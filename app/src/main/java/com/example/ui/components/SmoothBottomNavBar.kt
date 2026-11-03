package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Mosque
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

enum class FahadTab(
    val titleAr: String,
    val titleEn: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("الرئيسية", "Home", Icons.Filled.Home, Icons.Outlined.Home),
    CALENDAR("التقويم", "Calendar", Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth),
    AGENTS("الوكلاء", "AI Agents", Icons.Filled.Psychology, Icons.Outlined.Psychology),
    STORE("المتجر", "Store", Icons.Filled.ShoppingBag, Icons.Outlined.ShoppingBag),
    WORSHIP("العبادات", "Worship", Icons.Filled.Mosque, Icons.Outlined.Mosque)
}

/**
 * الشريط السفلي الانسيابي (Smooth Flowing Bottom Navigation Bar)
 * يدعم الحركة السلسة للأيقونات والعناوين مع خلفية بيضاء نقية
 */
@Composable
fun SmoothBottomNavBar(
    selectedTab: FahadTab,
    onTabSelected: (FahadTab) -> Unit,
    isArabic: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        shape = RoundedCornerShape(26.dp),
        color = FahadWhite,
        border = androidx.compose.foundation.BorderStroke(1.dp, FahadBorder),
        shadowElevation = 6.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            FahadTab.values().forEach { tab ->
                val isSelected = tab == selectedTab
                val animatedBg by animateColorAsState(
                    targetValue = if (isSelected) SaudiGreenLight else Color.Transparent,
                    animationSpec = tween(durationMillis = 250),
                    label = "bg"
                )
                val animatedColor by animateColorAsState(
                    targetValue = if (isSelected) SaudiGreenPrimary else TextSecondary,
                    animationSpec = tween(durationMillis = 250),
                    label = "color"
                )

                val interactionSource = remember { MutableInteractionSource() }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(animatedBg)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null
                        ) { onTabSelected(tab) }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = if (isArabic) tab.titleAr else tab.titleEn,
                            tint = animatedColor,
                            modifier = Modifier.size(22.dp)
                        )

                        AnimatedVisibility(
                            visible = isSelected,
                            enter = fadeIn(animationSpec = tween(300)),
                            exit = fadeOut(animationSpec = tween(200))
                        ) {
                            Row {
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isArabic) tab.titleAr else tab.titleEn,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = animatedColor
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
