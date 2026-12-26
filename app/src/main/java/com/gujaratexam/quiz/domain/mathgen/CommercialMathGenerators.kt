package com.gujaratexam.quiz.domain.mathgen

import com.gujaratexam.quiz.domain.model.Question
import kotlin.random.Random

internal object CommercialMathGenerators {

    private val cleanWorkPairs = listOf(
        6 to 3, 12 to 4, 12 to 6, 15 to 10, 20 to 5,
        24 to 8, 30 to 6, 30 to 15, 20 to 30, 18 to 9,
        10 to 15, 12 to 24, 40 to 10, 60 to 20, 60 to 30,
        14 to 14, 18 to 18, 24 to 24, 36 to 12, 60 to 15
    )

    fun generate(
        type: MathQuestionType,
        id: String,
        date: String,
        rng: Random,
        en: Boolean = false
    ): Question {
        return when (type) {
            MathQuestionType.PERCENTAGE_OF_NUMBER -> {
                val pct = listOf(5, 10, 15, 20, 25, 30, 40, 50, 75)[rng.nextInt(9)]
                val base = rng.nextInt(2, 30) * 100
                val ans = (base * pct) / 100
                makeQuestion(
                    id, date, type,
                    bi(en, "$base ના $pct% કેટલા થાય?", "What is $pct% of $base?"),
                    MathOptionBuilder.fromInts(ans, listOf(ans + 20, ans - 20, ans + 50, ans / 2), rng),
                    "($base × $pct) ÷ 100 = $ans."
                )
            }

            MathQuestionType.PERCENTAGE_INCREASE -> {
                val pct = listOf(10, 20, 25, 30, 40, 50)[rng.nextInt(6)]
                val base = rng.nextInt(2, 25) * 100
                val inc = (base * pct) / 100
                val ans = base + inc
                makeQuestion(
                    id, date, type,
                    bi(en, "$base માં $pct% વધારો કરતાં નવી કિંમત કેટલી થાય?", "What is $base after a $pct% increase?"),
                    MathOptionBuilder.fromInts(ans, listOf(inc, base - inc, ans + 50, ans - 50), rng),
                    bi(en, "વધારો = $inc, તેથી નવી કિંમત = $base + $inc = $ans.", "Increase = $inc, so new value = $base + $inc = $ans.")
                )
            }

            MathQuestionType.PERCENTAGE_DECREASE -> {
                val pct = listOf(10, 15, 20, 25, 30, 40)[rng.nextInt(6)]
                val base = rng.nextInt(2, 25) * 100
                val dec = (base * pct) / 100
                val ans = base - dec
                makeQuestion(
                    id, date, type,
                    bi(en, "$base માં $pct% ઘટાડો કરતાં નવી કિંમત કેટલી થાય?", "What is $base after a $pct% decrease?"),
                    MathOptionBuilder.fromInts(ans, listOf(dec, base + dec, ans + 40, ans - 40), rng),
                    bi(en, "ઘટાડો = $dec, તેથી નવી કિંમત = $base - $dec = $ans.", "Decrease = $dec, so new value = $base - $dec = $ans.")
                )
            }

            MathQuestionType.WHAT_PERCENT_OF -> {
                val pct = listOf(10, 15, 20, 25, 30, 40, 50, 60, 75, 80)[rng.nextInt(10)]
                val total = rng.nextInt(2, 20) * 100
                val part = (total * pct) / 100
                makeQuestion(
                    id, date, type,
                    bi(en, "$part એ $total ના કેટલા ટકા થાય?", "$part is what percent of $total?"),
                    MathOptionBuilder.fromInts(pct, listOf(pct + 5, pct - 5, pct + 10, pct - 10), rng, suffix = "%"),
                    "($part ÷ $total) × 100 = $pct%."
                )
            }

            MathQuestionType.SIMPLE_INTEREST -> {
                val p = rng.nextInt(2, 25) * 500
                val r = rng.nextInt(4, 15)
                val t = rng.nextInt(2, 6)
                val si = (p * r * t) / 100
                makeQuestion(
                    id, date, type,
                    bi(
                        en,
                        "₹$p નું $r% લેખે $t વર્ષનું સાદું વ્યાજ કેટલું થાય?",
                        "What is the simple interest on ₹$p at $r% per year for $t years?"
                    ),
                    MathOptionBuilder.fromInts(si, listOf(si + 100, si - 100, (p * r) / 100, si + r * 10), rng, suffix = "₹"),
                    bi(en, "સાદું વ્યાજ = (P × R × T) ÷ 100 = ($p × $r × $t) ÷ 100 = ₹$si.", "SI = (P × R × T) ÷ 100 = ($p × $r × $t) ÷ 100 = ₹$si.")
                )
            }

            MathQuestionType.SI_TOTAL_AMOUNT -> {
                val p = rng.nextInt(2, 20) * 500
                val r = rng.nextInt(5, 13)
                val t = rng.nextInt(2, 6)
                val si = (p * r * t) / 100
                val total = p + si
                makeQuestion(
                    id, date, type,
                    bi(
                        en,
                        "₹$p નું $r% લેખે $t વર્ષમાં કુલ વ્યાજમુદ્દલ કેટલું થશે?",
                        "What is the total amount for ₹$p at $r% simple interest after $t years?"
                    ),
                    MathOptionBuilder.fromInts(total, listOf(si, total + 100, total - 100, total + 200), rng, suffix = "₹"),
                    bi(en, "સાદું વ્યાજ = ₹$si, તેથી વ્યાજમુદ્દલ = ₹$p + ₹$si = ₹$total.", "SI = ₹$si, so total amount = ₹$p + ₹$si = ₹$total.")
                )
            }

            MathQuestionType.COMPOUND_INTEREST_2Y -> {
                val r = listOf(10, 20)[rng.nextInt(2)]
                val p = rng.nextInt(1, 20) * 1000
                val year1 = (p * r) / 100
                val year2 = ((p + year1) * r) / 100
                val ci = year1 + year2
                val si = year1 * 2
                makeQuestion(
                    id, date, type,
                    bi(
                        en,
                        "₹$p નું $r% વાર્ષિક ચક્રવૃદ્ધિ વ્યાજે 2 વર્ષનું ચક્રવૃદ્ધિ વ્યાજ કેટલું થાય?",
                        "What is the compound interest on ₹$p at $r% per year for 2 years?"
                    ),
                    MathOptionBuilder.fromInts(ci, listOf(si, ci + 50, ci - 50, p + ci), rng, suffix = "₹"),
                    bi(en, "પ્રથમ વર્ષનું વ્યાજ ₹$year1; બીજા વર્ષનું વ્યાજ ₹$year2; કુલ = ₹$ci.", "Year 1 interest ₹$year1; Year 2 interest ₹$year2; Total = ₹$ci.")
                )
            }

            MathQuestionType.PROFIT_LOSS_AMOUNT -> {
                val cp = rng.nextInt(15, 120) * 10
                val profit = rng.nextInt(3, 35) * 10
                val sp = cp + profit
                makeQuestion(
                    id, date, type,
                    bi(
                        en,
                        "એક વસ્તુ ₹$cp માં ખરીદી ₹$sp માં વેચવામાં આવે તો કેટલો નફો થાય?",
                        "An item bought for ₹$cp is sold for ₹$sp. What is the profit?"
                    ),
                    MathOptionBuilder.fromInts(profit, listOf(profit + 20, profit - 20, profit + 50, profit + 10), rng, suffix = "₹"),
                    bi(en, "નફો = વેચાણકિંમત - ખરીદકિંમત = ₹$sp - ₹$cp = ₹$profit.", "Profit = SP - CP = ₹$sp - ₹$cp = ₹$profit.")
                )
            }

            MathQuestionType.PROFIT_PERCENT -> {
                val pct = listOf(5, 10, 15, 20, 25, 30, 40, 50)[rng.nextInt(8)]
                val cp = rng.nextInt(2, 20) * 100
                val profit = (cp * pct) / 100
                val sp = cp + profit
                makeQuestion(
                    id, date, type,
                    bi(
                        en,
                        "₹$cp ની વસ્તુ ₹$sp માં વેચતાં કેટલા ટકા નફો થાય?",
                        "An item costing ₹$cp is sold for ₹$sp. What is the profit percentage?"
                    ),
                    MathOptionBuilder.fromInts(pct, listOf(pct + 5, pct - 5, pct + 10, pct + 2), rng, suffix = "%"),
                    bi(en, "નફો = ₹$profit, નફા% = ($profit ÷ $cp) × 100 = $pct%.", "Profit = ₹$profit, Profit% = ($profit ÷ $cp) × 100 = $pct%.")
                )
            }

            MathQuestionType.DISCOUNT_SELLING_PRICE -> {
                val mp = rng.nextInt(3, 30) * 100
                val discPct = listOf(5, 10, 15, 20, 25, 30)[rng.nextInt(6)]
                val disc = (mp * discPct) / 100
                val sp = mp - disc
                makeQuestion(
                    id, date, type,
                    bi(
                        en,
                        "₹$mp છાપેલી કિંમત પર $discPct% વળતર આપ્યા બાદ વેચાણકિંમત કેટલી થશે?",
                        "What is the selling price of an item marked ₹$mp after a $discPct% discount?"
                    ),
                    MathOptionBuilder.fromInts(sp, listOf(disc, mp + disc, sp + 50, sp - 50), rng, suffix = "₹"),
                    bi(en, "વળતર = ₹$disc, વેચાણકિંમત = ₹$mp - ₹$disc = ₹$sp.", "Discount = ₹$disc, SP = ₹$mp - ₹$disc = ₹$sp.")
                )
            }

            MathQuestionType.AVERAGE_3_4_NUMBERS -> {
                val count = if (rng.nextBoolean()) 3 else 4
                val avg = rng.nextInt(15, 85)
                val nums = MutableList(count) { avg }
                val d1 = rng.nextInt(1, 12)
                val d2 = rng.nextInt(1, 10)
                nums[0] = avg - d1
                nums[1] = avg + d1
                if (count == 4) {
                    nums[2] = avg - d2
                    nums[3] = avg + d2
                }
                val sum = nums.sum()
                makeQuestion(
                    id, date, type,
                    bi(en, "${nums.joinToString(", ")} ની સરેરાશ કેટલી થાય?", "What is the average of ${nums.joinToString(", ")}?"),
                    MathOptionBuilder.fromInts(avg, listOf(avg + 2, avg - 2, avg + 4, avg - 3), rng),
                    bi(en, "સરવાળો = $sum, સરેરાશ = $sum ÷ $count = $avg.", "Sum = $sum, Average = $sum ÷ $count = $avg.")
                )
            }

            MathQuestionType.FIND_MISSING_FOR_AVERAGE -> {
                val targetAvg = rng.nextInt(20, 75)
                val a = targetAvg - rng.nextInt(2, 12)
                val b = targetAvg + rng.nextInt(1, 14)
                val c = targetAvg - rng.nextInt(1, 10)
                val totalNeeded = targetAvg * 4
                val d = totalNeeded - (a + b + c)
                makeQuestion(
                    id, date, type,
                    bi(
                        en,
                        "ચાર સંખ્યાઓ $a, $b, $c અને x ની સરેરાશ $targetAvg છે, તો x = ?",
                        "The average of $a, $b, $c, and x is $targetAvg. Find x."
                    ),
                    MathOptionBuilder.fromInts(d, listOf(d + 3, d - 3, d + 6, targetAvg), rng),
                    bi(
                        en,
                        "કુલ સરવાળો = $targetAvg × 4 = $totalNeeded, તેથી x = $totalNeeded - ${a + b + c} = $d.",
                        "Total sum = $targetAvg × 4 = $totalNeeded, so x = $totalNeeded - ${a + b + c} = $d."
                    )
                )
            }

            MathQuestionType.RATIO_SHARE -> {
                val r1 = rng.nextInt(2, 7)
                var r2 = rng.nextInt(2, 9)
                if (r2 == r1) r2 += 1
                val partValue = rng.nextInt(20, 150) * 10
                val total = (r1 + r2) * partValue
                val askFirst = rng.nextBoolean()
                val ans = if (askFirst) r1 * partValue else r2 * partValue
                val label = if (askFirst) bi(en, "પ્રથમ", "first") else bi(en, "બીજો", "second")
                makeQuestion(
                    id, date, type,
                    bi(
                        en,
                        "₹$total ને $r1:$r2 ના ગુણોત્તરમાં વહેંચતાં $label ભાગ કેટલો થશે?",
                        "Divide ₹$total in the ratio $r1:$r2. What is the $label share?"
                    ),
                    MathOptionBuilder.fromInts(ans, listOf((if (askFirst) r2 else r1) * partValue, partValue, ans + 100, ans - 100), rng, suffix = "₹"),
                    bi(en, "એક ભાગ = ₹$total ÷ ${r1 + r2} = ₹$partValue, તેથી $label ભાગ = ₹$ans.", "1 part = ₹$total ÷ ${r1 + r2} = ₹$partValue, so $label share = ₹$ans.")
                )
            }

            MathQuestionType.SPEED_DISTANCE_TIME -> {
                val speed = rng.nextInt(6, 22) * 5
                val time = rng.nextInt(2, 9)
                val dist = speed * time
                makeQuestion(
                    id, date, type,
                    bi(
                        en,
                        "એક ગાડી $speed કિ.મી./કલાકની ઝડપે $time કલાકમાં કેટલું અંતર કાપશે?",
                        "How far will a car travel in $time hours at a speed of $speed km/h?"
                    ),
                    MathOptionBuilder.fromInts(dist, listOf(dist + speed, dist - speed, dist + 20, dist - 20), rng, suffix = bi(en, "કિ.મી.", "km")),
                    bi(en, "અંતર = ઝડપ × સમય = $speed × $time = $dist કિ.મી.", "Distance = Speed × Time = $speed × $time = $dist km.")
                )
            }

            MathQuestionType.TIME_FROM_DISTANCE_SPEED -> {
                val speed = rng.nextInt(6, 19) * 5
                val time = rng.nextInt(2, 12)
                val dist = speed * time
                makeQuestion(
                    id, date, type,
                    bi(
                        en,
                        "$speed કિ.મી./કલાકની ઝડપે $dist કિ.મી. અંતર કાપવા કેટલા કલાક લાગશે?",
                        "How many hours does it take to travel $dist km at $speed km/h?"
                    ),
                    MathOptionBuilder.fromInts(time, listOf(time + 1, time - 1, time + 2, time + 3), rng, suffix = bi(en, "કલાક", "hrs")),
                    bi(en, "સમય = અંતર ÷ ઝડપ = $dist ÷ $speed = $time કલાક.", "Time = Distance ÷ Speed = $dist ÷ $speed = $time hours.")
                )
            }

            MathQuestionType.WORK_AND_TIME_TWO -> {
                val (a, b) = cleanWorkPairs[rng.nextInt(cleanWorkPairs.size)]
                val together = (a * b) / (a + b)
                makeQuestion(
                    id, date, type,
                    bi(
                        en,
                        "A એક કામ $a દિવસમાં અને B તે જ કામ $b દિવસમાં પૂરું કરે છે. બંને મળીને તે કામ કેટલા દિવસમાં પૂરું કરશે?",
                        "A finishes a job in $a days and B in $b days. Together, in how many days will they finish it?"
                    ),
                    MathOptionBuilder.fromInts(together, listOf(together + 1, together + 2, a + b, maxOf(1, together - 1)), rng, suffix = bi(en, "દિવસ", "days")),
                    bi(en, "સૂત્ર: (A × B) ÷ (A + B) = ($a × $b) ÷ (${a + b}) = $together દિવસ.", "Formula: (A × B) ÷ (A + B) = ($a × $b) ÷ (${a + b}) = $together days.")
                )
            }

            MathQuestionType.UNITARY_METHOD -> {
                val unitPrice = rng.nextInt(12, 95)
                val m = rng.nextInt(3, 12)
                val k = rng.nextInt(4, 15).let { if (it == m) it + 2 else it }
                val costM = unitPrice * m
                val costK = unitPrice * k
                makeQuestion(
                    id, date, type,
                    bi(en, "જો $m પેનની કિંમત ₹$costM હોય, તો $k પેનની કિંમત કેટલી થશે?", "If $m pens cost ₹$costM, what is the cost of $k pens?"),
                    MathOptionBuilder.fromInts(costK, listOf(costK + unitPrice, costK - unitPrice, costK + 10, unitPrice), rng, suffix = "₹"),
                    bi(en, "1 પેનની કિંમત = ₹$unitPrice, તેથી $k પેન = ₹$unitPrice × $k = ₹$costK.", "Cost of 1 pen = ₹$unitPrice, so $k pens = ₹$unitPrice × $k = ₹$costK.")
                )
            }

            MathQuestionType.AGE_PROBLEM -> {
                val k = rng.nextInt(2, 5)
                val son = rng.nextInt(6, 22)
                val father = k * son
                val yearsLater = rng.nextInt(3, 12)
                val sumLater = (father + yearsLater) + (son + yearsLater)
                makeQuestion(
                    id, date, type,
                    bi(
                        en,
                        "પિતાની હાલની ઉંમર પુત્રની ઉંમર કરતાં $k ગણી છે. બંનેની હાલની ઉંમરનો સરવાળો ${father + son} વર્ષ છે. $yearsLater વર્ષ પછી બંનેની ઉંમરનો સરવાળો કેટલો થશે?",
                        "A father is $k times as old as his son. Their current ages sum to ${father + son} years. What will the sum of their ages be after $yearsLater years?"
                    ),
                    MathOptionBuilder.fromInts(sumLater, listOf(father + son + yearsLater, sumLater + 2, sumLater - 2, father), rng, suffix = bi(en, "વર્ષ", "yrs")),
                    bi(en, "હાલનો સરવાળો ${father + son} + (2 × $yearsLater) = $sumLater વર્ષ.", "Current sum ${father + son} + (2 × $yearsLater) = $sumLater years.")
                )
            }

            MathQuestionType.PERIMETER_RECTANGLE -> {
                val l = rng.nextInt(8, 45)
                val b = rng.nextInt(4, l - 1)
                val p = 2 * (l + b)
                makeQuestion(
                    id, date, type,
                    bi(en, "$l મી. લંબાઈ અને $b મી. પહોળાઈ ધરાવતા લંબચોરસની પરિમિતિ કેટલી થાય?", "What is the perimeter of a rectangle with length $l m and width $b m?"),
                    MathOptionBuilder.fromInts(p, listOf(l + b, l * b, p + 4, p - 4), rng, suffix = bi(en, "મી.", "m")),
                    bi(en, "પરિમિતિ = 2 × (લંબાઈ + પહોળાઈ) = 2 × ($l + $b) = $p મી.", "Perimeter = 2 × (L + W) = 2 × ($l + $b) = $p m.")
                )
            }

            MathQuestionType.AREA_RECTANGLE -> {
                val l = rng.nextInt(8, 35)
                val b = rng.nextInt(4, 25)
                val area = l * b
                makeQuestion(
                    id, date, type,
                    bi(en, "$l સે.મી. લંબાઈ અને $b સે.મી. પહોળાઈ ધરાવતા લંબચોરસનું ક્ષેત્રફળ કેટલું થાય?", "What is the area of a rectangle with length $l cm and width $b cm?"),
                    MathOptionBuilder.fromInts(area, listOf(2 * (l + b), area + l, area - b, area + 10), rng, suffix = bi(en, "ચો.સે.મી.", "cm²")),
                    bi(en, "ક્ષેત્રફળ = લંબાઈ × પહોળાઈ = $l × $b = $area ચો.સે.મી.", "Area = L × W = $l × $b = $area cm².")
                )
            }

            MathQuestionType.AREA_TRIANGLE -> {
                val base = rng.nextInt(4, 20) * 2
                val height = rng.nextInt(5, 30)
                val area = (base * height) / 2
                makeQuestion(
                    id, date, type,
                    bi(en, "પાયો $base સે.મી. અને ઊંચાઈ $height સે.મી. ધરાવતા ત્રિકોણનું ક્ષેત્રફળ કેટલું થાય?", "What is the area of a triangle with base $base cm and height $height cm?"),
                    MathOptionBuilder.fromInts(area, listOf(base * height, area + base, area + 10, area - 5), rng, suffix = bi(en, "ચો.સે.મી.", "cm²")),
                    bi(en, "ક્ષેત્રફળ = ½ × પાયો × ઊંચાઈ = ½ × $base × $height = $area ચો.સે.મી.", "Area = ½ × base × height = ½ × $base × $height = $area cm².")
                )
            }

            MathQuestionType.AREA_SQUARE_FROM_PERIMETER -> {
                val side = rng.nextInt(5, 30)
                val perimeter = side * 4
                val area = side * side
                makeQuestion(
                    id, date, type,
                    bi(en, "એક ચોરસની પરિમિતિ $perimeter સે.મી. છે, તો તેનું ક્ષેત્રફળ કેટલું થાય?", "The perimeter of a square is $perimeter cm. What is its area?"),
                    MathOptionBuilder.fromInts(area, listOf(perimeter, area + side, area - side, side * 2), rng, suffix = bi(en, "ચો.સે.મી.", "cm²")),
                    bi(en, "બાજુ = $perimeter ÷ 4 = $side સે.મી.; ક્ષેત્રફળ = $side × $side = $area ચો.સે.મી.", "Side = $perimeter ÷ 4 = $side cm; Area = $side × $side = $area cm².")
                )
            }

            else -> error("Unsupported commercial math type: $type")
        }
    }
}
