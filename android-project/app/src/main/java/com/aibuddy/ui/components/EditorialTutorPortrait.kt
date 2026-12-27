package com.aibuddy.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.*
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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aibuddy.live.AudioSessionState
import com.aibuddy.ui.theme.NeonLime
import com.aibuddy.ui.theme.SoftPurple
import kotlinx.coroutines.delay
import kotlin.math.sin

enum class TutorCharacter(
    val id: String,
    val displayName: String,
    val taglineId: String,
    val taglineEn: String,
    val defaultVoice: String,
    val backdropTop: Color,
    val backdropBottom: Color,
    val ringColor: Color
) {
    KEVIN(
        id = "kevin",
        displayName = "Kevin",
        taglineId = "Tutor Karier & Percakapan",
        taglineEn = "Career & Conversation Tutor",
        defaultVoice = "Puck",
        backdropTop = Color(0xFF2B2433),
        backdropBottom = Color(0xFF472C2B),
        ringColor = Color(0xFFFF9A66)
    ),
    SHAFIA(
        id = "shafia",
        displayName = "Shafia",
        taglineId = "Tutor Ramah & Dasar",
        taglineEn = "Warm Everyday Tutor",
        defaultVoice = "Aoede",
        backdropTop = Color(0xFF1F2B36),
        backdropBottom = Color(0xFF2E4556),
        ringColor = NeonLime
    ),
    OLIVE(
        id = "olive",
        displayName = "Olive",
        taglineId = "Tutor Ekspresif & Sosial",
        taglineEn = "Expressive Social Tutor",
        defaultVoice = "Leda",
        backdropTop = Color(0xFF3A2322),
        backdropBottom = Color(0xFF6B3228),
        ringColor = Color(0xFFF6CE1C)
    );

    companion object {
        fun fromId(raw: String?): TutorCharacter? =
            entries.firstOrNull { it.id.equals(raw, ignoreCase = true) }
    }
}

enum class TutorMood {
    IDLE,
    LISTENING,
    SPEAKING,
    THINKING,
    HAPPY
}

fun AudioSessionState.toTutorMood(): TutorMood = when (this) {
    AudioSessionState.BUDDY_SPEAKING -> TutorMood.SPEAKING
    AudioSessionState.PROCESSING, AudioSessionState.CONNECTING, AudioSessionState.RECONNECTING -> TutorMood.THINKING
    AudioSessionState.USER_SPEAKING, AudioSessionState.LISTENING, AudioSessionState.CONNECTED -> TutorMood.LISTENING
    AudioSessionState.IDLE, AudioSessionState.INTERRUPTED, AudioSessionState.ERROR -> TutorMood.IDLE
}

/**
 * Animated lineless editorial half-body vector portrait for Kevin, Shafia, and Olive.
 * Uses canonical 400x360 coordinate space with live breathing, natural blinking,
 * speech-reactive mouth animation, and Olive's swaying pendulum earrings.
 */
