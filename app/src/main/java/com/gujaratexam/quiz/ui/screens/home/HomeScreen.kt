package com.gujaratexam.quiz.ui.screens.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SquareFoot
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gujaratexam.quiz.R
import com.gujaratexam.quiz.domain.logic.HomeTopicBucket
import com.gujaratexam.quiz.domain.logic.HomeTopicId
import com.gujaratexam.quiz.domain.model.AppLanguage
import com.gujaratexam.quiz.domain.model.SavedQuizProgress
import com.gujaratexam.quiz.domain.model.StreakInfo
import com.gujaratexam.quiz.domain.model.SyncStatus
import com.gujaratexam.quiz.ui.SyncUiState
import com.gujaratexam.quiz.ui.components.DailySubjectCard
import com.gujaratexam.quiz.ui.components.DashboardHeroCard
import com.gujaratexam.quiz.ui.components.SectionHeader
import com.gujaratexam.quiz.ui.components.StreakCard
import com.gujaratexam.quiz.ui.theme.BrandBlue
import com.gujaratexam.quiz.ui.theme.BrandBlueLight
import com.gujaratexam.quiz.ui.theme.LocalQuizColors
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    homeTopics: List<HomeTopicBucket>,
    completedTopicScores: Map<String, String>,
    streak: StreakInfo,
    dueReviewCount: Int,
    mistakeVaultCount: Int = 0,
    lastUpdatedIst: String?,
    syncState: SyncUiState,
    savedProgress: SavedQuizProgress?,
    studentName: String = "",
    appLanguage: AppLanguage = AppLanguage.GUJARATI,
    onRefresh: () -> Unit,
    onResumeQuiz: (SavedQuizProgress) -> Unit,
    onDiscardSavedQuiz: () -> Unit,
    onOpenTopic: (HomeTopicBucket, String) -> Unit,
    onStartDailyAll: () -> Unit = {},
    onOpenDueReview: () -> Unit,
    onOpenMistakeVault: () -> Unit = {},
    onStartQuick: (Int) -> Unit = {},
    onCycleLanguage: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val totalQuestions = homeTopics.sumOf { it.count }
    val completedQuestions = homeTopics
        .filter { it.id.name in completedTopicScores }
        .sumOf { it.count }

    val hour = remember { LocalTime.now().hour }
    val cleanName = studentName.trim()
    val greetingText = if (cleanName.isNotEmpty()) {
        val namedRes = when {
            hour < 12 -> R.string.greeting_named_morning
            hour < 17 -> R.string.greeting_named_afternoon
            else -> R.string.greeting_named_evening
        }
        stringResource(namedRes, cleanName)
    } else {
        val defaultRes = when {
            hour < 12 -> R.string.greeting_morning
            hour < 17 -> R.string.greeting_afternoon
            else -> R.string.greeting_evening
        }
        stringResource(defaultRes)
    }
    val todayFormatted = remember {
        LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM", Locale.ENGLISH))
    }

    val heroCtaLabel = when {
        totalQuestions > 0 && completedQuestions >= totalQuestions -> stringResource(R.string.hero_all_done)
        else -> stringResource(R.string.hero_start_quiz)
    }

    val quizColors = LocalQuizColors.current

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BrandBlue,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.School,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "$greetingText · $todayFormatted",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.80f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = onRefresh,
                        enabled = syncState.status != SyncStatus.LOADING
                    ) {
                        if (syncState.status == SyncStatus.LOADING) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = stringResource(R.string.refresh_questions),
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                    Surface(
                        onClick = onCycleLanguage,
                        color = Color.White.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier.padding(end = 2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Translate,
                                contentDescription = stringResource(R.string.settings_language_section),
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = when (appLanguage) {
                                    AppLanguage.GUJARATI -> stringResource(R.string.lang_short_gu)
                                    AppLanguage.ENGLISH -> stringResource(R.string.lang_short_en)
                                    AppLanguage.BILINGUAL -> stringResource(R.string.lang_short_both)
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = stringResource(R.string.profile_section_title),
                            modifier = Modifier.size(23.dp)
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero Goal Card (starts all 100 fresh daily questions)
            DashboardHeroCard(
                totalQuestions = totalQuestions,
                completedQuestions = completedQuestions,
                currentStreak = streak.currentStreak,
                ctaLabel = heroCtaLabel,
                onStartQuiz = onStartDailyAll
            )

            // Resume banner (only when unfinished session exists)
            if (savedProgress != null && savedProgress.questionIds.isNotEmpty()) {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.resume_title),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = stringResource(
                                    R.string.resume_subtitle,
                                    savedProgress.title,
                                    savedProgress.currentIndex + 1,
                                    savedProgress.questionIds.size
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        TextButton(
                            onClick = { onResumeQuiz(savedProgress) },
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Text(stringResource(R.string.resume_action))
                        }
                        TextButton(
                            onClick = onDiscardSavedQuiz,
                            contentPadding = PaddingValues(horizontal = 6.dp)
                        ) {
                            Text(stringResource(R.string.resume_discard))
                        }
                    }
                }
            }

            // Calm, unboxed 4-Subject Shortcut row on canvas
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                val gkBucket = homeTopics.firstOrNull { it.id == HomeTopicId.GENERAL_KNOWLEDGE }
                val mathBucket = homeTopics.firstOrNull { it.id == HomeTopicId.ARITHMETIC }
                val reasonBucket = homeTopics.firstOrNull { it.id == HomeTopicId.REASONING }
                val caBucket = homeTopics.firstOrNull { it.id == HomeTopicId.CURRENT_AFFAIRS }

                val gkLabel = stringResource(R.string.home_shortcut_gk)
                val mathLabel = stringResource(R.string.home_shortcut_math)
                val reasonLabel = stringResource(R.string.home_shortcut_reasoning)
                val caLabel = stringResource(R.string.home_shortcut_ca)

                ShortcutCircle(gkLabel, Icons.Default.Public, Color(0xFFB45309), Color(0xFFFFF4DC)) {
                    gkBucket?.let { onOpenTopic(it, gkLabel) }
                }
                ShortcutCircle(mathLabel, Icons.Default.Calculate, Color(0xFF173B73), Color(0xFFE3ECFC)) {
                    mathBucket?.let { onOpenTopic(it, mathLabel) }
                }
                ShortcutCircle(reasonLabel, Icons.Default.Psychology, Color(0xFF6B46C1), Color(0xFFF1EBFE)) {
                    reasonBucket?.let { onOpenTopic(it, reasonLabel) }
                }
                ShortcutCircle(caLabel, Icons.Default.Newspaper, Color(0xFFD94B4B), Color(0xFFFDEAEA)) {
                    caBucket?.let { onOpenTopic(it, caLabel) }
                }
            }

            // Sleek single-line Quick Practice segmented row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(10 to R.string.rev_quick_10, 25 to R.string.rev_quick_25, 50 to R.string.rev_quick_50).forEach { (cnt, resId) ->
                    Surface(
                        onClick = { onStartQuick(cnt) },
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = stringResource(resId),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }

            // Mistake Vault compact banner (only when mistakes > 0)
            if (mistakeVaultCount > 0) {
                Surface(
                    onClick = onOpenMistakeVault,
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.25f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ErrorOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.rev_wrong_title),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Text(
                                text = stringResource(R.string.rev_wrong_subtitle, mistakeVaultCount),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.85f)
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }

            // Due review reminder (only when due > 0)
            if (dueReviewCount > 0) {
                Surface(
                    onClick = onOpenDueReview,
                    color = quizColors.amberBg,
                    border = BorderStroke(1.dp, quizColors.amberBorder.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = null,
                            tint = quizColors.amberText,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.due_review_banner, dueReviewCount),
                            color = quizColors.amberText,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Daily Streak Card with 7-day consistency dots
            StreakCard(streak = streak)

            // Minimal inline sync status line
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(enabled = syncState.status != SyncStatus.LOADING, onClick = onRefresh)
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                Icon(
                    imageVector = if (syncState.status == SyncStatus.ERROR) Icons.Default.CloudOff else Icons.Default.CloudDone,
                    contentDescription = null,
                    tint = if (syncState.status == SyncStatus.ERROR) MaterialTheme.colorScheme.error else quizColors.successText,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = when {
                        syncState.status == SyncStatus.LOADING -> stringResource(R.string.sync_loading)
                        syncState.status == SyncStatus.ERROR -> stringResource(R.string.sync_offline)
                        !lastUpdatedIst.isNullOrBlank() -> stringResource(R.string.last_updated_value, lastUpdatedIst)
                        else -> stringResource(R.string.home_sync_cached)
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Subject sections
            val mathTopics = homeTopics.filter {
                it.id in setOf(
                    HomeTopicId.ARITHMETIC,
                    HomeTopicId.PERCENT_INTEREST,
                    HomeTopicId.RATIO_WORK_AREA,
                    HomeTopicId.REASONING
                )
            }
            val gkTopics = homeTopics.filter { it.id == HomeTopicId.GENERAL_KNOWLEDGE }
            val caTopics = homeTopics.filter { it.id == HomeTopicId.CURRENT_AFFAIRS }

            if (mathTopics.isNotEmpty()) {
                SectionHeader(
                    icon = Icons.Default.Calculate,
                    title = stringResource(R.string.home_group_math_reasoning),
                    iconTint = BrandBlueLight
                )
                mathTopics.forEach { bucket ->
                    RenderTopicCard(bucket, completedTopicScores[bucket.id.name], onOpenTopic)
                }
            }

            if (gkTopics.isNotEmpty()) {
                SectionHeader(
                    icon = Icons.Default.Public,
                    title = stringResource(R.string.home_group_gk),
                    iconTint = Color(0xFFB45309)
                )
                gkTopics.forEach { bucket ->
                    RenderTopicCard(bucket, completedTopicScores[bucket.id.name], onOpenTopic)
                }
            }

            if (caTopics.isNotEmpty()) {
                SectionHeader(
                    icon = Icons.Default.Newspaper,
                    title = stringResource(R.string.home_group_ca),
                    iconTint = MaterialTheme.colorScheme.error
                )
                caTopics.forEach { bucket ->
                    RenderTopicCard(bucket, completedTopicScores[bucket.id.name], onOpenTopic)
                }
            }

            Text(
                text = stringResource(R.string.disclaimer_both),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)
            )
        }
    }
}

@Composable
private fun ShortcutCircle(
    label: String,
    icon: ImageVector,
    tint: Color,
    bg: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(bg)
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(23.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1
        )
    }
}

