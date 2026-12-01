package com.example.books

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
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

    suspend fun getPageCount(bookType: YemeniBookType): Int = withContext(Dispatchers.IO) {
        renderMutex.withLock {
            val file = ensureCachedBookFile(bookType)
            ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                PdfRenderer(pfd).use { renderer ->
                    renderer.pageCount
                }
            }
        }
    }

    suspend fun renderPage(
        bookType: YemeniBookType,
        pageNumber1Based: Int,
        targetWidthPx: Int = 1080
    ): RenderedBookPage = withContext(Dispatchers.IO) {
        renderMutex.withLock {
            val file = ensureCachedBookFile(bookType)
            ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                PdfRenderer(pfd).use { renderer ->
                    val total = renderer.pageCount.coerceAtLeast(1)
                    val safeIndex = (pageNumber1Based - 1).coerceIn(0, total - 1)
                    renderer.openPage(safeIndex).use { page ->
                        val width = targetWidthPx.coerceIn(480, 1440)
                        val scale = width.toFloat() / page.width.coerceAtLeast(1).toFloat()
                        val height = (page.height * scale).toInt().coerceAtLeast(1)
                        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                        Canvas(bitmap).drawColor(Color.WHITE)
                        page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        RenderedBookPage(
                            bitmap = bitmap,
                            pageNumber1Based = safeIndex + 1,
                            totalPages = total
                        )
                    }
                }
            }
        }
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
