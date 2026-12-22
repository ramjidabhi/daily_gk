package com.gujaratexam.quiz.data.sample

import com.gujaratexam.quiz.domain.model.Difficulty
import com.gujaratexam.quiz.domain.model.Question
import com.gujaratexam.quiz.domain.model.Subject

/**
 * Offline sample question bank for Stage 1 (100 questions total):
 * - 70 Maths & Reasoning questions (answers calculated by code, unique options)
 * - 20 static Gujarat & India GK questions
 * - 10 sample Current Affairs practice questions (clearly flagged as isSample = true)
 *
 * Stage 2 replaces the Maths/Reasoning section with the full 40+ type date-seeded generator.
 * Stage 3 replaces Current Affairs & GK with verified live PIB/ISRO JSON.
 */
object SampleQuestionBank {

    fun buildDailySample(date: String): List<Question> {
        return buildMathSamples(date) + buildGkSamples(date) + buildCurrentAffairsSamples(date)
    }

    /**
     * Used when building daily sets: rotates 20 static GK questions out of an
     * 80-question offline bank (deterministic by date) + 10 sample Current Affairs.
     */
    fun buildGkAndCaSamples(date: String): List<Question> {
        val allGk = buildGkSamples(date) + ExtendedGkBank.toQuestions(date)
        val rng = kotlin.random.Random(date.hashCode().toLong())
        val rotatedGk = allGk.shuffled(rng).take(20)
        return rotatedGk + buildCurrentAffairsSamples(date)
    }

    private fun uniqueNumericOptions(answer: Int, offsets: List<Int>, seed: Int): Pair<List<String>, Int> {
        val values = linkedSetOf(answer)
        for (offset in offsets) {
            if (values.size == 4) break
            val candidate = answer + offset
            if (candidate >= 0) values.add(candidate)
        }
        var extra = 1
        while (values.size < 4) {
            values.add(answer + extra * 3)
            extra++
        }
        val list = values.toList().map { it.toString() }.toMutableList()
        val shift = ((seed % 4) + 4) % 4
        val rotated = List(4) { i -> list[(i + shift) % 4] }
        val correctIndex = rotated.indexOf(answer.toString())
        return rotated to correctIndex
    }

