package com.gujaratexam.quiz

import com.gujaratexam.quiz.data.sample.ExtendedGkBank
import com.gujaratexam.quiz.data.sample.SampleQuestionBank
import com.gujaratexam.quiz.domain.model.AppLanguage
import com.gujaratexam.quiz.domain.model.Subject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExtendedFeaturesTest {

    @Test
    fun allSampleAndExtendedGkQuestionsHaveCompleteEnglishTranslations() {
        val baseGkAndCa = SampleQuestionBank.buildDailySample("2026-12-26")
            .filter { it.subject != Subject.MATH_REASONING }
        val extendedGk = ExtendedGkBank.toQuestions("2026-12-26")
        val all = baseGkAndCa + extendedGk

        assertEquals(90, all.size)

        all.forEach { q ->
            assertTrue("Missing English question for ${q.id}", !q.questionTextEn.isNullOrBlank())
            assertTrue("Missing English explanation for ${q.id}", !q.explanationEn.isNullOrBlank())
            val optsEn = q.optionsEn
            assertTrue("Missing 4 English options for ${q.id}", optsEn != null && optsEn.size == 4)
            assertTrue("Blank English option in ${q.id}", optsEn!!.all { it.isNotBlank() })
            assertEquals("Duplicate English options in ${q.id}", 4, optsEn.toSet().size)

            assertEquals(q.questionText, q.displayQuestionText(isEnglish = false))
            assertEquals(q.questionTextEn, q.displayQuestionText(isEnglish = true))
            assertEquals(q.options, q.displayOptions(isEnglish = false))
            assertEquals(q.optionsEn, q.displayOptions(isEnglish = true))
            assertEquals(q.explanation, q.displayExplanation(isEnglish = false))
            assertEquals(q.explanationEn, q.displayExplanation(isEnglish = true))
            assertTrue(q.displayQuestionText(AppLanguage.BILINGUAL).contains(q.questionText))
            assertTrue(q.displayQuestionText(AppLanguage.BILINGUAL).contains(q.questionTextEn!!))
        }
    }
}
