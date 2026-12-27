package com.aibuddy.ui.flashcard.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aibuddy.data.flashcard.model.FlashcardItem
import com.aibuddy.ui.components.tactileClickable
import com.aibuddy.ui.theme.ChromaticLavender
import com.aibuddy.ui.theme.ChromaticLime
import com.aibuddy.ui.theme.ChromaticMint
import com.aibuddy.ui.theme.FlueloChromaticBrush
import com.aibuddy.ui.theme.SkyCyan
import com.aibuddy.ui.theme.SoftPink
import com.aibuddy.ui.theme.accentPurpleInk
import kotlin.math.abs

private val ModernCardAccents = listOf(
    ChromaticLavender,
    ChromaticMint,
    ChromaticLime,
    SoftPink,
    SkyCyan
)

fun getFlashcardColor(entryId: Int): Color {
    val index = abs(entryId) % ModernCardAccents.size
    return ModernCardAccents[index]
}

/**
 * Modern Fluelo Pastel-Chromatic Vocabulary Card:
 * Elevated Obsidian/Light surface with delicate per-card chromatic corner wash,
 * crisp 1.2dp tinted border, tactile audio & bookmark actions, and smooth 3D Y-axis flip.
 */
@Composable
fun VocabularyCardView(
    item: FlashcardItem,
    isFlipped: Boolean,
    isSpeaking: Boolean,
    onFlip: () -> Unit,
    onSpeak: () -> Unit,
    onToggleBookmark: () -> Unit,
    modifier: Modifier = Modifier,
    cardColor: Color = getFlashcardColor(item.entry.id),
    reducedMotion: Boolean = false,
    hapticFeedbackEnabled: Boolean = true
) {
    val haptic = LocalHapticFeedback.current
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = if (reducedMotion) tween(durationMillis = 100) else tween(durationMillis = 360, easing = FastOutSlowInEasing),
        label = "CardFlipAnimation"
    )

    val interactionSource = remember { MutableInteractionSource() }
    val surfaceBase = MaterialTheme.colorScheme.surface
    val cardWash = remember(cardColor, isDark) {
        Brush.verticalGradient(
            colors = listOf(
                cardColor.copy(alpha = if (isDark) 0.20f else 0.16f),
                cardColor.copy(alpha = if (isDark) 0.05f else 0.04f),
                ChromaticLavender.copy(alpha = if (isDark) 0.06f else 0.04f)
            )
        )
    }
    val cardBorder = remember(cardColor, isDark) {
        Brush.linearGradient(
            colors = listOf(
                cardColor.copy(alpha = if (isDark) 0.55f else 0.65f),
                ChromaticMint.copy(alpha = if (isDark) 0.25f else 0.35f),
                ChromaticLavender.copy(alpha = if (isDark) 0.40f else 0.50f)
            )
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 400.dp, max = 490.dp)
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 14f * density
            }
            .clip(RoundedCornerShape(28.dp))
            .background(surfaceBase)
            .background(cardWash)
            .border(
                width = 1.2.dp,
                brush = cardBorder,
                shape = RoundedCornerShape(28.dp)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = {
                    if (hapticFeedbackEnabled) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    onFlip()
                }
            )
            .padding(24.dp)
            .semantics {
                contentDescription = if (isFlipped) {
                    "Bagian belakang kartu. Arti: ${item.entry.meaningsId}. Ketuk untuk membalik ke depan."
                } else {
                    "Bagian depan kartu. Kata: ${item.entry.headword}. Ketuk untuk membalik dan melihat arti."
                }
            }
    ) {
        if (rotation <= 90f) {
            CardFrontContent(
                item = item,
                accentColor = cardColor,
                isDark = isDark,
                isSpeaking = isSpeaking,
                onSpeak = onSpeak,
                onToggleBookmark = onToggleBookmark
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationY = 180f }
            ) {
                CardBackContent(
                    item = item,
                    accentColor = cardColor,
                    isDark = isDark,
                    isSpeaking = isSpeaking,
                    onSpeak = onSpeak,
                    onToggleBookmark = onToggleBookmark
                )
            }
        }
    }
}

