package com.tactileband.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * TactileBand vector brand emblem drawn purely with Compose Canvas so it stays
 * crisp at any size, works in light/dark/high-contrast themes, and needs no
 * external image assets. Depicts a tactile home-row key cluster with raised
 * F/J orientation bumps and a subtle sound arc.
 */
@Composable
fun TactileBandLogo(
    modifier: Modifier = Modifier,
    size: Dp = 88.dp,
    containerColor: Color = Color(0xFF0B4F46),
    barColor: Color = Color(0xFFF6F2E9),
    accentColor: Color = Color(0xFFE9B949),
    spokenDescription: String = "",
) {
    Canvas(
        modifier = modifier
            .size(size)
            .semantics {
                if (spokenDescription.isNotEmpty()) {
                    contentDescription = spokenDescription
                }
            },
    ) {
        val w = this.size.width
        val h = this.size.height
        val radius = CornerRadius(w * 0.24f, h * 0.24f)

        // Rounded badge background
        drawRoundRect(
            color = containerColor,
            topLeft = Offset.Zero,
            size = Size(w, h),
            cornerRadius = radius,
        )
        // Subtle inner ring for crisp edge separation
        drawRoundRect(
            color = accentColor.copy(alpha = 0.65f),
            topLeft = Offset(w * 0.05f, h * 0.05f),
            size = Size(w * 0.90f, h * 0.90f),
            cornerRadius = CornerRadius(w * 0.20f, h * 0.20f),
            style = Stroke(width = w * 0.025f),
        )

        // Top acoustic wave arc (symbolizes live musical sound)
        drawArc(
            color = accentColor,
            startAngle = 210f,
            sweepAngle = 120f,
            useCenter = false,
            topLeft = Offset(w * 0.24f, h * 0.14f),
            size = Size(w * 0.52f, h * 0.30f),
            style = Stroke(width = w * 0.05f, cap = StrokeCap.Round),
        )

        // Four tactile instrument / home-row keys
        val barWidth = w * 0.12f
        val barRadius = CornerRadius(barWidth * 0.35f, barWidth * 0.35f)
        val gap = w * 0.045f
        val totalWidth = barWidth * 4 + gap * 3
        val startX = (w - totalWidth) / 2f
        val heights = listOf(0.32f, 0.42f, 0.42f, 0.32f)
        val baseY = h * 0.80f

        heights.forEachIndexed { index, ratio ->
            val bh = h * ratio
            val x = startX + index * (barWidth + gap)
            val y = baseY - bh
            val isHomeAnchor = index == 1 || index == 2
            drawRoundRect(
                color = if (isHomeAnchor) accentColor else barColor,
                topLeft = Offset(x, y),
                size = Size(barWidth, bh),
                cornerRadius = barRadius,
            )
            // Tactile bump indicator on the two center anchor keys (F & J)
            if (isHomeAnchor) {
                drawLine(
                    color = containerColor,
                    start = Offset(x + barWidth * 0.22f, baseY - bh * 0.24f),
                    end = Offset(x + barWidth * 0.78f, baseY - bh * 0.24f),
                    strokeWidth = w * 0.032f,
                    cap = StrokeCap.Round,
                )
            }
        }
    }
}