    private fun buildMathSamples(date: String): List<Question> {
        val out = mutableListOf<Question>()

        // 1..15: Addition
        for (i in 1..15) {
            val a = 120 + i * 17
            val b = 45 + i * 13
            val ans = a + b
            val (opts, idx) = uniqueNumericOptions(ans, listOf(10, -10, 20, 5, -5), i)
            out += Question(
                id = "sample-math-$date-${out.size + 1}",
                subject = Subject.MATH_REASONING,
                difficulty = Difficulty.EASY,
                questionText = "$a + $b = ?",
                options = opts,
                correctIndex = idx,
                explanation = "$a અને $b નો સરવાળો $ans થાય છે.",
                questionDate = date,
                isSample = true
            )
        }

        // 16..30: Subtraction
        for (i in 1..15) {
            val a = 400 + i * 25
            val b = 115 + i * 9
            val ans = a - b
            val (opts, idx) = uniqueNumericOptions(ans, listOf(12, -12, 8, -8, 15), i + 1)
            out += Question(
                id = "sample-math-$date-${out.size + 1}",
                subject = Subject.MATH_REASONING,
                difficulty = Difficulty.EASY,
                questionText = "$a - $b = ?",
                options = opts,
                correctIndex = idx,
                explanation = "$a માંથી $b બાદ કરતાં $ans મળે છે.",
                questionDate = date,
                isSample = true
            )
        }

        // 31..45: Percentage
        for (i in 1..15) {
            val pct = listOf(10, 15, 20, 25, 30)[(i - 1) % 5]
            val base = 200 + i * 40
            val ans = (base * pct) / 100
            val (opts, idx) = uniqueNumericOptions(ans, listOf(10, -10, 20, 5, -5), i + 2)
            out += Question(
                id = "sample-math-$date-${out.size + 1}",
                subject = Subject.MATH_REASONING,
                difficulty = Difficulty.MEDIUM,
                questionText = "$base ના $pct% કેટલા થાય?",
                options = opts,
                correctIndex = idx,
                explanation = "($base × $pct) ÷ 100 = $ans.",
                questionDate = date,
                isSample = true
            )
        }

        // 46..55: Multiplication
        for (i in 1..10) {
            val a = 12 + i * 2
            val b = 7 + (i % 6)
            val ans = a * b
            val (opts, idx) = uniqueNumericOptions(ans, listOf(a, -a, b, 10, -10), i + 3)
            out += Question(
                id = "sample-math-$date-${out.size + 1}",
                subject = Subject.MATH_REASONING,
                difficulty = Difficulty.MEDIUM,
                questionText = "$a × $b = ?",
                options = opts,
                correctIndex = idx,
                explanation = "$a અને $b નો ગુણાકાર $ans થાય છે.",
                questionDate = date,
                isSample = true
            )
        }

        // 56..63: Number series reasoning
        for (i in 1..8) {
            val start = 3 + i * 2
            val step = 3 + (i % 5)
            val n1 = start
            val n2 = start + step
            val n3 = start + step * 2
            val n4 = start + step * 3
            val ans = start + step * 4
            val (opts, idx) = uniqueNumericOptions(ans, listOf(step, -step, 2, -2, 5), i)
            out += Question(
                id = "sample-math-$date-${out.size + 1}",
                subject = Subject.MATH_REASONING,
                difficulty = Difficulty.MEDIUM,
                questionText = "શ્રેણી પૂર્ણ કરો: $n1, $n2, $n3, $n4, ?",
                options = opts,
                correctIndex = idx,
                explanation = "દરેક પદમાં $step ઉમેરાય છે, તેથી આગળનું પદ $n4 + $step = $ans.",
                questionDate = date,
                isSample = true
            )
        }

        // 64..70: Speed / Distance & Simple Interest
        for (i in 1..7) {
            val speed = 40 + i * 5
            val hours = 2 + (i % 4)
            val ans = speed * hours
            val (opts, idx) = uniqueNumericOptions(ans, listOf(speed, -speed, 15, -15, 25), i + 1)
            out += Question(
                id = "sample-math-$date-${out.size + 1}",
                subject = Subject.MATH_REASONING,
                difficulty = Difficulty.HARD,
                questionText = "એક ગાડી $speed કિ.મી./કલાકની ઝડપે $hours કલાકમાં કેટલું અંતર કાપશે?",
                options = opts,
                correctIndex = idx,
                explanation = "અંતર = ઝડપ × સમય = $speed × $hours = $ans કિ.મી.",
                questionDate = date,
                isSample = true
            )
        }

        return out
    }

