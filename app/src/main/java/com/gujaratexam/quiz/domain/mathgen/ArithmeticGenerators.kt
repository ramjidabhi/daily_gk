package com.gujaratexam.quiz.domain.mathgen

import com.gujaratexam.quiz.domain.model.Difficulty
import com.gujaratexam.quiz.domain.model.Question
import com.gujaratexam.quiz.domain.model.Subject
import kotlin.random.Random

/**
 * 48 distinct Maths & Reasoning question types for Gujarat government exams.
 */
enum class MathQuestionType(val difficulty: Difficulty) {
    // Arithmetic (16)
    ADDITION_2_DIGIT(Difficulty.EASY),
    ADDITION_3_DIGIT(Difficulty.MEDIUM),
    SUBTRACTION_2_3_DIGIT(Difficulty.EASY),
    MULTIPLICATION_TABLE(Difficulty.EASY),
    MULTIPLICATION_2_DIGIT(Difficulty.MEDIUM),
    EXACT_DIVISION(Difficulty.EASY),
    BODMAS_BASIC(Difficulty.MEDIUM),
    BODMAS_BRACKETS(Difficulty.HARD),
    SQUARE_VALUE(Difficulty.EASY),
    SQUARE_ROOT(Difficulty.MEDIUM),
    CUBE_VALUE(Difficulty.MEDIUM),
    CUBE_ROOT(Difficulty.HARD),
    LCM_TWO_NUMBERS(Difficulty.MEDIUM),
    HCF_TWO_NUMBERS(Difficulty.MEDIUM),
    MODULO_REMAINDER(Difficulty.EASY),
    FRACTION_OF_NUMBER(Difficulty.EASY),

    // Commercial Math & Mensuration (22)
    PERCENTAGE_OF_NUMBER(Difficulty.EASY),
    PERCENTAGE_INCREASE(Difficulty.MEDIUM),
    PERCENTAGE_DECREASE(Difficulty.MEDIUM),
    WHAT_PERCENT_OF(Difficulty.MEDIUM),
    SIMPLE_INTEREST(Difficulty.MEDIUM),
    SI_TOTAL_AMOUNT(Difficulty.HARD),
    COMPOUND_INTEREST_2Y(Difficulty.HARD),
    PROFIT_LOSS_AMOUNT(Difficulty.EASY),
    PROFIT_PERCENT(Difficulty.MEDIUM),
    DISCOUNT_SELLING_PRICE(Difficulty.MEDIUM),
    AVERAGE_3_4_NUMBERS(Difficulty.EASY),
    FIND_MISSING_FOR_AVERAGE(Difficulty.HARD),
    RATIO_SHARE(Difficulty.MEDIUM),
    SPEED_DISTANCE_TIME(Difficulty.MEDIUM),
    TIME_FROM_DISTANCE_SPEED(Difficulty.EASY),
    WORK_AND_TIME_TWO(Difficulty.HARD),
    UNITARY_METHOD(Difficulty.EASY),
    AGE_PROBLEM(Difficulty.HARD),
    PERIMETER_RECTANGLE(Difficulty.EASY),
    AREA_RECTANGLE(Difficulty.EASY),
    AREA_TRIANGLE(Difficulty.MEDIUM),
    AREA_SQUARE_FROM_PERIMETER(Difficulty.HARD),

    // Reasoning (10)
    NUMBER_SERIES_ARITHMETIC(Difficulty.EASY),
    NUMBER_SERIES_GEOMETRIC(Difficulty.MEDIUM),
    NUMBER_SERIES_SQUARE(Difficulty.HARD),
    NUMBER_SERIES_DIFF_INCREASING(Difficulty.HARD),
    ALPHABET_SERIES(Difficulty.EASY),
    CAESAR_CODING(Difficulty.MEDIUM),
    ANALOGY_MULTIPLY(Difficulty.MEDIUM),
    CLOCK_ANGLE(Difficulty.HARD),
    CALENDAR_DAY_OFFSET(Difficulty.MEDIUM),
    DIRECTION_DISTANCE(Difficulty.HARD)
}

internal fun makeQuestion(
    id: String,
    date: String,
    type: MathQuestionType,
    text: String,
    optionsAndIndex: Pair<List<String>, Int>,
    explanation: String
): Question = Question(
    id = id,
    subject = Subject.MATH_REASONING,
    difficulty = type.difficulty,
    questionText = text,
    options = optionsAndIndex.first,
    correctIndex = optionsAndIndex.second,
    explanation = explanation,
    questionDate = date,
    isSample = false
)

internal fun bi(en: Boolean, guText: String, enText: String): String = if (en) enText else guText

internal object ArithmeticGenerators {

