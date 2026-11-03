package com.example.ui.screens.agents

import android.widget.Toast
import androidx.compose.foundation.background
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
import com.example.domain.model.AiAgent
import com.example.ui.components.WhiteFlowingCard
import com.example.ui.theme.*

/**
 * شاشة سوق وكلاء الذكاء الاصطناعي (AI Agents Marketplace)
 */
@Composable
fun AgentsScreen(
    isArabic: Boolean,
    onOpenAgentChat: (String) -> Unit,
    onOpenRecharge: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val userProfile by FahadRepository.userProfile.collectAsState()
    val allAgents = FahadRepository.aiAgents

    val categoriesAr = listOf("الكل", "أفراد", "توظيف", "أعمال", "تعليم", "دراسة")
    val categoriesEn = listOf("All", "Individuals", "Career", "Business", "Education", "Students")
    var selectedCategoryIndex by remember { mutableStateOf(0) }

    val filteredAgents = remember(selectedCategoryIndex) {
        if (selectedCategoryIndex == 0) allAgents
        else {
            val catAr = categoriesAr[selectedCategoryIndex]
            allAgents.filter { it.category == catAr }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 100.dp)
    ) {
        // بطاقة ترويسة سوق الوكلاء
        item {
            WhiteFlowingCard(
                borderColor = SaudiGreenPrimary.copy(alpha = 0.25f),
                elevation = 2.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(SaudiGreenLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Psychology,
                            contentDescription = "سوق الوكلاء",
                            tint = SaudiGreenPrimary,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isArabic) "سوق وكلاء الذكاء الاصطناعي الهجين" else "Hybrid AI Agents Marketplace",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = SaudiGreenPrimary
                        )
                        Text(
                            text = if (isArabic) "وكلاء مخصصون للسوق السعودي يعملون محلياً وسحابياً" else "Tailored agents for the Saudi market with offline & cloud plugins",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // تبويبات الفئات
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(categoriesAr.size) { idx ->
                        val isSelected = (idx == selectedCategoryIndex)
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { selectedCategoryIndex = idx },
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) SaudiGreenPrimary else FahadSurfaceVariant,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isSelected) SaudiGreenPrimary else FahadBorder
                            )
                        ) {
                            Text(
                                text = if (isArabic) categoriesAr[idx] else categoriesEn[idx],
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) FahadWhite else TextPrimary
                            )
                        }
                    }
                }
            }
        }

        // بطاقات الوكلاء
        items(filteredAgents) { agent ->
            AgentMarketplaceCard(
                agent = agent,
                isArabic = isArabic,
                userPoints = userProfile.pointsBalance,
                onChat = { onOpenAgentChat(agent.id) },
                onPurchase = {
                    if (FahadRepository.purchaseWithPoints(agent.priceSar)) {
                        Toast.makeText(context, if (isArabic) "تم شراء الوكيل بالنقاط بنجاح!" else "Agent purchased successfully!", Toast.LENGTH_SHORT).show()
                        onOpenAgentChat(agent.id)
                    } else {
                        Toast.makeText(context, if (isArabic) "رصيد نقاطك غير كافٍ. يرجى الشحن أولاً." else "Insufficient points. Please recharge.", Toast.LENGTH_SHORT).show()
                        onOpenRecharge()
                    }
                }
            )
        }
    }
}

@Composable
private fun AgentMarketplaceCard(
    agent: AiAgent,
    isArabic: Boolean,
    userPoints: Int,
    onChat: () -> Unit,
    onPurchase: () -> Unit
) {
    WhiteFlowingCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(SaudiGreenLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.SmartToy,
                    contentDescription = agent.nameAr,
                    tint = SaudiGreenPrimary,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isArabic) agent.nameAr else agent.nameEn,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )

                    // التقييم
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "تقييم",
                            tint = SaudiGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "${agent.rating}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }
                }

                Text(
                    text = if (isArabic) agent.roleAr else agent.roleEn,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = SaudiGreenPrimary
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = if (isArabic) agent.descriptionAr else agent.descriptionEn,
                    fontSize = 12.sp,
                    color = TextSecondary,
                    lineHeight = 17.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (agent.priceSar > 0 && !agent.isPurchased) {
                        Text(
                            text = "${agent.priceSar.toInt()} ${if (isArabic) "نقطة / ر.س" else "SAR Points"}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = SaudiGold
                        )
                    } else {
                        Text(
                            text = if (isArabic) "مشمول مجاناً ✓" else "Included Free ✓",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = SuccessGreen
                        )
                    }

                    if (agent.isPurchased || agent.priceSar == 0.0) {
                        Button(
                            onClick = onChat,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SaudiGreenPrimary)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ChatBubbleOutline,
                                contentDescription = "دردشة",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isArabic) "محادثة" else "Chat",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        FilledTonalButton(
                            onClick = onPurchase,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = SaudiGoldLight,
                                contentColor = SaudiGold
                            )
                        ) {
                            Text(
                                text = if (isArabic) "تفعيل بالنقاط" else "Unlock Agent",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
