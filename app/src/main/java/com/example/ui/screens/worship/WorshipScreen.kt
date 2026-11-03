package com.example.ui.screens.worship

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.widget.Toast
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.FahadRepository
import com.example.domain.model.PrayerAttendance
import com.example.domain.model.PrayerType
import com.example.domain.util.HijriCalendarHelper
import com.example.domain.util.QiblaCalculator
import com.example.ui.components.AchievementProgressRing
import com.example.ui.components.WhiteFlowingCard
import com.example.ui.theme.*

enum class WorshipSubTab(val titleAr: String, val titleEn: String) {
    PRAYERS("صلاتي", "Prayers"),
    QIBLA("القبلة", "Qibla"),
    FASTING("الصيام", "Fasting"),
    QURAN("القرآن", "Quran"),
    ADHKAR("الأذكار والتسبيح", "Adhkar & Tasbeeh")
}

/**
 * شاشة قسم العبادات الإسلامية المتكامل (Comprehensive Islamic Worship System)
 */
@Composable
fun WorshipScreen(
    isArabic: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val worshipState by FahadRepository.worshipState.collectAsState()
    val hijriInfo = remember { HijriCalendarHelper.getHijriDate() }

    var selectedSubTab by remember { mutableStateOf(WorshipSubTab.PRAYERS) }
    var tasbeehCount by remember { mutableStateOf(0) }
    var currentTasbeehDhikrIndex by remember { mutableStateOf(0) }

    val tasbeehPhrases = listOf(
        "سُبْحَانَ اللَّهِ",
        "الْحَمْدُ لِلَّهِ",
        "لَا إِلَهَ إِلَّا اللَّهُ",
        "اللَّهُ أَكْبَرُ",
        "أَسْتَغْفِرُ اللَّهَ وَأَتُوبُ إِلَيْهِ",
        "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 100.dp)
    ) {
        // شريط التبويبات الفرعية للعبادات
        item {
            WhiteFlowingCard(
                contentPadding = 8.dp,
                elevation = 2.dp
            ) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(WorshipSubTab.values()) { tab ->
                        val isSelected = (tab == selectedSubTab)
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { selectedSubTab = tab },
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) SaudiGreenPrimary else Color.Transparent,
                            border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, FahadBorder)
                        ) {
                            Text(
                                text = if (isArabic) tab.titleAr else tab.titleEn,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) FahadWhite else TextPrimary
                            )
                        }
                    }
                }
            }
        }

        // محتوى التبويب المختار
        when (selectedSubTab) {
            WorshipSubTab.PRAYERS -> {
                // ═══════════════════════════════════════════════════════
                // تتبع الصلوات الخمس والسنن الرواتب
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
                                    text = if (isArabic) "صلوات اليوم المفروضة والسنن" else "Daily Prayers & Sunnah",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SaudiGreenPrimary
                                )
                                Text(
                                    text = if (isArabic) "صلوات المسجد تمنحك +5 نقاط، والمنفرد +2 نقاط" else "Mosque prayer gives +5 pts, Solo +2 pts",
                                    fontSize = 11.sp,
                                    color = TextSecondary
                                )
                            }

                            // زر مشاركة الإنجاز
                            IconButton(onClick = {
                                val shareText = "إنجازي اليوم في منصة فهد الذكية: الصلوات مكتملة، وقراءة 14 صفحة من القرآن الكريم. الالتزام اليومي 7 أيام متتالية! #Fahad_Ai #السعودية"
                                val sendIntent = Intent().apply {
                                    action = Intent.ACTION_SEND
                                    putExtra(Intent.EXTRA_TEXT, shareText)
                                    type = "text/plain"
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "مشاركة الإنجاز"))
                            }) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "مشاركة",
                                    tint = SaudiGreenPrimary
                                )
                            }
                        }
                    }
                }

                items(PrayerType.values()) { prayerType ->
                    val prayerState = worshipState.prayers[prayerType]
                        ?: com.example.domain.model.SinglePrayerState(prayerType, prayerType.defaultTime)

                    PrayerTrackingCard(
                        prayerState = prayerState,
                        isArabic = isArabic,
                        onAttendanceChanged = { att ->
                            FahadRepository.updatePrayerAttendance(prayerType, att)
                        },
                        onToggleSunnahBefore = {
                            FahadRepository.toggleSunnah(prayerType, isBefore = true)
                        },
                        onToggleSunnahAfter = {
                            FahadRepository.toggleSunnah(prayerType, isBefore = false)
                        }
                    )
                }

                // بطاقة السنن الإضافية: الضحى وقيام الليل
                item {
                    WhiteFlowingCard {
                        Text(
                            text = if (isArabic) "النوافل وقيام الليل" else "Voluntary Prayers & Qiyam",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = if (isArabic) "صلاة الضحى (ركعتان فأكثر)" else "Duha Prayer",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isArabic) "وقتها من شروق الشمس حتى قبل الظهر" else "From sunrise until Dhuhr",
                                    fontSize = 11.sp,
                                    color = TextSecondary
                                )
                            }
                            Switch(
                                checked = worshipState.duhaDone,
                                onCheckedChange = { FahadRepository.toggleDuha() },
                                colors = SwitchDefaults.colors(checkedThumbColor = SaudiGreenPrimary)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = FahadBorder, thickness = 0.6.dp)
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = if (isArabic) "قيام الليل والوتر" else "Qiyam al-Layl & Witr",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isArabic) "شرف المؤمن قيام الليل" else "Night prayer",
                                    fontSize = 11.sp,
                                    color = TextSecondary
                                )
                            }
                            Switch(
                                checked = worshipState.qiyamDone,
                                onCheckedChange = { FahadRepository.toggleQiyam() },
                                colors = SwitchDefaults.colors(checkedThumbColor = SaudiGreenPrimary)
                            )
                        }
                    }
                }
            }

            WorshipSubTab.QIBLA -> {
                // ═══════════════════════════════════════════════════════
                // بوصلة القبلة الدقيقة نحو الكعبة المشرفة
                // ═══════════════════════════════════════════════════════
                item {
                    val qiblaAngle = remember { QiblaCalculator.calculateQiblaAngle() }

                    WhiteFlowingCard(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (isArabic) "اتجاه القبلة الشريفة (مكة المكرمة)" else "Qibla Direction (Holy Kaaba)",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = SaudiGreenPrimary
                            )
                            Text(
                                text = if (isArabic) "زاوية القبلة: ${qiblaAngle.toInt()}° بالنسبة للشمال الجغرافي (الرياض)"
                                       else "Qibla Angle: ${qiblaAngle.toInt()}° from North (Riyadh)",
                                fontSize = 12.sp,
                                color = TextSecondary
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            // رسم بوصلة القبلة المتحركة
                            Box(
                                modifier = Modifier
                                    .size(220.dp)
                                    .clip(CircleShape)
                                    .background(SaudiGreenLight)
                                    .border(2.dp, SaudiGreenPrimary.copy(alpha = 0.3f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                // مؤشر الكعبة والزاوية
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.rotate(qiblaAngle)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Navigation,
                                        contentDescription = "مؤشر الكعبة",
                                        tint = SaudiGreenPrimary,
                                        modifier = Modifier.size(44.dp)
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color.Black),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "🕋",
                                            fontSize = 20.sp
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = SaudiGoldLight,
                                border = androidx.compose.foundation.BorderStroke(1.dp, SaudiGold)
                            ) {
                                Text(
                                    text = if (isArabic) "المسافة التقريبية إلى الحرم المكي: 870 كم" else "Approximate distance to Makkah: 870 km",
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                }
            }

            WorshipSubTab.FASTING -> {
                // ═══════════════════════════════════════════════════════
                // تتبع الصيام والمناسبات الدورية
                // ═══════════════════════════════════════════════════════
                item {
                    val daysToRamadan = remember { HijriCalendarHelper.getDaysUntilNextRamadan() }

                    WhiteFlowingCard {
                        Text(
                            text = if (isArabic) "الصيام والمناسبات المباركة" else "Fasting & Islamic Occasions",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = SaudiGreenPrimary
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // بطاقة العد التنازلي لرمضان
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = SaudiGreenLight,
                            border = androidx.compose.foundation.BorderStroke(1.dp, SaudiGreenPrimary.copy(alpha = 0.3f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = "🌙", fontSize = 28.sp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = if (isArabic) "شهر رمضان المبارك" else "Holy Ramadan",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SaudiGreenDark
                                    )
                                    Text(
                                        text = if (isArabic) "متبقي حوالي $daysToRamadan يوماً بحول الله"
                                               else "$daysToRamadan days remaining",
                                        fontSize = 12.sp,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // أزرار تتبع صيام اليوم
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = if (isArabic) "هل أنت صائم اليوم؟" else "Fasting Today?",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (hijriInfo.isAyyamBeed) (if (isArabic) "اليوم من أيام البيض المباركة" else "Today is Ayyam al-Beed")
                                           else if (hijriInfo.isMonOrThu) (if (isArabic) "سنة صيام الاثنين والخميس" else "Sunnah Mon/Thu Fasting")
                                           else (if (isArabic) "صيام تطوع / قضاء" else "Voluntary fasting"),
                                    fontSize = 11.sp,
                                    color = SaudiGold
                                )
                            }
                            Switch(
                                checked = worshipState.fastingToday,
                                onCheckedChange = { FahadRepository.toggleFasting() },
                                colors = SwitchDefaults.colors(checkedThumbColor = SaudiGreenPrimary)
                            )
                        }
                    }
                }
            }

            WorshipSubTab.QURAN -> {
                // ═══════════════════════════════════════════════════════
                // ختم القرآن الكريم مع قراءة السور بالرسم العثماني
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
                                    text = if (isArabic) "ختمة القرآن الكريم" else "Holy Quran Progress",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SaudiGreenPrimary
                                )
                                Text(
                                    text = if (isArabic) "الجزء ${worshipState.currentJuz} من 30 جزء (604 صفحات)"
                                           else "Juz ${worshipState.currentJuz} of 30 (604 pages)",
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )
                            }

                            AchievementProgressRing(
                                progress = worshipState.quranPagesRead.toFloat() / 20f,
                                size = 50.dp
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // زر تسجيل قراءة صفحة جديدة
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isArabic) "المقروء اليوم: ${worshipState.quranPagesRead} صفحات" else "Pages read today: ${worshipState.quranPagesRead}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Button(
                                onClick = { FahadRepository.incrementQuranPage() },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SaudiGreenPrimary)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "زيادة صفحة", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isArabic) "تسجيل صفحة (+1 ن)" else "+1 Page")
                            }
                        }
                    }
                }

                // عرض نموذج مصحف Uthmani لسورة الفاتحة المباركة
                item {
                    WhiteFlowingCard(
                        borderColor = SaudiGold.copy(alpha = 0.4f)
                    ) {
                        Text(
                            text = "سُورَةُ الفَاتِحَةِ (مَكِّيَّةٌ)",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = SaudiGreenPrimary,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ (1) الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ (2) الرَّحْمَٰنِ الرَّحِيمِ (3) مَالِكِ يَوْمِ الدِّينِ (4) إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ (5) اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ (6) صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ (7)",
                            fontSize = 17.sp,
                            lineHeight = 28.sp,
                            color = TextPrimary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            WorshipSubTab.ADHKAR -> {
                // ═══════════════════════════════════════════════════════
                // الأذكار والتسبيح الرقمي مع الاهتزاز
                // ═══════════════════════════════════════════════════════
                item {
                    WhiteFlowingCard {
                        Text(
                            text = if (isArabic) "التسبيح الرقمي الذكي" else "Smart Digital Tasbeeh",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = SaudiGreenPrimary
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        // اختيار الذكر الحالي
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SaudiGreenLight,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = tasbeehPhrases[currentTasbeehDhikrIndex],
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SaudiGreenDark
                                )

                                IconButton(onClick = {
                                    currentTasbeehDhikrIndex = (currentTasbeehDhikrIndex + 1) % tasbeehPhrases.size
                                    tasbeehCount = 0
                                }) {
                                    Icon(
                                        imageVector = Icons.Default.Cached,
                                        contentDescription = "تبديل الذكر",
                                        tint = SaudiGreenPrimary
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // زر العداد الكبير مع الاهتزاز اللمسي (Haptic Feedback)
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                modifier = Modifier
                                    .size(130.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        tasbeehCount++
                                        val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                            vibrator?.vibrate(VibrationEffect.createOneShot(35, VibrationEffect.DEFAULT_AMPLITUDE))
                                        } else {
                                            @Suppress("DEPRECATION")
                                            vibrator?.vibrate(35)
                                        }
                                    },
                                shape = CircleShape,
                                color = SaudiGreenPrimary,
                                shadowElevation = 6.dp
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = "$tasbeehCount",
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = FahadWhite
                                    )
                                    Text(
                                        text = if (isArabic) "تسبيحة" else "Count",
                                        fontSize = 11.sp,
                                        color = FahadWhite.copy(alpha = 0.8f)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            TextButton(onClick = { tasbeehCount = 0 }) {
                                Icon(Icons.Default.Refresh, contentDescription = "تصفير", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isArabic) "تصفير العداد" else "Reset")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PrayerTrackingCard(
    prayerState: com.example.domain.model.SinglePrayerState,
    isArabic: Boolean,
    onAttendanceChanged: (PrayerAttendance) -> Unit,
    onToggleSunnahBefore: () -> Unit,
    onToggleSunnahAfter: () -> Unit
) {
    WhiteFlowingCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = if (isArabic) prayerState.type.arName else prayerState.type.enName,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = prayerState.time,
                    fontSize = 12.sp,
                    color = SaudiGreenPrimary,
                    fontWeight = FontWeight.Medium
                )
            }

            // حالات الحضور: مسجد (+5) / منفرد (+2) / متأخر (+1)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                PrayerAttendance.values().forEach { att ->
                    if (att != PrayerAttendance.NONE) {
                        val isSelected = (prayerState.attendance == att)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) SaudiGreenPrimary else FahadSurfaceVariant,
                            border = androidx.compose.foundation.BorderStroke(
                                0.8.dp,
                                if (isSelected) SaudiGreenPrimary else FahadBorder
                            ),
                            modifier = Modifier.clickable { onAttendanceChanged(att) }
                        ) {
                            Text(
                                text = att.arTitle,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) FahadWhite else TextSecondary
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // سنن الرواتب القبلية والبعدية
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FilterChip(
                selected = prayerState.hasSunnahBefore,
                onClick = onToggleSunnahBefore,
                label = { Text(if (isArabic) "سنة قبلية" else "Sunnah Before", fontSize = 10.sp) }
            )
            FilterChip(
                selected = prayerState.hasSunnahAfter,
                onClick = onToggleSunnahAfter,
                label = { Text(if (isArabic) "سنة بعدية" else "Sunnah After", fontSize = 10.sp) }
            )
        }
    }
}
