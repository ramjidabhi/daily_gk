package com.gujaratexam.quiz.ui.screens.quiz

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gujaratexam.quiz.R
import com.gujaratexam.quiz.data.ReportConfig
import com.gujaratexam.quiz.domain.model.Subject
import com.gujaratexam.quiz.ui.QuizSessionState
import com.gujaratexam.quiz.ui.components.difficultyLabel
import com.gujaratexam.quiz.ui.components.optionLetter
import com.gujaratexam.quiz.ui.components.subjectLabel
import java.util.Locale

private fun formatElapsed(seconds: Int): String {
    val mins = seconds / 60
    val secs = seconds % 60
    return String.format(Locale.US, "%02d:%02d", mins, secs)
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun QuizScreen(
    state: QuizSessionState,
    showTimer: Boolean,
    onSaveAndExit: () -> Unit,
    onSelectOption: (Int) -> Unit,
    onPreviousQuestion: () -> Unit,
    onToggleBookmark: () -> Unit,
    onNextOrFinish: () -> Unit
) {
    val question = state.currentQuestion
    val context = LocalContext.current
    var showExitDialog by remember { mutableStateOf(false) }
    var quoteExpanded by remember(question?.id) { mutableStateOf(false) }

    val handleBack = {
        if (question != null) {
            showExitDialog = true
        } else {
            onSaveAndExit()
        }
    }

    BackHandler(enabled = question != null) {
        showExitDialog = true
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text(stringResource(R.string.exit_quiz_title)) },
            text = { Text(stringResource(R.string.exit_quiz_body)) },
            confirmButton = {
                Button(onClick = { showExitDialog = false }) {
                    Text(stringResource(R.string.exit_quiz_keep))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showExitDialog = false
                        onSaveAndExit()
                    }
                ) {
                    Text(stringResource(R.string.exit_quiz_leave))
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(state.title) },
                navigationIcon = {
                    IconButton(onClick = handleBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                },
                actions = {
                    if (question != null) {
                        IconButton(onClick = onToggleBookmark) {
                            Icon(
                                imageVector = if (question.isBookmarked) {
                                    Icons.Default.Bookmark
                                } else {
                                    Icons.Default.BookmarkBorder
                                },
                                contentDescription = stringResource(
                                    if (question.isBookmarked) R.string.bookmark_remove else R.string.bookmark_add
                                )
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        if (question == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.empty_quiz_message),
                    style = MaterialTheme.typography.titleMedium
                )
            }
            return@Scaffold
        }

        val progress = (state.currentIndex + 1).toFloat() / state.questions.size.toFloat()
        val revealAnswer = !state.mockMode && state.isAnswered

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = stringResource(
                        R.string.question_progress,
                        state.currentIndex + 1,
                        state.questions.size
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.CenterVertically)
                )
                AssistChip(onClick = {}, label = { Text(subjectLabel(question.subject)) })
                AssistChip(onClick = {}, label = { Text(difficultyLabel(question.difficulty)) })
                if (state.mockMode) {
                    AssistChip(onClick = {}, label = { Text(stringResource(R.string.mock_mode_badge)) })
                }
                if (showTimer || state.mockMode) {
                    AssistChip(
                        onClick = {},
                        leadingIcon = { Icon(Icons.Default.Timer, contentDescription = null) },
                        label = { Text(formatElapsed(state.elapsedSeconds)) }
                    )
                }
            }

            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth()
            )

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = question.questionText,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (question.isSample) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.sample_tag),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else if (question.subject == Subject.CURRENT_AFFAIRS || question.subject == Subject.GK) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.question_date_label, question.questionDate),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            question.options.forEachIndexed { index, optionText ->
                val isSelected = state.selectedOption == index
                val isCorrectOption = index == question.correctIndex

                val containerColor = when {
                    state.mockMode && isSelected -> MaterialTheme.colorScheme.primaryContainer
                    !revealAnswer -> MaterialTheme.colorScheme.surface
                    isCorrectOption -> MaterialTheme.colorScheme.secondaryContainer
                    isSelected && !isCorrectOption -> MaterialTheme.colorScheme.errorContainer
                    else -> MaterialTheme.colorScheme.surface
                }
                val contentColor = when {
                    state.mockMode && isSelected -> MaterialTheme.colorScheme.onPrimaryContainer
                    !revealAnswer -> MaterialTheme.colorScheme.onSurface
                    isCorrectOption -> MaterialTheme.colorScheme.onSecondaryContainer
                    isSelected && !isCorrectOption -> MaterialTheme.colorScheme.onErrorContainer
                    else -> MaterialTheme.colorScheme.onSurface
                }
                val borderColor = when {
                    state.mockMode && isSelected -> MaterialTheme.colorScheme.primary
                    !revealAnswer -> MaterialTheme.colorScheme.outlineVariant
                    isCorrectOption -> MaterialTheme.colorScheme.secondary
                    isSelected && !isCorrectOption -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.outlineVariant
                }

                Surface(
                    onClick = { onSelectOption(index) },
                    enabled = state.mockMode || !state.isAnswered,
                    color = containerColor,
                    contentColor = contentColor,
                    border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = optionLetter(index),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = optionText,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }

            if (state.mockMode && state.isAnswered) {
                Text(
                    text = stringResource(R.string.mock_selected_note),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (revealAnswer) {
                val answeredCorrectly = state.selectedOption == question.correctIndex
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (answeredCorrectly) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.errorContainer
                        }
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (answeredCorrectly) {
                                stringResource(R.string.correct_answer)
                            } else {
                                stringResource(R.string.wrong_answer)
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (!answeredCorrectly) {
                            Text(
                                text = stringResource(
                                    R.string.correct_option_is,
                                    "${optionLetter(question.correctIndex)} - ${question.options[question.correctIndex]}"
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = stringResource(R.string.explanation_title) + ": " + question.explanation,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        if (!question.sourceName.isNullOrBlank()) {
                            Text(
                                text = stringResource(R.string.source_label, question.sourceName),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (!question.sourceQuote.isNullOrBlank()) {
                                TextButton(onClick = { quoteExpanded = !quoteExpanded }) {
                                    Text(
                                        stringResource(
                                            if (quoteExpanded) R.string.hide_source_quote
                                            else R.string.show_source_quote
                                        )
                                    )
                                }
                            }
                            if (!question.sourceUrl.isNullOrBlank()) {
                                TextButton(
                                    onClick = {
                                        runCatching {
                                            context.startActivity(
                                                Intent(Intent.ACTION_VIEW, Uri.parse(question.sourceUrl))
                                            )
                                        }
                                    }
                                ) {
                                    Text(stringResource(R.string.open_source_link))
                                }
                            }
                        }
                        if (quoteExpanded && !question.sourceQuote.isNullOrBlank()) {
                            Text(
                                text = "\"${question.sourceQuote}\"",
                                style = MaterialTheme.typography.bodySmall,
                                fontStyle = FontStyle.Italic
                            )
                        }
                    }
                }
            }

            // Navigation buttons: Previous + Next/Skip/Finish
            if (state.isAnswered || state.mockMode) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (!state.isFirstQuestion) {
                        OutlinedButton(
                            onClick = onPreviousQuestion,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(stringResource(R.string.prev_question))
                        }
                    }
                    Button(
                        onClick = onNextOrFinish,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = when {
                                state.isLastQuestion -> stringResource(R.string.finish_quiz)
                                state.mockMode && !state.isAnswered -> stringResource(R.string.skip_question)
                                else -> stringResource(R.string.next_question)
                            }
                        )
                    }
                }
            }

            // Disclaimers + Report button wrapped cleanly with FlowRow for small screens / Large Text
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.disclaimer_ai_generated),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = stringResource(R.string.disclaimer_not_gov),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(
                    onClick = {
                        val intent = ReportConfig.buildReportEmailIntent(question)
                        runCatching {
                            context.startActivity(intent)
                        }.onFailure {
                            Toast.makeText(
                                context,
                                context.getString(R.string.report_no_email_app),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                ) {
                    Icon(imageVector = Icons.Default.Flag, contentDescription = null)
                    Spacer(modifier = Modifier.padding(2.dp))
                    Text(stringResource(R.string.report_question))
                }
            }
        }
    }
}