@Composable
private fun CardFrontContent(
    item: FlashcardItem,
    accentColor: Color,
    isDark: Boolean,
    isSpeaking: Boolean,
    onSpeak: () -> Unit,
    onToggleBookmark: () -> Unit
) {
    val accentInk = if (isDark) accentColor else accentPurpleInk()

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top row: Part of speech badge & Audio + Bookmark pills
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(accentColor.copy(alpha = if (isDark) 0.18f else 0.24f))
                    .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = item.entry.partOfSpeech.lowercase(),
                    color = accentInk,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .then(
                            if (isSpeaking) Modifier.background(FlueloChromaticBrush)
                            else Modifier.background(MaterialTheme.colorScheme.surfaceVariant)
                        )
                        .tactileClickable(role = Role.Button, onClick = onSpeak),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.VolumeUp,
                        contentDescription = "Dengarkan ${item.entry.headword}",
                        tint = if (isSpeaking) Color(0xFF09090B) else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(21.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .then(
                            if (item.progress.isBookmarked) Modifier.background(FlueloChromaticBrush)
                            else Modifier.background(MaterialTheme.colorScheme.surfaceVariant)
                        )
                        .tactileClickable(role = Role.Button, onClick = onToggleBookmark),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (item.progress.isBookmarked) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = if (item.progress.isBookmarked) "Hapus markah" else "Tandai kata",
                        tint = if (item.progress.isBookmarked) Color(0xFF09090B) else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
        }

        // Center: Headword + IPA Phonetics
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 20.dp)
        ) {
            Text(
                text = item.entry.headword,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 38.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                lineHeight = 46.sp
            )

            if (item.entry.ipa.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = item.entry.ipa,
                        color = accentInk,
                        fontSize = 15.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Bottom hint
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.TouchApp,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "Ketuk untuk melihat arti",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun CardBackContent(
    item: FlashcardItem,
    accentColor: Color,
    isDark: Boolean,
    isSpeaking: Boolean,
    onSpeak: () -> Unit,
    onToggleBookmark: () -> Unit
) {
    val accentInk = if (isDark) accentColor else accentPurpleInk()
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(accentColor.copy(alpha = if (isDark) 0.18f else 0.24f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = item.entry.partOfSpeech.lowercase(),
                            color = accentInk,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = item.entry.headword,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .then(
                                if (isSpeaking) Modifier.background(FlueloChromaticBrush)
                                else Modifier.background(MaterialTheme.colorScheme.surfaceVariant)
                            )
                            .tactileClickable(role = Role.Button, onClick = onSpeak),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.VolumeUp,
                            contentDescription = "Dengarkan ${item.entry.headword}",
                            tint = if (isSpeaking) Color(0xFF09090B) else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .then(
                                if (item.progress.isBookmarked) Modifier.background(FlueloChromaticBrush)
                                else Modifier.background(MaterialTheme.colorScheme.surfaceVariant)
                            )
                            .tactileClickable(role = Role.Button, onClick = onToggleBookmark),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (item.progress.isBookmarked) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = if (item.progress.isBookmarked) "Hapus markah" else "Tandai kata",
                            tint = if (item.progress.isBookmarked) Color(0xFF09090B) else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = item.entry.meaningsId,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 25.sp,
                fontWeight = FontWeight.ExtraBold,
                lineHeight = 31.sp
            )

            if (item.entry.ipa.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = item.entry.ipa,
                    color = accentInk,
                    fontSize = 14.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Example box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                    .border(
                        width = 1.dp,
                        color = accentColor.copy(alpha = 0.28f),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(16.dp)
            ) {
                Column {
                    Text(
                        text = "CONTOH KALIMAT",
                        color = accentInk,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "\"${item.entry.exampleEn}\"",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 15.sp,
                        fontStyle = FontStyle.Italic,
                        lineHeight = 22.sp
                    )

                    if (item.entry.exampleId.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = item.entry.exampleId,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Ketuk kartu untuk kembali",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