@Composable
fun EditorialTutorPortrait(
    tutor: TutorCharacter,
    mood: TutorMood = TutorMood.IDLE,
    audioAmplitude: Float = 0f,
    closeUpAvatar: Boolean = false,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "tutor_life")

    val breathPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "breath_phase"
    )

    val talkPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(540, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "talk_phase"
    )

    // Natural periodic blink
    var isBlinking by remember { mutableStateOf(false) }
    LaunchedEffect(tutor) {
        while (true) {
            delay(2800L + (tutor.ordinal * 650L))
            isBlinking = true
            delay(150L)
            isBlinking = false
        }
    }
    val blinkProgress by animateFloatAsState(
        targetValue = if (isBlinking) 1f else 0f,
        animationSpec = tween(durationMillis = 90),
        label = "blink"
    )

    val smoothAmp by animateFloatAsState(
        targetValue = audioAmplitude.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMedium),
        label = "smooth_amp"
    )

    Canvas(modifier = modifier) {
        val scale: Float
        val dx: Float
        val dy: Float

        if (closeUpAvatar) {
            // Precision head-and-shoulders circular crop centered mathematically around x = 200f
            val (topY, viewSpan) = when (tutor) {
                TutorCharacter.KEVIN -> 64f to 224f
                TutorCharacter.SHAFIA -> 70f to 224f
                TutorCharacter.OLIVE -> 40f to 244f
            }
            scale = minOf(size.width, size.height) / viewSpan
            dx = size.width / 2f - 200f * scale
            dy = (size.height - viewSpan * scale) / 2f - topY * scale
        } else {
            // Half-body editorial card framing anchored cleanly at bottom without clipping hair/bun
            scale = minOf(size.width / 340f, size.height / 315f)
            dx = (size.width - 400f * scale) / 2f
            dy = size.height - 360f * scale
        }

        val breathY = sin(breathPhase) * 2.8f
        val headTilt = when (mood) {
            TutorMood.THINKING -> -5.5f + sin(breathPhase) * 1.4f
            TutorMood.SPEAKING -> sin(breathPhase * 2f) * 3.2f
            TutorMood.HAPPY -> sin(breathPhase * 2f) * 4.0f
            TutorMood.LISTENING -> 2.0f + sin(breathPhase) * 1.5f
            TutorMood.IDLE -> sin(breathPhase) * 1.8f
        }

        val lookX = when (mood) {
            TutorMood.THINKING -> 4.5f
            TutorMood.LISTENING -> sin(breathPhase) * 1.8f
            else -> sin(breathPhase) * 2.4f
        }
        val lookY = when (mood) {
            TutorMood.THINKING -> -3.5f
            else -> 0f
        }

        val mouthOpen = when (mood) {
            TutorMood.SPEAKING -> {
                val baseWave = (sin(talkPhase) * 0.5f + 0.5f) * 0.55f
                (baseWave + smoothAmp * 0.85f).coerceIn(0.18f, 1f)
            }
            TutorMood.HAPPY -> 0.42f
            else -> 0f
        }

        val earringSwingDeg = sin(breathPhase * 2f) * (if (mood == TutorMood.SPEAKING) 9f else 3.5f) - headTilt * 0.75f

        withTransform({
            translate(left = dx, top = dy)
            scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
        }) {
            when (tutor) {
                TutorCharacter.KEVIN -> drawKevin(breathY, headTilt, lookX, lookY, blinkProgress, mood, mouthOpen)
                TutorCharacter.SHAFIA -> drawShafia(breathY, headTilt, lookX, lookY, blinkProgress, mood, mouthOpen)
                TutorCharacter.OLIVE -> drawOlive(breathY, headTilt, lookX, lookY, blinkProgress, mood, mouthOpen, earringSwingDeg)
            }
        }
    }
}

/**
 * Circular cropped face avatar for Kevin, Shafia, or Olive.
 * Used in Practice topic rows, Chat header, Reading Exercise, and Lesson sub-cards.
 */
@Composable
fun EditorialTutorAvatar(
    tutor: TutorCharacter,
    size: Dp = 60.dp,
    mood: TutorMood = TutorMood.IDLE,
    audioAmplitude: Float = 0f,
    borderColor: Color = tutor.ringColor,
    borderWidth: Dp = 2.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .border(borderWidth, borderColor, CircleShape)
            .background(
                Brush.verticalGradient(listOf(tutor.backdropTop, tutor.backdropBottom))
            ),
        contentAlignment = Alignment.Center
    ) {
        EditorialTutorPortrait(
            tutor = tutor,
            mood = mood,
            audioAmplitude = audioAmplitude,
            closeUpAvatar = true,
            modifier = Modifier.fillMaxSize()
        )
    }
}

