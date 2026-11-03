package com.example.ui.screens.store

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.example.domain.model.ProductType
import com.example.domain.model.StoreProduct
import com.example.ui.components.WhiteFlowingCard
import com.example.ui.theme.*

/**
 * شاشة المتجر والخدمات الرقمية (Store & Digital Services)
 */
@Composable
fun StoreScreen(
    isArabic: Boolean,
    onOpenRecharge: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val userProfile by FahadRepository.userProfile.collectAsState()
    val products = FahadRepository.storeProducts

    var selectedProductForCheckout by remember { mutableStateOf<StoreProduct?>(null) }
    var couponCode by remember { mutableStateOf("") }
    var discountPercent by remember { mutableStateOf(0) }
    var showProductDeliveryDialog by remember { mutableStateOf<StoreProduct?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 100.dp)
    ) {
        // بطاقة رصيد المتجر والعروض
        item {
            WhiteFlowingCard(
                borderColor = SaudiGold.copy(alpha = 0.35f),
                elevation = 3.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (isArabic) "متجر الخدمات والمنتجات الرقمية" else "Digital Services & Store",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = SaudiGreenPrimary
                        )
                        Text(
                            text = if (isArabic) "تسليم فوري داخل التطبيق متوافق مع الأنظمة السعودية" else "Instant in-app delivery compliant with Saudi standards",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }

                    // كبسولة الرصيد
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SaudiGoldLight,
                        border = androidx.compose.foundation.BorderStroke(1.dp, SaudiGold),
                        modifier = Modifier.clickable { onOpenRecharge() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountBalanceWallet,
                                contentDescription = "محفظة",
                                tint = SaudiGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${userProfile.pointsBalance} ${if (isArabic) "ر.س" else "SAR"}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // بانر كود الخصم اليومي
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SaudiGreenLight,
                    border = androidx.compose.foundation.BorderStroke(0.8.dp, SaudiGreenPrimary.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.LocalOffer,
                                contentDescription = "خصم",
                                tint = SaudiGreenPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = if (isArabic) "كود خصم 20%: FAHAD20" else "20% OFF Coupon: FAHAD20",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SaudiGreenDark
                                )
                                Text(
                                    text = if (isArabic) "صالح على جميع المنتجات الرقمية اليوم" else "Valid on all digital products today",
                                    fontSize = 10.sp,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        // بطاقات المنتجات
        items(products) { product ->
            WhiteFlowingCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (product.type == ProductType.ELECTRONIC) SaudiGreenLight else SaudiGoldLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when {
                                product.id.contains("cv") -> Icons.Default.Description
                                product.id.contains("menu") -> Icons.Default.RestaurantMenu
                                product.id.contains("jobs") -> Icons.Default.WorkOutline
                                product.id.contains("contracts") -> Icons.Default.Gavel
                                product.id.contains("zatca") -> Icons.Default.ReceiptLong
                                else -> Icons.Default.Storefront
                            },
                            contentDescription = product.titleAr,
                            tint = if (product.type == ProductType.ELECTRONIC) SaudiGreenPrimary else SaudiGold,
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
                                text = if (isArabic) product.titleAr else product.titleEn,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "${product.priceSar.toInt()} ${if (isArabic) "ر.س" else "SAR"}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = SaudiGreenPrimary
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = product.descriptionAr,
                            fontSize = 12.sp,
                            color = TextSecondary,
                            lineHeight = 17.sp
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // ميزات المنتج
                        product.features.forEach { feat ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(vertical = 1.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "ميزة",
                                    tint = SuccessGreen,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = feat,
                                    fontSize = 11.sp,
                                    color = TextPrimary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            if (product.type == ProductType.ELECTRONIC) {
                                Button(
                                    onClick = { selectedProductForCheckout = product },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = SaudiGreenPrimary)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ShoppingBag,
                                        contentDescription = "شراء",
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isArabic) "شراء وتسليم فوري" else "Buy & Download",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            } else {
                                FilledTonalButton(
                                    onClick = {
                                        Toast.makeText(context, if (isArabic) "قريباً الربط مع منصة سلة Salla" else "Coming soon via Salla", Toast.LENGTH_SHORT).show()
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = FahadSurfaceVariant,
                                        contentColor = TextSecondary
                                    )
                                ) {
                                    Text(
                                        text = if (isArabic) "متجر سلة (قريباً)" else "Salla (Soon)",
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // ═══════════════════════════════════════════════════════
    // حوار إتمام الشراء (Checkout Dialog)
    // ═══════════════════════════════════════════════════════
    selectedProductForCheckout?.let { product ->
        val effectivePrice = (product.priceSar * (1.0 - (discountPercent / 100.0))).coerceAtLeast(0.0)

        AlertDialog(
            onDismissRequest = { selectedProductForCheckout = null },
            title = {
                Text(
                    text = if (isArabic) "تأكيد شراء الخدمة" else "Checkout Confirmation",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = product.titleAr,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = SaudiGreenPrimary
                    )
                    Text(
                        text = if (isArabic) "السعر الأساسي: ${product.priceSar.toInt()} ر.س" else "Price: ${product.priceSar.toInt()} SAR",
                        fontSize = 12.sp
                    )

                    // حقل كود الخصم
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = couponCode,
                            onValueChange = { couponCode = it },
                            label = { Text(if (isArabic) "كود الخصم (جرب FAHAD20)" else "Coupon code") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Button(
                            onClick = {
                                if (couponCode.trim().equals("FAHAD20", ignoreCase = true) || couponCode.trim().equals("SAVE20", ignoreCase = true)) {
                                    discountPercent = 20
                                    Toast.makeText(context, if (isArabic) "تم تطبيق خصم 20%!" else "20% Discount applied!", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(context, if (isArabic) "كود خصم غير صالح" else "Invalid coupon", Toast.LENGTH_SHORT).show()
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SaudiGold)
                        ) {
                            Text(if (isArabic) "تطبيق" else "Apply")
                        }
                    }

                    if (discountPercent > 0) {
                        Text(
                            text = if (isArabic) "خصم $discountPercent%: -${(product.priceSar * 0.2).toInt()} ر.س" else "Discount 20%",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = SuccessGreen
                        )
                    }

                    Text(
                        text = "${if (isArabic) "المبلغ النهائي للدفع: " else "Final Amount: "} ${effectivePrice.toInt()} ${if (isArabic) "ريال / نقطة" else "SAR Points"}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )

                    Text(
                        text = "${if (isArabic) "رصيدك الحالي: " else "Your Balance: "} ${userProfile.pointsBalance} ${if (isArabic) "نقطة" else "Points"}",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (FahadRepository.purchaseWithPoints(effectivePrice)) {
                            selectedProductForCheckout = null
                            showProductDeliveryDialog = product
                            Toast.makeText(context, if (isArabic) "تمت عملية الشراء بنجاح وجاهز للتحميل!" else "Purchase successful!", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, if (isArabic) "عذراً، رصيد نقاطك غير كافٍ. يرجى الشحن أولاً." else "Insufficient balance. Please recharge.", Toast.LENGTH_SHORT).show()
                            selectedProductForCheckout = null
                            onOpenRecharge()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SaudiGreenPrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(if (isArabic) "دفع بالنقاط (1 ن = 1 ر.س)" else "Pay with Points")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedProductForCheckout = null }) {
                    Text(if (isArabic) "إلغاء" else "Cancel")
                }
            }
        )
    }

    // ═══════════════════════════════════════════════════════
    // حوار تسليم المنتج الرقمي الفوري (Instant Delivery Dialog)
    // ═══════════════════════════════════════════════════════
    showProductDeliveryDialog?.let { delivered ->
        AlertDialog(
            onDismissRequest = { showProductDeliveryDialog = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "تم",
                        tint = SuccessGreen,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isArabic) "تم تسليم المنتج بنجاح!" else "Digital Delivery Complete",
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = delivered.titleAr,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = SaudiGreenPrimary
                    )
                    Text(
                        text = if (isArabic)
                            "أصبح الملف الرقمي متاحاً في حسابك، ويمكنك استعراضه وتعديله وتصديره بصيغة PDF مباشرة."
                        else
                            "Your digital asset is now active and ready to view and export as PDF.",
                        fontSize = 12.sp,
                        color = TextPrimary
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showProductDeliveryDialog = null },
                    colors = ButtonDefaults.buttonColors(containerColor = SaudiGreenPrimary)
                ) {
                    Text(if (isArabic) "فتح المستند الآن" else "Open Document")
                }
            }
        )
    }
}
