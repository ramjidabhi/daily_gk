package com.gujaratexam.quiz.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.gujaratexam.quiz.R
import com.gujaratexam.quiz.domain.model.MathTopic
import com.gujaratexam.quiz.domain.model.Subject
import com.gujaratexam.quiz.ui.AppViewModel
import com.gujaratexam.quiz.ui.screens.home.HomeScreen
import com.gujaratexam.quiz.ui.screens.quiz.QuizScreen
import com.gujaratexam.quiz.ui.screens.result.ResultScreen
import com.gujaratexam.quiz.ui.screens.revision.RevisionScreen
import com.gujaratexam.quiz.ui.screens.settings.SettingsScreen

private object Routes {
    const val HOME = "home"
    const val REVISION = "revision"
    const val SETTINGS = "settings"
    const val QUIZ = "quiz"
    const val RESULT = "result"
}

@Composable
fun QuizNavHost(viewModel: AppViewModel) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    val showBottomBar = currentRoute in setOf(Routes.HOME, Routes.REVISION, Routes.SETTINGS)

    val dailySets by viewModel.dailySets.collectAsStateWithLifecycle()
    val streak by viewModel.streak.collectAsStateWithLifecycle()
    val revisionOverview by viewModel.revisionOverview.collectAsStateWithLifecycle()
    val quizState by viewModel.quizState.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val syncState by viewModel.syncState.collectAsStateWithLifecycle()
    val savedProgress by viewModel.savedProgress.collectAsStateWithLifecycle()

    val setTitlePrefix = stringResource(R.string.set_title, 1).replace("1", "").trim()
    val dueTitle = stringResource(R.string.rev_due_title)
    val wrongTitle = stringResource(R.string.rev_wrong_title)
    val bookmarksTitle = stringResource(R.string.rev_bookmarks_title)
    val quick10 = stringResource(R.string.rev_quick_10)
    val quick25 = stringResource(R.string.rev_quick_25)
    val quick50 = stringResource(R.string.rev_quick_50)
    val mathTitle = stringResource(R.string.subject_math)
    val gkTitle = stringResource(R.string.subject_gk)
    val caTitle = stringResource(R.string.subject_ca)
    val topicArithmetic = stringResource(R.string.topic_arithmetic)
    val topicPercent = stringResource(R.string.topic_percent_interest)
    val topicAvg = stringResource(R.string.topic_avg_ratio_work)
    val topicMensuration = stringResource(R.string.topic_mensuration)
    val topicReasoning = stringResource(R.string.topic_reasoning)

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    NavigationBarItem(
                        selected = currentRoute == Routes.HOME,
                        onClick = {
                            navController.navigate(Routes.HOME) {
                                launchSingleTop = true
                                popUpTo(Routes.HOME) { inclusive = false }
                            }
                        },
                        icon = { Icon(Icons.Default.Home, contentDescription = null) },
                        label = { Text(stringResource(R.string.nav_home)) }
                    )
                    NavigationBarItem(
                        selected = currentRoute == Routes.REVISION,
                        onClick = {
                            navController.navigate(Routes.REVISION) {
                                launchSingleTop = true
                                popUpTo(Routes.HOME) { inclusive = false }
                            }
                        },
                        icon = { Icon(Icons.Default.HistoryEdu, contentDescription = null) },
                        label = { Text(stringResource(R.string.nav_revision)) }
                    )
                    NavigationBarItem(
                        selected = currentRoute == Routes.SETTINGS,
                        onClick = {
                            navController.navigate(Routes.SETTINGS) {
                                launchSingleTop = true
                                popUpTo(Routes.HOME) { inclusive = false }
                            }
                        },
                        icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                        label = { Text(stringResource(R.string.nav_settings)) }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(padding)
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    dailySets = dailySets,
                    streak = streak,
                    dueReviewCount = revisionOverview.dueReviewCount,
                    lastUpdatedIst = settings.lastUpdatedIst,
                    syncState = syncState,
                    savedProgress = savedProgress,
                    onRefresh = viewModel::refreshRemoteFeed,
                    onResumeQuiz = { saved ->
                        viewModel.resumeSavedQuiz(saved) { navController.navigate(Routes.QUIZ) }
                    },
                    onDiscardSavedQuiz = viewModel::discardSavedQuiz,
                    onOpenSet = { set ->
                        viewModel.startDailySet(
                            date = set.date,
                            setNumber = set.setNumber,
                            title = "$setTitlePrefix ${set.setNumber}"
                        ) {
                            navController.navigate(Routes.QUIZ)
                        }
                    },
                    onOpenDueReview = {
                        viewModel.startDueReview(dueTitle) {
                            navController.navigate(Routes.QUIZ)
                        }
                    }
                )
            }

            composable(Routes.REVISION) {
                RevisionScreen(
                    overview = revisionOverview,
                    onOpenDueReview = {
                        viewModel.startDueReview(dueTitle) { navController.navigate(Routes.QUIZ) }
                    },
                    onOpenWrong = {
                        viewModel.startWrongReview(wrongTitle) { navController.navigate(Routes.QUIZ) }
                    },
                    onOpenBookmarks = {
                        viewModel.startBookmarksReview(bookmarksTitle) { navController.navigate(Routes.QUIZ) }
                    },
                    onStartQuick = { count ->
                        val title = when (count) {
                            10 -> quick10
                            25 -> quick25
                            else -> quick50
                        }
                        viewModel.startQuickQuiz(count, title) { navController.navigate(Routes.QUIZ) }
                    },
                    onStartMathTopic = { topic ->
                        val title = when (topic) {
                            MathTopic.ARITHMETIC -> topicArithmetic
                            MathTopic.PERCENTAGE_INTEREST -> topicPercent
                            MathTopic.AVERAGE_RATIO_WORK -> topicAvg
                            MathTopic.MENSURATION -> topicMensuration
                            MathTopic.REASONING -> topicReasoning
                        }
                        viewModel.startMathTopic(topic, title) { navController.navigate(Routes.QUIZ) }
                    },
                    onOpenSubject = { subject ->
                        val title = when (subject) {
                            Subject.MATH_REASONING -> mathTitle
                            Subject.GK -> gkTitle
                            Subject.CURRENT_AFFAIRS -> caTitle
                        }
                        viewModel.startBySubject(subject, title) { navController.navigate(Routes.QUIZ) }
                    },
                    onOpenDate = { date ->
                        viewModel.startByDate(date, date) { navController.navigate(Routes.QUIZ) }
                    }
                )
            }

            composable(Routes.SETTINGS) {
                SettingsScreen(
                    settings = settings,
                    onThemeChange = viewModel::setThemeMode,
                    onLargeTextChange = viewModel::setLargeText,
                    onMockModeChange = viewModel::setMockMode,
                    onNegativeMarkingChange = viewModel::setNegativeMarking,
                    onTimerChange = viewModel::setTimerEnabled,
                    onReminderToggle = viewModel::setReminderEnabled,
                    onReminderTimeChange = viewModel::setReminderTime
                )
            }

            composable(Routes.QUIZ) {
                QuizScreen(
                    state = quizState,
                    showTimer = settings.timerEnabled,
                    onSaveAndExit = {
                        viewModel.saveAndExitQuiz()
                        navController.popBackStack()
                    },
                    onSelectOption = viewModel::selectOption,
                    onPreviousQuestion = viewModel::previousQuestion,
                    onToggleBookmark = viewModel::toggleCurrentBookmark,
                    onNextOrFinish = {
                        viewModel.nextOrFinish {
                            navController.navigate(Routes.RESULT) {
                                popUpTo(Routes.QUIZ) { inclusive = true }
                            }
                        }
                    }
                )
            }

            composable(Routes.RESULT) {
                ResultScreen(
                    result = quizState.lastResult,
                    onGoHome = {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.HOME) { inclusive = true }
                        }
                    },
                    onPracticeWrong = {
                        viewModel.startWrongReview(wrongTitle) {
                            navController.navigate(Routes.QUIZ) {
                                popUpTo(Routes.HOME) { inclusive = false }
                            }
                        }
                    }
                )
            }
        }
    }
}
