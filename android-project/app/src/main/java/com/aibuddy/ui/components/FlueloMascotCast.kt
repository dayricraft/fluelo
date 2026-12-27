package com.aibuddy.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aibuddy.ui.theme.NeonLime
import com.aibuddy.ui.theme.SoftPurple

enum class MascotId(
    val id: String,
    val displayName: String,
    val roleId: String,
    val roleEn: String,
    val badgeBg: Color
) {
    BRAM("bram", "Bram", "Mentor Kalem", "Calm Mentor", Color(0xFF3A2D18)),
    PIP("pip", "Pip", "Maskot Energik", "Energetic Bird", Color(0xFF12323A)),
    MINA("mina", "Mina", "Sesepuh Cerdas", "Sharp Elder", Color(0xFF14352B)),
    TARIQ("tariq", "Tariq", "Sahabat Hangat", "Warm Friend", Color(0xFF3A231B)),
    NADIA("nadia", "Nadia", "Percaya Diri", "Confident Lead", Color(0xFF163434)),
    ROCCO("rocco", "Rocco", "Pelatih Semangat", "Energetic Coach", Color(0xFF1A2844)),
    KIKI("kiki", "Kiki", "Ceria & Lincah", "Playful Kid", Color(0xFF3B1E28)),
    SAFA("safa", "Safa", "Optimis & Ramah", "Optimistic Friend", Color(0xFF382F16)),
    VEX("vex", "Vex", "Santai & Keren", "Chill Teen", Color(0xFF1D2C33)),
    KAI("kai", "Kai", "Pengelana Bebas", "Free Wanderer", Color(0xFF213022)),
    BRUNO("bruno", "Bruno", "Seniman Ekspresif", "Art Critic", Color(0xFF361D2E));

    companion object {
        fun fromId(raw: String?): MascotId? = entries.firstOrNull { it.id.equals(raw, ignoreCase = true) }
    }
}

enum class MascotExpression {
    NORMAL,
    HAPPY,
    SURPRISED,
    FOCUS
}

/**
 * Renders any of the 11 owner-designed geometric vector mascots natively in Compose Canvas
 * using the canonical 200x240 coordinate space and live facial expression layers.
 */
@Composable
fun FlueloMascotCharacter(
    mascot: MascotId,
    modifier: Modifier = Modifier,
    expression: MascotExpression = MascotExpression.NORMAL,
    showShadow: Boolean = true,
    isDarkSurface: Boolean = true
) {
    Canvas(modifier = modifier) {
        val scale = minOf(size.width / 200f, size.height / 240f)
        val dx = (size.width - 200f * scale) / 2f
        val dy = (size.height - 240f * scale) / 2f

        withTransform({
            translate(left = dx, top = dy)
            scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
        }) {
            val shadowColor = if (isDarkSurface) Color(0x3894A3B8) else Color(0xFFE5E7EB)
            when (mascot) {
                MascotId.BRAM -> drawBram(expression, showShadow, shadowColor)
                MascotId.PIP -> drawPip(expression, showShadow, shadowColor)
                MascotId.MINA -> drawMina(expression, showShadow, shadowColor)
                MascotId.TARIQ -> drawTariq(expression, showShadow, shadowColor)
                MascotId.NADIA -> drawNadia(expression, showShadow, shadowColor)
                MascotId.ROCCO -> drawRocco(expression, showShadow, shadowColor)
                MascotId.KIKI -> drawKiki(expression, showShadow, shadowColor)
                MascotId.SAFA -> drawSafa(expression, showShadow, shadowColor)
                MascotId.VEX -> drawVex(expression, showShadow, shadowColor)
                MascotId.KAI -> drawKai(expression, showShadow, shadowColor)
                MascotId.BRUNO -> drawBruno(expression, showShadow, shadowColor)
            }
        }
    }
}

/**
 * Circular avatar showing either a chosen vector mascot (cropped neatly to head & shoulders)
 * or crisp initials when no mascot is selected.
 */
