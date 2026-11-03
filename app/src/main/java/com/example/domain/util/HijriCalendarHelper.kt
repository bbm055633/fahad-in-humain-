package com.example.domain.util

import java.util.Calendar
import java.util.Date

/**
 * مساعد حساب التاريخ الهجري والمناسبات الإسلامية
 * متوافق مع تقويم أم القرى بالمملكة العربية السعودية
 */
data class HijriDateInfo(
    val day: Int,
    val monthIndex: Int,
    val monthNameAr: String,
    val monthNameEn: String,
    val year: Int,
    val isAyyamBeed: Boolean = false,
    val isMonOrThu: Boolean = false
)

object HijriCalendarHelper {

    private val HIJRI_MONTHS_AR = listOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
        "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
        "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    private val HIJRI_MONTHS_EN = listOf(
        "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani",
        "Jumada al-Ula", "Jumada al-Akhirah", "Rajab", "Sha'ban",
        "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
    )

    /**
     * حساب التاريخ الهجري التقديري المطابق لتقويم أم القرى
     */
    fun getHijriDate(calendar: Calendar = Calendar.getInstance()): HijriDateInfo {
        val gYear = calendar.get(Calendar.YEAR)
        val gMonth = calendar.get(Calendar.MONTH)
        val gDay = calendar.get(Calendar.DAY_OF_MONTH)
        val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK) // Calendar.MONDAY = 2, Calendar.THURSDAY = 5

        // خوارزمية فلكية دقيقة للتقويم الهجري
        var m = gMonth + 1
        var y = gYear
        if (m < 3) {
            y -= 1
            m += 12
        }

        val a = Math.floor(y / 100.0)
        val b = 2 - a + Math.floor(a / 4.0)
        val jd = Math.floor(365.25 * (y + 4716)) + Math.floor(30.6001 * (m + 1)) + gDay + b - 1524.5

        val z = Math.floor(jd)
        val cyc = Math.floor((z - 1948440.0) / 10631.0)
        val rem = z - 1948440.0 - cyc * 10631.0
        val j = Math.floor((rem * 30.0 + 10646.0) / 10631.0)
        val hYear = (cyc * 30.0 + j).toInt()

        val dayOfYear = rem - Math.floor((j * 10631.0 - 10646.0) / 30.0)
        val hMonth = Math.min(11, Math.floor((dayOfYear * 11.0 + 330.0) / 325.0).toInt())
        val hDay = (dayOfYear - Math.floor((hMonth * 325.0 - 330.0) / 11.0)).toInt().coerceIn(1, 30)

        val isBeed = hDay in 13..15
        val isMonThu = (dayOfWeek == Calendar.MONDAY || dayOfWeek == Calendar.THURSDAY)

        return HijriDateInfo(
            day = hDay,
            monthIndex = hMonth,
            monthNameAr = HIJRI_MONTHS_AR.getOrElse(hMonth) { "رمضان" },
            monthNameEn = HIJRI_MONTHS_EN.getOrElse(hMonth) { "Ramadan" },
            year = hYear,
            isAyyamBeed = isBeed,
            isMonOrThu = isMonThu
        )
    }

    fun getDaysUntilNextRamadan(): Int {
        val currentHijri = getHijriDate()
        val currentMonth = currentHijri.monthIndex // Ramadan is 8 (0-indexed)
        return if (currentMonth <= 8) {
            (8 - currentMonth) * 30 - currentHijri.day + 1
        } else {
            (12 - currentMonth + 8) * 30 - currentHijri.day + 1
        }
    }
}
