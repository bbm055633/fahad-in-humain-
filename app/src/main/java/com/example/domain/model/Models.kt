package com.example.domain.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ═══════════════════════════════════════════════════════
// نماذج العبادات والصلاة (Islamic Worship Models)
// ═══════════════════════════════════════════════════════

enum class PrayerType(val arName: String, val enName: String, val defaultTime: String) {
    FAJR("الفجر", "Fajr", "05:04"),
    DHUHR("الظهر", "Dhuhr", "11:58"),
    ASR("العصر", "Asr", "15:15"),
    MAGHRIB("المغرب", "Maghrib", "17:35"),
    ISHA("العشاء", "Isha", "19:05")
}

enum class PrayerAttendance(val arTitle: String, val points: Int) {
    MOSQUE("في المسجد", 5),
    SOLO("منفرد", 2),
    LATE("قضاء / متأخر", 1),
    NONE("لم يصلِّ بعد", 0)
}

data class SinglePrayerState(
    val type: PrayerType,
    val time: String,
    val attendance: PrayerAttendance = PrayerAttendance.NONE,
    val hasSunnahBefore: Boolean = false,
    val hasSunnahAfter: Boolean = false
)

data class DailyWorshipState(
    val dateKey: String = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
    val prayers: Map<PrayerType, SinglePrayerState> = PrayerType.values().associateWith {
        SinglePrayerState(it, it.defaultTime)
    },
    val duhaDone: Boolean = false,
    val qiyamDone: Boolean = false,
    val fastingToday: Boolean = false,
    val morningAdhkarDone: Boolean = false,
    val eveningAdhkarDone: Boolean = false,
    val quranPagesRead: Int = 12,
    val totalQuranPagesGoal: Int = 20,
    val currentJuz: Int = 14
)

// ═══════════════════════════════════════════════════════
// نماذج التقويم والدوام (Calendar & Dawam Models)
// ═══════════════════════════════════════════════════════

enum class EventPriority(val labelAr: String, val labelEn: String) {
    HIGH("أولوية قصوى", "High"),
    MEDIUM("متوسطة", "Medium"),
    LOW("عادية", "Low")
}

enum class RecurrenceType(val labelAr: String) {
    ONCE("مرة واحدة"),
    DAILY("يومياً"),
    WEEKLY("أسبوعياً"),
    MONTHLY("شهرياً")
}

data class CalendarEventItem(
    val id: String,
    val title: String,
    val description: String = "",
    val timeString: String,
    val dateString: String,
    val location: String = "الرياض",
    val priority: EventPriority = EventPriority.MEDIUM,
    val recurrence: RecurrenceType = RecurrenceType.ONCE,
    val isCompleted: Boolean = false,
    val isPrayerOverlap: Boolean = false,
    val isDawamOverlap: Boolean = false
)

enum class ShiftType(val titleAr: String, val defaultStart: String, val defaultEnd: String) {
    GOVERNMENT("دوام حكومي", "08:00", "14:00"),
    PRIVATE("دوام قطاع خاص", "08:00", "16:00"),
    SHIFTS("مناوبات متغيرة", "16:00", "00:00"),
    MILITARY("دوام عسكري", "07:00", "15:00"),
    UNIVERSITY("جدول محاضرات جامعية", "08:00", "15:00"),
    TEACHER("جدول الحصص المدرسية", "07:15", "13:45")
}

data class DawamSchedule(
    val id: String = "current_dawam",
    val type: ShiftType = ShiftType.GOVERNMENT,
    val organizationName: String = "وزارة الموارد البشرية - الرياض",
    val startTime: String = "08:00",
    val endTime: String = "14:00",
    val workDays: List<Int> = listOf(1, 2, 3, 4, 5), // الأحد إلى الخميس
    val isCheckedIn: Boolean = false,
    val checkInTimestamp: String? = null,
    val alertMinutesBefore: Int = 30
)

// ═══════════════════════════════════════════════════════
// نماذج وكلاء الذكاء الاصطناعي (AI Agents Models)
// ═══════════════════════════════════════════════════════

data class AiAgent(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val roleAr: String,
    val roleEn: String,
    val category: String,
    val descriptionAr: String,
    val descriptionEn: String,
    val priceSar: Double = 0.0,
    val isPurchased: Boolean = true,
    val rating: Float = 4.9f,
    val reviewsCount: Int = 120,
    val welcomeMessageAr: String,
    val samplePrompts: List<String>
)

data class ChatMessage(
    val id: String = System.currentTimeMillis().toString(),
    val agentId: String,
    val isUser: Boolean,
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)

// ═══════════════════════════════════════════════════════
// نماذج المتجر والخدمات (Store & Services Models)
// ═══════════════════════════════════════════════════════

enum class ProductType { ELECTRONIC, PHYSICAL }

data class StoreProduct(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val categoryAr: String,
    val descriptionAr: String,
    val priceSar: Double,
    val type: ProductType = ProductType.ELECTRONIC,
    val rating: Float = 4.8f,
    val features: List<String> = emptyList(),
    val isAvailableNow: Boolean = true
)

// ═══════════════════════════════════════════════════════
// نماذج المستخدم والنقاط (User & Points)
// ═══════════════════════════════════════════════════════

data class UserProfile(
    val fullName: String = "فهد بن عبد العزيز",
    val username: String = "fahad_demo",
    val email: String = "demo@fahad-ai.example",
    val phone: String = "+966 50 000 0000",
    val pointsBalance: Int = 100, // 1 pt = 1 SAR
    val streakDays: Int = 7,
    val isDevModeActive: Boolean = false,
    val dailyProgressPercentage: Float = 0.85f
)