// ============================================================================
// 1. KEVIN — Editorial Young Man with Round White Glasses & Coral Tee
// ============================================================================
private fun DrawScope.drawKevin(
    breathY: Float,
    headTilt: Float,
    lookX: Float,
    lookY: Float,
    blink: Float,
    mood: TutorMood,
    mouthOpen: Float
) {
    // Torso
    withTransform({ translate(top = breathY * 0.5f) }) {
        val torso = Path().apply {
            moveTo(56f, 368f)
            cubicTo(64f, 316f, 74f, 282f, 108f, 267f)
            cubicTo(136f, 255f, 164f, 252f, 200f, 252f)
            cubicTo(236f, 252f, 264f, 255f, 292f, 267f)
            cubicTo(326f, 282f, 336f, 316f, 344f, 368f)
            close()
        }
        drawPath(torso, Color(0xFFFF9A66))
        drawRoundRect(Color(0xFFE07D4F), Offset(242f, 314f), Size(32f, 6.5f), CornerRadius(3.2f))
    }

    // Neck
    val neck = Path().apply {
        moveTo(167f, 222f); lineTo(233f, 222f); lineTo(233f, 268f)
        cubicTo(233f, 287f, 219f, 298f, 200f, 298f)
        cubicTo(181f, 298f, 167f, 287f, 167f, 268f); close()
    }
    drawPath(neck, Color(0xFFDFB195))
    val chinShadow = Path().apply {
        moveTo(167f, 224f); cubicTo(178f, 242f, 222f, 242f, 233f, 224f)
        lineTo(233f, 240f); cubicTo(220f, 258f, 180f, 258f, 167f, 240f); close()
    }
    drawPath(chinShadow, Color(0xFFC8997D))

    // Head Root
    withTransform({
        translate(left = lookX * 0.45f, top = breathY)
        rotate(headTilt, pivot = Offset(200f, 232f))
    }) {
        // Back hair
        val backHair = Path().apply {
            moveTo(153f, 176f); cubicTo(148f, 148f, 152f, 122f, 168f, 110f)
            cubicTo(186f, 98f, 216f, 98f, 234f, 110f)
            cubicTo(250f, 122f, 252f, 148f, 247f, 176f); close()
        }
        drawPath(backHair, Color(0xFF0F0933))

        // Ears
        val earL = Path().apply {
            moveTo(156f, 174f); cubicTo(143f, 172f, 138f, 185f, 141f, 196f)
            cubicTo(144f, 206f, 154f, 209f, 161f, 205f); close()
        }
        val earR = Path().apply {
            moveTo(244f, 174f); cubicTo(257f, 172f, 262f, 185f, 259f, 196f)
            cubicTo(256f, 206f, 246f, 209f, 239f, 205f); close()
        }
        drawPath(earL, Color(0xFFDFB195))
        drawPath(earR, Color(0xFFDFB195))

        // Head base
        val head = Path().apply {
            moveTo(155f, 162f); cubicTo(155f, 128f, 174f, 116f, 200f, 116f)
            cubicTo(226f, 116f, 245f, 128f, 245f, 162f); lineTo(244f, 196f)
            cubicTo(243f, 226f, 226f, 244f, 200f, 244f)
            cubicTo(174f, 244f, 157f, 226f, 156f, 196f); close()
        }
        drawPath(head, Color(0xFFDFB195))

        // Face features with subtle 2.5D parallax
        withTransform({ translate(left = lookX, top = lookY * 0.7f) }) {
            // Rosy blushes
            drawOval(Color(0x55F28994), Offset(152f, 188f), Size(34f, 24f))
            drawOval(Color(0x55F28994), Offset(214f, 188f), Size(34f, 24f))

            // Eyebrows
            val browLift = if (mood == TutorMood.HAPPY || mood == TutorMood.SPEAKING) -2.5f else 0f
            val browL = Path().apply { moveTo(167f, 164f + browLift); cubicTo(173f, 159f + browLift, 182f, 158f + browLift, 188f, 161f + browLift) }
            val browR = Path().apply { moveTo(212f, 161f + browLift); cubicTo(218f, 158f + browLift, 227f, 159f + browLift, 233f, 164f + browLift) }
            drawPath(browL, Color(0xFF0F0933), style = Stroke(4.2f, cap = StrokeCap.Round))
            drawPath(browR, Color(0xFF0F0933), style = Stroke(4.2f, cap = StrokeCap.Round))

            // Eyes
            if (mood == TutorMood.HAPPY) {
                val hL = Path().apply { moveTo(172f, 184f); quadraticTo(178f, 176f, 184f, 184f) }
                val hR = Path().apply { moveTo(216f, 184f); quadraticTo(222f, 176f, 228f, 184f) }
                drawPath(hL, Color(0xFF0F0933), style = Stroke(3.2f, cap = StrokeCap.Round))
                drawPath(hR, Color(0xFF0F0933), style = Stroke(3.2f, cap = StrokeCap.Round))
            } else {
                val eyeScaleY = (1f - blink * 0.88f).coerceAtLeast(0.12f)
                drawOval(Color(0xFF0F0933), Offset(173.5f + lookX * 0.25f, 183f - 4.3f * eyeScaleY), Size(8.6f, 8.6f * eyeScaleY))
                drawOval(Color(0xFF0F0933), Offset(217.5f + lookX * 0.25f, 183f - 4.3f * eyeScaleY), Size(8.6f, 8.6f * eyeScaleY))
                if (blink < 0.5f) {
                    drawCircle(Color.White, 1.3f, Offset(176.5f + lookX * 0.25f, 181.2f))
                    drawCircle(Color.White, 1.3f, Offset(220.5f + lookX * 0.25f, 181.2f))
                }
            }

            // Nose
            val nose = Path().apply { moveTo(199f, 185f); cubicTo(199f, 190f, 201f, 193f, 200f, 196f) }
            drawPath(nose, Color(0xB84A3038), style = Stroke(1.9f, cap = StrokeCap.Round))

            // Mouth (morphs smoothly when speaking!)
            drawAnimatedMouth(
                cx = 200f,
                cy = 213f,
                halfW = if (mood == TutorMood.HAPPY) 11f else 8.5f,
                mouthOpen = mouthOpen,
                strokeColor = Color(0xFFBD866B),
                fillColor = Color(0xFFA95248),
                strokeWidth = 2.8f
            )
        }

        // Front curly hair
        val frontHair = Path().apply {
            moveTo(154f, 150f)
            cubicTo(142f, 138f, 144f, 114f, 162f, 108f)
            cubicTo(165f, 92f, 186f, 86f, 202f, 98f)
            cubicTo(216f, 88f, 238f, 96f, 244f, 114f)
            cubicTo(252f, 126f, 250f, 144f, 242f, 152f)
            cubicTo(233f, 158f, 220f, 156f, 212f, 148f)
            cubicTo(202f, 156f, 184f, 157f, 174f, 148f)
            cubicTo(166f, 153f, 158f, 153f, 154f, 150f); close()
        }
        drawPath(frontHair, Color(0xFF0F0933))

        // Signature white circular glasses
        withTransform({ translate(left = lookX * 1.15f, top = lookY * 0.8f) }) {
            drawLine(Color.White, Offset(154.5f, 180f), Offset(147f, 177f), strokeWidth = 2.5f, cap = StrokeCap.Round)
            drawLine(Color.White, Offset(247.5f, 180f), Offset(254f, 177f), strokeWidth = 2.5f, cap = StrokeCap.Round)
            val bridge = Path().apply { moveTo(199.5f, 181f); quadraticTo(201f, 178f, 202.5f, 181f) }
            drawPath(bridge, Color.White, style = Stroke(2.6f, cap = StrokeCap.Round))
            drawCircle(Color(0x1CFFFFFF), 22.5f, Offset(177f, 182f))
            drawCircle(Color.White, 22.5f, Offset(177f, 182f), style = Stroke(2.8f))
            drawCircle(Color(0x1CFFFFFF), 22.5f, Offset(225f, 182f))
            drawCircle(Color.White, 22.5f, Offset(225f, 182f), style = Stroke(2.8f))
            // Subtle lens gleam
            drawLine(Color(0x38FFFFFF), Offset(164f, 194f), Offset(178f, 168f), strokeWidth = 3.5f, cap = StrokeCap.Round)
            drawLine(Color(0x38FFFFFF), Offset(212f, 194f), Offset(226f, 168f), strokeWidth = 3.5f, cap = StrokeCap.Round)
        }
    }
}