    private fun buildGkSamples(date: String): List<Question> {
        val raw = listOf(
            Quad("ગુજરાતની રાજધાની કઈ છે?", listOf("ગાંધીનગર", "અમદાવાદ", "વડોદરા", "સુરત"), 0, "ગુજરાત રાજ્યની રાજધાની ગાંધીનગર છે."),
            Quad("એશિયાટિક સિંહ માટે ગુજરાતનું કયું રાષ્ટ્રીય ઉદ્યાન પ્રખ્યાત છે?", listOf("બ્લેકબક", "ગીર", "વાંસદા", "મરીન"), 1, "ગીર રાષ્ટ્રીય ઉદ્યાન એશિયાટિક સિંહોનું કુદરતી નિવાસસ્થાન છે."),
            Quad("સ્ટેચ્યુ ઓફ યુનિટી ગુજરાતના કયા જિલ્લામાં આવેલું છે?", listOf("ભરૂચ", "આણંદ", "નર્મદા", "ખેડા"), 2, "સ્ટેચ્યુ ઓફ યુનિટી નર્મદા જિલ્લાના એકતા નગર ખાતે આવેલું છે."),
            Quad("ગુજરાતની સૌથી લાંબી નદી કઈ છે?", listOf("સાબરમતી", "તાપી", "મહી", "નર્મદા"), 3, "નર્મદા ગુજરાતની સૌથી મોટી અને જીવાદોરી સમાન નદી છે."),
            Quad("ગુજરાત રાજ્યની સ્થાપના ક્યારે થઈ હતી?", listOf("1 મે 1960", "15 ઓગસ્ટ 1947", "26 જાન્યુઆરી 1950", "1 નવેમ્બર 1956"), 0, "મહાગુજરાત આંદોલન બાદ 1 મે 1960ના રોજ ગુજરાત રાજ્યની સ્થાપના થઈ."),
            Quad("ભારતના બંધારણના પિતા તરીકે કોને ઓળખવામાં આવે છે?", listOf("મહાત્મા ગાંધી", "ડૉ. બી. આર. આંબેડકર", "સરદાર પટેલ", "જવાહરલાલ નેહરુ"), 1, "ડૉ. બી. આર. આંબેડકર બંધારણ મુસદ્દા સમિતિના અધ્યક્ષ હતા."),
            Quad("ગુજરાતનું કયું શહેર 'ડાયમંડ સિટી' તરીકે ઓળખાય છે?", listOf("રાજકોટ", "જામનગર", "સુરત", "ભાવનગર"), 2, "સુરત હીરા ઉદ્યોગ માટે વિશ્વભરમાં પ્રખ્યાત છે."),
            Quad("સાબરમતી આશ્રમ કયા શહેરમાં આવેલો છે?", listOf("પોરબંદર", "રાજકોટ", "વડોદરા", "અમદાવાદ"), 3, "મહાત્મા ગાંધીનો સાબરમતી આશ્રમ અમદાવાદમાં આવેલો છે."),
            Quad("કચ્છનું સફેદ રણ કયા ઉત્સવ માટે પ્રખ્યાત છે?", listOf("રણોત્સવ", "નવરાત્રી", "પતંગોત્સવ", "મોઢેરા નૃત્ય મહોત્સવ"), 0, "દર વર્ષે શિયાળામાં કચ્છમાં રણોત્સવ યોજાય છે."),
            Quad("ગુજરાતનો સૌથી ઊંચો પર્વત કયો છે?", listOf("પાવાગઢ", "ગિરનાર", "ચોટીલા", "સાપુતારા"), 1, "ગિરનાર ગુજરાતનો સૌથી ઊંચો પર્વત છે."),
            Quad("રાણી કી વાવ ગુજરાતના કયા શહેરમાં આવેલી છે?", listOf("અમદાવાદ", "મહેસાણા", "પાટણ", "જૂનાગઢ"), 2, "પાટણ ખાતે આવેલી રાણી કી વાવ યુનેસ્કો વિશ્વ ધરોહર સ્થળ છે."),
            Quad("ભારતની સંસદના ઉપલા ગૃહને શું કહે છે?", listOf("લોકસભા", "વિધાનસભા", "વિધાન પરિષદ", "રાજ્યસભા"), 3, "રાજ્યસભા ભારતની સંસદનું ઉપલું અને કાયમી ગૃહ છે."),
            Quad("સરદાર સરોવર બંધ કઈ નદી પર બાંધવામાં આવ્યો છે?", listOf("નર્મદા", "તાપી", "બનાસ", "ભાદર"), 0, "સરદાર સરોવર બંધ નર્મદા નદી પર આવેલો છે."),
            Quad("ગુજરાતનું લોકનૃત્ય કયું છે?", listOf("ભાંગડા", "ગરબા", "કથકલી", "બિહુ"), 1, "ગરબા ગુજરાતનું વિશ્વપ્રસિદ્ધ લોકનૃત્ય છે."),
            Quad("ભારતમાં પ્રથમ વખત પંચાયતી રાજ કયા રાજ્યમાં શરૂ થયું?", listOf("ગુજરાત", "મહારાષ્ટ્ર", "રાજસ્થાન", "પંજાબ"), 2, "2 ઓક્ટોબર 1959ના રોજ રાજસ્થાનના નાગૌરથી શરૂઆત થઈ હતી."),
            Quad("ગુજરાતની સૌથી મોટી કૃષિ યુનિવર્સિટી ક્યાં આવેલી છે?", listOf("જૂનાગઢ", "નવસારી", "સરદારકૃષિનગર", "આણંદ"), 3, "આણંદ કૃષિ ક્ષેત્રે ગુજરાતનું મહત્વનું શિક્ષણ કેન્દ્ર છે."),
            Quad("મોઢેરાનું સૂર્ય મંદિર કયા જિલ્લામાં આવેલું છે?", listOf("મહેસાણા", "પાટણ", "બનાસકાંઠા", "સાબરકાંઠા"), 0, "મોઢેરાનું સૂર્ય મંદિર મહેસાણા જિલ્લામાં આવેલું છે."),
            Quad("ભારતના રાષ્ટ્રધ્વજમાં અશોક ચક્રમાં કેટલા આરા હોય છે?", listOf("16", "24", "12", "32"), 1, "અશોક ચક્રમાં કુલ 24 આરા હોય છે."),
            Quad("લોથલ પુરાતત્વ સ્થળ કયા જિલ્લામાં આવેલું છે?", listOf("કચ્છ", "સુરત", "અમદાવાદ", "ભરૂચ"), 2, "લોથલ અમદાવાદ જિલ્લામાં આવેલું સિંધુ ખીણની સંસ્કૃતિનું બંદર હતું."),
            Quad("ગુજરાતનો દરિયાકિનારો લગભગ કેટલા કિલોમીટર લાંબો છે?", listOf("900 કિ.મી.", "1200 કિ.મી.", "2100 કિ.મી.", "1600 કિ.મી."), 3, "ગુજરાત પાસે ભારતનો સૌથી લાંબો (આશરે 1600 કિ.મી.) દરિયાકિનારો છે.")
        )

        return raw.mapIndexed { index, item ->
            Question(
                id = "sample-gk-$date-${index + 1}",
                subject = Subject.GK,
                difficulty = if (index < 10) Difficulty.EASY else Difficulty.MEDIUM,
                questionText = item.q,
                options = item.options,
                correctIndex = item.correctIndex,
                explanation = item.explanation,
                questionDate = date,
                isSample = true
            )
        }
    }

