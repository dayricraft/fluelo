package com.aibuddy.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aibuddy.ui.theme.NeonLime
import com.aibuddy.ui.theme.SoftPurple
import com.aibuddy.ui.theme.SoftPurpleLightInk

/**
 * Frameless vector brand mark of the Fluelo shadow-cat silhouette (no square tile background).
 * Features a sleek obsidian body with a subtle Soft Lavender -> Neon Lime chromatic rim
 * and luminous tilted eyes that harmonize with both Dark and Light themes.
 */
@Composable
fun FlueloBrandMark(
    modifier: Modifier = Modifier,
    size: Dp = 34.dp,
    contentDesc: String? = "Fluelo"
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    Canvas(
        modifier = modifier
            .size(size)
            .then(
                if (contentDesc != null) Modifier.semantics { contentDescription = contentDesc }
                else Modifier
            )
    ) {
        val w = this.size.width
        val h = this.size.height
        val scale = minOf(w, h) / 100f
        val dx = (w - 100f * scale) / 2f
        val dy = (h - 100f * scale) / 2f

        withTransform({
            translate(left = dx, top = dy)
            scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
        }) {
            // Subtle ambient behind-mark chromatic halo in dark mode only
            if (isDark) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            SoftPurple.copy(alpha = 0.24f),
                            NeonLime.copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        center = Offset(50f, 54f),
                        radius = 52f
                    ),
                    radius = 52f,
                    center = Offset(50f, 54f)
                )
            }

            // Iconic tilted shadow-cat head silhouette (matches user's glossy cat mark)
            val catHead = Path().apply {
                moveTo(30f, 12f) // Left ear tip
                cubicTo(34f, 10f, 39f, 20f, 44f, 24f) // Inner left ear -> crown
                cubicTo(52f, 26f, 60f, 25f, 67f, 21f) // Crown dip
                cubicTo(71f, 16f, 75f, 10f, 79f, 13f) // Right ear tip
                cubicTo(85f, 24f, 89f, 44f, 87f, 63f) // Right cheek
                cubicTo(85f, 82f, 71f, 91f, 50f, 91f) // Right chin -> base
                cubicTo(28f, 91f, 13f, 82f, 12f, 62f) // Base -> left cheek
                cubicTo(11f, 43f, 19f, 22f, 30f, 12f) // Back to left ear tip
                close()
            }

            // Glossy obsidian body with soft depth gradient
            val bodyBrush = Brush.linearGradient(
                colors = if (isDark) {
                    listOf(Color(0xFF23212E), Color(0xFF0E0E13), Color(0xFF07070A))
                } else {
                    listOf(Color(0xFF282436), Color(0xFF14131B), Color(0xFF09090D))
                },
                start = Offset(20f, 14f),
                end = Offset(82f, 88f)
            )
            drawPath(path = catHead, brush = bodyBrush)

            // Subtle inner specular highlight along left cheek (matches glossy logo feel)
            val glossHighlight = Path().apply {
                moveTo(22f, 42f)
                cubicTo(18f, 54f, 19f, 68f, 27f, 76f)
            }
            drawPath(
                path = glossHighlight,
                color = SoftPurple.copy(alpha = if (isDark) 0.28f else 0.22f),
                style = Stroke(width = 3.2f, cap = StrokeCap.Round)
            )

            // Chromatic rim stroke: Soft Lavender (top-left) -> Neon Lime (bottom-right)
            val rimBrush = Brush.linearGradient(
                colorStops = arrayOf(
                    0.0f to (if (isDark) SoftPurple else SoftPurpleLightInk),
                    0.55f to (if (isDark) SoftPurple.copy(alpha = 0.72f) else SoftPurpleLightInk.copy(alpha = 0.6f)),
                    1.0f to NeonLime
                ),
                start = Offset(14f, 12f),
                end = Offset(86f, 88f)
            )
            drawPath(
                path = catHead,
                brush = rimBrush,
                style = Stroke(
                    width = if (isDark) 3.4f else 2.8f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )

            // Luminous tilted oval eyes
            rotate(degrees = 10f, pivot = Offset(38f, 58f)) {
                drawOval(
                    color = Color(0xFFFAFAFC),
                    topLeft = Offset(30.5f, 45f),
                    size = Size(14.5f, 25f)
                )
            }
            rotate(degrees = 10f, pivot = Offset(62f, 60f)) {
                drawOval(
                    color = Color(0xFFFAFAFC),
                    topLeft = Offset(54.5f, 47f),
                    size = Size(14.5f, 25f)
                )
            }
        }
    }
}
