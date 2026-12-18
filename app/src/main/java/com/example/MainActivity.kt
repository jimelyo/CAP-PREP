package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.ExamScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ResultScreen
import com.example.ui.screens.ReviewScreen
import com.example.ui.screens.TopicsScreen
import com.example.ui.state.AppDestination
import com.example.ui.state.CapViewModel
import com.example.ui.state.MainUiState
import com.example.ui.theme.TestCapTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: CapViewModel = viewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val resolvedDark = state.isDarkThemeOverride ?: isSystemInDarkTheme()
            TestCapTheme(darkTheme = resolvedDark) {
                TestCapApp(
                    viewModel = viewModel,
                    state = state,
                    isDarkTheme = resolvedDark,
                    onToggleTheme = { viewModel.toggleTheme(resolvedDark) }
                )
            }
        }
    }
}

private data class NavTab(
    val destination: AppDestination,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val mainTabs = listOf(
    NavTab(
        destination = AppDestination.Home,
        label = "Inicio",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_home"
    ),
    NavTab(
        destination = AppDestination.Topics,
        label = "Objetivos",
        selectedIcon = Icons.Filled.MenuBook,
        unselectedIcon = Icons.Outlined.MenuBook,
        testTag = "nav_topics"
    ),
    NavTab(
        destination = AppDestination.History,
        label = "Historial",
        selectedIcon = Icons.Filled.History,
        unselectedIcon = Icons.Outlined.History,
        testTag = "nav_history"
    )
)

@Composable
fun TestCapApp(
    viewModel: CapViewModel,
    state: MainUiState,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    if (state.isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
        return
    }

    AnimatedContent(
        targetState = state.destination,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "app_destination"
    ) { dest ->
        when (dest) {
            AppDestination.Exam -> {
                val exam = state.activeExam
                if (exam != null) {
                    ExamScreen(
                        session = exam,
                        bookmarkedIds = state.bookmarkedIds,
                        isDarkTheme = isDarkTheme,
                        showQuestionGrid = state.showQuestionGrid,
                        showExitDialog = state.showExitDialog,
                        showFinishDialog = state.showFinishDialog,
                        onToggleTheme = onToggleTheme,
                        onSelectAnswer = viewModel::selectAnswer,
                        onClearAnswer = viewModel::clearCurrentAnswer,
                        onNext = viewModel::nextQuestion,
                        onPrevious = viewModel::previousQuestion,
                        onJumpToIndex = viewModel::jumpToQuestion,
                        onToggleBookmark = viewModel::toggleBookmarkCurrent,
                        onShowGrid = viewModel::setQuestionGridVisible,
                        onShowExitDialog = viewModel::setExitDialogVisible,
                        onShowFinishDialog = viewModel::setFinishDialogVisible,
                        onConfirmExit = viewModel::confirmExitExam,
                        onConfirmFinish = viewModel::finishExam
                    )
                }
            }

            AppDestination.Result -> {
                val result = state.lastResult
                if (result != null) {
                    ResultScreen(
                        result = result,
                        onOpenReview = viewModel::openReview,
                        onRetryWrong = viewModel::retryWrongFromLastResult,
                        onGoHome = viewModel::returnHomeFromResult
                    )
                }
            }

            AppDestination.Review -> {
                val result = state.lastResult
                if (result != null) {
                    ReviewScreen(
                        result = result,
                        filter = state.reviewFilter,
                        bookmarkedIds = state.bookmarkedIds,
                        onSelectFilter = viewModel::setReviewFilter,
                        onToggleBookmark = viewModel::toggleBookmark,
                        onBack = viewModel::returnToResult
                    )
                }
            }

            AppDestination.Home,
            AppDestination.Topics,
            AppDestination.History -> {
                if (dest != AppDestination.Home) {
                    BackHandler { viewModel.selectTab(AppDestination.Home) }
                }
                AdaptiveTabShell(
                    state = state,
                    currentDestination = dest,
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = onToggleTheme,
                    onSelectTab = viewModel::selectTab,
                    viewModel = viewModel
                )
            }
        }
    }
}

@Composable
private fun AdaptiveTabShell(
    state: MainUiState,
    currentDestination: AppDestination,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onSelectTab: (AppDestination) -> Unit,
    viewModel: CapViewModel
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        if (useRail) {
            Row(modifier = Modifier.fillMaxSize()) {
                NavigationRail(
                    modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars),
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    mainTabs.forEach { tab ->
                        val selected = currentDestination == tab.destination
                        NavigationRailItem(
                            selected = selected,
                            onClick = { onSelectTab(tab.destination) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label
                                )
                            },
                            label = { Text(tab.label) },
                            modifier = Modifier.testTag(tab.testTag)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.statusBars)
                ) {
                    TabContent(
                        destination = currentDestination,
                        state = state,
                        isDarkTheme = isDarkTheme,
                        onToggleTheme = onToggleTheme,
                        viewModel = viewModel,
                        contentPadding = PaddingValues(0.dp)
                    )
                }
            }
        } else {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        mainTabs.forEach { tab ->
                            val selected = currentDestination == tab.destination
                            NavigationBarItem(
                                selected = selected,
                                onClick = { onSelectTab(tab.destination) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = innerPadding.calculateBottomPadding())
                ) {
                    TabContent(
                        destination = currentDestination,
                        state = state,
                        isDarkTheme = isDarkTheme,
                        onToggleTheme = onToggleTheme,
                        viewModel = viewModel,
                        contentPadding = PaddingValues(
                            top = innerPadding.calculateTopPadding(),
                            bottom = 8.dp
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun TabContent(
    destination: AppDestination,
    state: MainUiState,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    viewModel: CapViewModel,
    contentPadding: PaddingValues
) {
    when (destination) {
        AppDestination.Home -> HomeScreen(
            state = state,
            isDarkTheme = isDarkTheme,
            onToggleTheme = onToggleTheme,
            onSelectSpecialty = viewModel::selectSpecialty,
            onSelectExamType = viewModel::selectExamType,
            onSelectCorrectionMode = viewModel::selectCorrectionMode,
            onStartConfiguredExam = viewModel::startConfiguredExam,
            onStartQuickDrill = { viewModel.startQuickDrill(20) },
            onStartFailedDrill = viewModel::startFailedQuestionsDrill,
            onStartBookmarkedDrill = viewModel::startBookmarkedDrill,
            onOpenTopics = { viewModel.selectTab(AppDestination.Topics) },
            contentPadding = contentPadding
        )

        AppDestination.Topics -> TopicsScreen(
            state = state,
            isDarkTheme = isDarkTheme,
            onToggleTheme = onToggleTheme,
            onSelectCorrectionMode = viewModel::selectCorrectionMode,
            onObjectiveClick = viewModel::openObjectivePicker,
            onDismissPicker = viewModel::dismissObjectivePicker,
            onStartObjectiveWithLimit = viewModel::startObjectiveExam,
            contentPadding = contentPadding
        )

        AppDestination.History -> HistoryScreen(
            history = state.history,
            questionCount = state.questionBank.size,
            isDarkTheme = isDarkTheme,
            onToggleTheme = onToggleTheme,
            onDeleteItem = viewModel::deleteHistoryEntry,
            onClearAll = viewModel::clearAllHistory,
            contentPadding = contentPadding
        )

        else -> Unit
    }
}
