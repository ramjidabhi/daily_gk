package com.gujaratexam.quiz.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.gujaratexam.quiz.R
import com.gujaratexam.quiz.audio.GujaratiTtsHelper
import com.gujaratexam.quiz.domain.model.AppLanguage
import com.gujaratexam.quiz.domain.model.MathTopic
import com.gujaratexam.quiz.domain.model.Subject
import com.gujaratexam.quiz.ui.AppViewModel
import com.gujaratexam.quiz.ui.screens.home.HomeScreen
import com.gujaratexam.quiz.ui.screens.practice.PracticeScreen
import com.gujaratexam.quiz.ui.screens.quiz.QuizScreen
import com.gujaratexam.quiz.ui.screens.result.ResultScreen
import com.gujaratexam.quiz.ui.screens.revision.RevisionScreen
import com.gujaratexam.quiz.ui.screens.settings.SettingsScreen
import com.gujaratexam.quiz.ui.theme.BrandBlue

private object Routes {
    const val HOME = "home"
    const val PRACTICE = "practice"
    const val REVISION = "revision"
    const val SETTINGS = "settings"
    const val QUIZ = "quiz"
    const val RESULT = "result"
}

@Composable
fun QuizNavHost(
    viewModel: AppViewModel,
    ttsHelper: GujaratiTtsHelper
) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    val showBottomBar = currentRoute in setOf(Routes.HOME, Routes.PRACTICE, Routes.REVISION, Routes.SETTINGS)

    val homeTopics by viewModel.homeTopics.collectAsStateWithLifecycle()
    val completedTopics by viewModel.completedHomeTopics.collectAsStateWithLifecycle()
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
    val yesterdayTitle = stringResource(R.string.rev_yesterday)
    val last7Title = stringResource(R.string.rev_last_7_days)

    val totalBankCount = revisionOverview.mathCount + revisionOverview.gkCount + revisionOverview.caCount

    val dailyQuizTitle = stringResource(R.string.home_daily_quiz)

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    val itemColors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    )
                    NavigationBarItem(
                        selected = currentRoute == Routes.HOME,
                        onClick = {
                            navController.navigate(Routes.HOME) {
                                launchSingleTop = true
                                popUpTo(Routes.HOME) { inclusive = false }
                            }
                        },
                        colors = itemColors,
                        icon = { Icon(Icons.Default.Home, contentDescription = null) },
                        label = { Text(stringResource(R.string.nav_home), maxLines = 1, overflow = TextOverflow.Ellipsis) }
                    )
                    NavigationBarItem(
                        selected = currentRoute == Routes.PRACTICE,
                        onClick = {
                            navController.navigate(Routes.PRACTICE) {
                                launchSingleTop = true
                                popUpTo(Routes.HOME) { inclusive = false }
                            }
                        },
                        colors = itemColors,
                        icon = { Icon(Icons.Default.FitnessCenter, contentDescription = null) },
                        label = { Text(stringResource(R.string.nav_practice), maxLines = 1, overflow = TextOverflow.Ellipsis) }
                    )
                    NavigationBarItem(
                        selected = currentRoute == Routes.REVISION,
                        onClick = {
                            navController.navigate(Routes.REVISION) {
                                launchSingleTop = true
                                popUpTo(Routes.HOME) { inclusive = false }
                            }
                        },
                        colors = itemColors,
                        icon = { Icon(Icons.Default.HistoryEdu, contentDescription = null) },
                        label = { Text(stringResource(R.string.nav_revision), maxLines = 1, overflow = TextOverflow.Ellipsis) }
                    )
                    NavigationBarItem(
                        selected = currentRoute == Routes.SETTINGS,
                        onClick = {
                            navController.navigate(Routes.SETTINGS) {
                                launchSingleTop = true
                                popUpTo(Routes.HOME) { inclusive = false }
                            }
                        },
                        colors = itemColors,
                        icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                        label = { Text(stringResource(R.string.nav_settings), maxLines = 1, overflow = TextOverflow.Ellipsis) }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            enterTransition = { fadeIn(animationSpec = tween(180)) },
            exitTransition = { fadeOut(animationSpec = tween(140)) },
            modifier = Modifier.padding(padding)
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    homeTopics = homeTopics,
                    completedTopicScores = completedTopics,
                    streak = streak,
                    dueReviewCount = revisionOverview.dueReviewCount,
                    mistakeVaultCount = revisionOverview.wrongCount,
                    lastUpdatedIst = settings.lastUpdatedIst,
                    syncState = syncState,
                    savedProgress = savedProgress,
                    studentName = settings.studentName,
                    appLanguage = settings.appLanguage,
                    onRefresh = viewModel::refreshRemoteFeed,
                    onResumeQuiz = { saved ->
                        viewModel.resumeSavedQuiz(saved) { navController.navigate(Routes.QUIZ) }
                    },
                    onDiscardSavedQuiz = viewModel::discardSavedQuiz,
                    onOpenTopic = { bucket, title ->
                        viewModel.startHomeTopic(bucket, title) {
                            navController.navigate(Routes.QUIZ)
                        }
                    },
                    onStartDailyAll = {
                        viewModel.startAllTodayQuestions(dailyQuizTitle) {
                            navController.navigate(Routes.QUIZ)
                        }
                    },
                    onOpenDueReview = {
                        viewModel.startDueReview(dueTitle) {
                            navController.navigate(Routes.QUIZ)
                        }
                    },
                    onOpenMistakeVault = {
                        viewModel.startWrongReview(wrongTitle) {
                            navController.navigate(Routes.QUIZ)
                        }
                    },
                    onStartQuick = { count ->
                        val title = when (count) {
                            10 -> quick10
                            25 -> quick25
                            else -> quick50
                        }
                        viewModel.startQuickQuiz(count, title) { navController.navigate(Routes.QUIZ) }
                    },
                    onCycleLanguage = {
                        val next = when (settings.appLanguage) {
                            AppLanguage.GUJARATI -> AppLanguage.ENGLISH
                            AppLanguage.ENGLISH -> AppLanguage.BILINGUAL
                            AppLanguage.BILINGUAL -> AppLanguage.GUJARATI
                        }
                        viewModel.setAppLanguage(next)
                    },
                    onOpenSettings = {
                        navController.navigate(Routes.SETTINGS) {
                            launchSingleTop = true
                            popUpTo(Routes.HOME) { inclusive = false }
                        }
                    }
                )
            }

            composable(Routes.PRACTICE) {
                PracticeScreen(
                    overview = revisionOverview,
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
                    onOpenYesterday = {
                        viewModel.startYesterdayQuestions(yesterdayTitle) { navController.navigate(Routes.QUIZ) }
                    },
                    onOpenLastSevenDays = {
                        viewModel.startLastSevenDaysQuestions(last7Title) { navController.navigate(Routes.QUIZ) }
                    },
                    onOpenDate = { date ->
                        viewModel.startByDate(date, date) { navController.navigate(Routes.QUIZ) }
                    },
                    onOpenSubject = { subject ->
                        val title = when (subject) {
                            Subject.MATH_REASONING -> mathTitle
                            Subject.GK -> gkTitle
                            Subject.CURRENT_AFFAIRS -> caTitle
                        }
                        viewModel.startBySubject(subject, title) { navController.navigate(Routes.QUIZ) }
                    }
                )
            }

            composable(Routes.SETTINGS) {
                SettingsScreen(
                    settings = settings,
                    totalBankCount = totalBankCount,
                    ttsHelper = ttsHelper,
                    onRefreshFeed = viewModel::refreshRemoteFeed,
                    onLanguageChange = viewModel::setAppLanguage,
                    onThemeChange = viewModel::setThemeMode,
                    onLargeTextChange = viewModel::setLargeText,
                    onMockModeChange = viewModel::setMockMode,
                    onNegativeMarkingChange = viewModel::setNegativeMarking,
                    onTimerChange = viewModel::setTimerEnabled,
                    onReminderToggle = viewModel::setReminderEnabled,
                    onSlotToggle = viewModel::setSlotReminderEnabled,
                    onSlotTimeChange = viewModel::setSlotReminderTime,
                    onSaveProfile = viewModel::saveProfile
                )
            }

            composable(Routes.QUIZ) {
                QuizScreen(
                    state = quizState,
                    showTimer = settings.timerEnabled,
                    appLanguage = settings.appLanguage,
                    ttsHelper = ttsHelper,
                    onSaveAndExit = {
                        viewModel.saveAndExitQuiz()
                        navController.popBackStack()
                    },
                    onSelectOption = viewModel::selectOption,
                    onPreviousQuestion = viewModel::previousQuestion,
                    onJumpToQuestion = viewModel::jumpToQuestion,
                    onToggleBookmark = viewModel::toggleCurrentBookmark,
                    onNextOrFinish = {
                        viewModel.nextOrFinish {
                            navController.navigate(Routes.RESULT) {
                                popUpTo(Routes.QUIZ) { inclusive = true }
                            }
                        }
                    },
                    onFinishTestNow = {
                        viewModel.finishQuizNow {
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
                    appLanguage = settings.appLanguage,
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
                    },
                    onPracticeAgain = {
                        viewModel.startQuickQuiz(25, quick25) {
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
