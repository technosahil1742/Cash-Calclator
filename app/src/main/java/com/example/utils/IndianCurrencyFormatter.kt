package com.example.utils

import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object IndianCurrencyFormatter {

    fun formatIndianNumber(num: Double): String {
        if (num.isNaN() || num.isInfinite()) return "0"
        val isNegative = num < 0
        val absNum = Math.abs(num)

        val integerPart = absNum.toLong()
        val decimalPart = ((absNum - integerPart) * 100).toLong()

        val intStr = integerPart.toString()
        val formattedInt = if (intStr.length <= 3) {
            intStr
        } else {
            val lastThree = intStr.substring(intStr.length - 3)
            val rest = intStr.substring(0, intStr.length - 3)
            val regex = "(\\d+?)(?=(\\d{2})+$)".toRegex()
            val groupedRest = rest.replace(regex, "$1,")
            "$groupedRest,$lastThree"
        }

        val result = if (decimalPart > 0) {
            String.format(Locale.ENGLISH, "%s.%02d", formattedInt, decimalPart)
        } else {
            formattedInt
        }

        return if (isNegative) "-$result" else result
    }

    fun formatIndianCurrency(amount: Double, symbol: String = "₹"): String {
        return "$symbol ${formatIndianNumber(amount)}"
    }

    fun formatDateTime(timestamp: Long): String {
        val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ENGLISH)
        return sdf.format(Date(timestamp))
    }

    fun formatDateOnly(timestamp: Long): String {
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)
        return sdf.format(Date(timestamp))
    }
}