@Composable
fun UserProfileAvatar(
    userName: String,
    mascotId: String?,
    size: Dp = 64.dp,
    expression: MascotExpression = MascotExpression.NORMAL,
    modifier: Modifier = Modifier,
    borderColor: Color = SoftPurple.copy(alpha = 0.5f)
) {
    val mascot = MascotId.fromId(mascotId)
    val initials = computeInitials(userName)

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                if (mascot != null) {
                    Brush.verticalGradient(listOf(mascot.badgeBg, Color(0xFF15151A)))
                } else {
                    Brush.linearGradient(listOf(NeonLime, Color(0xFFA6DA1E)))
                }
            )
            .border(width = 2.dp, color = borderColor, shape = CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (mascot != null) {
            FlueloMascotCharacter(
                mascot = mascot,
                expression = expression,
                showShadow = false,
                modifier = Modifier
                    .size(size * 1.45f)
                    .offset(y = size * 0.22f)
            )
        } else {
            Text(
                text = initials,
                color = Color(0xFF09090B),
                fontSize = (size.value * 0.36f).sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

fun computeInitials(name: String): String {
    val parts = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    return when {
        parts.isEmpty() -> "FL"
        parts.size == 1 -> parts[0].take(2).uppercase()
        else -> "${parts.first().first()}${parts.last().first()}".uppercase()
    }
}

/**
 * Extracts a short single-word greeting name (last name when full name has multiple words,
 * e.g. "Ahmad Hariri" -> "Hariri"; single word stays as-is).
 */
fun computeGreetingName(fullName: String): String {
    val parts = fullName.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    return when {
        parts.isEmpty() -> "Teman"
        parts.size == 1 -> parts[0]
        else -> parts.last()
    }
}

// ============================================================================
// SHARED EXPRESSION LAYER
// ============================================================================

private fun DrawScope.drawExpressionOverlay(
    cx: Float,
    cy: Float,
    expression: MascotExpression,
    eyeGap: Float = 13f,
    eyeR: Float = 6f,
    pupilR: Float = 3f,
    browColor: Color = Color(0xFF1E293B),
    mouthColor: Color = Color(0xFF7F1D1D),
    skinColor: Color = Color(0xFFFCD5B5),
    mouthOffset: Float = 16f
) {
    val lx = cx - eyeGap
    val rx = cx + eyeGap
    val mouthY = cy + mouthOffset

    when (expression) {
        MascotExpression.HAPPY -> {
            val leftEye = Path().apply {
                moveTo(lx - 6f, cy + 1f)
                quadraticTo(lx, cy - 7f, lx + 6f, cy + 1f)
            }
            val rightEye = Path().apply {
                moveTo(rx - 6f, cy + 1f)
                quadraticTo(rx, cy - 7f, rx + 6f, cy + 1f)
            }
            drawPath(leftEye, browColor, style = Stroke(3.5f, cap = StrokeCap.Round))
            drawPath(rightEye, browColor, style = Stroke(3.5f, cap = StrokeCap.Round))
            drawCircle(Color(0x73FB7185), radius = 4.2f, center = Offset(lx - 7f, cy + 7f))
            drawCircle(Color(0x73FB7185), radius = 4.2f, center = Offset(rx + 7f, cy + 7f))

            val smile = Path().apply {
                moveTo(cx - 9f, mouthY - 2f)
                quadraticTo(cx, mouthY + 11f, cx + 9f, mouthY - 2f)
                close()
            }
            drawPath(smile, mouthColor)
        }
        MascotExpression.SURPRISED -> {
            drawCircle(Color.White, radius = eyeR + 1.2f, center = Offset(lx, cy))
            drawCircle(Color.White, radius = eyeR + 1.2f, center = Offset(rx, cy))
            drawCircle(Color(0xFF0F172A), radius = (pupilR - 0.5f).coerceAtLeast(1.8f), center = Offset(lx, cy))
            drawCircle(Color(0xFF0F172A), radius = (pupilR - 0.5f).coerceAtLeast(1.8f), center = Offset(rx, cy))
            drawCircle(Color.White, radius = 1.5f, center = Offset(lx - 2f, cy - 2f))
            drawCircle(Color.White, radius = 1.5f, center = Offset(rx - 2f, cy - 2f))

            val lb = Path().apply {
                moveTo(lx - 5f, cy - 11f)
                quadraticTo(lx, cy - 15f, lx + 5f, cy - 11f)
            }
            val rb = Path().apply {
                moveTo(rx - 5f, cy - 11f)
                quadraticTo(rx, cy - 15f, rx + 5f, cy - 11f)
            }
            drawPath(lb, browColor, style = Stroke(3f, cap = StrokeCap.Round))
            drawPath(rb, browColor, style = Stroke(3f, cap = StrokeCap.Round))
            drawOval(mouthColor, topLeft = Offset(cx - 5.5f, mouthY - 5f), size = Size(11f, 14f))
        }
        MascotExpression.FOCUS -> {
            drawCircle(Color.White, radius = eyeR, center = Offset(lx, cy))
            drawCircle(Color.White, radius = eyeR, center = Offset(rx, cy))
            drawCircle(Color(0xFF0F172A), radius = pupilR, center = Offset(lx + 1.5f, cy))
            drawCircle(Color(0xFF0F172A), radius = pupilR, center = Offset(rx + 1.5f, cy))
            drawRect(skinColor, topLeft = Offset(lx - eyeR - 1f, cy - eyeR - 1f), size = Size(eyeR * 2f + 2f, eyeR * 0.75f))
            drawRect(skinColor, topLeft = Offset(rx - eyeR - 1f, cy - eyeR - 1f), size = Size(eyeR * 2f + 2f, eyeR * 0.75f))
            drawLine(browColor, Offset(lx - 6f, cy - 8f), Offset(lx + 6f, cy - 6f), strokeWidth = 3.2f, cap = StrokeCap.Round)
            drawLine(browColor, Offset(rx - 6f, cy - 6f), Offset(rx + 6f, cy - 8f), strokeWidth = 3.2f, cap = StrokeCap.Round)
            drawLine(browColor, Offset(cx - 6f, mouthY + 1f), Offset(cx + 6f, mouthY + 1f), strokeWidth = 3.2f, cap = StrokeCap.Round)
        }
        MascotExpression.NORMAL -> Unit
    }
}

// ============================================================================
// 1. BRAM — Warm Caramel Capybara with Marigold Scarf
// ============================================================================
private fun DrawScope.drawBram(expr: MascotExpression, showShadow: Boolean, shadowColor: Color) {
    if (showShadow) {
        drawOval(shadowColor, Offset(52f, 210f), Size(96f, 16f))
    }
    // Feet
    drawRoundRect(Color(0xFF5C3A21), Offset(70f, 202f), Size(22f, 14f), CornerRadius(7f))
    drawRoundRect(Color(0xFF5C3A21), Offset(108f, 202f), Size(22f, 14f), CornerRadius(7f))
    // Torso
    val torso = Path().apply {
        moveTo(64f, 82f)
        cubicTo(64f, 46f, 80f, 38f, 100f, 38f)
        cubicTo(120f, 38f, 136f, 46f, 136f, 82f)
        lineTo(144f, 178f)
        cubicTo(144f, 198f, 130f, 208f, 100f, 208f)
        cubicTo(70f, 208f, 56f, 198f, 56f, 178f)
        close()
    }
    drawPath(torso, Color(0xFFC2855A))
    drawOval(Color(0xFFD9A57C), Offset(72f, 128f), Size(56f, 68f))
    // Arms
    val leftArm = Path().apply {
        moveTo(62f, 128f)
        cubicTo(52f, 142f, 54f, 162f, 64f, 168f)
    }
    val rightArm = Path().apply {
        moveTo(138f, 128f)
        cubicTo(148f, 142f, 146f, 162f, 136f, 168f)
    }
    drawPath(leftArm, Color(0xFFA66B43), style = Stroke(14f, cap = StrokeCap.Round))
    drawPath(rightArm, Color(0xFFA66B43), style = Stroke(14f, cap = StrokeCap.Round))
    // Ears
    drawCircle(Color(0xFFA66B43), 10f, Offset(72f, 48f))
    drawCircle(Color(0xFFE6B89C), 5f, Offset(72f, 48f))
    drawCircle(Color(0xFFA66B43), 10f, Offset(128f, 48f))
    drawCircle(Color(0xFFE6B89C), 5f, Offset(128f, 48f))
    // Eyes
    if (expr == MascotExpression.NORMAL) {
        drawCircle(Color.White, 6f, Offset(86f, 74f))
        drawCircle(Color.White, 6f, Offset(114f, 74f))
        drawCircle(Color(0xFF1E293B), 3f, Offset(87f, 75f))
        drawCircle(Color(0xFF1E293B), 3f, Offset(113f, 75f))
        drawRoundRect(Color(0xFFA66B43), Offset(79f, 67f), Size(14f, 5.5f), CornerRadius(2f))
        drawRoundRect(Color(0xFFA66B43), Offset(107f, 67f), Size(14f, 5.5f), CornerRadius(2f))
    } else {
        drawExpressionOverlay(100f, 74f, expr, eyeGap = 14f, eyeR = 6f, browColor = Color(0xFF4A2E1B), skinColor = Color(0xFFC2855A), mouthOffset = 22f)
    }
    // Snout
    drawRoundRect(Color(0xFF6D452C), Offset(84f, 84f), Size(32f, 24f), CornerRadius(11f))
    drawCircle(Color(0xFF3B2314), 2.2f, Offset(93f, 93f))
    drawCircle(Color(0xFF3B2314), 2.2f, Offset(107f, 93f))
    val snoutSmile = Path().apply {
        moveTo(96f, 101f)
        quadraticTo(100f, 105f, 104f, 101f)
    }
    drawPath(snoutSmile, Color(0xFF3B2314), style = Stroke(2.4f, cap = StrokeCap.Round))
    // Marigold scarf
    drawRoundRect(Color(0xFFE09F00), Offset(64f, 114f), Size(22f, 44f), CornerRadius(9f))
    drawRect(Color(0xFFFB8500), Offset(64f, 144f), Size(22f, 5f))
    drawRoundRect(Color(0xFFFFB703), Offset(55f, 108f), Size(90f, 24f), CornerRadius(12f))
    drawRect(Color(0x73FB8500), Offset(86f, 108f), Size(8f, 24f))
    drawRect(Color(0x73FB8500), Offset(108f, 108f), Size(8f, 24f))
}

// ============================================================================
// 2. PIP — Electric-Turquoise Songbird with Coral Crest
// ============================================================================
private fun DrawScope.drawPip(expr: MascotExpression, showShadow: Boolean, shadowColor: Color) {
    if (showShadow) {
        drawOval(shadowColor, Offset(62f, 211f), Size(76f, 14f))
    }
    rotate(-10f, Offset(86f, 201f)) {
        drawRoundRect(Color(0xFFFF6B4A), Offset(78f, 196f), Size(16f, 10f), CornerRadius(5f))
    }
    rotate(10f, Offset(114f, 201f)) {
        drawRoundRect(Color(0xFFFF6B4A), Offset(106f, 196f), Size(16f, 10f), CornerRadius(5f))
    }
    val leftWing = Path().apply {
        moveTo(52f, 132f)
        cubicTo(34f, 140f, 34f, 166f, 56f, 168f)
        cubicTo(64f, 168f, 68f, 156f, 66f, 140f)
        close()
    }
    val rightWing = Path().apply {
        moveTo(148f, 132f)
        cubicTo(166f, 140f, 166f, 166f, 144f, 168f)
        cubicTo(136f, 168f, 132f, 156f, 134f, 140f)
        close()
    }
    drawPath(leftWing, Color(0xFF0EA5E9))
    drawPath(rightWing, Color(0xFF0EA5E9))
    val body = Path().apply {
        moveTo(52f, 126f)
        cubicTo(52f, 84f, 74f, 74f, 100f, 74f)
        cubicTo(126f, 74f, 148f, 84f, 148f, 126f)
        cubicTo(148f, 168f, 130f, 188f, 100f, 188f)
        cubicTo(70f, 188f, 52f, 168f, 52f, 126f)
        close()
    }
    drawPath(body, Color(0xFF00C2D1))
    drawOval(Color(0xFF7CE8F0), Offset(70f, 132f), Size(60f, 48f))
    val crest = Path().apply {
        moveTo(94f, 76f)
        cubicTo(88f, 54f, 102f, 48f, 106f, 66f)
        cubicTo(112f, 52f, 122f, 60f, 112f, 78f)
        close()
    }
    drawPath(crest, Color(0xFFFF6B4A))
    if (expr == MascotExpression.NORMAL) {
        drawCircle(Color.White, 14f, Offset(82f, 118f))
        drawCircle(Color.White, 14f, Offset(118f, 118f))
        drawCircle(Color(0xFF0F172A), 6.8f, Offset(84f, 118f))
        drawCircle(Color(0xFF0F172A), 6.8f, Offset(116f, 118f))
        drawCircle(Color.White, 2.8f, Offset(81f, 114f))
        drawCircle(Color.White, 2.8f, Offset(113f, 114f))
    } else {
        drawExpressionOverlay(100f, 118f, expr, eyeGap = 18f, eyeR = 12f, pupilR = 5.5f, browColor = Color(0xFF0E7490), skinColor = Color(0xFF00C2D1), mouthOffset = 18f)
    }
    val beak = Path().apply {
        moveTo(92f, 128f)
        lineTo(108f, 128f)
        lineTo(100f, 143f)
        close()
    }
    drawPath(beak, Color(0xFFFFC800))
}

// ============================================================================
// 3. MINA — Spunky Silver-Haired Grandmother
// ============================================================================
private fun DrawScope.drawMina(expr: MascotExpression, showShadow: Boolean, shadowColor: Color) {
    if (showShadow) {
        drawOval(shadowColor, Offset(56f, 210.5f), Size(88f, 15f))
    }
    drawRoundRect(Color(0xFFF43F5E), Offset(74f, 204f), Size(22f, 11f), CornerRadius(5.5f))
    drawRoundRect(Color(0xFFF43F5E), Offset(104f, 204f), Size(22f, 11f), CornerRadius(5.5f))
    drawLine(Color(0xFF00B894), Offset(132f, 146f), Offset(166f, 138f), strokeWidth = 18f, cap = StrokeCap.Round)
    drawCircle(Color(0xFFFAD3B2), 8f, Offset(170f, 137f))
    drawLine(Color(0xFF008F72), Offset(68f, 148f), Offset(56f, 172f), strokeWidth = 17f, cap = StrokeCap.Round)
    drawCircle(Color(0xFFFAD3B2), 7.5f, Offset(55f, 175f))
    val tunic = Path().apply {
        moveTo(68f, 130f)
        cubicTo(68f, 122f, 132f, 122f, 132f, 130f)
        lineTo(142f, 198f)
        cubicTo(142f, 204f, 134f, 206f, 100f, 206f)
        cubicTo(66f, 206f, 58f, 204f, 58f, 198f)
        close()
    }
    drawPath(tunic, Color(0xFF00B894))
    val collar = Path().apply {
        moveTo(84f, 126f)
        quadraticTo(92f, 138f, 100f, 130f)
        quadraticTo(108f, 138f, 116f, 126f)
        close()
    }
    drawPath(collar, Color.White)
    // Hair
    drawCircle(Color(0xFF94A3B8), 18f, Offset(100f, 52f))
    drawCircle(Color(0xFFCBD5E1), 22f, Offset(70f, 84f))
    drawCircle(Color(0xFFCBD5E1), 22f, Offset(130f, 84f))
    drawCircle(Color(0xFFCBD5E1), 30f, Offset(100f, 70f))
    drawRoundRect(Color(0xFFFAD3B2), Offset(72f, 66f), Size(56f, 58f), CornerRadius(26f))
    val bangs = Path().apply {
        moveTo(72f, 78f)
        cubicTo(78f, 64f, 122f, 64f, 128f, 78f)
        cubicTo(118f, 72f, 82f, 72f, 72f, 78f)
        close()
    }
    drawPath(bangs, Color(0xFFCBD5E1))
    if (expr == MascotExpression.NORMAL) {
        drawCircle(Color.White, 5.5f, Offset(87f, 92f))
        drawCircle(Color.White, 5.5f, Offset(113f, 92f))
        drawCircle(Color(0xFF0F172A), 2.8f, Offset(88f, 92f))
        drawCircle(Color(0xFF0F172A), 2.8f, Offset(112f, 92f))
        val mouth = Path().apply {
            moveTo(91f, 106f)
            quadraticTo(100f, 102f, 109f, 106f)
            quadraticTo(109f, 116f, 100f, 116f)
            quadraticTo(91f, 116f, 91f, 106f)
            close()
        }
        drawPath(mouth, Color(0xFF991B1B))
    } else {
        drawExpressionOverlay(100f, 92f, expr, eyeGap = 13f, eyeR = 5.5f, browColor = Color(0xFF475569), skinColor = Color(0xFFFAD3B2), mouthOffset = 16f)
    }
    // Crimson glasses
    drawCircle(Color(0x33FFFFFF), 11f, Offset(87f, 92f))
    drawCircle(Color(0x33FFFFFF), 11f, Offset(113f, 92f))
    drawCircle(Color(0xFFE11D48), 11f, Offset(87f, 92f), style = Stroke(3.2f))
    drawCircle(Color(0xFFE11D48), 11f, Offset(113f, 92f), style = Stroke(3.2f))
    drawLine(Color(0xFFE11D48), Offset(98f, 92f), Offset(102f, 92f), strokeWidth = 3.2f)
}

// ============================================================================
// 4. TARIQ — Friendly Bearded Mentor with Terracotta Beanie
// ============================================================================
private fun DrawScope.drawTariq(expr: MascotExpression, showShadow: Boolean, shadowColor: Color) {
    if (showShadow) {
        drawOval(shadowColor, Offset(60f, 211f), Size(80f, 14f))
    }
    val pants = Path().apply {
        moveTo(74f, 166f); lineTo(126f, 166f); lineTo(116f, 206f); lineTo(84f, 206f); close()
    }
    drawPath(pants, Color(0xFF1E3A8A))
    drawRoundRect(Color(0xFF78350F), Offset(80f, 204f), Size(18f, 11f), CornerRadius(5.5f))
    drawRoundRect(Color(0xFF78350F), Offset(102f, 204f), Size(18f, 11f), CornerRadius(5.5f))
    drawRoundRect(Color(0xFF0F766E), Offset(60f, 118f), Size(80f, 58f), CornerRadius(28f))
    drawRoundRect(Color(0xFFF59E0B), Offset(76f, 124f), Size(48f, 54f), CornerRadius(10f))
    drawRoundRect(Color(0x80D97706), Offset(86f, 150f), Size(28f, 16f), CornerRadius(5f))
    drawCircle(Color(0xFFC67D4B), 8f, Offset(94f, 150f))
    drawCircle(Color(0xFFB56E3E), 8f, Offset(106f, 150f))
    drawRoundRect(Color(0xFFC67D4B), Offset(72f, 56f), Size(56f, 62f), CornerRadius(28f))
    val beard = Path().apply {
        moveTo(71f, 88f)
        cubicTo(71f, 114f, 82f, 126f, 100f, 126f)
        cubicTo(118f, 126f, 129f, 114f, 129f, 88f)
        cubicTo(120f, 94f, 112f, 92f, 100f, 92f)
        cubicTo(88f, 92f, 80f, 94f, 71f, 88f)
        close()
    }
    drawPath(beard, Color(0xFF1F2937))
    if (expr == MascotExpression.NORMAL) {
        drawCircle(Color.White, 5.5f, Offset(88f, 82f))
        drawCircle(Color.White, 5.5f, Offset(112f, 82f))
        drawCircle(Color(0xFF0F172A), 2.8f, Offset(88f, 82f))
        drawCircle(Color(0xFF0F172A), 2.8f, Offset(112f, 82f))
        val smile = Path().apply {
            moveTo(91f, 98f); quadraticTo(100f, 107f, 109f, 98f); close()
        }
        drawPath(smile, Color.White)
    } else {
        drawExpressionOverlay(100f, 82f, expr, eyeGap = 12f, eyeR = 5.5f, browColor = Color(0xFF1F2937), skinColor = Color(0xFFC67D4B), mouthOffset = 17f)
    }
    // Beanie
    val beanie = Path().apply {
        moveTo(68f, 72f); cubicTo(68f, 44f, 132f, 44f, 132f, 72f); close()
    }
    drawPath(beanie, Color(0xFFE76F51))
    drawRoundRect(Color(0xFFD65A3E), Offset(66f, 64f), Size(68f, 12f), CornerRadius(6f))
    drawCircle(Color(0xFFE76F51), 6f, Offset(100f, 44f))
}

// ============================================================================
// 5. NADIA — Confident Young Woman with Space-Buns
// ============================================================================
private fun DrawScope.drawNadia(expr: MascotExpression, showShadow: Boolean, shadowColor: Color) {
    if (showShadow) {
        drawOval(shadowColor, Offset(62f, 211f), Size(76f, 14f))
    }
    val leftLeg = Path().apply { moveTo(80f, 156f); lineTo(98f, 156f); lineTo(94f, 206f); lineTo(74f, 206f); close() }
    val rightLeg = Path().apply { moveTo(102f, 156f); lineTo(120f, 156f); lineTo(126f, 206f); lineTo(106f, 206f); close() }
    drawPath(leftLeg, Color(0xFF2B4C7E))
    drawPath(rightLeg, Color(0xFF2B4C7E))
    drawRoundRect(Color(0xFFFACC15), Offset(70f, 204f), Size(22f, 10f), CornerRadius(5f))
    drawRoundRect(Color(0xFFFACC15), Offset(108f, 204f), Size(22f, 10f), CornerRadius(5f))
    val hipArm = Path().apply { moveTo(118f, 124f); lineTo(138f, 144f); lineTo(120f, 158f) }
    drawPath(hipArm, Color(0xFF8D5524), style = Stroke(11f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawLine(Color(0xFF8D5524), Offset(82f, 124f), Offset(68f, 154f), strokeWidth = 11f, cap = StrokeCap.Round)
    drawRoundRect(Color.White, Offset(80f, 118f), Size(40f, 42f), CornerRadius(14f))
    drawRect(Color(0xFF2EC4B6), Offset(78f, 118f), Size(16f, 32f))
    drawRect(Color(0xFF2EC4B6), Offset(106f, 118f), Size(16f, 32f))
    drawRoundRect(Color(0xFF2B4C7E), Offset(78f, 148f), Size(44f, 8f), CornerRadius(3f))
    // Space-buns & ribbons
    drawCircle(Color(0xFF231F20), 16f, Offset(68f, 52f))
    drawCircle(Color(0xFF231F20), 16f, Offset(132f, 52f))
    rotate(-35f, Offset(72f, 63f)) {
        drawRoundRect(Color(0xFFFF5D73), Offset(64f, 61f), Size(16f, 5f), CornerRadius(2.5f))
    }
    rotate(35f, Offset(128f, 63f)) {
        drawRoundRect(Color(0xFFFF5D73), Offset(120f, 61f), Size(16f, 5f), CornerRadius(2.5f))
    }
    drawRoundRect(Color(0xFF8D5524), Offset(74f, 56f), Size(52f, 58f), CornerRadius(24f))
    val hairline = Path().apply {
        moveTo(74f, 74f); cubicTo(80f, 56f, 120f, 56f, 126f, 74f); cubicTo(116f, 64f, 84f, 64f, 74f, 74f); close()
    }
    drawPath(hairline, Color(0xFF231F20))
    if (expr == MascotExpression.NORMAL) {
        drawCircle(Color.White, 5.5f, Offset(88f, 84f))
        drawCircle(Color.White, 5.5f, Offset(112f, 84f))
        drawCircle(Color(0xFF0F172A), 2.8f, Offset(89f, 84f))
        drawCircle(Color(0xFF0F172A), 2.8f, Offset(113f, 84f))
        drawLine(Color(0xFF231F20), Offset(82f, 75f), Offset(94f, 75f), strokeWidth = 2.8f, cap = StrokeCap.Round)
        val smirk = Path().apply { moveTo(95f, 100f); quadraticTo(103f, 103f, 108f, 97f) }
        drawPath(smirk, Color(0xFF451A03), style = Stroke(2.8f, cap = StrokeCap.Round))
    } else {
        drawExpressionOverlay(100f, 84f, expr, eyeGap = 12f, eyeR = 5.5f, browColor = Color(0xFF231F20), skinColor = Color(0xFF8D5524), mouthOffset = 16f)
    }
}

// ============================================================================
// 6. ROCCO — Athletic Coach with Neon-Lime Sweatband
// ============================================================================
private fun DrawScope.drawRocco(expr: MascotExpression, showShadow: Boolean, shadowColor: Color) {
    if (showShadow) {
        drawOval(shadowColor, Offset(54f, 210.5f), Size(92f, 15f))
    }
    drawRoundRect(Color(0xFFFDBA94), Offset(78f, 176f), Size(15f, 30f), CornerRadius(7.5f))
    drawRoundRect(Color(0xFFFDBA94), Offset(107f, 176f), Size(15f, 30f), CornerRadius(7.5f))
    drawRoundRect(NeonLime, Offset(72f, 202f), Size(24f, 12f), CornerRadius(6f))
    drawRoundRect(NeonLime, Offset(104f, 202f), Size(24f, 12f), CornerRadius(6f))
    drawRoundRect(Color.White, Offset(74f, 210f), Size(20f, 4f), CornerRadius(2f))
    drawRoundRect(Color.White, Offset(106f, 210f), Size(20f, 4f), CornerRadius(2f))
    drawRoundRect(Color(0xFF1E3A8A), Offset(70f, 162f), Size(60f, 24f), CornerRadius(10f))
    drawRoundRect(Color(0xFF2563EB), Offset(58f, 112f), Size(84f, 58f), CornerRadius(18f))
    drawLine(Color.White, Offset(100f, 112f), Offset(100f, 170f), strokeWidth = 4f)
    val leftArm = Path().apply { moveTo(58f, 128f); lineTo(42f, 142f); lineTo(56f, 154f) }
    val rightArm = Path().apply { moveTo(142f, 128f); lineTo(158f, 142f); lineTo(144f, 154f) }
    drawPath(leftArm, Color(0xFF2563EB), style = Stroke(18f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(rightArm, Color(0xFF2563EB), style = Stroke(18f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawCircle(Color(0xFFFDBA94), 10f, Offset(58f, 154f))
    drawCircle(Color(0xFFFDBA94), 10f, Offset(142f, 154f))
    val hair = Path().apply {
        moveTo(68f, 64f); cubicTo(66f, 40f, 94f, 34f, 110f, 42f); cubicTo(122f, 36f, 134f, 48f, 132f, 66f); close()
    }
    drawPath(hair, Color(0xFFF97316))
    drawRoundRect(Color(0xFFFDBA94), Offset(70f, 58f), Size(60f, 56f), CornerRadius(18f))
    if (expr == MascotExpression.NORMAL) {
        drawCircle(Color.White, 6f, Offset(87f, 82f))
        drawCircle(Color.White, 6f, Offset(113f, 82f))
        drawCircle(Color(0xFF0F172A), 3f, Offset(87f, 82f))
        drawCircle(Color(0xFF0F172A), 3f, Offset(113f, 82f))
        val grin = Path().apply { moveTo(88f, 96f); quadraticTo(100f, 109f, 112f, 96f); close() }
        drawPath(grin, Color.White)
    } else {
        drawExpressionOverlay(100f, 82f, expr, eyeGap = 13f, eyeR = 6f, browColor = Color(0xFFC2410C), skinColor = Color(0xFFFDBA94), mouthOffset = 16f)
    }
    drawRoundRect(NeonLime, Offset(68f, 60f), Size(64f, 11f), CornerRadius(5.5f))
}

// ============================================================================
// 7. KIKI — Playful Kid with Cap, Boba Cup & Hover-Scooter
// ============================================================================
private fun DrawScope.drawKiki(expr: MascotExpression, showShadow: Boolean, shadowColor: Color) {
    if (showShadow) {
        drawOval(shadowColor, Offset(56f, 211f), Size(88f, 14f))
    }
    drawCircle(Color(0xFFFACC15), 7f, Offset(76f, 204f))
    drawCircle(Color(0xFFFACC15), 7f, Offset(124f, 204f))
    drawRoundRect(Color(0xFF2EC4B6), Offset(60f, 192f), Size(80f, 12f), CornerRadius(6f))
    drawRoundRect(Color(0xFFFF595E), Offset(74f, 195f), Size(52f, 5f), CornerRadius(2.5f))
    drawRoundRect(Color(0xFF2563EB), Offset(80f, 154f), Size(40f, 18f), CornerRadius(7f))
    drawRoundRect(Color(0xFF1E293B), Offset(78f, 176f), Size(14f, 8f), CornerRadius(4f))
    drawRoundRect(Color(0xFF1E293B), Offset(108f, 176f), Size(14f, 8f), CornerRadius(4f))
    drawRoundRect(Color(0xFFFF595E), Offset(74f, 118f), Size(52f, 42f), CornerRadius(16f))
    drawLine(Color(0xFFFF595E), Offset(74f, 132f), Offset(54f, 128f), strokeWidth = 12f, cap = StrokeCap.Round)
    // Boba cup
    drawLine(Color.White, Offset(48f, 98f), Offset(52f, 112f), strokeWidth = 3f, cap = StrokeCap.Round)
    val cup = Path().apply { moveTo(40f, 112f); lineTo(58f, 112f); lineTo(55f, 138f); lineTo(43f, 138f); close() }
    drawPath(cup, Color(0xFFA855F7))
    drawRoundRect(Color(0xFFE9D5FF), Offset(38f, 110f), Size(22f, 5f), CornerRadius(2.5f))
    // Head & cap
    drawRoundRect(Color(0xFFFCD5B5), Offset(74f, 72f), Size(52f, 48f), CornerRadius(20f))
    val cap = Path().apply { moveTo(74f, 84f); cubicTo(74f, 62f, 126f, 62f, 126f, 84f); close() }
    drawPath(cap, Color(0xFFFACC15))
    drawRoundRect(Color(0xFFEAB308), Offset(112f, 76f), Size(24f, 8f), CornerRadius(4f))
    drawCircle(Color(0xFF92400E), 6f, Offset(78f, 76f))
    if (expr == MascotExpression.NORMAL) {
        drawCircle(Color.White, 5f, Offset(89f, 96f))
        drawCircle(Color.White, 5f, Offset(111f, 96f))
        drawCircle(Color(0xFF0F172A), 2.5f, Offset(90f, 96f))
        drawCircle(Color(0xFF0F172A), 2.5f, Offset(112f, 96f))
        val smile = Path().apply { moveTo(95f, 107f); quadraticTo(100f, 112f, 105f, 107f) }
        drawPath(smile, Color(0xFF7C2D12), style = Stroke(2.5f, cap = StrokeCap.Round))
    } else {
        drawExpressionOverlay(100f, 96f, expr, eyeGap = 11f, eyeR = 5f, pupilR = 2.5f, browColor = Color(0xFF7C2D12), skinColor = Color(0xFFFCD5B5), mouthOffset = 13f)
    }
}

// ============================================================================
// 8. SAFA — Bubbly Optimistic Girl with Buttercup Hijab
// ============================================================================
private fun DrawScope.drawSafa(expr: MascotExpression, showShadow: Boolean, shadowColor: Color) {
    if (showShadow) {
        drawOval(shadowColor, Offset(66f, 211.5f), Size(68f, 13f))
    }
    val backLeg = Path().apply { moveTo(96f, 164f); lineTo(74f, 176f); lineTo(64f, 156f) }
    drawPath(backLeg, Color(0xFFFB7185), style = Stroke(18f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawLine(Color(0xFFFB7185), Offset(104f, 162f), Offset(106f, 204f), strokeWidth = 18f, cap = StrokeCap.Round)
    drawRoundRect(Color(0xFFF43F5E), Offset(98f, 204f), Size(20f, 10f), CornerRadius(5f))
    val top = Path().apply {
        moveTo(82f, 122f); cubicTo(82f, 114f, 118f, 114f, 118f, 122f); lineTo(124f, 164f); lineTo(76f, 164f); close()
    }
    drawPath(top, Color(0xFF7C5CFF))
    val arm = Path().apply { moveTo(114f, 132f); lineTo(128f, 116f); lineTo(118f, 106f) }
    drawPath(arm, Color(0xFF7C5CFF), style = Stroke(12f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawCircle(Color(0xFFDDA174), 7f, Offset(117f, 105f))
    // Hijab & face
    drawCircle(Color(0xFFFFD166), 34f, Offset(100f, 84f))
    val hijabDrape = Path().apply {
        moveTo(70f, 96f); cubicTo(66f, 124f, 84f, 130f, 100f, 130f); cubicTo(116f, 130f, 134f, 124f, 130f, 96f); close()
    }
    drawPath(hijabDrape, Color(0xFFFFD166))
    drawCircle(Color(0xFFF59E0B), 25f, Offset(100f, 86f))
    drawCircle(Color(0xFFDDA174), 22f, Offset(100f, 88f))
    if (expr == MascotExpression.NORMAL) {
        drawCircle(Color.White, 6.2f, Offset(89f, 86f))
        drawCircle(Color.White, 6.2f, Offset(111f, 86f))
        drawCircle(Color(0xFF0F172A), 3.6f, Offset(89f, 86f))
        drawCircle(Color(0xFF0F172A), 3.6f, Offset(111f, 86f))
        drawCircle(Color.White, 1.8f, Offset(87f, 84f))
        drawCircle(Color.White, 1.8f, Offset(109f, 84f))
        val laugh = Path().apply { moveTo(93f, 99f); quadraticTo(100f, 110f, 107f, 99f); close() }
        drawPath(laugh, Color(0xFF991B1B))
    } else {
        drawExpressionOverlay(100f, 86f, expr, eyeGap = 11f, eyeR = 6f, browColor = Color(0xFF451A03), skinColor = Color(0xFFDDA174), mouthOffset = 15f)
    }
}

// ============================================================================
// 9. VEX — Deadpan Cyber-Alt Teen
// ============================================================================
private fun DrawScope.drawVex(expr: MascotExpression, showShadow: Boolean, shadowColor: Color) {
    if (showShadow) {
        drawOval(shadowColor, Offset(66f, 211.5f), Size(68f, 13f))
    }
    drawRoundRect(Color(0xFF1E293B), Offset(86f, 164f), Size(11f, 40f), CornerRadius(5.5f))
    drawRoundRect(Color(0xFF1E293B), Offset(103f, 164f), Size(11f, 40f), CornerRadius(5.5f))
    drawRoundRect(Color(0xFF0F172A), Offset(82f, 200f), Size(17f, 14f), CornerRadius(4f))
    drawRoundRect(Color(0xFF0F172A), Offset(101f, 200f), Size(17f, 14f), CornerRadius(4f))
    val sweater = Path().apply {
        moveTo(76f, 118f); cubicTo(76f, 112f, 124f, 112f, 124f, 118f); lineTo(130f, 172f); lineTo(70f, 172f); close()
    }
    drawPath(sweater, Color(0xFF334155))
    drawRoundRect(Color(0xFF1E293B), Offset(72f, 138f), Size(56f, 14f), CornerRadius(7f))
    // Hair back & face
    val hairBack = Path().apply {
        moveTo(66f, 84f); cubicTo(66f, 48f, 134f, 48f, 134f, 84f); lineTo(138f, 122f); lineTo(62f, 116f); close()
    }
    drawPath(hairBack, Color(0xFF0F766E))
    drawRoundRect(Color(0xFFF3D7CA), Offset(76f, 64f), Size(48f, 52f), CornerRadius(18f))
    if (expr == MascotExpression.NORMAL) {
        drawCircle(Color.White, 5.5f, Offset(88f, 88f))
        drawCircle(Color.White, 5.5f, Offset(112f, 88f))
        drawCircle(Color(0xFF0F172A), 2.6f, Offset(88f, 89f))
        drawCircle(Color(0xFF0F172A), 2.6f, Offset(112f, 89f))
        drawRect(Color(0xFF94A3B8), Offset(81f, 81f), Size(14f, 6.5f))
        drawRect(Color(0xFF94A3B8), Offset(105f, 81f), Size(14f, 6.5f))
        drawLine(Color(0xFF0F172A), Offset(81f, 87.5f), Offset(95f, 87.5f), strokeWidth = 2.2f)
        drawLine(Color(0xFF0F172A), Offset(105f, 87.5f), Offset(119f, 87.5f), strokeWidth = 2.2f)
        drawLine(Color(0xFF475569), Offset(94f, 104f), Offset(106f, 104f), strokeWidth = 2.6f, cap = StrokeCap.Round)
    } else {
        drawExpressionOverlay(100f, 88f, expr, eyeGap = 12f, eyeR = 5.5f, browColor = Color(0xFF0F172A), skinColor = Color(0xFFF3D7CA), mouthOffset = 16f)
    }
    val bangs = Path().apply {
        moveTo(68f, 74f); cubicTo(72f, 48f, 130f, 48f, 132f, 76f); lineTo(112f, 72f); lineTo(98f, 92f); lineTo(82f, 72f); close()
    }
    drawPath(bangs, Color(0xFF14B8A6))
}

// ============================================================================
// 10. KAI — Laid-Back Wanderer with Olive Trench Coat
// ============================================================================
private fun DrawScope.drawKai(expr: MascotExpression, showShadow: Boolean, shadowColor: Color) {
    if (showShadow) {
        drawOval(shadowColor, Offset(56f, 211f), Size(88f, 14f))
    }
    drawRoundRect(Color(0xFF4A2E1B), Offset(78f, 166f), Size(18f, 40f), CornerRadius(6f))
    drawRoundRect(Color(0xFF4A2E1B), Offset(104f, 166f), Size(18f, 40f), CornerRadius(6f))
    drawRoundRect(Color(0xFFEAB308), Offset(74f, 204f), Size(22f, 10f), CornerRadius(5f))
    drawRoundRect(Color(0xFFEAB308), Offset(104f, 204f), Size(22f, 10f), CornerRadius(5f))
    drawLine(Color(0xFF588157), Offset(72f, 130f), Offset(48f, 136f), strokeWidth = 15f, cap = StrokeCap.Round)
    drawCircle(Color(0xFFF5CBA7), 7.5f, Offset(44f, 136f))
    drawRoundRect(Color(0xFFFEF3C7), Offset(82f, 118f), Size(36f, 54f), CornerRadius(10f))
    val leftCoat = Path().apply { moveTo(68f, 118f); lineTo(92f, 118f); lineTo(88f, 188f); lineTo(64f, 188f); close() }
    val rightCoat = Path().apply { moveTo(108f, 118f); lineTo(132f, 118f); lineTo(136f, 188f); lineTo(112f, 188f); close() }
    drawPath(leftCoat, Color(0xFF588157))
    drawPath(rightCoat, Color(0xFF588157))
    // Vintage camera bag
    drawRoundRect(Color(0xFF2563EB), Offset(118f, 138f), Size(28f, 24f), CornerRadius(7f))
    drawRoundRect(Color(0xFFFACC15), Offset(122f, 144f), Size(20f, 6f), CornerRadius(3f))
    drawCircle(Color(0xFF1E293B), 4f, Offset(132f, 155f))
    // Head & two-tone undercut
    drawRoundRect(Color(0xFFF5CBA7), Offset(72f, 58f), Size(56f, 54f), CornerRadius(24f))
    val sideHair = Path().apply { moveTo(114f, 58f); cubicTo(128f, 60f, 132f, 74f, 128f, 84f); lineTo(118f, 80f); close() }
    drawPath(sideHair, Color(0xFFE5E7EB))
    val topHair = Path().apply { moveTo(68f, 78f); cubicTo(64f, 46f, 116f, 42f, 124f, 66f); cubicTo(106f, 78f, 86f, 68f, 68f, 78f); close() }
    drawPath(topHair, Color(0xFF1F2937))
    if (expr == MascotExpression.NORMAL) {
        drawCircle(Color.White, 5.5f, Offset(88f, 84f))
        drawCircle(Color.White, 5.5f, Offset(112f, 84f))
        drawCircle(Color(0xFF0F172A), 2.8f, Offset(88f, 84f))
        drawCircle(Color(0xFF0F172A), 2.8f, Offset(112f, 84f))
        val smile = Path().apply { moveTo(93f, 99f); quadraticTo(101f, 104f, 108f, 98f) }
        drawPath(smile, Color(0xFF78350F), style = Stroke(2.8f, cap = StrokeCap.Round))
    } else {
        drawExpressionOverlay(100f, 84f, expr, eyeGap = 12f, eyeR = 5.5f, browColor = Color(0xFF1F2937), skinColor = Color(0xFFF5CBA7), mouthOffset = 16f)
    }
}

// ============================================================================
// 11. BRUNO — Dramatic Art Connoisseur with Beret & Mustache
// ============================================================================
private fun DrawScope.drawBruno(expr: MascotExpression, showShadow: Boolean, shadowColor: Color) {
    if (showShadow) {
        drawOval(shadowColor, Offset(58f, 211f), Size(84f, 14f))
    }
    val pants = Path().apply { moveTo(76f, 160f); lineTo(124f, 160f); lineTo(120f, 198f); lineTo(80f, 198f); close() }
    drawPath(pants, Color(0xFFD97706))
    drawRoundRect(Color(0xFF1E293B), Offset(78f, 198f), Size(18f, 13f), CornerRadius(6.5f))
    drawRoundRect(Color(0xFF1E293B), Offset(106f, 194f), Size(18f, 13f), CornerRadius(6.5f))
    drawRoundRect(Color(0xFF38BDF8), Offset(64f, 116f), Size(72f, 52f), CornerRadius(22f))
    val ascot = Path().apply { moveTo(88f, 116f); lineTo(112f, 116f); lineTo(100f, 134f); close() }
    drawPath(ascot, Color(0xFFFBBF24))
    drawLine(Color(0xFF38BDF8), Offset(132f, 134f), Offset(152f, 146f), strokeWidth = 14f, cap = StrokeCap.Round)
    drawOval(Color(0xFFFDE68A), Offset(144f, 137f), Size(28f, 22f))
    drawCircle(Color(0xFFEF4444), 2.8f, Offset(153f, 144f))
    drawCircle(Color(0xFF3B82F6), 2.8f, Offset(161f, 143f))
    drawCircle(Color(0xFF10B981), 2.8f, Offset(163f, 151f))
    // Head
    drawCircle(Color(0xFF1F2937), 14f, Offset(76f, 72f))
    drawCircle(Color(0xFF1F2937), 14f, Offset(124f, 72f))
    drawRoundRect(Color(0xFFC98258), Offset(72f, 58f), Size(56f, 58f), CornerRadius(24f))
    if (expr == MascotExpression.NORMAL) {
        drawCircle(Color.White, 5.5f, Offset(88f, 84f))
        drawCircle(Color.White, 5.5f, Offset(112f, 84f))
        drawCircle(Color(0xFF0F172A), 2.8f, Offset(88f, 84f))
        drawCircle(Color(0xFF0F172A), 2.8f, Offset(112f, 84f))
        drawLine(Color(0xFF1F2937), Offset(80f, 74f), Offset(95f, 79f), strokeWidth = 3.6f, cap = StrokeCap.Round)
        drawLine(Color(0xFF1F2937), Offset(120f, 74f), Offset(105f, 79f), strokeWidth = 3.6f, cap = StrokeCap.Round)
    } else {
        drawExpressionOverlay(100f, 84f, expr, eyeGap = 12f, eyeR = 5.5f, browColor = Color(0xFF1F2937), skinColor = Color(0xFFC98258), mouthOffset = 17f)
    }
    // Handlebar mustache
    val mustache = Path().apply {
        moveTo(100f, 94f)
        cubicTo(90f, 89f, 76f, 96f, 74f, 104f)
        cubicTo(82f, 108f, 94f, 106f, 100f, 101f)
        cubicTo(106f, 106f, 118f, 108f, 126f, 104f)
        cubicTo(124f, 96f, 110f, 89f, 100f, 94f)
        close()
    }
    drawPath(mustache, Color(0xFF1F2937))
    // Beret
    rotate(-10f, Offset(96f, 54f)) {
        drawOval(Color(0xFF9D174D), Offset(62f, 41f), Size(68f, 26f))
        drawRoundRect(Color(0xFF9D174D), Offset(92f, 38f), Size(6f, 8f), CornerRadius(3f))
    }
}
