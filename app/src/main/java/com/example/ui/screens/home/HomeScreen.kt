package com.example.ui.screens.home

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.FahadRepository
import com.example.domain.model.PrayerAttendance
import com.example.domain.model.PrayerType
import com.example.domain.util.SaudiCalculators
import com.example.ui.components.AchievementProgressRing
import com.example.ui.components.FahadTab
import com.example.ui.components.WhiteFlowingCard
import com.example.ui.theme.*

/**
 * شاشة القسم الرئيسي (Home Hub Screen)
 * تجمع ملخص اليوم، الذكاء السلوكي، الإشعارات الذكية، والوصول السريع
 */
@Composable
fun HomeScreen(
    isArabic: Boolean,
    onNavigateTab: (FahadTab) -> Unit,
    onOpenAgentChat: (String) -> Unit,
    onOpenRecharge: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val userProfile by FahadRepository.userProfile.collectAsState()
    val worshipState by FahadRepository.worshipState.collectAsState()
    val dawamSchedule by FahadRepository.dawamSchedule.collectAsState()
    val calendarEvents by FahadRepository.calendarEvents.collectAsState()

    var showZakatDialog by remember { mutableStateOf(false) }
    var showVatDialog by remember { mutableStateOf(false) }
    var quickTasbeehCount by remember { mutableStateOf(33) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 100.dp)
    ) {
        // ═══════════════════════════════════════════════════════
        // بطاقة ملخص اليوم المركزية (Today's Summary Card)
        // ═══════════════════════════════════════════════════════
        item {
            WhiteFlowingCard(
                borderColor = SaudiGreenPrimary.copy(alpha = 0.25f),
                elevation = 3.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (isArabic) "ملخص اليوم الشامل" else "Today's Brief",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = SaudiGreenPrimary
                        )
                        Text(
                            text = if (isArabic) "مرحباً يا ${userProfile.fullName}" else "Welcome, ${userProfile.fullName}",
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                    }

                    // حلقة الإنجاز اليومية
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AchievementProgressRing(
                            progress = userProfile.dailyProgressPercentage,
                            size = 52.dp,
                            strokeWidth = 4.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "${userProfile.streakDays} ${if (isArabic) "أيام التزام" else "Days Streak"}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = SaudiGold
                            )
                            Text(
                                text = "${userProfile.pointsBalance} ${if (isArabic) "ر.س نقاط" else "SAR Points"}",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = FahadBorder, thickness = 0.8.dp)
                Spacer(modifier = Modifier.height(14.dp))

                // شبكة مؤشرات اليوم: الصلاة القادمة + الدوام + المواعيد + المهام
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // كبسولة الصلاة القادمة
                    SummaryMiniBadge(
                        icon = Icons.Default.Mosque,
                        title = if (isArabic) "صلاة العصر" else "Next: Asr",
                        subtitle = "15:15 (مسجد)",
                        badgeColor = SaudiGreenLight,
                        iconTint = SaudiGreenPrimary,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateTab(FahadTab.WORSHIP) }
                    )

                    // كبسولة الدوام
                    SummaryMiniBadge(
                        icon = Icons.Default.Work,
                        title = if (isArabic) "حالة الدوام" else "Work Shift",
                        subtitle = if (dawamSchedule.isCheckedIn) (if (isArabic) "تم الدخول ✓" else "Checked In")
                                   else (if (isArabic) "تسجيل دخولي" else "Check-in"),
                        badgeColor = if (dawamSchedule.isCheckedIn) SuccessGreen.copy(alpha = 0.15f) else SaudiGoldLight,
                        iconTint = if (dawamSchedule.isCheckedIn) SuccessGreen else SaudiGold,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            if (!dawamSchedule.isCheckedIn) {
                                FahadRepository.performDawamCheckIn()
                                Toast.makeText(context, if (isArabic) "تم تسجيل حضورك بنجاح (+5 نقاط)" else "Check-in successful (+5 pts)", Toast.LENGTH_SHORT).show()
                            }
                        }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // الموعد القادم مع فحص التعارض
                val conflictEvent = calendarEvents.firstOrNull { it.isPrayerOverlap }
                if (conflictEvent != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(WarningOrange.copy(alpha = 0.12f))
                            .border(1.dp, WarningOrange.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.WarningAmber,
                            contentDescription = "تعارض",
                            tint = WarningOrange,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isArabic) "تنبيه تعارض موعد مع الصلاة" else "Prayer Overlap Alert",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = WarningOrange
                            )
                            Text(
                                text = "${conflictEvent.title} (${conflictEvent.timeString}) " +
                                        if (isArabic) "يتعارض مع صلاة الظهر" else "overlaps with Dhuhr prayer",
                                fontSize = 11.sp,
                                color = TextPrimary
                            )
                        }
                        TextButton(
                            onClick = { onNavigateTab(FahadTab.CALENDAR) }
                        ) {
                            Text(
                                text = if (isArabic) "تعديل" else "Adjust",
                                fontSize = 11.sp,
                                color = WarningOrange,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // ═══════════════════════════════════════════════════════
        // ذكاء فهم سلوك المستخدم (Smart Behavioral Suggestions)
        // ═══════════════════════════════════════════════════════
        item {
            WhiteFlowingCard(
                borderColor = SaudiGold.copy(alpha = 0.35f),
                elevation = 2.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(SaudiGoldLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "اقتراح ذكي",
                            tint = SaudiGold,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (isArabic) "اقتراح فهد الذكي لسلوكك اليوم" else "Fahad AI Smart Insight",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = if (isArabic)
                        "«لاحظت أنك أتممت صلاة الفجر والظهر بالمسجد، ما شاء الله! باقي لك صفحتان لإتمام قراءة الجزء الخامس عشر، هل ترغب بفتح المصحف الآن؟»"
                    else
                        "«Great consistency! Fajr & Dhuhr recorded in Mosque. You only have 2 pages left to complete Juz 15. Open Quran reader now?»",
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilledTonalButton(
                        onClick = { onNavigateTab(FahadTab.WORSHIP) },
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = SaudiGreenPrimary,
                            contentColor = FahadWhite
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = if (isArabic) "فتح القرآن والعبادات" else "Open Quran & Worship",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // ═══════════════════════════════════════════════════════
        // أدوات الوصول السريع (Quick Utility Capsules)
        // ═══════════════════════════════════════════════════════
        item {
            Text(
                text = if (isArabic) "أدوات وحاسبات سعودية فورية" else "Instant Saudi Tools & Calculators",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickToolCard(
                    title = if (isArabic) "حاسبة الزكاة" else "Zakat Calc",
                    subtitle = "2.5% صافي الثروة",
                    icon = Icons.Default.Calculate,
                    color = SaudiGreenPrimary,
                    modifier = Modifier.weight(1f),
                    onClick = { showZakatDialog = true }
                )

                QuickToolCard(
                    title = if (isArabic) "ضريبة ZATCA" else "ZATCA VAT",
                    subtitle = "15% الضريبة المضافة",
                    icon = Icons.Default.ReceiptLong,
                    color = SaudiGold,
                    modifier = Modifier.weight(1f),
                    onClick = { showVatDialog = true }
                )

                QuickToolCard(
                    title = if (isArabic) "تسبيح سريع" else "Quick Tasbeeh",
                    subtitle = "$quickTasbeehCount تسبيحة",
                    icon = Icons.Default.TouchApp,
                    color = Color(0xFF2E7D32),
                    modifier = Modifier.weight(1f),
                    onClick = {
                        quickTasbeehCount++
                        val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            vibrator?.vibrate(VibrationEffect.createOneShot(40, VibrationEffect.DEFAULT_AMPLITUDE))
                        } else {
                            @Suppress("DEPRECATION")
                            vibrator?.vibrate(40)
                        }
                    }
                )
            }
        }

        // ═══════════════════════════════════════════════════════
        // وكلاء الذكاء الاصطناعي المميزون (Featured Agents)
        // ═══════════════════════════════════════════════════════
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isArabic) "وكلاء الذكاء الاصطناعي المميزون" else "Featured AI Agents",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                TextButton(onClick = { onNavigateTab(FahadTab.AGENTS) }) {
                    Text(
                        text = if (isArabic) "عرض الكل" else "View All",
                        fontSize = 12.sp,
                        color = SaudiGreenPrimary
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                FahadRepository.aiAgents.take(2).forEach { agent ->
                    WhiteFlowingCard(
                        modifier = Modifier.clickable { onOpenAgentChat(agent.id) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(SaudiGreenLight),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Psychology,
                                    contentDescription = agent.nameAr,
                                    tint = SaudiGreenPrimary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isArabic) agent.nameAr else agent.nameEn,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = if (isArabic) agent.roleAr else agent.roleEn,
                                    fontSize = 12.sp,
                                    color = TextSecondary,
                                    maxLines = 1
                                )
                            }
                            IconButton(onClick = { onOpenAgentChat(agent.id) }) {
                                Icon(
                                    imageVector = Icons.Default.ChatBubbleOutline,
                                    contentDescription = "محادثة",
                                    tint = SaudiGreenPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // ═══════════════════════════════════════════════════════
    // حوار حاسبة الزكاة الشرعية (Zakat Calculator Dialog)
    // ═══════════════════════════════════════════════════════
    if (showZakatDialog) {
        var wealthInput by remember { mutableStateOf("100000") }
        val wealth = wealthInput.toDoubleOrNull() ?: 0.0
        val zakatDue = SaudiCalculators.calculateZakat(wealth)

        AlertDialog(
            onDismissRequest = { showZakatDialog = false },
            title = {
                Text(
                    text = if (isArabic) "حاسبة الزكاة الشرعية (2.5%)" else "Saudi Zakat Calculator",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isArabic) "أدخل صافي ثروتك النقدية التي حال عليها الحول:" else "Enter your total liquid wealth:",
                        fontSize = 12.sp
                    )
                    OutlinedTextField(
                        value = wealthInput,
                        onValueChange = { wealthInput = it },
                        label = { Text(if (isArabic) "المبلغ بالريال السعودي" else "Amount in SAR") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SaudiGreenLight),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = if (isArabic) "مقدار الزكاة الواجبة إخراجها:" else "Zakat Due:",
                                fontSize = 12.sp,
                                color = SaudiGreenDark
                            )
                            Text(
                                text = "${"%,.2f".format(zakatDue)} ${if (isArabic) "ريال سعودي" else "SAR"}",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = SaudiGreenPrimary
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showZakatDialog = false }) {
                    Text(if (isArabic) "إغلاق" else "Close")
                }
            }
        )
    }

    // ═══════════════════════════════════════════════════════
    // حوار حاسبة ضريبة ZATCA (VAT Calculator Dialog)
    // ═══════════════════════════════════════════════════════
    if (showVatDialog) {
        var vatInput by remember { mutableStateOf("1000") }
        var isInclusive by remember { mutableStateOf(false) }
        val amount = vatInput.toDoubleOrNull() ?: 0.0
        val vatResult = SaudiCalculators.calculateVat(amount, isInclusive)

        AlertDialog(
            onDismissRequest = { showVatDialog = false },
            title = {
                Text(
                    text = if (isArabic) "حاسبة ضريبة القيمة المضافة ZATCA (15%)" else "ZATCA 15% VAT Calculator",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = vatInput,
                        onValueChange = { vatInput = it },
                        label = { Text(if (isArabic) "المبلغ بالريال" else "Amount in SAR") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Checkbox(
                            checked = isInclusive,
                            onCheckedChange = { isInclusive = it }
                        )
                        Text(
                            text = if (isArabic) "المبلغ شامل الضريبة مسبقاً" else "Amount already includes VAT",
                            fontSize = 12.sp
                        )
                    }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SaudiGoldLight),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "${if (isArabic) "قيمة الضريبة (15%): " else "VAT (15%): "} ${"%,.2f".format(vatResult.vatAmount)} SAR",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "${if (isArabic) "الإجمالي النهائي: " else "Total Amount: "} ${"%,.2f".format(vatResult.totalWithVat)} SAR",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = SaudiGreenPrimary
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showVatDialog = false }) {
                    Text(if (isArabic) "تم" else "Done")
                }
            }
        )
    }
}

@Composable
private fun SummaryMiniBadge(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badgeColor: Color,
    iconTint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        color = badgeColor,
        border = androidx.compose.foundation.BorderStroke(0.8.dp, iconTint.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = title,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun QuickToolCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        color = FahadWhite,
        border = androidx.compose.foundation.BorderStroke(1.dp, FahadBorder),
        shadowElevation = 1.5.dp
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = color,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                text = subtitle,
                fontSize = 9.sp,
                color = TextSecondary
            )
        }
    }
}
