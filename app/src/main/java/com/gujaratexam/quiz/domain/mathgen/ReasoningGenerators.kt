package com.gujaratexam.quiz.domain.mathgen

import com.gujaratexam.quiz.domain.model.Question
import kotlin.random.Random

internal object ReasoningGenerators {

    private val gujaratiDays = listOf(
        "સોમવાર", "મંગળવાર", "બુધવાર", "ગુરુવાર", "શુક્રવાર", "શનિવાર", "રવિવાર"
    )

    private val englishDays = listOf(
        "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"
    )

    private val codeWords = listOf(
        "CAT", "DOG", "SUN", "PEN", "MAP", "BUS", "CAR", "BOX",
        "BOOK", "HAND", "ROAD", "STAR", "BIRD", "GOLD", "TIME", "WIND"
    )

    private val pythagoreanTriples = listOf(
        Triple(3, 4, 5),
        Triple(5, 12, 13),
        Triple(6, 8, 10),
        Triple(8, 15, 17),
        Triple(9, 12, 15),
        Triple(12, 16, 20),
        Triple(15, 20, 25),
        Triple(7, 24, 25)
    )

    fun generate(
        type: MathQuestionType,
        id: String,
        date: String,
        rng: Random,
        en: Boolean = false
    ): Question {
        return when (type) {
            MathQuestionType.NUMBER_SERIES_ARITHMETIC -> {
                val start = rng.nextInt(3, 40)
                val step = rng.nextInt(3, 18)
                val terms = List(4) { i -> start + i * step }
                val ans = start + 4 * step
                makeQuestion(
                    id, date, type,
                    bi(en, "શ્રેણી પૂર્ણ કરો: ${terms.joinToString(", ")}, ?", "Complete the series: ${terms.joinToString(", ")}, ?"),
                    MathOptionBuilder.fromInts(ans, listOf(ans + step, ans - step, ans + 2, ans - 2), rng),
                    bi(en, "દરેક પદમાં $step ઉમેરાય છે: ${terms.last()} + $step = $ans.", "Add $step each step: ${terms.last()} + $step = $ans.")
                )
            }

            MathQuestionType.NUMBER_SERIES_GEOMETRIC -> {
                val start = rng.nextInt(2, 9)
                val ratio = if (rng.nextBoolean()) 2 else 3
                val terms = MutableList(4) { start }
                for (i in 1 until 4) terms[i] = terms[i - 1] * ratio
                val ans = terms.last() * ratio
                makeQuestion(
                    id, date, type,
                    bi(en, "શ્રેણી પૂર્ણ કરો: ${terms.joinToString(", ")}, ?", "Complete the series: ${terms.joinToString(", ")}, ?"),
                    MathOptionBuilder.fromInts(ans, listOf(ans + terms.last(), ans - terms.last(), terms.last() + ratio, ans + 4), rng),
                    bi(en, "દરેક પદને $ratio વડે ગુણાય છે: ${terms.last()} × $ratio = $ans.", "Multiply by $ratio each step: ${terms.last()} × $ratio = $ans.")
                )
            }

            MathQuestionType.NUMBER_SERIES_SQUARE -> {
                val start = rng.nextInt(2, 14)
                val offset = rng.nextInt(0, 6)
                val terms = List(4) { i ->
                    val n = start + i
                    n * n + offset
                }
                val nextN = start + 4
                val ans = nextN * nextN + offset
                val explain = if (offset == 0) {
                    bi(en, "આ ક્રમિક સંખ્યાઓના વર્ગ છે: $nextN² = $ans.", "These are consecutive squares: $nextN² = $ans.")
                } else {
                    bi(en, "દરેક પદ n² + $offset છે: $nextN² + $offset = $ans.", "Each term follows n² + $offset: $nextN² + $offset = $ans.")
                }
                makeQuestion(
                    id, date, type,
                    bi(en, "શ્રેણી પૂર્ણ કરો: ${terms.joinToString(", ")}, ?", "Complete the series: ${terms.joinToString(", ")}, ?"),
                    MathOptionBuilder.fromInts(ans, listOf(ans + nextN, ans - nextN, ans + 2, ans - 1), rng),
                    explain
                )
            }

            MathQuestionType.NUMBER_SERIES_DIFF_INCREASING -> {
                val start = rng.nextInt(2, 20)
                val stepInc = rng.nextInt(1, 5)
                val firstDiff = rng.nextInt(2, 7)
                val terms = mutableListOf(start)
                var diff = firstDiff
                repeat(4) {
                    terms.add(terms.last() + diff)
                    diff += stepInc
                }
                val ans = terms.removeAt(terms.lastIndex)
                val usedDiff = diff - stepInc
                makeQuestion(
                    id, date, type,
                    bi(en, "શ્રેણી પૂર્ણ કરો: ${terms.joinToString(", ")}, ?", "Complete the series: ${terms.joinToString(", ")}, ?"),
                    MathOptionBuilder.fromInts(ans, listOf(ans + stepInc, ans - stepInc, ans + 2, ans - 2), rng),
                    bi(en, "તફાવત દર વખતે $stepInc વધે છે; છેલ્લો ઉમેરો +$usedDiff = $ans.", "The gap increases by $stepInc each step; last step +$usedDiff = $ans.")
                )
            }

            MathQuestionType.ALPHABET_SERIES -> {
                val step = rng.nextInt(1, 5)
                val start = rng.nextInt(0, 26 - step * 4)
                val letters = List(4) { i -> ('A' + (start + i * step)).toString() }
                val ansChar = 'A' + (start + 4 * step)
                val candidates = listOf(ansChar + 1, ansChar - 1, ansChar + 2, ansChar - 2)
                    .filter { it in 'A'..'Z' }
                    .map { it.toString() }
                val fallback = ('A'..'Z').map { it.toString() }
                makeQuestion(
                    id, date, type,
                    bi(en, "મૂળાક્ષર શ્રેણી પૂર્ણ કરો: ${letters.joinToString(", ")}, ?", "Complete the letter series: ${letters.joinToString(", ")}, ?"),
                    MathOptionBuilder.fromStrings(ansChar.toString(), candidates, fallback, rng),
                    bi(en, "દરેક અક્ષર પછી $step અક્ષર આગળ વધે છે, તેથી સાચો અક્ષર $ansChar છે.", "Each letter shifts +$step forward, so the answer is $ansChar.")
                )
            }

            MathQuestionType.CAESAR_CODING -> {
                val word = codeWords[rng.nextInt(codeWords.size)]
                val shift = rng.nextInt(1, 4)
                fun encode(w: String, s: Int): String = w.map { ch ->
                    'A' + ((ch - 'A' + s) % 26)
                }.joinToString("")
                val correct = encode(word, shift)
                val candidates = listOf(
                    encode(word, shift + 1),
                    encode(word, shift + 2),
                    encode(word, (shift + 25) % 26),
                    word.reversed()
                )
                val fallback = listOf(
                    encode(word, shift + 3),
                    encode(word, shift + 4),
                    encode(word, shift + 5)
                )
                makeQuestion(
                    id, date, type,
                    bi(
                        en,
                        "જો સાંકેતિક ભાષામાં દરેક અક્ષરને $shift સ્થાન આગળ ખસેડવામાં આવે, તો $word નો કોડ શું થશે?",
                        "If each letter is shifted forward by $shift places, what is the code for $word?"
                    ),
                    MathOptionBuilder.fromStrings(correct, candidates, fallback, rng),
                    bi(en, "દરેક અક્ષરમાં +$shift કરતાં $word → $correct થાય છે.", "Shifting each letter by +$shift turns $word into $correct.")
                )
            }

            MathQuestionType.ANALOGY_MULTIPLY -> {
                val k = rng.nextInt(2, 9)
                val add = rng.nextInt(1, 8)
                val a = rng.nextInt(3, 15)
                val b = rng.nextInt(4, 18).let { if (it == a) it + 2 else it }
                val fa = a * k + add
                val fb = b * k + add
                makeQuestion(
                    id, date, type,
                    "$a : $fa :: $b : ?",
                    MathOptionBuilder.fromInts(fb, listOf(fb + k, fb - k, b * k, fb + add), rng),
                    bi(en, "નિયમ: (સંખ્યા × $k) + $add; તેથી ($b × $k) + $add = $fb.", "Rule: (n × $k) + $add; so ($b × $k) + $add = $fb.")
                )
            }

            MathQuestionType.CLOCK_ANGLE -> {
                val hour = rng.nextInt(1, 13)
                val isHalf = rng.nextBoolean()
                val minute = if (isHalf) 30 else 0
                val hourAngle = (hour % 12) * 30.0 + minute * 0.5
                val minuteAngle = minute * 6.0
                val diff = kotlin.math.abs(hourAngle - minuteAngle)
                val ans = minOf(diff, 360.0 - diff)
                val minText = if (isHalf) "30" else "00"
                makeQuestion(
                    id, date, type,
                    bi(
                        en,
                        "ઘડિયાળમાં $hour:$minText વાગ્યે કલાક કાંટા અને મિનિટ કાંટા વચ્ચેનો નાનો ખૂણો કેટલા અંશનો હોય?",
                        "What is the smaller angle between the hour and minute hands at $hour:$minText?"
                    ),
                    MathOptionBuilder.fromDoubles(ans, listOf(ans + 15.0, ans - 15.0, ans + 30.0, 180.0 - ans), rng, decimals = 0, suffix = "°"),
                    bi(
                        en,
                        "કલાક કાંટો = ${hourAngle.toInt()}°, મિનિટ કાંટો = ${minuteAngle.toInt()}°, નાનો તફાવત = ${ans.toInt()}°.",
                        "Hour hand = ${hourAngle.toInt()}°, Minute hand = ${minuteAngle.toInt()}°, smaller angle = ${ans.toInt()}°."
                    )
                )
            }

            MathQuestionType.CALENDAR_DAY_OFFSET -> {
                val days = if (en) englishDays else gujaratiDays
                val startDay = rng.nextInt(0, 7)
                val offset = rng.nextInt(10, 95)
                val rem = offset % 7
                val ansIdx = (startDay + rem) % 7
                val ansDay = days[ansIdx]
                val candidates = listOf(
                    days[(ansIdx + 1) % 7],
                    days[(ansIdx + 6) % 7],
                    days[(ansIdx + 2) % 7],
                    days[(ansIdx + 3) % 7]
                )
                makeQuestion(
                    id, date, type,
                    bi(
                        en,
                        "જો આજે ${days[startDay]} હોય, તો $offset દિવસ પછી કયો વાર આવશે?",
                        "If today is ${days[startDay]}, what day will it be after $offset days?"
                    ),
                    MathOptionBuilder.fromStrings(ansDay, candidates, days, rng),
                    bi(
                        en,
                        "$offset ÷ 7 કરતાં શેષ $rem વધે. ${days[startDay]} + $rem દિવસ = $ansDay.",
                        "$offset ÷ 7 leaves remainder $rem. ${days[startDay]} + $rem days = $ansDay."
                    )
                )
            }

            MathQuestionType.DIRECTION_DISTANCE -> {
                val (a, b, c) = pythagoreanTriples[rng.nextInt(pythagoreanTriples.size)]
                makeQuestion(
                    id, date, type,
                    bi(
                        en,
                        "એક વ્યક્તિ ઉત્તર દિશામાં $a કિ.મી. ચાલીને જમણી બાજુ વળીને પૂર્વમાં $b કિ.મી. ચાલે છે. તે મૂળ સ્થાનથી સીધા અંતરે કેટલો દૂર છે?",
                        "A person walks $a km North, turns right and walks $b km East. What is the straight-line distance from the start?"
                    ),
                    MathOptionBuilder.fromInts(c, listOf(a + b, c + 1, c + 2, maxOf(1, c - 1)), rng, suffix = bi(en, "કિ.મી.", "km")),
                    bi(
                        en,
                        "પાયથાગોરસ પ્રમેય: √($a² + $b²) = √(${a * a + b * b}) = $c કિ.મી.",
                        "Pythagoras theorem: √($a² + $b²) = √(${a * a + b * b}) = $c km."
                    )
                )
            }

            else -> error("Unsupported reasoning type: $type")
        }
    }
}
