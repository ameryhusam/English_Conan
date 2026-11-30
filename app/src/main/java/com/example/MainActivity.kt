package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.ai.LocalFallbackAiTutorRepository
import com.example.data.local.AppDatabase
import com.example.data.repository.LearningRepository
import com.example.ocr.OcrProcessor
import com.example.speech.VoiceCoachManager
import com.example.ui.basics.BasicsScreen
import com.example.ui.basics.BasicsViewModel
import com.example.ui.conversation.ConversationScreen
import com.example.ui.conversation.ConversationViewModel
import com.example.ui.navigation.BottomNavDestination
import com.example.ui.navigation.ConanRoutes
import com.example.ui.scanner.ScannerScreen
import com.example.ui.scanner.ScannerViewModel
import com.example.ui.theme.ConanEnglishTheme
import com.example.ui.wordbook.WordbookScreen
import com.example.ui.wordbook.WordbookViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ConanEnglishTheme {
                ConanEnglishApp()
            }
        }
    }
}

@Composable
fun ConanEnglishApp() {
    val context = LocalContext.current.applicationContext
    val database = remember { AppDatabase.getInstance(context) }
    val repository = remember { LearningRepository(database.wordDao(), database.lessonProgressDao()) }
    val aiTutorRepository = remember { LocalFallbackAiTutorRepository() }
    val ocrProcessor = remember { OcrProcessor(context) }
    val voiceCoach = remember { VoiceCoachManager(context) }

    DisposableEffect(voiceCoach) {
        onDispose {
            voiceCoach.release()
        }
    }

    val basicsViewModel: BasicsViewModel = viewModel(
        factory = BasicsViewModel.Factory(repository, voiceCoach)
    )
    val conversationViewModel: ConversationViewModel = viewModel(
        factory = ConversationViewModel.Factory(repository, aiTutorRepository, voiceCoach)
    )
    val scannerViewModel: ScannerViewModel = viewModel(
        factory = ScannerViewModel.Factory(ocrProcessor, repository, voiceCoach)
    )
    val wordbookViewModel: WordbookViewModel = viewModel(
        factory = WordbookViewModel.Factory(repository, voiceCoach)
    )

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ConanRoutes.BASICS

    val navigateToTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val practiceWordInConversation: (String) -> Unit = { word ->
        conversationViewModel.startWordPractice(word)
        navigateToTab(ConanRoutes.SPEAK)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useNavigationRail) {
                    NavigationBar {
                        BottomNavDestination.entries.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    NavigationRail {
                        BottomNavDestination.entries.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = ConanRoutes.BASICS,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(ConanRoutes.BASICS) {
                        BasicsScreen(viewModel = basicsViewModel)
                    }
                    composable(ConanRoutes.SPEAK) {
                        ConversationScreen(viewModel = conversationViewModel)
                    }
                    composable(ConanRoutes.SCANNER) {
                        ScannerScreen(
                            viewModel = scannerViewModel,
                            onPracticeWord = practiceWordInConversation
                        )
                    }
                    composable(ConanRoutes.WORDBOOK) {
                        WordbookScreen(
                            viewModel = wordbookViewModel,
                            onPracticeWord = practiceWordInConversation
                        )
                    }
                }
            }
        }
    }
}