// ============================================================================
// 2. SHAFIA — Editorial Woman in Slate-Navy Hijab & Teal Cardigan
// ============================================================================
private fun DrawScope.drawShafia(
    breathY: Float,
    headTilt: Float,
    lookX: Float,
    lookY: Float,
    blink: Float,
    mood: TutorMood,
    mouthOpen: Float
) {
    // Torso (Teal cardigan + oatmeal inner)
    withTransform({ translate(top = breathY * 0.5f) }) {
        val cardigan = Path().apply {
            moveTo(58f, 368f)
            cubicTo(68f, 314f, 82f, 278f, 118f, 264f)
            cubicTo(146f, 253f, 170f, 250f, 200f, 250f)
            cubicTo(230f, 250f, 254f, 253f, 282f, 264f)
            cubicTo(318f, 278f, 332f, 314f, 342f, 368f); close()
        }
        drawPath(cardigan, Color(0xFF2F526A))
        val shirt = Path().apply {
            moveTo(168f, 258f); lineTo(232f, 258f); lineTo(238f, 368f); lineTo(162f, 368f); close()
        }
        drawPath(shirt, Color(0xFFD8D4CE))
    }

    // Lower hijab drape
    withTransform({
        translate(left = lookX * 0.25f, top = breathY * 0.5f)
        rotate(headTilt * 0.35f, pivot = Offset(200f, 232f))
    }) {
        val drapeOuter = Path().apply {
            moveTo(148f, 224f); cubicTo(156f, 266f, 174f, 288f, 200f, 290f)
            cubicTo(226f, 288f, 244f, 266f, 252f, 224f); close()
        }
        val drapeInner = Path().apply {
            moveTo(156f, 226f); cubicTo(164f, 256f, 180f, 274f, 200f, 276f)
            cubicTo(220f, 274f, 236f, 256f, 244f, 226f); close()
        }
        drawPath(drapeOuter, Color(0xFF1A2B39))
        drawPath(drapeInner, Color(0xFF233748))
        val highlight = Path().apply { moveTo(172f, 254f); cubicTo(184f, 264f, 216f, 264f, 228f, 254f) }
        drawPath(highlight, Color(0xB32E465B), style = Stroke(3.5f, cap = StrokeCap.Round))
    }

    // Head Root
    withTransform({
        translate(left = lookX * 0.45f, top = breathY)
        rotate(headTilt, pivot = Offset(200f, 232f))
    }) {
        val hijabOuter = Path().apply {
            moveTo(138f, 176f); cubicTo(138f, 122f, 162f, 96f, 200f, 96f)
            cubicTo(238f, 96f, 262f, 122f, 262f, 176f)
            cubicTo(262f, 216f, 244f, 246f, 200f, 248f)
            cubicTo(156f, 246f, 138f, 216f, 138f, 176f); close()
        }
        drawPath(hijabOuter, Color(0xFF233748))
        val topHighlight = Path().apply { moveTo(154f, 142f); cubicTo(162f, 114f, 182f, 104f, 206f, 105f) }
        drawPath(topHighlight, Color(0x992E465B), style = Stroke(5f, cap = StrokeCap.Round))

        // Inner shadow & warm peach face
        drawOval(Color(0xFF1A2B39), Offset(151f, 124f), Size(98f, 112f))
        val faceOval = Path().apply {
            moveTo(156f, 176f); cubicTo(156f, 142f, 174f, 128f, 200f, 128f)
            cubicTo(226f, 128f, 244f, 142f, 244f, 176f)
            cubicTo(244f, 212f, 226f, 234f, 200f, 234f)
            cubicTo(174f, 234f, 156f, 212f, 156f, 176f); close()
        }
        drawPath(faceOval, Color(0xFFEBB998))

        withTransform({ translate(left = lookX, top = lookY * 0.7f) }) {
            drawOval(Color(0x60F08A88), Offset(153f, 185f), Size(32f, 22f))
            drawOval(Color(0x60F08A88), Offset(215f, 185f), Size(32f, 22f))

            val browLift = if (mood == TutorMood.HAPPY || mood == TutorMood.SPEAKING) -2.5f else 0f
            val browL = Path().apply { moveTo(168f, 164f + browLift); cubicTo(174f, 159f + browLift, 183f, 159f + browLift, 188f, 162f + browLift) }
            val browR = Path().apply { moveTo(212f, 162f + browLift); cubicTo(217f, 159f + browLift, 226f, 159f + browLift, 232f, 164f + browLift) }
            drawPath(browL, Color(0xFF3A2622), style = Stroke(3.2f, cap = StrokeCap.Round))
            drawPath(browR, Color(0xFF3A2622), style = Stroke(3.2f, cap = StrokeCap.Round))

            // Subtle lash flicks
            val lashL = Path().apply { moveTo(174f, 178f); cubicTo(172f, 176f, 170f, 175f, 168f, 175f) }
            val lashR = Path().apply { moveTo(226f, 178f); cubicTo(228f, 176f, 230f, 175f, 232f, 175f) }
            drawPath(lashL, Color(0xFF1B1628), style = Stroke(2f, cap = StrokeCap.Round))
            drawPath(lashR, Color(0xFF1B1628), style = Stroke(2f, cap = StrokeCap.Round))

            if (mood == TutorMood.HAPPY) {
                val hL = Path().apply { moveTo(173f, 181f); quadraticTo(179f, 173f, 185f, 181f) }
                val hR = Path().apply { moveTo(215f, 181f); quadraticTo(221f, 173f, 227f, 181f) }
                drawPath(hL, Color(0xFF1B1628), style = Stroke(3f, cap = StrokeCap.Round))
                drawPath(hR, Color(0xFF1B1628), style = Stroke(3f, cap = StrokeCap.Round))
            } else {
                val eyeScaleY = (1f - blink * 0.88f).coerceAtLeast(0.12f)
                drawOval(Color(0xFF1B1628), Offset(174.6f + lookX * 0.25f, 180f - 5f * eyeScaleY), Size(8.8f, 10f * eyeScaleY))
                drawOval(Color(0xFF1B1628), Offset(216.6f + lookX * 0.25f, 180f - 5f * eyeScaleY), Size(8.8f, 10f * eyeScaleY))
                if (blink < 0.5f) {
                    drawCircle(Color.White, 1.4f, Offset(177.5f + lookX * 0.25f, 178f))
                    drawCircle(Color.White, 1.4f, Offset(219.5f + lookX * 0.25f, 178f))
                }
            }

            // Nose
            val nose = Path().apply { moveTo(200f, 183f); cubicTo(200f, 188f, 198f, 191f, 201f, 193f) }
            drawPath(nose, Color(0xFFC98E6E), style = Stroke(2f, cap = StrokeCap.Round))

            // Warm smile / speaking mouth
            drawAnimatedMouth(
                cx = 200f,
                cy = 208f,
                halfW = if (mood == TutorMood.HAPPY) 11.5f else 9.5f,
                mouthOpen = mouthOpen,
                strokeColor = Color(0xFFD47C6A),
                fillColor = Color(0xFFA95248),
                strokeWidth = 3f
            )
        }
    }
}

