package com.gujaratexam.quiz.ui.screens.revision

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gujaratexam.quiz.R
import com.gujaratexam.quiz.domain.model.RevisionOverview
import com.gujaratexam.quiz.domain.model.Subject

@Composable
fun RevisionScreen(
    overview: RevisionOverview,
    onOpenDueReview: () -> Unit,
    onOpenWrong: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onStartQuick: (Int) -> Unit,
    onOpenSubject: (Subject) -> Unit,
    onOpenDate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.revision_title),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        RevisionActionCard(
            title = stringResource(R.string.rev_due_title),
            subtitle = stringResource(R.string.rev_due_subtitle, overview.dueReviewCount),
            onClick = onOpenDueReview
        )

        RevisionActionCard(
            title = stringResource(R.string.rev_wrong_title),
            subtitle = stringResource(R.string.rev_wrong_subtitle, overview.wrongCount),
            onClick = onOpenWrong
        )

        RevisionActionCard(
            title = stringResource(R.string.rev_bookmarks_title),
            subtitle = stringResource(R.string.rev_bookmarks_subtitle, overview.bookmarkCount),
            onClick = onOpenBookmarks
        )

        Text(
            text = stringResource(R.string.rev_quick_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 6.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(onClick = { onStartQuick(10) }, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.rev_quick_10))
            }
            Button(onClick = { onStartQuick(25) }, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.rev_quick_25))
            }
            Button(onClick = { onStartQuick(50) }, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.rev_quick_50))
            }
        }

        Text(
            text = stringResource(R.string.rev_by_subject_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 6.dp)
        )
        RevisionActionCard(
            title = stringResource(R.string.subject_math),
            subtitle = stringResource(R.string.rev_question_count, overview.mathCount),
            onClick = { onOpenSubject(Subject.MATH_REASONING) }
        )
        RevisionActionCard(
            title = stringResource(R.string.subject_gk),
            subtitle = stringResource(R.string.rev_question_count, overview.gkCount),
            onClick = { onOpenSubject(Subject.GK) }
        )
        RevisionActionCard(
            title = stringResource(R.string.subject_ca),
            subtitle = stringResource(R.string.rev_question_count, overview.caCount),
            onClick = { onOpenSubject(Subject.CURRENT_AFFAIRS) }
        )

        Text(
            text = stringResource(R.string.rev_by_date_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 6.dp)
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
                    onClick = { onOpenDate(row.date) }
                )
            }
        }
    }
}

@Composable
private fun RevisionActionCard(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = stringResource(R.string.start),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
