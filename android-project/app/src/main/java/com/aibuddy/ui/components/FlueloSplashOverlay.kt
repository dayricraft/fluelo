package com.aibuddy.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aibuddy.audio.UiSoundEffects
import com.aibuddy.ui.theme.ChromaticLavender
import com.aibuddy.ui.theme.ChromaticLime
import com.aibuddy.ui.theme.ChromaticMint
import com.aibuddy.ui.theme.SoftPurple
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class StarDot(val xFrac: Float, val yFrac: Float, val radiusPx: Float, val alpha: Float)

private val SplashStars = listOf(
    StarDot(0.14f, 0.16f, 2.2f, 0.35f),
    StarDot(0.82f, 0.14f, 1.8f, 0.42f),
    StarDot(0.68f, 0.24f, 2.4f, 0.28f),
    StarDot(0.26f, 0.28f, 1.5f, 0.32f),
    StarDot(0.90f, 0.32f, 2.0f, 0.36f),
    StarDot(0.10f, 0.41f, 1.7f, 0.26f),
    StarDot(0.76f, 0.44f, 1.6f, 0.30f),
    StarDot(0.32f, 0.56f, 1.5f, 0.24f),
    StarDot(0.86f, 0.58f, 2.2f, 0.38f),
    StarDot(0.18f, 0.68f, 2.0f, 0.34f),
    StarDot(0.64f, 0.72f, 1.7f, 0.28f),
    StarDot(0.45f, 0.78f, 2.3f, 0.30f),
    StarDot(0.80f, 0.82f, 1.6f, 0.36f),
    StarDot(0.24f, 0.86f, 1.9f, 0.26f),
    StarDot(0.55f, 0.18f, 1.6f, 0.40f),
    StarDot(0.39f, 0.34f, 1.4f, 0.25f),
    StarDot(0.12f, 0.79f, 1.5f, 0.32f),
    StarDot(0.72f, 0.63f, 1.4f, 0.28f)
)

/**
 * Full-screen launch splash choreography modeled on the user's video reference:
 * 1. Midnight obsidian sky + Soft Lavender aurora + subtle stars
 * 2. Center luminous orb blooms into frameless FlueloBrandMark
 * 3. Brand mark slides smoothly left as "Fluelo" wordmark reveals beside it
 * 4. Tagline fades up smoothly, then the whole overlay dissolves cleanly into the app
 */
@Composable
fun FlueloSplashOverlay(
    isIndonesian: Boolean,
    onFinished: () -> Unit
) {
    val context = LocalContext.current
    val orbScale = remember { Animatable(0f) }
    val orbAlpha = remember { Animatable(0f) }
    val logoScale = remember { Animatable(0.2f) }
    val logoAlpha = remember { Animatable(0f) }
    val wordReveal = remember { Animatable(0f) }
    val subtitleAlpha = remember { Animatable(0f) }
    val subtitleOffsetY = remember { Animatable(18f) }
    val overlayAlpha = remember { Animatable(1f) }
    val overlayScale = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        // Phase 1: Center light orb bloom
        launch { orbAlpha.animateTo(1f, tween(280, easing = FastOutSlowInEasing)) }
        orbScale.animateTo(1f, tween(340, easing = FastOutSlowInEasing))

        // Phase 2: Morph orb into FlueloBrandMark
        launch { orbAlpha.animateTo(0f, tween(240)) }
        launch { logoAlpha.animateTo(1f, tween(260)) }
        logoScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMediumLow)
        )
        delay(120)

        // Phase 3: Reveal "Fluelo" wordmark cleanly beside the logo + soft brand chime
        UiSoundEffects.playStreak(context)
        wordReveal.animateTo(1f, tween(460, easing = FastOutSlowInEasing))

        // Phase 4: Tagline rises softly
        launch { subtitleAlpha.animateTo(1f, tween(360, easing = FastOutSlowInEasing)) }
        subtitleOffsetY.animateTo(0f, tween(360, easing = FastOutSlowInEasing))

        // Hold briefly for polished brand recognition
        delay(560)

        // Phase 5: Smooth dissolve into app
        launch { overlayScale.animateTo(1.04f, tween(340, easing = FastOutSlowInEasing)) }
        overlayAlpha.animateTo(0f, tween(320, easing = FastOutSlowInEasing))
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .alpha(overlayAlpha.value)
            .graphicsLayer {
                scaleX = overlayScale.value
                scaleY = overlayScale.value
            }
            .background(Color(0xFF0A0912)),
        contentAlignment = Alignment.Center
    ) {
        // Deep Soft-Lavender nebula backdrop + micro-stars
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        SoftPurple.copy(alpha = 0.28f),
                        Color(0xFF1A1436).copy(alpha = 0.45f),
                        Color(0xFF0A0912)
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.14f),
                    radius = size.maxDimension * 0.62f
                )
            )
            SplashStars.forEach { s ->
                drawCircle(
                    color = Color.White.copy(alpha = s.alpha),
                    radius = s.radiusPx,
                    center = Offset(size.width * s.xFrac, size.height * s.yFrac)
                )
            }
            if (orbAlpha.value > 0.01f) {
                val r = 28f * orbScale.value
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = orbAlpha.value),
                            ChromaticLavender.copy(alpha = orbAlpha.value * 0.65f),
                            ChromaticMint.copy(alpha = orbAlpha.value * 0.25f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = (r * 3.4f).coerceAtLeast(1f)
                    ),
                    radius = r * 3.4f,
                    center = center
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 32.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .alpha(logoAlpha.value)
                        .graphicsLayer {
                            scaleX = logoScale.value
                            scaleY = logoScale.value
                        }
                ) {
                    FlueloBrandMark(
                        size = 56.dp,
                        contentDesc = "Fluelo"
                    )
                }

                // Expanding wordmark container so FlueloBrandMark glides naturally left from center
                Box(
                    modifier = Modifier
                        .width((124.dp * wordReveal.value))
                        .clipToBounds()
                        .padding(start = (12.dp * wordReveal.value))
                ) {
                    val wordmark = buildAnnotatedString {
                        withStyle(SpanStyle(color = Color(0xFFFAFAFC), fontWeight = FontWeight.ExtraBold)) {
                            append("Flue")
                        }
                        withStyle(
                            SpanStyle(
                                brush = Brush.horizontalGradient(listOf(ChromaticLavender, ChromaticMint, ChromaticLime)),
                                fontWeight = FontWeight.ExtraBold
                            )
                        ) {
                            append("lo")
                        }
                    }
                    Text(
                        text = wordmark,
                        fontSize = 36.sp,
                        letterSpacing = (-0.8).sp,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier
                            .alpha(wordReveal.value)
                            .graphicsLayer {
                                translationX = -24f * (1f - wordReveal.value)
                            }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = if (isIndonesian) {
                    "Teman latihan bahasa Inggrismu"
                } else {
                    "Your personal English companion"
                },
                color = Color(0xFFD0CEE0),
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .alpha(subtitleAlpha.value)
                    .graphicsLayer {
                        translationY = subtitleOffsetY.value
                    }
            )
        }
    }
}
