package com.gujaratexam.quiz.data

import android.content.Intent
import android.net.Uri
import com.gujaratexam.quiz.domain.model.Question
import com.gujaratexam.quiz.domain.model.Subject

/**
 * Developer support email used when students report a question error.
 */
object ReportConfig {
    const val SUPPORT_EMAIL = "sooryavanshi598@gmail.com"

    private fun gujaratiSubject(subject: Subject): String = when (subject) {
        Subject.MATH_REASONING -> "ગણિત અને તર્ક"
        Subject.GK -> "સામાન્ય જ્ઞાન"
        Subject.CURRENT_AFFAIRS -> "ચાલુ ઘટનાઓ"
    }

    fun buildReportEmailIntent(question: Question): Intent {
        val subject = "પ્રશ્ન રિપોર્ટ: ${question.id}"
        val body = buildString {
            appendLine("પ્રશ્ન ID: ${question.id}")
            appendLine("વિષય: ${gujaratiSubject(question.subject)}")
            appendLine("તારીખ: ${question.questionDate}")
            appendLine()
            appendLine("પ્રશ્ન: ${question.questionText}")
            question.options.forEachIndexed { idx, opt ->
                appendLine("${idx + 1}. $opt")
            }
            if (!question.sourceUrl.isNullOrBlank()) {
                appendLine()
                appendLine("સ્રોત લિંક: ${question.sourceUrl}")
            }
            appendLine()
            appendLine("ભૂલની વિગત (અહીં લખો):")
        }

        return Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:$SUPPORT_EMAIL")
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
        }
    }
}