    private fun buildCurrentAffairsSamples(date: String): List<Question> {
        val raw = listOf(
            Quad("[નમૂના] ભારતીય અવકાશ સંશોધન સંસ્થા (ISRO) નું મુખ્ય મથક ક્યાં આવેલું છે?", listOf("બેંગલુરુ", "મુંબઈ", "હૈદરાબાદ", "ચેન્નાઈ"), 0, "ISRO નું મુખ્ય મથક કર્ણાટકના બેંગલુરુ શહેરમાં આવેલું છે. (સ્ટેજ 3 માં તાજી ચાલુ ઘટનાઓ આવશે.)"),
            Quad("[નમૂના] PIB નું પૂરું નામ શું છે?", listOf("Public Information Board", "Press Information Bureau", "Press India Bulletin", "Public India Bureau"), 1, "PIB એટલે Press Information Bureau, જે ભારત સરકારની સત્તાવાર માહિતી સંસ્થા છે."),
            Quad("[નમૂના] ISRO દ્વારા લોન્ચ કરાયેલ ચંદ્રયાન-3 નું લેન્ડર કયા નામે ઓળખાય છે?", listOf("પ્રજ્ઞાન", "આર્યભટ્ટ", "વિક્રમ", "રોહિણી"), 2, "ચંદ્રયાન-3 ના લેન્ડરનું નામ વિક્રમ અને રોવરનું નામ પ્રજ્ઞાન છે."),
            Quad("[નમૂના] ભારતની ડિજિટલ ચુકવણી પ્રણાલી UPI નું સંચાલન કઈ સંસ્થા કરે છે?", listOf("SEBI", "IRDAI", "SIDBI", "NPCI"), 3, "UPI નું સંચાલન NPCI (National Payments Corporation of India) કરે છે."),
            Quad("[નમૂના] આંતરરાષ્ટ્રીય યોગ દિવસ દર વર્ષે ક્યારે ઉજવવામાં આવે છે?", listOf("21 જૂન", "5 જૂન", "15 ઓગસ્ટ", "2 ઓક્ટોબર"), 0, "દર વર્ષે 21 જૂનના રોજ આંતરરાષ્ટ્રીય યોગ દિવસ ઉજવાય છે."),
            Quad("[નમૂના] ભારતના રાષ્ટ્રીય વિજ્ઞાન દિવસની ઉજવણી ક્યારે થાય છે?", listOf("12 જાન્યુઆરી", "28 ફેબ્રુઆરી", "22 માર્ચ", "11 મે"), 1, "સી. વી. રામનના સન્માનમાં 28 ફેબ્રુઆરીએ રાષ્ટ્રીય વિજ્ઞાન દિવસ ઉજવાય છે."),
            Quad("[નમૂના] GIFT સિટી ગુજરાતના કયા શહેર પાસે આવેલું છે?", listOf("સુરત", "રાજકોટ", "ગાંધીનગર", "વડોદરા"), 2, "GIFT સિટી ગાંધીનગર પાસે આવેલું ભારતનું પ્રથમ IFSC ફાઇનાન્સિયલ હબ છે."),
            Quad("[નમૂના] ભારત સરકારની 'ડિજિટલ ઇન્ડિયા' પહેલનો મુખ્ય હેતુ શું છે?", listOf("માત્ર રમતગમત", "માત્ર કૃષિ નિકાસ", "માત્ર રેલવે વિસ્તરણ", "સરકારી સેવાઓ ઓનલાઇન ઉપલબ્ધ કરવી"), 3, "ડિજિટલ ઇન્ડિયા નાગરિકોને ડિજિટલ માધ્યમથી ઝડપી અને પારદર્શક સેવાઓ આપે છે."),
            Quad("[નમૂના] આદિત્ય-L1 મિશનનો મુખ્ય અભ્યાસ વિષય શું છે?", listOf("સૂર્ય", "મંગળ", "શુક્ર", "શનિ"), 0, "આદિત્ય-L1 એ ભારતનું પ્રથમ સૂર્ય અભ્યાસ અવકાશ મિશન છે."),
            Quad("[નમૂના] વિશ્વ પર્યાવરણ દિવસ ક્યારે ઉજવવામાં આવે છે?", listOf("22 એપ્રિલ", "5 જૂન", "16 સપ્ટેમ્બર", "14 નવેમ્બર"), 1, "દર વર્ષે 5 જૂનના રોજ વિશ્વ પર્યાવરણ દિવસ ઉજવવામાં આવે છે.")
        )

        return raw.mapIndexed { index, item ->
            Question(
                id = "sample-ca-$date-${index + 1}",
                subject = Subject.CURRENT_AFFAIRS,
                difficulty = Difficulty.EASY,
                questionText = item.q,
                options = item.options,
                correctIndex = item.correctIndex,
                explanation = item.explanation,
                questionDate = date,
                isSample = true
            )
        }
    }

    private data class Quad(
        val q: String,
        val options: List<String>,
        val correctIndex: Int,
        val explanation: String
    )
}
