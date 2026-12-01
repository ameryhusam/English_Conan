package com.example.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.School
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R

object ConanRoutes {
    const val YEMEN_7TH = "yemen7"
    const val BASICS = "basics"
    const val SPEAK = "speak"
    const val SCANNER = "scanner"
    const val WORDBOOK = "wordbook"
}

enum class BottomNavDestination(
    val route: String,
    @StringRes val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    YEMEN_7TH(
        route = ConanRoutes.YEMEN_7TH,
        labelRes = R.string.nav_yemen7,
        selectedIcon = Icons.Filled.School,
        unselectedIcon = Icons.Outlined.School,
        testTag = "nav_yemen7"
    ),
    BASICS(
        route = ConanRoutes.BASICS,
        labelRes = R.string.nav_basics,
        selectedIcon = Icons.AutoMirrored.Filled.MenuBook,
        unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook,
        testTag = "nav_basics"
    ),
    SPEAK(
        route = ConanRoutes.SPEAK,
        labelRes = R.string.nav_speak,
        selectedIcon = Icons.Filled.RecordVoiceOver,
        unselectedIcon = Icons.Outlined.RecordVoiceOver,
        testTag = "nav_speak"
    ),
    SCANNER(
        route = ConanRoutes.SCANNER,
        labelRes = R.string.nav_scanner,
        selectedIcon = Icons.Filled.CameraAlt,
        unselectedIcon = Icons.Outlined.CameraAlt,
        testTag = "nav_scanner"
    ),
    WORDBOOK(
        route = ConanRoutes.WORDBOOK,
        labelRes = R.string.nav_wordbook,
        selectedIcon = Icons.Filled.Book,
        unselectedIcon = Icons.Outlined.Book,
        testTag = "nav_wordbook"
    )
}
