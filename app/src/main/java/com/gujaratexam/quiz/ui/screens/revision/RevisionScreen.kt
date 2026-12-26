package com.gujaratexam.quiz.ui.screens.revision

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gujaratexam.quiz.R
import com.gujaratexam.quiz.domain.model.RevisionOverview
import com.gujaratexam.quiz.domain.model.Subject
import com.gujaratexam.quiz.ui.components.RevisionActionCard
import com.gujaratexam.quiz.ui.components.SectionHeader
import com.gujaratexam.quiz.ui.theme.BrandBlue
import com.gujaratexam.quiz.ui.theme.BrandBlueLight
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RevisionScreen(
    overview: RevisionOverview,
    onOpenDueReview: () -> Unit,
    onOpenWrong: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenYesterday: () -> Unit,
    onOpenLastSevenDays: () -> Unit,
    onOpenDate: (String) -> Unit,
    onOpenSubject: (Subject) -> Unit = {},
    modifier: Modifier = Modifier
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BrandBlue,
                    titleContentColor = Color.White
                ),
                title = {
                    Column {
                        Text(
                            text = stringResource(R.string.revision_title),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(R.string.revision_subtitle),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f)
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            RevisionActionCard(
                title = stringResource(R.string.rev_due_title),
                subtitle = stringResource(R.string.rev_due_subtitle, overview.dueReviewCount),
                enabled = overview.dueReviewCount > 0,
                icon = Icons.Default.NotificationsActive,
                onClick = onOpenDueReview
            )

            RevisionActionCard(
                title = stringResource(R.string.rev_wrong_title),
                subtitle = stringResource(R.string.rev_wrong_subtitle, overview.wrongCount),
                enabled = overview.wrongCount > 0,
                icon = Icons.Default.ErrorOutline,
                onClick = onOpenWrong
            )

            RevisionActionCard(
                title = stringResource(R.string.rev_bookmarks_title),
                subtitle = stringResource(R.string.rev_bookmarks_subtitle, overview.bookmarkCount),
                enabled = overview.bookmarkCount > 0,
                icon = Icons.Default.Bookmark,
                onClick = onOpenBookmarks
            )

            val yesterdayStr = LocalDate.now().minusDays(1).toString()
            val hasYesterday = overview.availableDates.any { it.date == yesterdayStr && it.count > 0 }
            val hasAnyDates = overview.availableDates.isNotEmpty()

            SectionHeader(
                icon = Icons.Default.History,
                title = stringResource(R.string.rev_previous_title),
                iconTint = BrandBlueLight
            )
            RevisionActionCard(
                title = stringResource(R.string.rev_yesterday),
                subtitle = stringResource(if (hasYesterday) R.string.rev_yesterday_desc else R.string.rev_yesterday_empty),
                enabled = hasYesterday,
                icon = Icons.Default.CalendarToday,
                onClick = onOpenYesterday
            )
            RevisionActionCard(
                title = stringResource(R.string.rev_last_7_days),
                subtitle = stringResource(R.string.rev_last_7_days_desc),
                enabled = hasAnyDates,
                icon = Icons.Default.History,
                onClick = onOpenLastSevenDays
            )

            SectionHeader(
                icon = Icons.AutoMirrored.Filled.MenuBook,
                title = stringResource(R.string.rev_by_subject_quick),
                iconTint = BrandBlueLight
            )
            RevisionActionCard(
                title = stringResource(R.string.subject_math),
                subtitle = stringResource(R.string.rev_question_count, overview.mathCount),
                enabled = overview.mathCount > 0,
                icon = Icons.Default.Calculate,
                onClick = { onOpenSubject(Subject.MATH_REASONING) }
            )
            RevisionActionCard(
                title = stringResource(R.string.subject_gk),
                subtitle = stringResource(R.string.rev_question_count, overview.gkCount),
                enabled = overview.gkCount > 0,
                icon = Icons.Default.Public,
                onClick = { onOpenSubject(Subject.GK) }
            )
            RevisionActionCard(
                title = stringResource(R.string.subject_ca),
                subtitle = stringResource(R.string.rev_question_count, overview.caCount),
                enabled = overview.caCount > 0,
                icon = Icons.Default.Newspaper,
                onClick = { onOpenSubject(Subject.CURRENT_AFFAIRS) }
            )

            SectionHeader(
                icon = Icons.Default.CalendarToday,
                title = stringResource(R.string.rev_by_date_title),
                iconTint = BrandBlueLight
            )
            if (overview.availableDates.isEmpty()) {
                Text(
                    text = stringResource(R.string.rev_no_dates),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                overview.availableDates.forEach { row ->
                    RevisionActionCard(
                        title = row.date,
                        subtitle = stringResource(R.string.rev_question_count, row.count),
                        icon = Icons.Default.CalendarToday,
                        onClick = { onOpenDate(row.date) }
                    )
                }
            }
        }
    }
}
