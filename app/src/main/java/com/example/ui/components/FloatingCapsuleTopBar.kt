package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.util.HijriCalendarHelper
import com.example.ui.theme.*

/**
 * الكبسولة العائمة أعلى الشاشة (Floating Capsule Top Bar)
 * تعرض التاريخ الهجري، رصيد النقاط، وتبديل اللغة والإعدادات
 */
@Composable
fun FloatingCapsuleTopBar(
    pointsBalance: Int,
    dailyProgress: Float,
    isArabic: Boolean,
    isDevMode: Boolean,
    onToggleLanguage: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenRecharge: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hijri = HijriCalendarHelper.getHijriDate()

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(26.dp),
        color = FahadWhite,
        border = androidx.compose.foundation.BorderStroke(1.dp, FahadBorder),
        shadowElevation = 3.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // الصورة الشخصية مع حلقة الإنجاز
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { onOpenSettings() }
            ) {
                Box(
                    contentAlignment = Alignment.Center
                ) {
                    AchievementProgressRing(
                        progress = dailyProgress,
                        size = 42.dp,
                        strokeWidth = 3.5.dp,
                        showText = false
                    )
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(SaudiGreenLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "الملف الشخصي",
                            tint = SaudiGreenPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // التاريخ الهجري اليومي المتغير
                Column {
                    Text(
                        text = if (isArabic) "${hijri.day} ${hijri.monthNameAr} ${hijri.year} هـ"
                               else "${hijri.day} ${hijri.monthNameEn} ${hijri.year} AH",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = if (isArabic) "الرياض، المملكة العربية السعودية" else "Riyadh, Saudi Arabia",
                        fontSize = 10.sp,
                        color = TextSecondary
                    )
                }
            }

            // الجانب الأيمن / الأيسر: كبسولة النقاط وزر اللغة والإعدادات
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // كبسولة النقاط (1 نقطة = 1 ريال)
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(SaudiGoldLight)
                        .border(1.dp, SaudiGold.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                        .clickable { onOpenRecharge() }
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "نقاط فهد",
                        tint = SaudiGold,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "$pointsBalance ${if (isArabic) "ر.س" else "SAR"}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }

                // زر تبديل اللغة الفوري (AR / EN)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(FahadSurfaceVariant)
                        .clickable { onToggleLanguage() }
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isArabic) "EN" else "عربي",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = SaudiGreenPrimary
                    )
                }

                // زر الإعدادات
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "الإعدادات",
                        tint = TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