    fun generate(
        type: MathQuestionType,
        id: String,
        date: String,
        rng: Random,
        en: Boolean = false
    ): Question {
        return when (type) {
            MathQuestionType.ADDITION_2_DIGIT -> {
                val a = rng.nextInt(15, 99)
                val b = rng.nextInt(15, 99)
                val ans = a + b
                makeQuestion(
                    id, date, type,
                    "$a + $b = ?",
                    MathOptionBuilder.fromInts(ans, listOf(ans + 10, ans - 10, ans + 2, ans - 2), rng),
                    "$a + $b = $ans."
                )
            }

            MathQuestionType.ADDITION_3_DIGIT -> {
                val a = rng.nextInt(125, 899)
                val b = rng.nextInt(115, 799)
                val ans = a + b
                makeQuestion(
                    id, date, type,
                    "$a + $b = ?",
                    MathOptionBuilder.fromInts(ans, listOf(ans + 10, ans - 10, ans + 100, ans - 20), rng),
                    bi(en, "$a અને $b નો સરવાળો $ans થાય છે.", "The sum of $a and $b is $ans.")
                )
            }

            MathQuestionType.SUBTRACTION_2_3_DIGIT -> {
                val a = rng.nextInt(250, 999)
                val b = rng.nextInt(45, a - 15)
                val ans = a - b
                makeQuestion(
                    id, date, type,
                    "$a - $b = ?",
                    MathOptionBuilder.fromInts(ans, listOf(ans + 10, ans - 10, ans + 5, ans - 5), rng),
                    bi(en, "$a માંથી $b બાદ કરતાં $ans મળે.", "$a minus $b equals $ans.")
                )
            }

            MathQuestionType.MULTIPLICATION_TABLE -> {
                val a = rng.nextInt(6, 20)
                val b = rng.nextInt(3, 12)
                val ans = a * b
                makeQuestion(
                    id, date, type,
                    "$a × $b = ?",
                    MathOptionBuilder.fromInts(ans, listOf(ans + a, ans - a, ans + b, ans - b), rng),
                    "$a × $b = $ans."
                )
            }

            MathQuestionType.MULTIPLICATION_2_DIGIT -> {
                val a = rng.nextInt(13, 49)
                val b = rng.nextInt(11, 29)
                val ans = a * b
                makeQuestion(
                    id, date, type,
                    "$a × $b = ?",
                    MathOptionBuilder.fromInts(ans, listOf(ans + a, ans - a, ans + b, ans + 10), rng),
                    "$a × $b = $ans."
                )
            }

            MathQuestionType.EXACT_DIVISION -> {
                val divisor = rng.nextInt(3, 21)
                val quotient = rng.nextInt(8, 45)
                val dividend = divisor * quotient
                makeQuestion(
                    id, date, type,
                    "$dividend ÷ $divisor = ?",
                    MathOptionBuilder.fromInts(quotient, listOf(quotient + 2, quotient - 2, quotient + 4, quotient - 1), rng),
                    bi(
                        en,
                        "$dividend ÷ $divisor = $quotient કારણ કે $divisor × $quotient = $dividend.",
                        "$dividend ÷ $divisor = $quotient because $divisor × $quotient = $dividend."
                    )
                )
            }

            MathQuestionType.BODMAS_BASIC -> {
                val a = rng.nextInt(10, 60)
                val b = rng.nextInt(3, 15)
                val c = rng.nextInt(2, 12)
                val ans = a + b * c
                val trap = (a + b) * c
                makeQuestion(
                    id, date, type,
                    bi(en, "સાદું રૂપ આપો: $a + $b × $c = ?", "Simplify: $a + $b × $c = ?"),
                    MathOptionBuilder.fromInts(ans, listOf(trap, ans + c, ans - b, ans + 10), rng),
                    bi(
                        en,
                        "BODMAS મુજબ પહેલા ગુણાકાર: $b × $c = ${b * c}, પછી સરવાળો: $a + ${b * c} = $ans.",
                        "By BODMAS, multiply first: $b × $c = ${b * c}, then add: $a + ${b * c} = $ans."
                    )
                )
            }

            MathQuestionType.BODMAS_BRACKETS -> {
                val a = rng.nextInt(8, 25)
                val b = rng.nextInt(4, 20)
                val c = rng.nextInt(2, 9)
                val d = rng.nextInt(3, (a + b) * c - 2)
                val ans = (a + b) * c - d
                val trap = a + b * c - d
                makeQuestion(
                    id, date, type,
                    bi(en, "સાદું રૂપ આપો: ($a + $b) × $c - $d = ?", "Simplify: ($a + $b) × $c - $d = ?"),
                    MathOptionBuilder.fromInts(ans, listOf(trap, ans + d, ans + c, ans - c), rng),
                    bi(
                        en,
                        "પહેલા કૌંસ: ${a + b}, પછી ગુણાકાર: ${(a + b) * c}, પછી બાદબાકી: ${(a + b) * c} - $d = $ans.",
                        "Brackets first: ${a + b}, then multiply: ${(a + b) * c}, then subtract $d = $ans."
                    )
                )
            }

            MathQuestionType.SQUARE_VALUE -> {
                val n = rng.nextInt(7, 36)
                val ans = n * n
                makeQuestion(
                    id, date, type,
                    bi(en, "$n નો વર્ગ ($n²) કેટલો થાય?", "What is the square of $n ($n²)?"),
                    MathOptionBuilder.fromInts(ans, listOf(n * 2, ans + n, ans - n, ans + 10), rng),
                    "$n × $n = $ans."
                )
            }

            MathQuestionType.SQUARE_ROOT -> {
                val root = rng.nextInt(8, 41)
                val sq = root * root
                makeQuestion(
                    id, date, type,
                    "√$sq = ?",
                    MathOptionBuilder.fromInts(root, listOf(root + 2, root - 2, root + 4, root - 1), rng),
                    bi(en, "$root × $root = $sq, તેથી √$sq = $root.", "$root × $root = $sq, so √$sq = $root.")
                )
            }

            MathQuestionType.CUBE_VALUE -> {
                val n = rng.nextInt(3, 16)
                val ans = n * n * n
                makeQuestion(
                    id, date, type,
                    bi(en, "$n નો ઘન ($n³) કેટલો થાય?", "What is the cube of $n ($n³)?"),
                    MathOptionBuilder.fromInts(ans, listOf(n * n, ans + n * n, ans - n * n, ans + n), rng),
                    "$n × $n × $n = $ans."
                )
            }

            MathQuestionType.CUBE_ROOT -> {
                val root = rng.nextInt(3, 21)
                val cube = root * root * root
                makeQuestion(
                    id, date, type,
                    "∛$cube = ?",
                    MathOptionBuilder.fromInts(root, listOf(root + 1, root - 1, root + 2, root + 3), rng),
                    bi(en, "$root × $root × $root = $cube, તેથી ∛$cube = $root.", "$root × $root × $root = $cube, so ∛$cube = $root.")
                )
            }

            MathQuestionType.LCM_TWO_NUMBERS -> {
                val a = rng.nextInt(4, 21)
                var b = rng.nextInt(4, 25)
                if (b == a) b += 2
                val ans = MathOptionBuilder.lcm(a, b)
                val g = MathOptionBuilder.gcd(a, b)
                makeQuestion(
                    id, date, type,
                    bi(en, "$a અને $b નો લ.સા.અ. (LCM) કેટલો થાય?", "What is the LCM of $a and $b?"),
                    MathOptionBuilder.fromInts(ans, listOf(a * b, g, ans + a, ans + b), rng),
                    bi(en, "($a × $b) ÷ ગુ.સા.અ.($g) = $ans.", "($a × $b) ÷ HCF($g) = $ans.")
                )
            }

            MathQuestionType.HCF_TWO_NUMBERS -> {
                val g = rng.nextInt(2, 16)
                val m1 = rng.nextInt(2, 9)
                var m2 = rng.nextInt(2, 10)
                while (m2 == m1 || MathOptionBuilder.gcd(m1, m2) != 1) {
                    m2 = rng.nextInt(2, 12)
                }
                val a = g * m1
                val b = g * m2
                makeQuestion(
                    id, date, type,
                    bi(en, "$a અને $b નો ગુ.સા.અ. (HCF) કેટલો થાય?", "What is the HCF of $a and $b?"),
                    MathOptionBuilder.fromInts(g, listOf(g * 2, g + 1, g - 1, m1), rng),
                    bi(
                        en,
                        "$a = $g × $m1 અને $b = $g × $m2, તેથી સામાન્ય મોટો અવયવ $g છે.",
                        "$a = $g × $m1 and $b = $g × $m2, so the highest common factor is $g."
                    )
                )
            }

            MathQuestionType.MODULO_REMAINDER -> {
                val divisor = rng.nextInt(4, 17)
                val q = rng.nextInt(5, 30)
                val rem = rng.nextInt(1, divisor)
                val dividend = divisor * q + rem
                makeQuestion(
                    id, date, type,
                    bi(
                        en,
                        "$dividend ને $divisor વડે ભાગતાં શેષ કેટલી વધે?",
                        "What is the remainder when $dividend is divided by $divisor?"
                    ),
                    MathOptionBuilder.fromInts(rem, listOf(0, rem + 1, rem - 1, rem + 2), rng),
                    bi(
                        en,
                        "$dividend = $divisor × $q + $rem, તેથી શેષ $rem વધે.",
                        "$dividend = $divisor × $q + $rem, so the remainder is $rem."
                    )
                )
            }

            MathQuestionType.FRACTION_OF_NUMBER -> {
                val den = listOf(2, 3, 4, 5, 6, 8, 10)[rng.nextInt(7)]
                val num = rng.nextInt(1, den)
                val mult = rng.nextInt(4, 30)
                val total = den * mult
                val ans = num * mult
                makeQuestion(
                    id, date, type,
                    bi(en, "$total નો $num/$den ભાગ કેટલો થાય?", "What is $num/$den of $total?"),
                    MathOptionBuilder.fromInts(ans, listOf(ans + mult, ans - mult, mult, ans + den), rng),
                    "($total ÷ $den) × $num = $mult × $num = $ans."
                )
            }

            else -> error("Unsupported arithmetic type: $type")
        }
    }
}
