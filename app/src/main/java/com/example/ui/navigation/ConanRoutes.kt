package com.example.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R

object ConanRoutes {
    const val DASHBOARD = "dashboard"
    const val CURRICULUM = "curriculum"
    const val SPEAK = "speak"
    const val DICTIONARY = "dictionary"
    const val YEMENI_TUTOR = "yemeni_tutor"
}

enum class BottomNavDestination(
    val route: String,
    @StringRes val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    DASHBOARD(
        route = ConanRoutes.DASHBOARD,
        labelRes = R.string.nav_dashboard,
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_dashboard"
    ),
    CURRICULUM(
        route = ConanRoutes.CURRICULUM,
        labelRes = R.string.nav_curriculum,
        selectedIcon = Icons.AutoMirrored.Filled.MenuBook,
        unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook,
        testTag = "nav_curriculum"
    ),
    SPEAK(
        route = ConanRoutes.SPEAK,
        labelRes = R.string.nav_speak,
        selectedIcon = Icons.Filled.RecordVoiceOver,
        unselectedIcon = Icons.Outlined.RecordVoiceOver,
        testTag = "nav_speak"
    ),
    DICTIONARY(
        route = ConanRoutes.DICTIONARY,
        labelRes = R.string.nav_dictionary,
        selectedIcon = Icons.Filled.Book,
        unselectedIcon = Icons.Filled.Book,
        testTag = "nav_dictionary"
    )
}
