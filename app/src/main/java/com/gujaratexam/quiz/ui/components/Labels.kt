package com.gujaratexam.quiz.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.gujaratexam.quiz.R
import com.gujaratexam.quiz.domain.model.Difficulty
import com.gujaratexam.quiz.domain.model.Subject

@Composable
fun subjectLabel(subject: Subject): String = when (subject) {
    Subject.MATH_REASONING -> stringResource(R.string.subject_math)
    Subject.GK -> stringResource(R.string.subject_gk)
    Subject.CURRENT_AFFAIRS -> stringResource(R.string.subject_ca)
}

@Composable
fun difficultyLabel(difficulty: Difficulty): String = when (difficulty) {
    Difficulty.EASY -> stringResource(R.string.difficulty_easy)
    Difficulty.MEDIUM -> stringResource(R.string.difficulty_medium)
    Difficulty.HARD -> stringResource(R.string.difficulty_hard)
}

fun optionLetter(index: Int): String = when (index) {
    0 -> "A"
    1 -> "B"
    2 -> "C"
    else -> "D"
}