@Composable
private fun RenderTopicCard(
    bucket: HomeTopicBucket,
    scoreText: String?,
    onOpenTopic: (HomeTopicBucket, String) -> Unit
) {
    val meta = topicVisuals(bucket.id)
    val title = stringResource(meta.titleRes)
    val subtitle = stringResource(meta.subRes)
    DailySubjectCard(
        title = title,
        subtitle = subtitle,
        questionCount = bucket.count,
        icon = meta.icon,
        accentColor = meta.color,
        badgeBg = meta.bg,
        scoreText = scoreText,
        onClick = { onOpenTopic(bucket, title) }
    )
}

private data class TopicMeta(
    val titleRes: Int,
    val subRes: Int,
    val icon: ImageVector,
    val color: Color,
    val bg: Color
)

private fun topicVisuals(id: HomeTopicId): TopicMeta = when (id) {
    HomeTopicId.ARITHMETIC -> TopicMeta(
        R.string.home_topic_arithmetic,
        R.string.home_topic_arithmetic_sub,
        Icons.Default.Calculate,
        Color(0xFF173B73),
        Color(0xFFE3ECFC)
    )
    HomeTopicId.PERCENT_INTEREST -> TopicMeta(
        R.string.home_topic_percent,
        R.string.home_topic_percent_sub,
        Icons.Default.Percent,
        Color(0xFF16865C),
        Color(0xFFE3F7EF)
    )
    HomeTopicId.RATIO_WORK_AREA -> TopicMeta(
        R.string.home_topic_ratio_area,
        R.string.home_topic_ratio_area_sub,
        Icons.Default.SquareFoot,
        Color(0xFF0E7490),
        Color(0xFFE0F4F9)
    )
    HomeTopicId.REASONING -> TopicMeta(
        R.string.home_topic_reasoning,
        R.string.home_topic_reasoning_sub,
        Icons.Default.Psychology,
        Color(0xFF6B46C1),
        Color(0xFFF1EBFE)
    )
    HomeTopicId.GENERAL_KNOWLEDGE -> TopicMeta(
        R.string.home_topic_gk,
        R.string.home_topic_gk_sub,
        Icons.Default.Public,
        Color(0xFFB45309),
        Color(0xFFFFF4DC)
    )
    HomeTopicId.CURRENT_AFFAIRS -> TopicMeta(
        R.string.home_topic_ca,
        R.string.home_topic_ca_sub,
        Icons.Default.Newspaper,
        Color(0xFFD94B4B),
        Color(0xFFFDEAEA)
    )
}
