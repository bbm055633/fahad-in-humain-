package com.example.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.FahadRepository
import com.example.ui.components.FahadTab
import com.example.ui.components.FloatingCapsuleTopBar
import com.example.ui.components.SmoothBottomNavBar
import com.example.ui.screens.agents.AgentChatScreen
import com.example.ui.screens.agents.AgentsScreen
import com.example.ui.screens.calendar.CalendarScreen
import com.example.ui.screens.home.HomeScreen
import com.example.ui.screens.settings.SettingsScreen
import com.example.ui.screens.store.StoreScreen
import com.example.ui.screens.worship.WorshipScreen
import com.example.ui.theme.FahadBackground
import com.example.ui.theme.SaudiGold
import com.example.ui.theme.SaudiGreenPrimary

sealed class AppDestination {
    data class TabDestination(val tab: FahadTab) : AppDestination()
    data object Settings : AppDestination()
    data class AgentChat(val agentId: String) : AppDestination()
}

/**
 * الحاوية المركزية لتطبيق منصة فهد الذكية (Fahad-Ai)
 * تتولى توجيه الشاشات، وإدارة الشريط العلوي والسفلي، ودعم الـ RTL والـ LTR التلقائي
 */
@Composable
fun FahadApp() {
    val context = LocalContext.current
    var isArabic by remember { mutableStateOf(true) } // الافتراضي هو اللغة العربية مع RTL
    val layoutDirection = if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr

    var currentDestination by remember { mutableStateOf<AppDestination>(AppDestination.TabDestination(FahadTab.HOME)) }
    var showGlobalRechargeDialog by remember { mutableStateOf(false) }

    val userProfile by FahadRepository.userProfile.collectAsState()

    // التعامل مع زر الرجوع
    BackHandler(enabled = currentDestination !is AppDestination.TabDestination || (currentDestination as AppDestination.TabDestination).tab != FahadTab.HOME) {
        currentDestination = AppDestination.TabDestination(FahadTab.HOME)
    }

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        Scaffold(
            topBar = {
                // يظهر الشريط العلوي العائم في التبويبات الرئيسية فقط
                if (currentDestination is AppDestination.TabDestination) {
                    FloatingCapsuleTopBar(
                        pointsBalance = userProfile.pointsBalance,
                        dailyProgress = userProfile.dailyProgressPercentage,
                        isArabic = isArabic,
                        isDevMode = userProfile.isDevModeActive,
                        onToggleLanguage = { isArabic = !isArabic },
                        onOpenSettings = { currentDestination = AppDestination.Settings },
                        onOpenRecharge = { showGlobalRechargeDialog = true }
                    )
                }
            },
            bottomBar = {
                // يظهر الشريط السفلي في التبويبات الرئيسية فقط
                if (currentDestination is AppDestination.TabDestination) {
                    val currentTab = (currentDestination as AppDestination.TabDestination).tab
                    SmoothBottomNavBar(
                        selectedTab = currentTab,
                        onTabSelected = { tab ->
                            currentDestination = AppDestination.TabDestination(tab)
                        },
                        isArabic = isArabic
                    )
                }
            },
            containerColor = FahadBackground
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(FahadBackground)
                    .padding(innerPadding)
            ) {
                when (val dest = currentDestination) {
                    is AppDestination.TabDestination -> {
                        AnimatedContent(
                            targetState = dest.tab,
                            label = "tab_transition"
                        ) { tab ->
                            when (tab) {
                                FahadTab.HOME -> HomeScreen(
                                    isArabic = isArabic,
                                    onNavigateTab = { targetTab ->
                                        currentDestination = AppDestination.TabDestination(targetTab)
                                    },
                                    onOpenAgentChat = { agentId ->
                                        currentDestination = AppDestination.AgentChat(agentId)
                                    },
                                    onOpenRecharge = { showGlobalRechargeDialog = true }
                                )
                                FahadTab.CALENDAR -> CalendarScreen(
                                    isArabic = isArabic
                                )
                                FahadTab.AGENTS -> AgentsScreen(
                                    isArabic = isArabic,
                                    onOpenAgentChat = { agentId ->
                                        currentDestination = AppDestination.AgentChat(agentId)
                                    },
                                    onOpenRecharge = { showGlobalRechargeDialog = true }
                                )
                                FahadTab.STORE -> StoreScreen(
                                    isArabic = isArabic,
                                    onOpenRecharge = { showGlobalRechargeDialog = true }
                                )
                                FahadTab.WORSHIP -> WorshipScreen(
                                    isArabic = isArabic
                                )
                            }
                        }
                    }
                    is AppDestination.Settings -> {
                        SettingsScreen(
                            isArabic = isArabic,
                            onToggleLanguage = { isArabic = !isArabic },
                            onBack = { currentDestination = AppDestination.TabDestination(FahadTab.HOME) }
                        )
                    }
                    is AppDestination.AgentChat -> {
                        AgentChatScreen(
                            agentId = dest.agentId,
                            isArabic = isArabic,
                            onBack = { currentDestination = AppDestination.TabDestination(FahadTab.AGENTS) }
                        )
                    }
                }
            }
        }
    }

    // حوار الشحن العام
    if (showGlobalRechargeDialog) {
        var codeInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showGlobalRechargeDialog = false },
            title = {
                Text(
                    text = if (isArabic) "شحن النقاط السريع (1 نقطة = 1 ريال)" else "Quick Points Recharge",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isArabic) "أدخل رمز كود الشحن الصادر من الإدارة (أكواد صالحة: BARAKAH-2024, FAHAD-SAUDI-1, KSA-RECHARGE-9):"
                               else "Enter your 12-char recharge code (e.g. BARAKAH-2024, FAHAD-SAUDI-1):",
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
                        if (result.first) showGlobalRechargeDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SaudiGold)
                ) {
                    Text(if (isArabic) "شحن الرصيد" else "Redeem")
                }
            },
            dismissButton = {
                TextButton(onClick = { showGlobalRechargeDialog = false }) {
                    Text(if (isArabic) "إلغاء" else "Cancel")
                }
            }
        )
    }
}
