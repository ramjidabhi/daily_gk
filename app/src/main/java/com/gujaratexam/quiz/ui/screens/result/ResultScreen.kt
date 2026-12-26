package com.gujaratexam.quiz.ui.screens.result

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.gujaratexam.quiz.R
import com.gujaratexam.quiz.domain.model.AppLanguage
import com.gujaratexam.quiz.domain.model.Question
import com.gujaratexam.quiz.domain.model.QuizResultSummary
import com.gujaratexam.quiz.domain.model.SessionType
import com.gujaratexam.quiz.domain.model.Subject
import com.gujaratexam.quiz.ui.AppViewModel
import com.gujaratexam.quiz.ui.components.PerformanceSummaryCard
import com.gujaratexam.quiz.ui.components.PrimaryActionButton
import com.gujaratexam.quiz.ui.components.StreakCard
import com.gujaratexam.quiz.ui.components.optionLetter
import com.gujaratexam.quiz.ui.components.subjectLabel
import com.gujaratexam.quiz.ui.theme.BrandBlue
import java.util.Locale

private fun formatDuration(seconds: Int): String {
    val mins = seconds / 60
    val secs = seconds % 60
    return String.format(Locale.US, "%02d:%02d", mins, secs)
}

@Composable
fun ResultScreen(
    result: QuizResultSummary?,
    appLanguage: AppLanguage = AppLanguage.GUJARATI,
    onGoHome: () -> Unit,
    onPracticeWrong: () -> Unit,
    onPracticeAgain: (() -> Unit)? = null
) {
    val context = LocalContext.current
    var showExplanations by remember { mutableStateOf(true) }
    var oneByOneMode by remember { mutableStateOf(true) }
    var reviewIndex by remember(result) { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.result_title),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        if (result != null) {
            PerformanceSummaryCard(
                score = result.score,
                elapsedSeconds = result.elapsedSeconds,
                formatTime = ::formatDuration
            )

            if (result.sessionType == SessionType.DAILY_SET) {
                StreakCard(streak = result.updatedStreak)
            }

            if (result.reviewedQuestions.isNotEmpty()) {
                val bySubject = result.reviewedQuestions
                    .mapIndexed { idx, q -> q.subject to (result.selectedOptions[idx] == q.correctIndex) }
                    .groupBy { it.first }
                if (bySubject.size > 1) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.result_subject_breakdown),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            bySubject.forEach { (subj, list) ->
                                val right = list.count { it.second }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = subjectLabel(subj), style = MaterialTheme.typography.bodySmall)
                                    Text(
                                        text = "$right / ${list.size}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (result.score.wrong > 0) {
                Text(
                    text = stringResource(R.string.result_review_rule_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                OutlinedButton(
                    onClick = onPracticeWrong,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.result_practice_wrong))
                }
            }

            if (result.reviewedQuestions.isNotEmpty()) {
                OutlinedButton(
                    onClick = { showExplanations = !showExplanations },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = if (showExplanations) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null
                    )
                    Text(
                        text = stringResource(
                            if (showExplanations) R.string.result_review_all_hide else R.string.result_review_all_show,
                            result.reviewedQuestions.size
                        ),
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }

                if (showExplanations) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        FilterChip(
                            selected = oneByOneMode,
                            onClick = { oneByOneMode = true },
                            label = { Text(stringResource(R.string.result_mode_one_by_one)) }
                        )
                        FilterChip(
                            selected = !oneByOneMode,
                            onClick = { oneByOneMode = false },
                            label = { Text(stringResource(R.string.result_mode_all, result.reviewedQuestions.size)) }
                        )
                    }

                    if (oneByOneMode) {
                        val safeIdx = reviewIndex.coerceIn(0, result.reviewedQuestions.lastIndex)
                        val q = result.reviewedQuestions[safeIdx]
                        ReviewExplanationCard(
                            index = safeIdx,
                            question = q,
                            chosen = result.selectedOptions[safeIdx],
                            appLanguage = appLanguage
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = { if (safeIdx > 0) reviewIndex = safeIdx - 1 },
                                enabled = safeIdx > 0,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(stringResource(R.string.btn_prev_short))
                            }
                            Text(
                                text = "${safeIdx + 1} / ${result.reviewedQuestions.size}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Button(
                                onClick = { if (safeIdx < result.reviewedQuestions.lastIndex) reviewIndex = safeIdx + 1 },
                                enabled = safeIdx < result.reviewedQuestions.lastIndex,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(stringResource(R.string.btn_next_short))
                            }
                        }
                    } else {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            result.reviewedQuestions.forEachIndexed { idx, q ->
                                ReviewExplanationCard(
                                    index = idx,
                                    question = q,
                                    chosen = result.selectedOptions[idx],
                                    appLanguage = appLanguage
                                )
                            }
                        }
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = {
                        val shareText = context.getString(
                            R.string.share_score_template,
                            result.title.ifBlank { context.getString(R.string.app_name) },
                            result.score.correct,
                            result.score.total,
                            result.score.percentage,
                            result.updatedStreak.currentStreak
                        )
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        runCatching {
                            context.startActivity(Intent.createChooser(sendIntent, context.getString(R.string.result_share)))
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null)
                    Text(
                        text = stringResource(R.string.result_share),
                        modifier = Modifier.padding(start = 6.dp)
                    )
                }

                if (onPracticeAgain != null) {
                    OutlinedButton(
                        onClick = onPracticeAgain,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null)
                        Text(
                            text = stringResource(R.string.result_practice_again),
                            modifier = Modifier.padding(start = 6.dp)
                        )
                    }
                }
            }
        }

        PrimaryActionButton(
            text = stringResource(R.string.result_go_home),
            onClick = onGoHome,
            icon = Icons.Default.Home,
            containerColor = BrandBlue
        )
    }
}

@Composable
private fun ReviewExplanationCard(
    index: Int,
    question: Question,
    chosen: Int?,
    appLanguage: AppLanguage
) {
    val isSkipped = chosen == null || chosen == AppViewModel.OPTION_NOT_ATTEMPTED
    val isRight = !isSkipped && chosen == question.correctIndex
    val opts = question.displayOptions(appLanguage)

    val cardBg = when {
        isRight -> MaterialTheme.colorScheme.secondaryContainer
        isSkipped -> MaterialTheme.colorScheme.surfaceVariant
        else -> MaterialTheme.colorScheme.errorContainer
    }
    val yourText = when {
        isSkipped -> stringResource(R.string.result_not_attempted)
        else -> "${optionLetter(chosen!!)} - ${opts.getOrElse(chosen) { "" }}"
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = "${index + 1}. ${question.displayQuestionText(appLanguage)}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = stringResource(R.string.result_your_choice, yourText),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = stringResource(
                    R.string.correct_option_is,
                    "${optionLetter(question.correctIndex)} - ${opts.getOrElse(question.correctIndex) { "" }}"
                ),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = stringResource(R.string.explanation_title) + ": " + question.displayExplanation(appLanguage),
                style = MaterialTheme.typography.bodySmall
            )
            if (!question.sourceName.isNullOrBlank()) {
                Text(
                    text = stringResource(R.string.source_label, question.sourceName) + " (${question.questionDate})",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