// ============================================================================
// 3. OLIVE — Editorial Woman with High Bun & Pendulum Yellow Earrings
// ============================================================================
private fun DrawScope.drawOlive(
    breathY: Float,
    headTilt: Float,
    lookX: Float,
    lookY: Float,
    blink: Float,
    mood: TutorMood,
    mouthOpen: Float,
    earringSwingDeg: Float
) {
    // Shoulders & cream tank top
    withTransform({ translate(top = breathY * 0.5f) }) {
        val shoulders = Path().apply {
            moveTo(44f, 368f); cubicTo(58f, 318f, 76f, 286f, 120f, 272f)
            cubicTo(152f, 262f, 174f, 260f, 200f, 260f)
            cubicTo(226f, 260f, 248f, 262f, 280f, 272f)
            cubicTo(324f, 286f, 342f, 318f, 356f, 368f); close()
        }
        drawPath(shoulders, Color(0xFFE89D58))
        val tank = Path().apply {
            moveTo(104f, 368f); cubicTo(114f, 336f, 122f, 302f, 128f, 270f)
            lineTo(152f, 265f); cubicTo(166f, 292f, 182f, 302f, 200f, 302f)
            cubicTo(218f, 302f, 234f, 292f, 248f, 265f); lineTo(272f, 270f)
            cubicTo(278f, 302f, 286f, 336f, 296f, 368f); close()
        }
        drawPath(tank, Color(0xFFDDD3C2))
    }

    // Neck & terracotta shadow
    val neck = Path().apply {
        moveTo(174f, 226f); lineTo(226f, 226f); lineTo(234f, 274f)
        cubicTo(222f, 292f, 178f, 292f, 166f, 274f); close()
    }
    drawPath(neck, Color(0xFFE89D58))
    val chinShadow = Path().apply {
        moveTo(172f, 228f); cubicTo(184f, 244f, 216f, 244f, 228f, 228f)
        lineTo(230f, 242f); cubicTo(216f, 260f, 184f, 260f, 170f, 242f); close()
    }
    drawPath(chinShadow, Color(0xFFC46F41))

    // Head Root
    withTransform({
        translate(left = lookX * 0.45f, top = breathY)
        rotate(headTilt, pivot = Offset(200f, 232f))
    }) {
        // High top bun & sleek back hair
        drawOval(Color(0xFF191032), Offset(166f, 59f), Size(68f, 50f))
        val bunSheen = Path().apply { moveTo(178f, 74f); cubicTo(188f, 64f, 212f, 64f, 222f, 74f) }
        drawPath(bunSheen, Color(0xB32B1E50), style = Stroke(4.5f, cap = StrokeCap.Round))

        val hairBack = Path().apply {
            moveTo(144f, 168f); cubicTo(140f, 126f, 162f, 96f, 200f, 96f)
            cubicTo(238f, 96f, 260f, 126f, 256f, 168f)
            cubicTo(254f, 184f, 246f, 196f, 240f, 200f); lineTo(160f, 200f)
            cubicTo(154f, 196f, 146f, 184f, 144f, 168f); close()
        }
        drawPath(hairBack, Color(0xFF1E143B))

        // Ears + swaying yellow triangle pendulum earrings
        val earL = Path().apply {
            moveTo(154f, 176f); cubicTo(141f, 174f, 137f, 186f, 141f, 196f)
            cubicTo(145f, 204f, 154f, 206f, 160f, 202f); close()
        }
        val earR = Path().apply {
            moveTo(246f, 176f); cubicTo(259f, 174f, 263f, 186f, 259f, 196f)
            cubicTo(255f, 204f, 246f, 206f, 240f, 202f); close()
        }
        drawPath(earL, Color(0xFFEF9F54))
        drawPath(earR, Color(0xFFEF9F54))

        rotate(earringSwingDeg, pivot = Offset(148f, 202f)) {
            val triL = Path().apply { moveTo(148f, 202f); lineTo(140f, 246f); lineTo(154f, 246f); close() }
            drawPath(triL, Color(0xFFF6CE1C))
        }
        rotate(earringSwingDeg * 0.92f, pivot = Offset(252f, 202f)) {
            val triR = Path().apply { moveTo(252f, 202f); lineTo(246f, 246f); lineTo(260f, 246f); close() }
            drawPath(triR, Color(0xFFF6CE1C))
        }

        // Oval face & center-part hair frame
        val face = Path().apply {
            moveTo(154f, 166f); cubicTo(154f, 134f, 174f, 122f, 200f, 122f)
            cubicTo(226f, 122f, 246f, 134f, 246f, 166f)
            cubicTo(246f, 206f, 230f, 242f, 200f, 242f)
            cubicTo(170f, 242f, 154f, 206f, 154f, 166f); close()
        }
        drawPath(face, Color(0xFFEF9F54))
        val partL = Path().apply { moveTo(152f, 164f); cubicTo(152f, 132f, 172f, 114f, 200f, 116f); cubicTo(188f, 128f, 168f, 134f, 160f, 166f); close() }
        val partR = Path().apply { moveTo(248f, 164f); cubicTo(248f, 132f, 228f, 114f, 200f, 116f); cubicTo(212f, 128f, 232f, 134f, 240f, 166f); close() }
        drawPath(partL, Color(0xFF1E143B))
        drawPath(partR, Color(0xFF1E143B))

        // Face features
        withTransform({ translate(left = lookX, top = lookY * 0.7f) }) {
            drawOval(Color(0x4AE87A64), Offset(153f, 186f), Size(32f, 22f))
            drawOval(Color(0x4AE87A64), Offset(215f, 186f), Size(32f, 22f))

            val browLift = if (mood == TutorMood.HAPPY || mood == TutorMood.SPEAKING) -2.5f else 0f
            val browL = Path().apply { moveTo(167f, 164f + browLift); cubicTo(174f, 160f + browLift, 183f, 160f + browLift, 190f, 163f + browLift) }
            val browR = Path().apply { moveTo(210f, 163f + browLift); cubicTo(217f, 160f + browLift, 226f, 160f + browLift, 233f, 164f + browLift) }
            drawPath(browL, Color(0xFF1E143B), style = Stroke(3.2f, cap = StrokeCap.Round))
            drawPath(browR, Color(0xFF1E143B), style = Stroke(3.2f, cap = StrokeCap.Round))

            if (mood == TutorMood.HAPPY || blink > 0.65f) {
                val hL = Path().apply { moveTo(169f, 181f); quadraticTo(179f, 173f, 190f, 181f) }
                val hR = Path().apply { moveTo(210f, 181f); quadraticTo(221f, 173f, 231f, 181f) }
                drawPath(hL, Color(0xFF1E143B), style = Stroke(2.8f, cap = StrokeCap.Round))
                drawPath(hR, Color(0xFF1E143B), style = Stroke(2.8f, cap = StrokeCap.Round))
            } else {
                // Almond eyes with warm brown iris
                val eyePathL = Path().apply { moveTo(167f, 180f); quadraticTo(180f, 171f, 191f, 180f); quadraticTo(180f, 187f, 167f, 180f); close() }
                val eyePathR = Path().apply { moveTo(209f, 180f); quadraticTo(220f, 171f, 233f, 180f); quadraticTo(220f, 187f, 209f, 180f); close() }
                drawPath(eyePathL, Color.White)
                drawPath(eyePathR, Color.White)
                clipPath(eyePathL) {
                    drawCircle(Color(0xFFA94C38), 6f, Offset(179f + lookX * 0.25f, 180f))
                    drawCircle(Color(0xFF1B112B), 3f, Offset(179f + lookX * 0.25f, 180f))
                    drawCircle(Color.White, 1.3f, Offset(177.2f + lookX * 0.25f, 178.2f))
                }
                clipPath(eyePathR) {
                    drawCircle(Color(0xFFA94C38), 6f, Offset(221f + lookX * 0.25f, 180f))
                    drawCircle(Color(0xFF1B112B), 3f, Offset(221f + lookX * 0.25f, 180f))
                    drawCircle(Color.White, 1.3f, Offset(219.2f + lookX * 0.25f, 178.2f))
                }
                val lashL = Path().apply { moveTo(166f, 180f); quadraticTo(180f, 171f, 191f, 180f) }
                val lashR = Path().apply { moveTo(209f, 180f); quadraticTo(220f, 171f, 234f, 180f) }
                drawPath(lashL, Color(0xFF1E143B), style = Stroke(2.4f, cap = StrokeCap.Round))
                drawPath(lashR, Color(0xFF1E143B), style = Stroke(2.4f, cap = StrokeCap.Round))
            }

            // Nose shadow
            drawOval(Color(0xFFC86C42), Offset(195.8f, 193.8f), Size(8.4f, 4.4f))

            // Terracotta-berry lips
            drawAnimatedMouth(
                cx = 200f,
                cy = 212f,
                halfW = if (mood == TutorMood.HAPPY) 12f else 10f,
                mouthOpen = mouthOpen,
                strokeColor = Color(0xFFAD4040),
                fillColor = Color(0xFF9C3236),
                strokeWidth = 3.4f
            )
        }
    }
}

private fun DrawScope.drawAnimatedMouth(
    cx: Float,
    cy: Float,
    halfW: Float,
    mouthOpen: Float,
    strokeColor: Color,
    fillColor: Color,
    strokeWidth: Float
) {
    if (mouthOpen > 0.12f) {
        val openH = mouthOpen * 12.5f
        val mouthPath = Path().apply {
            moveTo(cx - halfW, cy)
            quadraticTo(cx, cy + 2.5f, cx + halfW, cy)
            quadraticTo(cx, cy + openH + 5f, cx - halfW, cy)
            close()
        }
        drawPath(mouthPath, fillColor)
        drawPath(mouthPath, strokeColor, style = Stroke(strokeWidth * 0.7f, cap = StrokeCap.Round))
    } else {
        val smilePath = Path().apply {
            moveTo(cx - halfW, cy)
            quadraticTo(cx, cy + 6.5f, cx + halfW, cy)
        }
        drawPath(smilePath, strokeColor, style = Stroke(strokeWidth, cap = StrokeCap.Round))
    }
}
