package com.gujaratexam.quiz.ui.screens.quiz

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gujaratexam.quiz.R
import com.gujaratexam.quiz.audio.GujaratiTtsHelper
import com.gujaratexam.quiz.audio.TtsStatus
import com.gujaratexam.quiz.data.ReportConfig
import com.gujaratexam.quiz.domain.model.AppLanguage
import com.gujaratexam.quiz.domain.model.Subject
import com.gujaratexam.quiz.ui.AppViewModel
import com.gujaratexam.quiz.ui.QuizSessionState
import com.gujaratexam.quiz.ui.components.difficultyLabel
import com.gujaratexam.quiz.ui.components.optionLetter
import com.gujaratexam.quiz.ui.components.subjectLabel
import com.gujaratexam.quiz.ui.theme.BrandAmberBorder
import com.gujaratexam.quiz.ui.theme.BrandBlue
import com.gujaratexam.quiz.ui.theme.BrandBlueLight
import com.gujaratexam.quiz.ui.theme.LocalQuizColors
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
    appLanguage: AppLanguage = AppLanguage.GUJARATI,
    ttsHelper: GujaratiTtsHelper,
    onSaveAndExit: () -> Unit,
    onSelectOption: (Int) -> Unit,
    onPreviousQuestion: () -> Unit,
    onJumpToQuestion: (Int) -> Unit,
    onToggleBookmark: () -> Unit,
    onNextOrFinish: () -> Unit,
    onFinishTestNow: () -> Unit
) {
    val question = state.currentQuestion
    val context = LocalContext.current
    var showExitDialog by remember { mutableStateOf(false) }
    var showFinishDialog by remember { mutableStateOf(false) }
    var showPaletteSheet by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    var hintStep by remember(question?.id) { mutableIntStateOf(0) }
    var quoteExpanded by remember(question?.id) { mutableStateOf(false) }

    val isSpeaking by ttsHelper.isSpeaking.collectAsStateWithLifecycle()
    val ttsStatus by ttsHelper.status.collectAsStateWithLifecycle()
    val quizColors = LocalQuizColors.current

    DisposableEffect(question?.id) {
        onDispose { ttsHelper.stop() }
    }

    val handleBack = {
        ttsHelper.stop()
        if (question != null) {
            showExitDialog = true
        } else {
            onSaveAndExit()
        }
    }

    BackHandler(enabled = question != null) {
        handleBack()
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

    if (showFinishDialog) {
        val answeredCount = state.selectedOptions.count { it.value != AppViewModel.OPTION_NOT_ATTEMPTED }
        AlertDialog(
            onDismissRequest = { showFinishDialog = false },
            title = { Text(stringResource(R.string.finish_dialog_title)) },
            text = {
                Text(stringResource(R.string.finish_dialog_body, answeredCount, state.questions.size))
            },
            confirmButton = {
                Button(
                    onClick = {
                        showFinishDialog = false
                        ttsHelper.stop()
                        onFinishTestNow()
                    }
                ) {
                    Text(stringResource(R.string.finish_dialog_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showFinishDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    if (showPaletteSheet && state.questions.isNotEmpty()) {
        ModalBottomSheet(
            onDismissRequest = { showPaletteSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Text(
                    text = stringResource(R.string.palette_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    LegendDot(BrandBlue, stringResource(R.string.palette_answered))
                    LegendDot(BrandAmberBorder, stringResource(R.string.palette_skipped))
                    LegendDot(MaterialTheme.colorScheme.surfaceVariant, stringResource(R.string.palette_remaining))
                }
                Spacer(modifier = Modifier.height(12.dp))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(5),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                ) {
                    items(state.questions.size) { idx ->
                        val sel = state.selectedOptions[idx]
                        val bg = when {
                            sel == AppViewModel.OPTION_NOT_ATTEMPTED -> quizColors.amberBg
                            sel != null -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                        val fg = when {
                            sel == AppViewModel.OPTION_NOT_ATTEMPTED -> quizColors.amberText
                            sel != null -> MaterialTheme.colorScheme.onPrimary
                            else -> MaterialTheme.colorScheme.onSurface
                        }
                        val borderCol = if (idx == state.currentIndex) MaterialTheme.colorScheme.primary else Color.Transparent

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(bg)
                                .border(if (idx == state.currentIndex) 2.5.dp else 0.dp, borderCol, RoundedCornerShape(12.dp))
                                .clickable {
                                    onJumpToQuestion(idx)
                                    showPaletteSheet = false
                                }
                        ) {
                            Text(
                                text = "${idx + 1}",
                                color = fg,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = BrandBlue,
                        titleContentColor = Color.White,
                        navigationIconContentColor = Color.White,
                        actionIconContentColor = Color.White
                    ),
                    title = {
                        Column {
                            Text(
                                text = if (question != null) {
                                    stringResource(
                                        R.string.quiz_header_progress,
                                        state.currentIndex + 1,
                                        state.questions.size
                                    )
                                } else {
                                    state.title
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (state.title.isNotBlank()) {
                                Text(
                                    text = state.title,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.85f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    },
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
                                    imageVector = if (question.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                    contentDescription = stringResource(
                                        if (question.isBookmarked) R.string.bookmark_remove else R.string.bookmark_add
                                    )
                                )
                            }
                            IconButton(onClick = { showPaletteSheet = true }) {
                                Icon(
                                    imageVector = Icons.Default.GridView,
                                    contentDescription = stringResource(R.string.palette_title)
                                )
                            }
                            Box {
                                IconButton(onClick = { showMenu = true }) {
                                    Icon(Icons.Default.MoreVert, contentDescription = null)
                                }
                                DropdownMenu(
                                    expanded = showMenu,
                                    onDismissRequest = { showMenu = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.report_question)) },
                                        leadingIcon = { Icon(Icons.Default.Flag, contentDescription = null) },
                                        onClick = {
                                            showMenu = false
                                            val intent = ReportConfig.buildReportEmailIntent(question)
                                            runCatching { context.startActivity(intent) }.onFailure {
                                                Toast.makeText(
                                                    context,
                                                    context.getString(R.string.report_no_email_app),
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        }
                                    )
                                    if (!question.sourceUrl.isNullOrBlank()) {
                                        DropdownMenuItem(
                                            text = { Text(stringResource(R.string.open_source_link)) },
                                            leadingIcon = { Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null) },
                                            onClick = {
                                                showMenu = false
                                                runCatching {
                                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(question.sourceUrl)))
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                )
                if (question != null && state.questions.isNotEmpty()) {
                    LinearProgressIndicator(
                        progress = { ((state.currentIndex + 1).toFloat() / state.questions.size.toFloat()).coerceIn(0f, 1f) },
                        color = BrandAmberBorder,
                        trackColor = Color(0xFF143160),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                    )
                }
            }
        },
        bottomBar = {
            if (question != null) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 8.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = onPreviousQuestion,
                            enabled = !state.isFirstQuestion,
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier.weight(0.9f)
                        ) {
                            Text(
                                text = stringResource(R.string.btn_prev_short),
                                maxLines = 1,
                                fontSize = 13.sp
                            )
                        }
                        Button(
                            onClick = {
                                ttsHelper.stop()
                                val answeredCount = state.selectedOptions.count {
                                    it.value != AppViewModel.OPTION_NOT_ATTEMPTED
                                }
                                if (answeredCount < state.questions.size) {
                                    showFinishDialog = true
                                } else {
                                    onFinishTestNow()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrandBlueLight,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier.weight(1.25f)
                        ) {
                            Text(
                                text = stringResource(R.string.btn_finish_test),
                                maxLines = 1,
                                fontSize = 13.sp,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Button(
                            onClick = {
                                ttsHelper.stop()
                                onNextOrFinish()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrandBlue,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier.weight(0.9f)
                        ) {
                            Text(
                                text = if (state.isLastQuestion) {
                                    stringResource(R.string.done)
                                } else {
                                    stringResource(R.string.btn_next_short)
                                },
                                maxLines = 1,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = stringResource(R.string.empty_quiz_message),
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = onSaveAndExit) {
                    Text(stringResource(R.string.back))
                }
            }
            return@Scaffold
        }

        val isOptionESelected = state.selectedOption == AppViewModel.OPTION_NOT_ATTEMPTED
        val isLockedInPractice = !state.mockMode && state.isAnswered && !isOptionESelected
        val revealAnswer = isLockedInPractice

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // White Question Card (matches screenshots)
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Topic pill
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = subjectLabel(question.subject),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }

                        // Audio Reader (Listen / Stop) pill using real Gujarati TTS
                        Surface(
                            onClick = {
                                if (isSpeaking) {
                                    ttsHelper.stop()
                                } else if (ttsStatus == TtsStatus.MISSING_LANGUAGE) {
                                    Toast.makeText(
                                        context,
                                        context.getString(R.string.tts_missing_toast),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    GujaratiTtsHelper.openVoiceSettings(context)
                                } else {
                                    val spoken = buildString {
                                        append(question.displayQuestionText(appLanguage))
                                        append(". ")
                                        question.displayOptions(appLanguage).forEachIndexed { i, opt ->
                                            append("${optionLetter(i)}: $opt. ")
                                        }
                                    }
                                    ttsHelper.speak(spoken)
                                }
                            },
                            color = if (isSpeaking) BrandBlue else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.heightIn(min = 40.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            ) {
                                Icon(
                                    imageVector = if (isSpeaking) Icons.Default.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = null,
                                    tint = if (isSpeaking) Color.White else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = stringResource(if (isSpeaking) R.string.stop_audio else R.string.listen_audio),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isSpeaking) Color.White else MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        // Difficulty pill
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = difficultyLabel(question.difficulty),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                            )
                        }

                        if (showTimer || state.mockMode) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Timer,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = formatElapsed(state.elapsedSeconds),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = question.displayQuestionText(appLanguage),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 18.sp,
                            lineHeight = 26.sp
                        ),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    if (question.isSample) {
                        Text(
                            text = stringResource(R.string.sample_tag),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else if (question.subject == Subject.CURRENT_AFFAIRS || question.subject == Subject.GK) {
                        Text(
                            text = stringResource(R.string.question_date_label, question.questionDate),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Amber Step Hint Pill (0/3) — hidden in strict mock mode
            if (!state.mockMode) {
                Surface(
                    onClick = { if (hintStep < 3) hintStep++ else hintStep = 0 },
                    color = quizColors.amberBg,
                    border = BorderStroke(1.dp, quizColors.amberBorder),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Lightbulb,
                                    contentDescription = null,
                                    tint = quizColors.amberBorder,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.step_hint_label, hintStep),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = quizColors.amberText
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                repeat(3) { dot ->
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (dot < hintStep) Color(0xFFD99000)
                                                else Color(0xFFE7DFC6)
                                            )
                                    )
                                }
                            }
                        }
                        if (hintStep > 0) {
                            Spacer(modifier = Modifier.height(8.dp))
                            val hintBody = when (hintStep) {
                                1 -> stringResource(R.string.step_hint_1)
                                2 -> if (!question.sourceName.isNullOrBlank()) {
                                    stringResource(R.string.step_hint_2, question.sourceName, question.questionDate)
                                } else {
                                    val exp = question.displayExplanation(appLanguage)
                                    exp.take(65) + if (exp.length > 65) "…" else ""
                                }
                                else -> question.displayExplanation(appLanguage)
                            }
                            Text(
                                text = hintBody,
                                style = MaterialTheme.typography.bodySmall,
                                color = quizColors.amberText
                            )
                        }
                    }
                }
            }

            // Options A, B, C, D with circular badges
            question.displayOptions(appLanguage).forEachIndexed { index, optionText ->
                val isSelected = state.selectedOption == index
                val isCorrectOption = index == question.correctIndex

                val containerColor = when {
                    state.mockMode && isSelected -> MaterialTheme.colorScheme.primaryContainer
                    !revealAnswer -> MaterialTheme.colorScheme.surface
                    isCorrectOption -> MaterialTheme.colorScheme.secondaryContainer
                    isSelected && !isCorrectOption -> MaterialTheme.colorScheme.errorContainer
                    else -> MaterialTheme.colorScheme.surface
                }
                val borderColor = when {
                    state.mockMode && isSelected -> BrandBlue
                    !revealAnswer -> MaterialTheme.colorScheme.outlineVariant
                    isCorrectOption -> MaterialTheme.colorScheme.secondary
                    isSelected && !isCorrectOption -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.outlineVariant
                }
                val badgeBg = when {
                    state.mockMode && isSelected -> BrandBlue
                    !revealAnswer -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    isCorrectOption -> MaterialTheme.colorScheme.secondary
                    isSelected && !isCorrectOption -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.surfaceVariant
                }
                val badgeFg = when {
                    (state.mockMode && isSelected) || (revealAnswer && (isCorrectOption || isSelected)) -> Color.White
                    else -> MaterialTheme.colorScheme.primary
                }

                OptionRowCard(
                    letter = optionLetter(index),
                    text = optionText,
                    enabled = !isLockedInPractice,
                    containerColor = containerColor,
                    borderColor = borderColor,
                    badgeBg = badgeBg,
                    badgeFg = badgeFg,
                    isBoldBorder = isSelected || (revealAnswer && isCorrectOption),
                    onClick = { onSelectOption(index) }
                )
            }

            // Option E: Not Attempted (0 Negative Mark) — Gujarat GPSC/GSSSB/GPRB exam style
            OptionRowCard(
                letter = "E",
                text = stringResource(R.string.option_e_text),
                enabled = !isLockedInPractice,
                containerColor = if (isOptionESelected) quizColors.amberBg else MaterialTheme.colorScheme.surface,
                borderColor = if (isOptionESelected) quizColors.amberBorder else MaterialTheme.colorScheme.outlineVariant,
                badgeBg = if (isOptionESelected) quizColors.amberBorder else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                badgeFg = if (isOptionESelected) Color.White else MaterialTheme.colorScheme.primary,
                isBoldBorder = isOptionESelected,
                onClick = { onSelectOption(AppViewModel.OPTION_NOT_ATTEMPTED) }
            )

            if (isOptionESelected) {
                Text(
                    text = stringResource(R.string.option_e_selected),
                    style = MaterialTheme.typography.labelMedium,
                    color = quizColors.amberText,
                    fontWeight = FontWeight.SemiBold
                )
            } else if (state.mockMode && state.isAnswered) {
                Text(
                    text = stringResource(R.string.mock_selected_note),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Explanation card (Practice Mode only)
            if (revealAnswer) {
                val answeredCorrectly = state.selectedOption == question.correctIndex
                Card(
                    shape = RoundedCornerShape(16.dp),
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
                            val opts = question.displayOptions(appLanguage)
                            Text(
                                text = stringResource(
                                    R.string.correct_option_is,
                                    "${optionLetter(question.correctIndex)} - ${opts.getOrElse(question.correctIndex) { "" }}"
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = stringResource(R.string.explanation_title) + ": " + question.displayExplanation(appLanguage),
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
                            verticalArrangement = Arrangement.spacedBy(2.dp)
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

            // Compact disclaimers at bottom of scroll area
            Text(
                text = stringResource(R.string.disclaimer_both),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
private fun OptionRowCard(
    letter: String,
    text: String,
    enabled: Boolean,
    containerColor: Color,
    borderColor: Color,
    badgeBg: Color,
    badgeFg: Color,
    isBoldBorder: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        color = containerColor,
        border = BorderStroke(if (isBoldBorder) 2.dp else 1.dp, borderColor),
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(badgeBg)
                    .border(1.dp, badgeFg.copy(alpha = 0.25f), CircleShape)
            ) {
                Text(
                    text = letter,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = badgeFg
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = label, style = MaterialTheme.typography.labelSmall)
    }
}
