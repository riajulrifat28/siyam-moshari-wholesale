package com.siyammoshari.app.domain

import java.util.Calendar
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

object BengaliFormatter {

    private val bengaliDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

    private val bengaliMonths = arrayOf(
        "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
        "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
    )

    fun toBengaliDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(bengaliDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun formatInt(value: Int): String = toBengaliDigits(formatWithSouthAsianGrouping(value.toLong()))

    fun formatTaka(amount: Double): String {
        val negative = amount < 0
        val absVal = abs(amount)
        val rounded = absVal.roundToLong()
        val isWhole = abs(absVal - rounded.toDouble()) < 0.005

        val formatted = if (isWhole) {
            formatWithSouthAsianGrouping(rounded)
        } else {
            val wholePart = absVal.toLong()
            val decimalPart = String.format(Locale.US, "%.2f", absVal).substringAfter('.')
            "${formatWithSouthAsianGrouping(wholePart)}.$decimalPart"
        }

        val prefix = if (negative) "-৳" else "৳"
        return prefix + toBengaliDigits(formatted)
    }

    /**
     * Formats numbers using Bangladeshi/South Asian comma grouping (e.g. 1,25,000).
     */
    private fun formatWithSouthAsianGrouping(number: Long): String {
        val s = abs(number).toString()
        if (s.length <= 3) return s
        val lastThree = s.takeLast(3)
        val remaining = s.dropLast(3)
        val groupedRemaining = remaining.reversed().chunked(2).joinToString(",").reversed()
        return "$groupedRemaining,$lastThree"
    }

    fun formatDateTime(epochMillis: Long): String {
        val cal = Calendar.getInstance().apply { timeInMillis = epochMillis }
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val month = bengaliMonths[cal.get(Calendar.MONTH)]
        val year = cal.get(Calendar.YEAR)
        val hour24 = cal.get(Calendar.HOUR_OF_DAY)
        val minute = cal.get(Calendar.MINUTE)

        val period = when {
            hour24 < 6 -> "ভোর"
            hour24 < 12 -> "সকাল"
            hour24 < 16 -> "দুপুর"
            hour24 < 19 -> "বিকেল"
            else -> "রাত"
        }
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        val minutePadded = minute.toString().padStart(2, '0')
        return toBengaliDigits("$day $month $year, $period $hour12:$minutePadded")
    }
}
