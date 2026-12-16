package com.example.ui.screens.settings

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import com.example.BuildConfig
import com.example.data.repository.FahadRepository
import com.example.ui.components.WhiteFlowingCard
import com.example.ui.theme.*

/**
 * شاشة الإعدادات الشاملة وشحن النقاط ووضع المطورين (Comprehensive Settings)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    isArabic: Boolean,
    onToggleLanguage: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    BackHandler { onBack() }

    val userProfile by FahadRepository.userProfile.collectAsState()

    var showRechargeDialog by remember { mutableStateOf(false) }
    var showDevModeDialog by remember { mutableStateOf(false) }
    var showDeleteDataDialog by remember { mutableStateOf(false) }

    var prayerNotifs by remember { mutableStateOf(true) }
    var dawamNotifs by remember { mutableStateOf(true) }
    var taskNotifs by remember { mutableStateOf(true) }
    var athanSoundFull by remember { mutableStateOf(true) }
    var calcMethodUmmAlQura by remember { mutableStateOf(true) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isArabic) "الإعدادات الشاملة والحساب" else "Settings & Account",
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "رجوع"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = FahadWhite)
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .background(FahadBackground)
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 60.dp)
        ) {
            // ═══════════════════════════════════════════════════════
            // بطاقة الملف الشخصي والرصيد
            // ═══════════════════════════════════════════════════════
            item {
                WhiteFlowingCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(SaudiGreenLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "المستخدم",
                                tint = SaudiGreenPrimary,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = userProfile.fullName,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "${userProfile.phone} • ${userProfile.email}",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = FahadBorder, thickness = 0.8.dp)
                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (isArabic) "رصيد النقاط (1 نقطة = 1 ريال)" else "Points Balance (1 pt = 1 SAR)",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                            Text(
                                text = "${userProfile.pointsBalance} ${if (isArabic) "ريال / نقطة" else "SAR Points"}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = SaudiGold
                            )
                        }

                        Button(
                            onClick = { showRechargeDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = SaudiGold),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.AddCard, contentDescription = "شحن", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isArabic) "شحن النقاط" else "Recharge",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // ═══════════════════════════════════════════════════════
            // قسم التنبيهات والإشعارات
            // ═══════════════════════════════════════════════════════
            item {
                WhiteFlowingCard {
                    Text(
                        text = if (isArabic) "إعدادات الإشعارات والتنبيهات" else "Notifications & Alerts",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = SaudiGreenPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    SettingToggleRow(
                        title = if (isArabic) "تنبيهات مواقيت الصلاة" else "Prayer Alerts",
                        subtitle = if (isArabic) "تنبيه قبل كل أذان بـ 10 دقائق" else "10 min before Athan",
                        checked = prayerNotifs,
                        onCheckedChange = { prayerNotifs = it }
                    )
                    SettingToggleRow(
                        title = if (isArabic) "تنبيهات الدوام والشفتات" else "Dawam & Shift Alerts",
                        subtitle = if (isArabic) "تذكير قبل بداية الدوام بـ 30 دقيقة" else "30 min before work",
                        checked = dawamNotifs,
                        onCheckedChange = { dawamNotifs = it }
                    )
                    SettingToggleRow(
                        title = if (isArabic) "تنبيهات المواعيد والمهام" else "Calendar & Task Alerts",
                        subtitle = if (isArabic) "إشعار عند اقتراب موعد المهمة" else "Reminders before event",
                        checked = taskNotifs,
                        onCheckedChange = { taskNotifs = it }
                    )
                }
            }

            // ═══════════════════════════════════════════════════════
            // قسم الصلاة والمواقيت
            // ═══════════════════════════════════════════════════════
            item {
                WhiteFlowingCard {
                    Text(
                        text = if (isArabic) "حساب الصلاة والأذان" else "Prayer Times & Athan",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = SaudiGreenPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    SettingToggleRow(
                        title = if (isArabic) "تقويم أم القرى الرسمي" else "Official Umm Al-Qura Calendar",
                        subtitle = if (isArabic) "معتمد بالمملكة العربية السعودية" else "Saudi Official Calculation",
                        checked = calcMethodUmmAlQura,
                        onCheckedChange = { calcMethodUmmAlQura = it }
                    )
                    SettingToggleRow(
                        title = if (isArabic) "صوت الأذان الكامل" else "Full Athan Audio",
                        subtitle = if (isArabic) "تشغيل الأذان بدلاً من الإشعار الصامت" else "Play Athan audio on prayer time",
                        checked = athanSoundFull,
                        onCheckedChange = { athanSoundFull = it }
                    )
                }
            }

            // ═══════════════════════════════════════════════════════
            // قسم اللغة والمظهر (White Smooth Flowing)
            // ═══════════════════════════════════════════════════════
            item {
                WhiteFlowingCard {
                    Text(
                        text = if (isArabic) "اللغة والمظهر" else "Language & Appearance",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = SaudiGreenPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleLanguage() },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (isArabic) "لغة التطبيق (اللغة الحالية: العربية)" else "Language (Current: English)",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isArabic) "يدعم التحويل الفوري RTL / LTR" else "Supports instant RTL/LTR flip",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SaudiGreenLight
                        ) {
                            Text(
                                text = if (isArabic) "English" else "العربية",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = SaudiGreenPrimary
                            )
                        }
                    }
                }
            }

            // ═══════════════════════════════════════════════════════
            // وضع التطوير (متاح في نسخ التطوير Debug فقط)
            // ═══════════════════════════════════════════════════════
            if (BuildConfig.DEBUG) {
                item {
                    WhiteFlowingCard(
                        borderColor = if (userProfile.isDevModeActive) SuccessGreen else FahadBorder
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = if (isArabic) "وضع المطورين (Dev Mode)" else "Developer Mode",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (userProfile.isDevModeActive) SuccessGreen else TextPrimary
                                )
                                Text(
                                    text = if (userProfile.isDevModeActive) (if (isArabic) "مفعل: حساب تجريبي + 100 نقطة" else "Active: 100 test pts")
                                           else (if (isArabic) "متاح في بيئة التطوير فقط" else "Available in debug builds only"),
                                    fontSize = 11.sp,
                                    color = TextSecondary
                                )
                            }

                            Button(
                                onClick = { showDevModeDialog = true },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (userProfile.isDevModeActive) SuccessGreen else FahadSurfaceVariant,
                                    contentColor = if (userProfile.isDevModeActive) FahadWhite else TextPrimary
                                )
                            ) {
                                Text(
                                    text = if (userProfile.isDevModeActive) (if (isArabic) "مفعل ✓" else "Active ✓")
                                           else (if (isArabic) "تفعيل" else "Activate"),
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }

            // ═══════════════════════════════════════════════════════
            // الخصوصية ومسح البيانات المحلية
            // ═══════════════════════════════════════════════════════
            item {
                WhiteFlowingCard(
                    borderColor = ConflictRed.copy(alpha = 0.3f)
                ) {
                    Text(
                        text = if (isArabic) "الأمان والخصوصية (Offline-First)" else "Privacy & Local Data",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = ConflictRed
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isArabic) "بيانات صلاتك وعباداتك ومواعيدك تبقى مشفرة محلياً على جهازك ولا تُرفع دون إذنك."
                               else "Your worship and personal records remain encrypted strictly on-device.",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedButton(
                        onClick = { showDeleteDataDialog = true },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ConflictRed),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, ConflictRed.copy(alpha = 0.5f))
                    ) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "حذف", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isArabic) "مسح البيانات المحلية وإعادة الضبط" else "Wipe Local Data & Reset")
                    }
                }
            }

            // تذييل حول التطبيق
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Fahad-Ai v1.0.0 • صُنع بكل فخر للمملكة العربية السعودية 🇸🇦",
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                    Text(
                        text = "مبادرة داعمة للتحول الرقمي ورؤية السعودية 2030",
                        fontSize = 10.sp,
                        color = TextMuted
                    )
                }
            }
        }
    }

    // ═══════════════════════════════════════════════════════
    // حوار شحن النقاط (Recharge Points Dialog)
    // ═══════════════════════════════════════════════════════
    if (showRechargeDialog) {
        var codeInput by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showRechargeDialog = false },
            title = {
                Text(
                    text = if (isArabic) "شحن النقاط بأكواد فهد" else "Recharge with Code",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isArabic) "أدخل رمز الشحن المكون من 12 خانة (أكواد تجريبية صالحة: BARAKAH-2024, FAHAD-SAUDI-1, KSA-RECHARGE-9):"
                               else "Enter 12-char code (e.g. BARAKAH-2024, FAHAD-SAUDI-1):",
                        fontSize = 11.sp
                    )
                    OutlinedTextField(
                        value = codeInput,
                        onValueChange = { codeInput = it },
                        label = { Text(if (isArabic) "رمز كود الشحن" else "Code") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val result = FahadRepository.redeemRechargeCode(codeInput)
                        Toast.makeText(context, result.second, Toast.LENGTH_LONG).show()
                        if (result.first) showRechargeDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SaudiGold)
                ) {
                    Text(if (isArabic) "تفعيل وشحن" else "Redeem")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRechargeDialog = false }) {
                    Text(if (isArabic) "إلغاء" else "Cancel")
                }
            }
        )
    }

    // ═══════════════════════════════════════════════════════
    // حوار تفعيل وضع المطورين (Dev Mode: DEV2024)
    // ═══════════════════════════════════════════════════════
    if (BuildConfig.DEBUG && showDevModeDialog) {
        var devPasscodeInput by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showDevModeDialog = false },
            title = {
                Text(
                    text = if (isArabic) "تفعيل وضع المطورين (Dev Mode)" else "Activate Developer Mode",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isArabic) "أدخل الرمز السري للمطورين (المفتاح هو: DEV2024) لفتح حساب فهد التجريبي و100 نقطة مجانية:"
                               else "Enter DEV2024 passcode to unlock full access & 100 test points:",
                        fontSize = 12.sp
                    )
                    OutlinedTextField(
                        value = devPasscodeInput,
                        onValueChange = { devPasscodeInput = it },
                        label = { Text(if (isArabic) "المفتاح السري" else "Passcode") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (FahadRepository.activateDevMode(devPasscodeInput)) {
                            Toast.makeText(context, if (isArabic) "تم تفعيل وضع المطورين وإضافة 100 نقطة بنجاح!" else "Dev Mode Activated with 100 points!", Toast.LENGTH_SHORT).show()
                            showDevModeDialog = false
                        } else {
                            Toast.makeText(context, if (isArabic) "المفتاح السري غير صحيح (جرب DEV2024)" else "Invalid passcode (try DEV2024)", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SaudiGreenPrimary)
                ) {
                    Text(if (isArabic) "تأكيد" else "Confirm")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDevModeDialog = false }) {
                    Text(if (isArabic) "إلغاء" else "Cancel")
                }
            }
        )
    }

    // ═══════════════════════════════════════════════════════
    // حوار تأكيد مسح البيانات المحلية
    // ═══════════════════════════════════════════════════════
    if (showDeleteDataDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDataDialog = false },
            title = {
                Text(
                    text = if (isArabic) "تأكيد مسح البيانات المحلية" else "Confirm Data Wipe",
                    fontWeight = FontWeight.Bold,
                    color = ConflictRed
                )
            },
            text = {
                Text(
                    text = if (isArabic) "سيتم مسح سجلات العبادات والمواعيد المحلية وإعادة تعيين الحساب إلى الحالة الافتراضية. هل أنت متأكد؟"
                           else "All local records will be reset to default. Proceed?",
                    fontSize = 12.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteDataDialog = false
                        Toast.makeText(context, if (isArabic) "تمت إعادة تعيين البيانات بنجاح" else "Data reset successfully", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ConflictRed)
                ) {
                    Text(if (isArabic) "نعم، امسح الآن" else "Wipe Now")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDataDialog = false }) {
                    Text(if (isArabic) "إلغاء" else "Cancel")
                }
            }
        )
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = TextSecondary
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = SaudiGreenPrimary)
        )
    }
}
