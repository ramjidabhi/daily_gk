package com.gujaratexam.quiz.domain.mathgen

import java.util.Locale
import kotlin.math.abs
import kotlin.random.Random

/**
 * Deterministic option builder that guarantees EXACTLY 4 unique options
 * and returns (options, correctIndex).
 */
object MathOptionBuilder {

    fun fromInts(
        correct: Int,
        candidates: List<Int>,
        rng: Random,
        allowNegative: Boolean = false,
        suffix: String = ""
    ): Pair<List<String>, Int> {
        val values = linkedSetOf(correct)
        for (c in candidates) {
            if (values.size == 4) break
            if (!allowNegative && c < 0) continue
            values.add(c)
        }
        var step = 1
        while (values.size < 4) {
            val plus = correct + step
            if (allowNegative || plus >= 0) values.add(plus)
            if (values.size < 4) {
                val minus = correct - step
                if (allowNegative || minus >= 0) values.add(minus)
            }
            step++
        }
        val correctText = formatWithSuffix(correct.toString(), suffix)
        val shuffled = values.map { formatWithSuffix(it.toString(), suffix) }.shuffled(rng)
        val correctIndex = shuffled.indexOf(correctText)
        check(shuffled.toSet().size == 4) { "Duplicate int options generated for $correct" }
        check(correctIndex in 0..3) { "Correct option missing for $correct" }
        return shuffled to correctIndex
    }

    fun fromLongs(
        correct: Long,
        candidates: List<Long>,
        rng: Random,
        suffix: String = ""
    ): Pair<List<String>, Int> {
        val values = linkedSetOf(correct)
        for (c in candidates) {
            if (values.size == 4) break
            if (c >= 0L) values.add(c)
        }
        var step = 1L
        while (values.size < 4) {
            values.add(correct + step)
            step++
        }
        val correctText = formatWithSuffix(correct.toString(), suffix)
        val shuffled = values.map { formatWithSuffix(it.toString(), suffix) }.shuffled(rng)
        val correctIndex = shuffled.indexOf(correctText)
        check(shuffled.toSet().size == 4) { "Duplicate long options generated for $correct" }
        check(correctIndex in 0..3) { "Correct option missing for $correct" }
        return shuffled to correctIndex
    }

    fun fromDoubles(
        correct: Double,
        candidates: List<Double>,
        rng: Random,
        decimals: Int = 1,
        suffix: String = ""
    ): Pair<List<String>, Int> {
        fun fmt(v: Double): String {
            val rounded = if (decimals == 0) {
                String.format(Locale.US, "%.0f", v)
            } else {
                String.format(Locale.US, "%.${decimals}f", v).trimEnd('0').trimEnd('.')
            }
            val clean = if (rounded == "-0") "0" else rounded
            return formatWithSuffix(clean, suffix)
        }

        val correctStr = fmt(correct)
        val unique = linkedSetOf(correctStr)
        for (c in candidates) {
            if (unique.size == 4) break
            if (c >= 0.0) unique.add(fmt(c))
        }
        var bump = 0.5
        while (unique.size < 4) {
            val candidate = correct + bump
            unique.add(fmt(candidate))
            bump += 0.5
        }
        val shuffled = unique.toList().shuffled(rng)
        val correctIndex = shuffled.indexOf(correctStr)
        check(shuffled.toSet().size == 4) { "Duplicate double options generated for $correctStr" }
        check(correctIndex in 0..3) { "Correct option missing for $correctStr" }
        return shuffled to correctIndex
    }

    fun fromStrings(
        correct: String,
        candidates: List<String>,
        fallbackPool: List<String>,
        rng: Random
    ): Pair<List<String>, Int> {
        val cleanCorrect = correct.trim()
        require(cleanCorrect.isNotBlank()) { "Correct option cannot be blank" }

        val unique = linkedSetOf(cleanCorrect)
        for (c in candidates) {
            if (unique.size == 4) break
            val t = c.trim()
            if (t.isNotBlank()) unique.add(t)
        }
        for (f in fallbackPool) {
            if (unique.size == 4) break
            val t = f.trim()
            if (t.isNotBlank()) unique.add(t)
        }
        require(unique.size == 4) { "Could not assemble 4 unique string options for '$cleanCorrect'" }

        val shuffled = unique.toList().shuffled(rng)
        val correctIndex = shuffled.indexOf(cleanCorrect)
        check(correctIndex in 0..3) { "Correct string option missing for '$cleanCorrect'" }
        return shuffled to correctIndex
    }

    private fun formatWithSuffix(value: String, suffix: String): String {
        return if (suffix.isEmpty()) value else "$value $suffix"
    }

    fun gcd(a: Int, b: Int): Int {
        var x = abs(a)
        var y = abs(b)
        while (y != 0) {
            val t = x % y
            x = y
            y = t
        }
        return x
    }

    fun lcm(a: Int, b: Int): Int {
        if (a == 0 || b == 0) return 0
        return abs(a / gcd(a, b) * b)
    }
}
