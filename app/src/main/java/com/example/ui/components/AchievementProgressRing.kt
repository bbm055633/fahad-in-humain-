package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.SaudiGold
import com.example.ui.theme.SaudiGreenPrimary
import com.example.ui.theme.TextPrimary

/**
 * حلقة الإنجاز اليومية (Circular Achievement Progress Ring)
 * تعرض النسبة المئوية للمهام والصلوات المكتملة لليوم
 */
@Composable
fun AchievementProgressRing(
    progress: Float, // 0.0f .. 1.0f
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    strokeWidth: Dp = 4.5.dp,
    trackColor: Color = Color(0xFFE4ECE7),
    showText: Boolean = true
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 600),
        label = "progress"
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val strokePx = strokeWidth.toPx()
            val arcSize = size.toPx() - strokePx

            // مسار الخلفية (Track)
            drawCircle(
                color = trackColor,
                radius = arcSize / 2,
                style = Stroke(width = strokePx)
            )

            // مسار التقدم بلون أخضر سعودي وذهبي متدرج
            drawArc(
                brush = Brush.sweepGradient(
                    listOf(SaudiGreenPrimary, SaudiGold, SaudiGreenPrimary)
                ),
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }

        if (showText) {
            val percentageInt = (animatedProgress * 100).toInt()
            Text(
                text = "$percentageInt%",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }
    }
}
