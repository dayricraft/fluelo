package com.aibuddy.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Clean vector WhatsApp mark (chat bubble + phone handset).
 */
@Composable
fun WhatsAppVectorIcon(
    tint: Color,
    size: Dp = 24.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = w * 0.085f

        // Outer speech bubble arc + bottom-left tail
        val bubble = Path().apply {
            moveTo(w * 0.17f, h * 0.85f)
            lineTo(w * 0.23f, h * 0.67f)
            cubicTo(w * 0.14f, h * 0.54f, w * 0.15f, h * 0.34f, w * 0.27f, h * 0.22f)
            cubicTo(w * 0.42f, h * 0.09f, w * 0.66f, h * 0.10f, w * 0.79f, h * 0.24f)
            cubicTo(w * 0.92f, h * 0.38f, w * 0.91f, h * 0.62f, w * 0.77f, h * 0.75f)
            cubicTo(w * 0.65f, h * 0.87f, w * 0.46f, h * 0.88f, w * 0.33f, h * 0.80f)
            close()
        }
        drawPath(
            path = bubble,
            color = tint,
            style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Inner handset curve
        val handset = Path().apply {
            moveTo(w * 0.39f, h * 0.36f)
            cubicTo(w * 0.37f, h * 0.48f, w * 0.49f, h * 0.62f, w * 0.62f, h * 0.61f)
            cubicTo(w * 0.66f, h * 0.60f, w * 0.68f, h * 0.57f, w * 0.65f, h * 0.54f)
            lineTo(w * 0.59f, h * 0.51f)
            lineTo(w * 0.55f, h * 0.54f)
            cubicTo(w * 0.50f, h * 0.52f, w * 0.46f, h * 0.48f, w * 0.44f, h * 0.43f)
            lineTo(w * 0.47f, h * 0.39f)
            lineTo(w * 0.44f, h * 0.33f)
            cubicTo(w * 0.42f, h * 0.31f, w * 0.39f, h * 0.33f, w * 0.39f, h * 0.36f)
            close()
        }
        drawPath(path = handset, color = tint)
    }
}

/**
 * Clean vector Instagram mark (rounded camera frame + lens ring + top-right dot).
 */
@Composable
fun InstagramVectorIcon(
    tint: Color,
    size: Dp = 24.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = w * 0.085f
        val inset = w * 0.13f

        drawRoundRect(
            color = tint,
            topLeft = Offset(inset, inset),
            size = Size(w - inset * 2f, h - inset * 2f),
            cornerRadius = CornerRadius(w * 0.24f, w * 0.24f),
            style = Stroke(width = stroke)
        )
        drawCircle(
            color = tint,
            radius = w * 0.19f,
            center = Offset(w * 0.5f, h * 0.5f),
            style = Stroke(width = stroke)
        )
        drawCircle(
            color = tint,
            radius = w * 0.055f,
            center = Offset(w * 0.72f, h * 0.28f)
        )
    }
}

/**
 * Clean vector Web / Portfolio Globe mark.
 */
@Composable
fun PortfolioGlobeVectorIcon(
    tint: Color,
    size: Dp = 24.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = w * 0.08f
        val r = w * 0.38f
        val cx = w * 0.5f
        val cy = h * 0.5f

        // Outer circle
        drawCircle(
            color = tint,
            radius = r,
            center = Offset(cx, cy),
            style = Stroke(width = stroke)
        )
        // Central vertical meridian ellipse
        drawOval(
            color = tint,
            topLeft = Offset(cx - r * 0.48f, cy - r),
            size = Size(r * 0.96f, r * 2f),
            style = Stroke(width = stroke * 0.85f)
        )
        // Horizontal latitude lines
        drawLine(
            color = tint,
            start = Offset(cx - r * 0.96f, cy - r * 0.32f),
            end = Offset(cx + r * 0.96f, cy - r * 0.32f),
            strokeWidth = stroke * 0.85f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(cx - r * 0.96f, cy + r * 0.32f),
            end = Offset(cx + r * 0.96f, cy + r * 0.32f),
            strokeWidth = stroke * 0.85f,
            cap = StrokeCap.Round
        )
    }
}
