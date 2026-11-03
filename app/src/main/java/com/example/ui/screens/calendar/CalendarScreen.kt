package com.example.ui.screens.calendar

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.FahadRepository
import com.example.domain.model.CalendarEventItem
import com.example.domain.model.EventPriority
import com.example.domain.model.ShiftType
import com.example.domain.util.HijriCalendarHelper
import com.example.ui.components.WhiteFlowingCard
import com.example.ui.theme.*
import java.util.Calendar

/**
 * شاشة التقويم الذكي ونظام الدوام (Smart Dual Hijri/Gregorian Calendar & Dawam)
 */
@Composable
fun CalendarScreen(
    isArabic: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val events by FahadRepository.calendarEvents.collectAsState()
    val dawam by FahadRepository.dawamSchedule.collectAsState()

    var selectedDayOffset by remember { mutableStateOf(0) } // 0 = اليوم، 1 = غداً، إلخ
    var showAddEventDialog by remember { mutableStateOf(false) }

    // حساب التاريخ الهجري لليوم المحدد
    val currentCal = remember(selectedDayOffset) {
        Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, selectedDayOffset) }
    }
    val hijriInfo = remember(selectedDayOffset) {
        HijriCalendarHelper.getHijriDate(currentCal)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 100.dp)
    ) {
        // ═══════════════════════════════════════════════════════
        // محدد الأيام التفاعلي (Dual Hijri / Gregorian Day Picker)
        // ═══════════════════════════════════════════════════════
        item {
            WhiteFlowingCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (isArabic) "${hijriInfo.day} ${hijriInfo.monthNameAr} ${hijriInfo.year} هـ"
                                   else "${hijriInfo.day} ${hijriInfo.monthNameEn} ${hijriInfo.year} AH",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = SaudiGreenPrimary
                        )
                        Text(
                            text = if (isArabic) "تقويم مزدوج هجري / ميلادي متزامن" else "Synchronized Dual Hijri / Gregorian",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }

                    if (hijriInfo.isAyyamBeed) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SaudiGoldLight,
                            border = androidx.compose.foundation.BorderStroke(1.dp, SaudiGold)
                        ) {
                            Text(
                                text = if (isArabic) "أيام البيض ☆" else "Ayyam al-Beed",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = SaudiGold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // شريط الأيام السبعة للتنقل الفوري
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val daysOfWeekAr = listOf("الأحد", "الاثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت")
                    val daysOfWeekEn = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

                    items(7) { offset ->
                        val dayCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, offset) }
                        val dayOfWeekIdx = (dayCal.get(Calendar.DAY_OF_WEEK) - 1) % 7
                        val dayNum = dayCal.get(Calendar.DAY_OF_MONTH)
                        val isSelected = (offset == selectedDayOffset)

                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { selectedDayOffset = offset },
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) SaudiGreenPrimary else FahadSurfaceVariant,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isSelected) SaudiGreenPrimary else FahadBorder
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = if (isArabic) daysOfWeekAr[dayOfWeekIdx] else daysOfWeekEn[dayOfWeekIdx],
                                    fontSize = 11.sp,
                                    color = if (isSelected) FahadWhite.copy(alpha = 0.9f) else TextSecondary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "$dayNum",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) FahadWhite else TextPrimary
                                )
                            }
                        }
                    }
                }
            }
        }

        // ═══════════════════════════════════════════════════════
        // نظام الدوام الذكي (Dawam Work Schedule & Check-in)
        // ═══════════════════════════════════════════════════════
        item {
            WhiteFlowingCard(
                borderColor = SaudiGold.copy(alpha = 0.3f),
                elevation = 2.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(SaudiGoldLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Work,
                                contentDescription = "الدوام",
                                tint = SaudiGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isArabic) "نظام الدوام (Dawam)" else "Dawam Work Schedule",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "${dawam.organizationName} (${dawam.type.titleAr})",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    // حالة الدوام
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (dawam.isCheckedIn) SuccessGreen.copy(alpha = 0.15f) else FahadSurfaceVariant
                    ) {
                        Text(
                            text = if (dawam.isCheckedIn) (if (isArabic) "تم الدخول ✓" else "Active")
                                   else (if (isArabic) "لم يبدأ" else "Pending"),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (dawam.isCheckedIn) SuccessGreen else TextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (isArabic) "ساعات العمل الرسمية" else "Work Hours",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                        Text(
                            text = "${dawam.startTime} - ${dawam.endTime} (أحد - خميس)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }

                    Button(
                        onClick = {
                            if (!dawam.isCheckedIn) {
                                FahadRepository.performDawamCheckIn()
                                Toast.makeText(context, if (isArabic) "تم تسجيل حضورك في الدوام (+5 نقاط)" else "GPS Check-in Confirmed (+5 pts)", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (dawam.isCheckedIn) SuccessGreen else SaudiGreenPrimary
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(
                            imageVector = if (dawam.isCheckedIn) Icons.Default.CheckCircle else Icons.Default.GpsFixed,
                            contentDescription = "تسجيل دخول",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (dawam.isCheckedIn) (if (isArabic) "تم الحضور" else "Checked In")
                                   else (if (isArabic) "تسجيل دخولي" else "GPS Check-In"),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // ═══════════════════════════════════════════════════════
        // قائمة المواعيد والمهام مع كشف التعارض التلقائي
        // ═══════════════════════════════════════════════════════
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isArabic) "مواعيد ومهام اليوم (${events.size})" else "Events & Tasks (${events.size})",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                IconButton(onClick = { showAddEventDialog = true }) {
                    Icon(
                        imageVector = Icons.Default.AddCircle,
                        contentDescription = "إضافة موعد",
                        tint = SaudiGreenPrimary,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }

        items(events) { event ->
            EventCardItem(event = event, isArabic = isArabic)
        }
    }

    // ═══════════════════════════════════════════════════════
    // حوار إضافة موعد أو مهمة جديدة
    // ═══════════════════════════════════════════════════════
    if (showAddEventDialog) {
        var title by remember { mutableStateOf("") }
        var description by remember { mutableStateOf("") }
        var time by remember { mutableStateOf("11:55") }
        var location by remember { mutableStateOf("الرياض") }
        var priority by remember { mutableStateOf(EventPriority.HIGH) }

        AlertDialog(
            onDismissRequest = { showAddEventDialog = false },
            title = {
                Text(
                    text = if (isArabic) "إضافة موعد أو مهمة جديدة" else "New Event / Task",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text(if (isArabic) "عنوان الموعد" else "Title") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = time,
                        onValueChange = { time = it },
                        label = { Text(if (isArabic) "الوقت (HH:mm) مثال: 12:00" else "Time (e.g. 12:00)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = location,
                        onValueChange = { location = it },
                        label = { Text(if (isArabic) "المكان" else "Location") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Text(
                        text = if (isArabic) "الأولوية:" else "Priority:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        EventPriority.values().forEach { p ->
                            FilterChip(
                                selected = (priority == p),
                                onClick = { priority = p },
                                label = { Text(if (isArabic) p.labelAr else p.labelEn) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            FahadRepository.addCalendarEvent(
                                title = title,
                                description = description,
                                timeString = time,
                                dateString = "2026-11-03",
                                location = location,
                                priority = priority
                            )
                            showAddEventDialog = false
                            Toast.makeText(context, if (isArabic) "تمت إضافة الموعد (+2 نقاط)" else "Event added (+2 pts)", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SaudiGreenPrimary)
                ) {
                    Text(if (isArabic) "حفظ الموعد" else "Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddEventDialog = false }) {
                    Text(if (isArabic) "إلغاء" else "Cancel")
                }
            }
        )
    }
}

@Composable
private fun EventCardItem(event: CalendarEventItem, isArabic: Boolean) {
    WhiteFlowingCard(
        borderColor = if (event.isPrayerOverlap) WarningOrange.copy(alpha = 0.5f)
                      else if (event.isDawamOverlap) ConflictRed.copy(alpha = 0.5f)
                      else FahadBorder
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(FahadSurfaceVariant)
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Text(
                    text = event.timeString,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = SaudiGreenPrimary
                )
                Text(
                    text = if (isArabic) "صباحاً" else "AM",
                    fontSize = 9.sp,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = event.title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }

                if (event.description.isNotBlank()) {
                    Text(
                        text = event.description,
                        fontSize = 11.sp,
                        color = TextSecondary,
                        maxLines = 1
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // شارة المكان
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = "مكان",
                            tint = TextMuted,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = event.location,
                            fontSize = 10.sp,
                            color = TextMuted
                        )
                    }

                    // كشف تعارض الصلاة التلقائي
                    if (event.isPrayerOverlap) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = WarningOrange.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = if (isArabic) "تعارض مع الصلاة ⚠️" else "Prayer Conflict",
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = WarningOrange
                            )
                        }
                    }
                }
            }

            // شارة الأولوية
            Surface(
                shape = CircleShape,
                color = when (event.priority) {
                    EventPriority.HIGH -> ConflictRed.copy(alpha = 0.15f)
                    EventPriority.MEDIUM -> AlertYellow.copy(alpha = 0.2f)
                    EventPriority.LOW -> SuccessGreen.copy(alpha = 0.15f)
                }
            ) {
                Box(
                    modifier = Modifier.size(10.dp),
                    contentAlignment = Alignment.Center
                ) {}
            }
        }
    }
}
