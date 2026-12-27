package com.aibuddy.ui.flashcard

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aibuddy.audio.UiSoundEffects
import com.aibuddy.data.preferences.UserPreferences
import com.aibuddy.ui.components.tactileClickable
import com.aibuddy.ui.flashcard.components.VocabularyCardView
import com.aibuddy.ui.flashcard.components.getFlashcardColor
import com.aibuddy.ui.theme.FlueloChromaticBorderBrush
import com.aibuddy.ui.theme.FlueloChromaticBrush
import com.aibuddy.ui.theme.FlueloChromaticSurfaceWash
import com.aibuddy.ui.theme.SoftPurple
import com.aibuddy.ui.theme.accentPurpleInk
import kotlinx.coroutines.launch
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlashcardScreen(
    viewModel: FlashcardViewModel,
    userPreferences: UserPreferences? = null,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(uiState.snackbarMessage) {
        uiState.snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.onDismissSnackbar()
        }
    }

    val offsetX = remember { Animatable(0f) }
    val offsetY = remember { Animatable(0f) }
    var isSwipingOut by remember { mutableStateOf(false) }

    fun performSwipe(direction: Int, onComplete: () -> Unit) {
        if (isSwipingOut) return
        if (userPreferences?.hapticFeedbackEnabled != false) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        UiSoundEffects.playSwipe(context)
        isSwipingOut = true
        coroutineScope.launch {
            val targetX = if (direction < 0) -1400f else 1400f
            offsetX.animateTo(
                targetValue = targetX,
                animationSpec = tween(durationMillis = 250, easing = FastOutLinearInEasing)
            )
            onComplete()
            offsetX.snapTo(0f)
            offsetY.snapTo(0f)
            isSwipingOut = false
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = Color.Transparent,
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        SoftPurple.copy(alpha = 0.09f),
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.background
                    )
                )
            ),
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        UiSoundEffects.playTap(context)
                        onBack()
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Kembali",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Modern Chromatic Mode Switcher (Jelajahi / Ulas)
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(22.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.16f), RoundedCornerShape(22.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val isExplore = uiState.activeMode == "EXPLORE"
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .then(
                                if (isExplore) Modifier.background(FlueloChromaticBrush)
                                else Modifier.background(Color.Transparent)
                            )
                            .tactileClickable(role = Role.Tab) {
                                UiSoundEffects.playTap(context)
                                viewModel.onSelectMode("EXPLORE")
                            }
                            .padding(horizontal = 16.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = "Jelajahi",
                            color = if (isExplore) Color(0xFF09090B) else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .then(
                                if (!isExplore) Modifier.background(FlueloChromaticBrush)
                                else Modifier.background(Color.Transparent)
                            )
                            .tactileClickable(role = Role.Tab) {
                                UiSoundEffects.playTap(context)
                                viewModel.onSelectMode("REVIEW")
                            }
                            .padding(horizontal = 16.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = "Ulas",
                            color = if (!isExplore) Color(0xFF09090B) else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Bookmark filter quick shortcut
                val isBookmarkActive = uiState.reviewFilter == "BOOKMARKED" && uiState.activeMode == "REVIEW"
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .then(
                            if (isBookmarkActive) Modifier.background(FlueloChromaticBrush)
                            else Modifier.background(MaterialTheme.colorScheme.surfaceVariant)
                        )
                        .tactileClickable(role = Role.Button) {
                            UiSoundEffects.playTap(context)
                            if (uiState.activeMode != "REVIEW") {
                                viewModel.onSelectMode("REVIEW")
                            }
                            val newFilter = if (uiState.reviewFilter == "BOOKMARKED") "ALL_SEEN" else "BOOKMARKED"
                            viewModel.onSelectReviewFilter(newFilter)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isBookmarkActive) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "Kata bertanda",
                        tint = if (isBookmarkActive) Color(0xFF09090B) else if (uiState.bookmarkedCount > 0) accentPurpleInk() else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
        ) {
            if (uiState.isLoading) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(
                        color = SoftPurple,
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Menyiapkan kartu kosakata...",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 14.sp
                    )
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Header Progress Bar
                    Column(modifier = Modifier.fillMaxWidth().padding(top = 6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (uiState.activeMode == "EXPLORE") {
                                    "Dilihat ${uiState.seenCount}"
                                } else if (uiState.reviewFilter == "BOOKMARKED") {
                                    "Tersimpan (${uiState.reviewCards.size})"
                                } else {
                                    "Ulasan (${uiState.reviewCards.size})"
                                },
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )

                            if (uiState.activeMode == "REVIEW") {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "Semua",
                                        color = if (uiState.reviewFilter == "ALL_SEEN") accentPurpleInk() else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.tactileClickable {
                                            UiSoundEffects.playTap(context)
                                            viewModel.onSelectReviewFilter("ALL_SEEN")
                                        }
                                    )
                                    Text(
                                        text = "•",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 12.sp
                                    )
                                    Text(
                                        text = "Bertanda (${uiState.bookmarkedCount})",
                                        color = if (uiState.reviewFilter == "BOOKMARKED") accentPurpleInk() else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.tactileClickable {
                                            UiSoundEffects.playTap(context)
                                            viewModel.onSelectReviewFilter("BOOKMARKED")
                                        }
                                    )
                                }
                            } else {
                                Text(
                                    text = "${uiState.bookmarkedCount} tersimpan",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        val progressRatio = if (uiState.totalCount > 0) {
                            (uiState.seenCount.toFloat() / uiState.totalCount.toFloat()).coerceIn(0.02f, 1f)
                        } else 0f

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(progressRatio)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(FlueloChromaticBrush)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Central Card Stack
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        val activeCard = uiState.currentCard

                        if (uiState.activeMode == "EXPLORE" && uiState.isFirstPassCompleted && activeCard == null) {
                            LaunchedEffect(Unit) { UiSoundEffects.playComplete(context) }
                            FirstPassCompletedCard(
                                onSwitchToReview = {
                                    UiSoundEffects.playTap(context)
                                    viewModel.onSelectMode("REVIEW")
                                }
                            )
                        } else if (activeCard != null) {
                            val dragDistance = abs(offsetX.value)
                            val dragProgress = (dragDistance / 800f).coerceIn(0f, 1f)

                            // Subtle Deck Stack Layer 3
                            val layer3Color = getFlashcardColor(activeCard.entry.id + 2)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 400.dp, max = 490.dp)
                                    .graphicsLayer {
                                        translationY = -20.dp.toPx()
                                        scaleX = 0.89f + (dragProgress * 0.04f)
                                        scaleY = 0.89f + (dragProgress * 0.04f)
                                        rotationZ = -2.6f
                                    }
                                    .clip(RoundedCornerShape(28.dp))
                                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.65f))
                                    .border(1.dp, layer3Color.copy(alpha = 0.22f), RoundedCornerShape(28.dp))
                            )

                            // Subtle Deck Stack Layer 2
                            val layer2Color = getFlashcardColor(activeCard.entry.id + 1)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 400.dp, max = 490.dp)
                                    .graphicsLayer {
                                        translationY = (-10.dp.toPx()) * (1f - dragProgress)
                                        scaleX = 0.945f + (dragProgress * 0.055f)
                                        scaleY = 0.945f + (dragProgress * 0.055f)
                                        rotationZ = 1.4f * (1f - dragProgress)
                                    }
                                    .clip(RoundedCornerShape(28.dp))
                                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f))
                                    .border(1.dp, layer2Color.copy(alpha = 0.32f), RoundedCornerShape(28.dp))
                            )

                            // Active Top Card
                            val rotationZ = (offsetX.value / 42f).coerceIn(-26f, 26f)
                            val cardAlpha = (1f - (dragDistance / 1600f)).coerceIn(0.25f, 1f)

                            VocabularyCardView(
                                item = activeCard,
                                isFlipped = uiState.isFlipped,
                                isSpeaking = uiState.isSpeaking,
                                onFlip = {
                                    UiSoundEffects.playFlip(context)
                                    viewModel.onFlipCard()
                                },
                                onSpeak = { viewModel.onSpeakHeadword() },
                                onToggleBookmark = {
                                    if (!activeCard.progress.isBookmarked) {
                                        UiSoundEffects.playBookmark(context)
                                    } else {
                                        UiSoundEffects.playTap(context)
                                    }
                                    viewModel.onToggleBookmark()
                                },
                                reducedMotion = false,
                                hapticFeedbackEnabled = true,
                                modifier = Modifier
                                    .graphicsLayer {
                                        translationX = offsetX.value
                                        translationY = offsetY.value
                                        this.rotationZ = rotationZ
                                        alpha = cardAlpha
                                    }
                                    .pointerInput(activeCard.entry.id) {
                                        detectDragGestures(
                                            onDragStart = { },
                                            onDrag = { change, dragAmount ->
                                                if (!isSwipingOut) {
                                                    change.consume()
                                                    coroutineScope.launch {
                                                        offsetX.snapTo(offsetX.value + dragAmount.x)
                                                        offsetY.snapTo((offsetY.value + dragAmount.y * 0.25f).coerceIn(-120f, 120f))
                                                    }
                                                }
                                            },
                                            onDragEnd = {
                                                if (isSwipingOut) return@detectDragGestures
                                                val swipeThreshold = 220f
                                                if (offsetX.value < -swipeThreshold) {
                                                    performSwipe(-1) { viewModel.onNextCard() }
                                                } else if (offsetX.value > swipeThreshold) {
                                                    performSwipe(1) { viewModel.onPreviousCard() }
                                                } else {
                                                    coroutineScope.launch {
                                                        launch {
                                                            offsetX.animateTo(
                                                                targetValue = 0f,
                                                                animationSpec = spring(
                                                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                                                    stiffness = Spring.StiffnessMedium
                                                                )
                                                            )
                                                        }
                                                        launch {
                                                            offsetY.animateTo(
                                                                targetValue = 0f,
                                                                animationSpec = spring(stiffness = Spring.StiffnessMedium)
                                                            )
                                                        }
                                                    }
                                                }
                                            },
                                            onDragCancel = {
                                                coroutineScope.launch {
                                                    offsetX.animateTo(0f, spring(stiffness = Spring.StiffnessMedium))
                                                    offsetY.animateTo(0f, spring(stiffness = Spring.StiffnessMedium))
                                                }
                                            }
                                        )
                                    }
                            )
                        } else {
                            EmptyReviewState(
                                isBookmarkedFilter = uiState.reviewFilter == "BOOKMARKED",
                                onSwitchToExplore = {
                                    UiSoundEffects.playTap(context)
                                    viewModel.onSelectMode("EXPLORE")
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Bottom Controls
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 18.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surface)
                                .border(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f), CircleShape)
                                .tactileClickable(role = Role.Button) {
                                    performSwipe(1) { viewModel.onPreviousCard() }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = "Kata sebelumnya",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        if (uiState.activeMode == "REVIEW" && uiState.reviewCards.isNotEmpty()) {
                            Text(
                                text = "${uiState.reviewIndex + 1} / ${uiState.reviewCards.size}",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        } else {
                            Text(
                                text = "Geser untuk lanjut",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(FlueloChromaticBrush)
                                .tactileClickable(role = Role.Button) {
                                    performSwipe(-1) { viewModel.onNextCard() }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                                contentDescription = "Kata berikutnya",
                                tint = Color(0xFF09090B)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FirstPassCompletedCard(
    onSwitchToReview: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(MaterialTheme.colorScheme.surface)
            .background(FlueloChromaticSurfaceWash)
            .border(1.dp, FlueloChromaticBorderBrush, RoundedCornerShape(28.dp))
            .padding(28.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(FlueloChromaticBrush),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = null,
                    tint = Color(0xFF09090B),
                    modifier = Modifier.size(30.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Luar Biasa!",
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Semua kartu kosakata sudah kamu jelajahi. Lanjutkan mengulang di mode Ulas.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(22.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(FlueloChromaticBrush)
                    .tactileClickable(role = Role.Button, onClick = onSwitchToReview),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Mulai Mode Ulas",
                    color = Color(0xFF09090B),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun EmptyReviewState(
    isBookmarkedFilter: Boolean,
    onSwitchToExplore: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.16f), RoundedCornerShape(28.dp))
            .padding(28.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = if (isBookmarkedFilter) Icons.Outlined.BookmarkBorder else Icons.Outlined.Layers,
                contentDescription = null,
                tint = accentPurpleInk(),
                modifier = Modifier.size(48.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = if (isBookmarkedFilter) "Belum Ada Kata Bertanda" else "Belum Ada Kata untuk Diulas",
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (isBookmarkedFilter) {
                    "Tekan ikon markah pada kartu kosakata untuk menyimpannya di sini."
                } else {
                    "Buka beberapa kartu di mode Jelajahi dulu untuk mulai mengulas."
                },
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                lineHeight = 19.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(FlueloChromaticBrush)
                    .tactileClickable(role = Role.Button, onClick = onSwitchToExplore)
                    .padding(horizontal = 24.dp, vertical = 13.dp)
            ) {
                Text(
                    text = "Jelajahi Kosakata",
                    color = Color(0xFF09090B),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
