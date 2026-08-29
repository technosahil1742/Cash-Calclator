package com.example.utils

object NumberToWords {

    private val units = arrayOf(
        "", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine",
        "Ten", "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen",
        "Seventeen", "Eighteen", "Nineteen"
    )

    private val tens = arrayOf(
        "", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety"
    )

    private val hindiNumbers = mapOf(
        0 to "शून्य", 1 to "एक", 2 to "दो", 3 to "तीन", 4 to "चार", 5 to "पाँच",
        6 to "छह", 7 to "सात", 8 to "आठ", 9 to "नौ", 10 to "दस",
        11 to "ग्यारह", 12 to "बारह", 13 to "तेरह", 14 to "चौदह", 15 to "पंद्रह",
        16 to "सोलह", 17 to "सत्रह", 18 to "अठारह", 19 to "उन्नीस", 20 to "बीस",
        21 to "इक्कीस", 22 to "बाईस", 23 to "तेईस", 24 to "चौबीस", 25 to "पच्चीस",
        26 to "छब्बीस", 27 to "सत्ताईस", 28 to "अट्ठाईस", 29 to "उनतीस", 30 to "तीस",
        31 to "इकतीस", 32 to "बत्तीस", 33 to "तैंतीस", 34 to "चौंतीस", 35 to "पैंतीस",
        36 to "छत्तीस", 37 to "सैंतीस", 38 to "अड़तीस", 39 to "उनतालीस", 40 to "चालीस",
        41 to "इकतालीस", 42 to "बयालीस", 43 to "तैंतालीस", 44 to "चवालीस", 45 to "पैंतालीस",
        46 to "छियालीस", 47 to "सैंतालीस", 48 to "अड़तालीस", 49 to "उनचास", 50 to "पचास",
        51 to "इक्यावन", 52 to "बावन", 53 to "तिरेपन", 54 to "चौवन", 55 to "पचपन",
        56 to "छप्पन", 57 to "सत्तावन", 58 to "अट्ठावन", 59 to "उनसठ", 60 to "साठ",
        61 to "इकसठ", 62 to "बासठ", 63 to "तिरेसठ", 64 to "चौंसठ", 65 to "पैंसठ",
        66 to "छियासठ", 67 to "सरसठ", 68 to "अड़सठ", 69 to "उनहत्तर", 70 to "सत्तर",
        71 to "इकहत्तर", 72 to "बहत्तर", 73 to "तिहत्तर", 74 to "चौहत्तर", 75 to "पचहत्तर",
        76 to "छिहत्तर", 77 to "सतहत्तर", 78 to "अठहत्तर", 79 to "उन्नासी", 80 to "अस्सी",
        81 to "इक्यासी", 82 to "बयासी", 83 to "तिरासी", 84 to "चौरासी", 85 to "पचासी",
        86 to "छियासी", 87 to "सत्तासी", 88 to "अठासी", 89 to "नवासी", 90 to "नब्बे",
        91 to "इक्यानवे", 92 to "बानवे", 93 to "तिरानवे", 94 to "चौरानवे", 95 to "पंचानवे",
        96 to "छियानवे", 97 to "सत्तानवे", 98 to "अट्ठानवे", 99 to "निन्यानवे"
    )

    private fun convertTwoDigits(n: Int): String {
        return if (n < 20) {
            units[n]
        } else {
            val t = tens[n / 10]
            val u = units[n % 10]
            if (u.isNotEmpty()) "$t $u" else t
        }
    }

    private fun convertThreeDigits(n: Int): String {
        val hundred = n / 100
        val rem = n % 100
        var str = ""
        if (hundred > 0) {
            str += "${units[hundred]} Hundred"
        }
        if (rem > 0) {
            val two = convertTwoDigits(rem)
            str += if (str.isNotEmpty()) " and $two" else two
        }
        return str
    }

    fun toWordsEnglish(amount: Double): String {
        val num = Math.round(amount)
        if (num == 0L) return "Zero Rupees Only"

        var remaining = num
        var words = ""

        val crore = remaining / 10000000L
        remaining %= 10000000L

        val lakh = remaining / 100000L
        remaining %= 100000L

        val thousand = remaining / 1000L
        remaining %= 1000L

        val hundredAndRest = remaining.toInt()

        if (crore > 0) {
            words += "${convertTwoDigits(crore.toInt())} Crore "
        }
        if (lakh > 0) {
            words += "${convertTwoDigits(lakh.toInt())} Lakh "
        }
        if (thousand > 0) {
            words += "${convertTwoDigits(thousand.toInt())} Thousand "
        }
        if (hundredAndRest > 0) {
            words += "${convertThreeDigits(hundredAndRest)} "
        }

        return words.trim() + " Rupees Only"
    }

    fun toWordsHindi(amount: Double): String {
        val num = Math.round(amount)
        if (num == 0L) return "शून्य रुपये मात्र"

        var remaining = num
        var words = ""

        val crore = remaining / 10000000L
        remaining %= 10000000L

        val lakh = remaining / 100000L
        remaining %= 100000L

        val thousand = remaining / 1000L
        remaining %= 1000L

        val hundred = (remaining / 100L).toInt()
        val rest = (remaining % 100L).toInt()

        if (crore > 0) {
            val w = hindiNumbers[crore.toInt()] ?: crore.toString()
            words += "$w करोड़ "
        }
        if (lakh > 0) {
            val w = hindiNumbers[lakh.toInt()] ?: lakh.toString()
            words += "$w लाख "
        }
        if (thousand > 0) {
            val w = hindiNumbers[thousand.toInt()] ?: thousand.toString()
            words += "$w हजार "
        }
        if (hundred > 0) {
            val w = hindiNumbers[hundred] ?: hundred.toString()
            words += "$w सौ "
        }
        if (rest > 0) {
            val w = hindiNumbers[rest] ?: rest.toString()
            words += "$w "
        }

        return words.trim() + " रुपये मात्र"
    }
}
