package com.example

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.only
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.curriculum.BasicsCurriculum
import com.example.data.curriculum.DuolingoLessonGenerator
import com.example.data.curriculum.YemeniCurriculumCatalog
import com.example.domain.model.BasicsLesson
import com.example.domain.model.DuolingoLessonSession
import com.example.domain.model.YemeniBookType
import com.example.domain.model.YemeniUnit
import kotlinx.coroutines.launch
import com.example.ui.components.ASSISTANT_VOICE_OWNER
import com.example.ui.components.ConanSmartAssistantOverlay
import com.example.ui.conversation.ConversationScreen
import com.example.ui.conversation.ConversationViewModel
import com.example.ui.curriculum.CurriculumHubScreen
import com.example.ui.dashboard.DashboardScreen
import com.example.ui.duolingo.DuolingoLessonSessionScreen
import com.example.ui.navigation.BottomNavDestination
import com.example.ui.navigation.ConanRoutes
import com.example.ui.scanner.ScannerViewModel
import com.example.ui.theme.ConanEnglishTheme
import com.example.ui.wordbook.WordbookScreen
import com.example.ui.wordbook.WordbookViewModel
import com.example.ui.yemen7.YemeniTutorScreen
import com.example.ui.yemen7.YemeniTutorTab
import com.example.ui.yemen7.YemeniTutorViewModel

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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ConanEnglishApp() {
    val context = LocalContext.current.applicationContext
    val lifecycleOwner = LocalLifecycleOwner.current
    val appContainer = remember(context) {
        (context as? ConanApplication)?.container
            ?: ConanAppContainer(context as Application)
    }
    val repository = appContainer.repository
    val aiTutorRepository = appContainer.aiTutorRepository
    val ocrProcessor = appContainer.ocrProcessor
    val pdfRenderer = appContainer.pdfRenderer
    val voiceCoach = appContainer.voiceCoach
    val audioRecorder = appContainer.audioRecorder

    val isSpeakingTts by voiceCoach.isSpeakingTts.collectAsStateWithLifecycle()
    val globalListenState by voiceCoach.listenState.collectAsStateWithLifecycle()

    var activeDuolingoSession by remember { mutableStateOf<DuolingoLessonSession?>(null) }

    DisposableEffect(lifecycleOwner, voiceCoach, audioRecorder) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                voiceCoach.cancelListening()
                audioRecorder.cancelRecording()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            voiceCoach.cancelListening()
            audioRecorder.cancelRecording()
        }
    }

    val yemenTutorViewModel: YemeniTutorViewModel = viewModel(
        factory = YemeniTutorViewModel.Factory(pdfRenderer, repository, voiceCoach)
    )
    val conversationViewModel: ConversationViewModel = viewModel(
        factory = ConversationViewModel.Factory(repository, aiTutorRepository, voiceCoach, audioRecorder)
    )
    val scannerViewModel: ScannerViewModel = viewModel(
        factory = ScannerViewModel.Factory(ocrProcessor, repository, voiceCoach)
    )
    val wordbookViewModel: WordbookViewModel = viewModel(
        factory = WordbookViewModel.Factory(repository, voiceCoach)
    )

    val yemenUiState by yemenTutorViewModel.uiState.collectAsStateWithLifecycle()
    val wordbookUiState by wordbookViewModel.uiState.collectAsStateWithLifecycle()
    val learningPathSkills by repository.learningPathSkills.collectAsStateWithLifecycle(initialValue = emptyMap())
    val lessonProgressList by repository.lessonProgress.collectAsStateWithLifecycle(initialValue = emptyList())
    val roomProgressBestScores = remember(lessonProgressList) {
        lessonProgressList.associate { it.lessonId to it.bestScore }
    }
    val coroutineScope = rememberCoroutineScope()

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ConanRoutes.DASHBOARD

    LaunchedEffect(currentRoute) {
        voiceCoach.cancelListening()
        audioRecorder.cancelRecording()
    }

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

    val imeVisible = WindowInsets.isImeVisible

    if (activeDuolingoSession != null) {
        DuolingoLessonSessionScreen(
            session = activeDuolingoSession!!,
            voiceCoach = voiceCoach,
            onFinishSession = { report ->
                coroutineScope.launch {
                    repository.recordDuolingoSessionResult(report)
                }
                activeDuolingoSession = null
            }
        )
    } else {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 600.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing.only(
                    WindowInsetsSides.Horizontal + WindowInsetsSides.Top
                ),
                bottomBar = {
                    if (!useNavigationRail) {
                        NavigationBar(containerColor = com.example.ui.theme.CosmicSurface) {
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
                                    label = {
                                        Text(
                                            text = stringResource(dest.labelRes),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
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
                        NavigationRail(containerColor = com.example.ui.theme.CosmicSurface) {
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
                                    label = {
                                        Text(
                                            text = stringResource(dest.labelRes),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        NavHost(
                            navController = navController,
                            startDestination = ConanRoutes.DASHBOARD,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            composable(ConanRoutes.DASHBOARD) {
                                DashboardScreen(
                                    wordsSavedCount = wordbookUiState.words.size,
                                    casesSolvedCount = learningPathSkills.values.count { it.completed },
                                    isCloudAiActive = aiTutorRepository.isCloudAiConfigured,
                                    learningPathSkills = learningPathSkills,
                                    roomProgressBestScores = roomProgressBestScores,
                                    onNavigateToCurriculum = { semester ->
                                        yemenTutorViewModel.selectSemester(semester)
                                        navigateToTab(ConanRoutes.CURRICULUM)
                                    },
                                    onNavigateToSpeak = { navigateToTab(ConanRoutes.SPEAK) },
                                    onNavigateToDictionary = { navigateToTab(ConanRoutes.DICTIONARY) },
                                    onStartYemeniLesson = { section, unitNum ->
                                        val u = YemeniCurriculumCatalog.getUnit(unitNum)
                                        activeDuolingoSession = DuolingoLessonGenerator.generateForYemeniSection(
                                            section = section,
                                            unitNumber = unitNum,
                                            unitExercises = u.workbookExercises,
                                            unitVocab = u.vocabulary
                                        )
                                    },
                                    onOpenUnitBook = { unitNum, bookType ->
                                        yemenTutorViewModel.selectUnit(unitNum)
                                        yemenTutorViewModel.openBookAtCurrentUnit(bookType)
                                        yemenTutorViewModel.selectTab(YemeniTutorTab.BOOK)
                                        navController.navigate(ConanRoutes.YEMENI_TUTOR)
                                    },
                                    onStartUnitVocabQuiz = { unit ->
                                        activeDuolingoSession = DuolingoLessonGenerator.generateForVocabMasteryQuiz(unit)
                                    },
                                    onStartQuickLesson = {
                                        activeDuolingoSession = DuolingoLessonGenerator.generateForBasicsLesson(BasicsCurriculum.lessons.first())
                                    }
                                )
                            }
                            composable(ConanRoutes.CURRICULUM) {
                                CurriculumHubScreen(
                                    onOpenYemeniBookReader = { unitNumber, bookType ->
                                        yemenTutorViewModel.selectUnit(unitNumber)
                                        yemenTutorViewModel.openBookAtCurrentUnit(bookType)
                                        yemenTutorViewModel.selectTab(YemeniTutorTab.BOOK)
                                        navController.navigate(ConanRoutes.YEMENI_TUTOR)
                                    },
                                    onStartYemeniInteractiveLesson = { unit ->
                                        activeDuolingoSession = DuolingoLessonGenerator.generateForYemeniUnitReview(unit)
                                    },
                                    onStartBasicsLesson = { lesson ->
                                        activeDuolingoSession = DuolingoLessonGenerator.generateForBasicsLesson(lesson)
                                    },
                                    onOpenYemeniUnitOverview = { unitNumber ->
                                        yemenTutorViewModel.selectUnit(unitNumber)
                                        yemenTutorViewModel.selectTab(YemeniTutorTab.LESSONS)
                                        navController.navigate(ConanRoutes.YEMENI_TUTOR)
                                    },
                                    onStartYemeniSectionDuolingo = { section, unitNum ->
                                        val u = YemeniCurriculumCatalog.getUnit(unitNum)
                                        activeDuolingoSession = DuolingoLessonGenerator.generateForYemeniSection(
                                            section = section,
                                            unitNumber = unitNum,
                                            unitExercises = u.workbookExercises,
                                            unitVocab = u.vocabulary
                                        )
                                    },
                                    learningPathSkills = learningPathSkills,
                                    roomProgressBestScores = roomProgressBestScores,
                                    onStartVocabMasteryQuiz = { unit ->
                                        activeDuolingoSession = DuolingoLessonGenerator.generateForVocabMasteryQuiz(unit)
                                    }
                                )
                            }
                            composable(ConanRoutes.YEMENI_TUTOR) {
                                YemeniTutorScreen(
                                    viewModel = yemenTutorViewModel,
                                    onStartDuolingoLesson = { section, unitNum ->
                                        val u = YemeniCurriculumCatalog.getUnit(unitNum)
                                        activeDuolingoSession = DuolingoLessonGenerator.generateForYemeniSection(
                                            section = section,
                                            unitNumber = unitNum,
                                            unitExercises = u.workbookExercises,
                                            unitVocab = u.vocabulary
                                        )
                                    },
                                    onStartVocabQuiz = { unit ->
                                        activeDuolingoSession = DuolingoLessonGenerator.generateForVocabMasteryQuiz(unit)
                                    }
                                )
                            }
                            composable(ConanRoutes.SPEAK) {
                                ConversationScreen(viewModel = conversationViewModel)
                            }
                            composable(ConanRoutes.DICTIONARY) {
                                WordbookScreen(
                                    viewModel = wordbookViewModel,
                                    onPracticeWord = practiceWordInConversation
                                )
                            }
                        }

                        if (!imeVisible) {
                            val unitCtx = "Unit ${yemenUiState.selectedUnit.unitNumber}: ${yemenUiState.selectedUnit.titleEnglish} (${yemenUiState.selectedUnit.titleArabic}) - Book Page ${yemenUiState.currentPdfPage}"
                            ConanSmartAssistantOverlay(
                                currentRoute = currentRoute,
                                activeUnitContext = unitCtx,
                                aiTutorRepository = aiTutorRepository,
                                isSpeakingTts = isSpeakingTts,
                                listenState = globalListenState,
                                onStartAssistantListening = { voiceCoach.startListening(ASSISTANT_VOICE_OWNER) },
                                onStopAssistantListening = { voiceCoach.stopListening() },
                                onResetAssistantListening = { voiceCoach.resetListenState(ASSISTANT_VOICE_OWNER) },
                                onCreateSystemSpeechIntent = {
                                    voiceCoach.createSystemSpeechIntent("Ask Detective Conan in English or Arabic")
                                },
                                onNavigateToRoute = navigateToTab,
                                onSpeakEnglish = { text -> voiceCoach.speakEnglish(text, slow = false) },
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(
                                        end = 14.dp,
                                        bottom = if (currentRoute == ConanRoutes.SPEAK) 204.dp else 14.dp
                                    )
                            )
                        }
                    }
                }
            }
        }
    }
}
