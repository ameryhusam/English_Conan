package com.example.books

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.util.LruCache
import com.example.domain.model.YemeniBookType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File

data class RenderedBookPage(
    val bitmap: Bitmap,
    val pageNumber1Based: Int,
    val totalPages: Int
)

class PdfBookPageRenderer(private val context: Context) {

    private val renderMutex = Mutex()
    private val cachedFiles = mutableMapOf<YemeniBookType, File>()
    private val pageCounts = mutableMapOf<YemeniBookType, Int>()

    // Cache up to ~20 MB of rendered page bitmaps for instant page flipping without GC thrashing
    private val maxCacheKb = (Runtime.getRuntime().maxMemory() / 1024L / 8L)
        .toInt()
        .coerceIn(8 * 1024, 24 * 1024)

    private val bitmapCache = object : LruCache<String, Bitmap>(maxCacheKb) {
        override fun sizeOf(key: String, value: Bitmap): Int {
            return (value.allocationByteCount / 1024).coerceAtLeast(1)
        }
    }

    private fun cacheKey(bookType: YemeniBookType, page1Based: Int, widthPx: Int): String {
        return "${bookType.name}_${page1Based}_$widthPx"
    }

    suspend fun getPageCount(bookType: YemeniBookType): Int = withContext(Dispatchers.IO) {
        pageCounts[bookType]?.let { return@withContext it }
        renderMutex.withLock {
            pageCounts[bookType]?.let { return@withLock it }
            val file = ensureCachedBookFile(bookType)
            ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                PdfRenderer(pfd).use { renderer ->
                    renderer.pageCount.coerceAtLeast(1).also { pageCounts[bookType] = it }
                }
            }
        }
    }

    suspend fun renderPage(
        bookType: YemeniBookType,
        pageNumber1Based: Int,
        targetWidthPx: Int = 1080
    ): RenderedBookPage = withContext(Dispatchers.IO) {
        val safeWidth = targetWidthPx.coerceIn(480, 1440)
        val knownTotal = pageCounts[bookType]
        if (knownTotal != null) {
            val safePage = pageNumber1Based.coerceIn(1, knownTotal)
            bitmapCache.get(cacheKey(bookType, safePage, safeWidth))?.let { cached ->
                if (!cached.isRecycled) {
                    return@withContext RenderedBookPage(cached, safePage, knownTotal)
                }
            }
        }

        renderMutex.withLock {
            val file = ensureCachedBookFile(bookType)
            ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                PdfRenderer(pfd).use { renderer ->
                    val total = renderer.pageCount.coerceAtLeast(1)
                    pageCounts[bookType] = total
                    val safeIndex = (pageNumber1Based - 1).coerceIn(0, total - 1)
                    val safePage = safeIndex + 1
                    val key = cacheKey(bookType, safePage, safeWidth)

                    bitmapCache.get(key)?.let { cached ->
                        if (!cached.isRecycled) {
                            return@withLock RenderedBookPage(cached, safePage, total)
                        }
                    }

                    renderer.openPage(safeIndex).use { page ->
                        val scale = safeWidth.toFloat() / page.width.coerceAtLeast(1).toFloat()
                        val height = (page.height * scale).toInt().coerceAtLeast(1)
                        val bitmap = Bitmap.createBitmap(safeWidth, height, Bitmap.Config.ARGB_8888)
                        Canvas(bitmap).drawColor(Color.WHITE)
                        page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        bitmapCache.put(key, bitmap)
                        RenderedBookPage(
                            bitmap = bitmap,
                            pageNumber1Based = safePage,
                            totalPages = total
                        )
                    }
                }
            }
        }
    }

    suspend fun prefetchPage(
        bookType: YemeniBookType,
        pageNumber1Based: Int,
        targetWidthPx: Int = 1080
    ) {
        runCatching {
            val total = pageCounts[bookType] ?: getPageCount(bookType)
            if (pageNumber1Based in 1..total) {
                renderPage(bookType, pageNumber1Based, targetWidthPx)
            }
        }
    }

    fun clearMemoryCache() {
        bitmapCache.evictAll()
    }

    private fun ensureCachedBookFile(bookType: YemeniBookType): File {
        cachedFiles[bookType]?.let { existing ->
            if (existing.exists() && existing.length() > 0L) return existing
        }
        val booksDir = File(context.cacheDir, "books").apply { mkdirs() }
        val outFile = File(booksDir, bookType.cacheFileName)
        if (!outFile.exists() || outFile.length() == 0L) {
            context.assets.open(bookType.assetPath).use { input ->
                outFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
        }
        cachedFiles[bookType] = outFile
        return outFile
    }
}
