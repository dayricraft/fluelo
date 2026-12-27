package com.aibuddy.ui.shell

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aibuddy.audio.UiSoundEffects
import com.aibuddy.data.history.model.ConversationSessionEntity
import com.aibuddy.data.preferences.AppLanguage
import com.aibuddy.data.preferences.UserPreferences
import com.aibuddy.domain.learn.UnitActivity
import com.aibuddy.domain.practice.PracticeScenarioItem
import com.aibuddy.domain.profile.ProfileStatsCalculator
import com.aibuddy.live.AudioSessionState
import com.aibuddy.ui.components.ByokRequiredDialog
import com.aibuddy.ui.components.ChromaticCatCharacter
import com.aibuddy.ui.components.tactileClickable
import com.aibuddy.ui.learn.LearnScreen
import com.aibuddy.ui.practice.PracticeScreen
import com.aibuddy.ui.profile.ProfileScreen
import com.aibuddy.ui.theme.FlueloChromaticBorderBrush
import com.aibuddy.ui.theme.FlueloChromaticBrush
import com.aibuddy.ui.theme.FlueloChromaticSurfaceWash
import com.aibuddy.ui.theme.FlueloNavPillBrush
import com.aibuddy.ui.theme.SoftPurple
import com.aibuddy.ui.theme.WarningAmber
import com.aibuddy.ui.theme.accentPurpleInk

enum class MainTab(
    val labelId: String,
    val labelEn: String,
    val icon: ImageVector
) {
    LEARN("Belajar", "Learn", Icons.AutoMirrored.Outlined.MenuBook),
    PRACTICE("Latihan", "Practice", Icons.Outlined.Forum),
    CALL("Telepon", "Call", Icons.Outlined.Call),
    PROFILE("Profil", "Profile", Icons.Outlined.Person)
}

/**
 * 4-Tab Floating Navigation Shell (Learn, Practice, Call, Profile) with directional
 * slide transitions, spring-sliding active dock pill, and soft-gate BYOK checks.
 */
@Composable
fun MainShellScreen(
    userPreferences: UserPreferences,
    sessionState: AudioSessionState,
    sessions: List<ConversationSessionEntity>,
    bookmarkedWordsCount: Int,
    completedLearnActivities: Set<String>,
    learnActivityTimestamps: List<Long> = emptyList(),
    hasApiKey: Boolean,
    onStartFreeCall: () -> Unit,
    onReturnToActiveCall: () -> Unit,
    onStartFreeChat: () -> Unit,
    onStartScenarioVoice: (PracticeScenarioItem) -> Unit,
    onStartScenarioChat: (PracticeScenarioItem) -> Unit,
    onOpenLearnReading: (UnitActivity) -> Unit,
    onOpenLearnGrammar: (UnitActivity) -> Unit,
    onStartLearnRoleplayVoice: (UnitActivity) -> Unit,
    onStartLearnRoleplayChat: (UnitActivity) -> Unit,
    onNavigateToFlashcards: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onUpdateUserName: (String) -> Unit,
    onUpdateAvatarMascot: (String?) -> Unit,
    onAiVoiceChange: (String) -> Unit = {}
) {
    var selectedTab by rememberSaveable { mutableStateOf(MainTab.LEARN) }
    var showByokGateDialog by remember { mutableStateOf(false) }

    val shellContext = LocalContext.current
    val isIndonesian = userPreferences.language == AppLanguage.INDONESIAN
    val streakStats = remember(sessions, learnActivityTimestamps) {
        ProfileStatsCalculator.calculateStreak(
            sessions.map { it.startTimeEpochMs } + learnActivityTimestamps
        )
    }
    var lastObservedStreak by rememberSaveable { mutableIntStateOf(-1) }
    LaunchedEffect(streakStats.currentStreakDays) {
        if (lastObservedStreak >= 0 && streakStats.currentStreakDays > lastObservedStreak) {
            UiSoundEffects.playStreak(shellContext)
        }
        lastObservedStreak = streakStats.currentStreakDays
    }

    fun requireApiKeyOrRun(action: () -> Unit) {
        if (hasApiKey) {
            action()
        } else {
            showByokGateDialog = true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AnimatedContent(
            targetState = selectedTab,
            transitionSpec = {
                val moveRight = targetState.ordinal > initialState.ordinal
                val enter = slideInHorizontally(
                    initialOffsetX = { width -> if (moveRight) width / 5 else -width / 5 },
                    animationSpec = tween(260, easing = FastOutSlowInEasing)
                ) + fadeIn(tween(200))
                val exit = slideOutHorizontally(
                    targetOffsetX = { width -> if (moveRight) -width / 5 else width / 5 },
                    animationSpec = tween(210, easing = FastOutSlowInEasing)
                ) + fadeOut(tween(150))
                enter togetherWith exit
            },
            modifier = Modifier.fillMaxSize(),
            label = "main_tab_content"
        ) { tab ->
            when (tab) {
                MainTab.LEARN -> LearnScreen(
                    userPreferences = userPreferences,
                    streakDays = streakStats.currentStreakDays,
                    bookmarkedWordsCount = bookmarkedWordsCount,
                    completedActivityIds = completedLearnActivities,
                    onOpenFlashcards = onNavigateToFlashcards,
                    onOpenReading = onOpenLearnReading,
                    onOpenGrammar = onOpenLearnGrammar,
                    onStartRoleplayVoice = { act ->
                        requireApiKeyOrRun { onStartLearnRoleplayVoice(act) }
                    },
                    onStartRoleplayChat = { act ->
                        requireApiKeyOrRun { onStartLearnRoleplayChat(act) }
                    }
                )
                MainTab.PRACTICE -> PracticeScreen(
                    isIndonesian = isIndonesian,
                    onOpenHistory = onNavigateToHistory,
                    onStartFreeChat = { requireApiKeyOrRun(onStartFreeChat) },
                    onStartScenarioVoice = { scenario ->
                        requireApiKeyOrRun { onStartScenarioVoice(scenario) }
                    },
                    onStartScenarioChat = { scenario ->
                        requireApiKeyOrRun { onStartScenarioChat(scenario) }
                    }
                )
                MainTab.CALL -> CallTabContent(
                    userPreferences = userPreferences,
                    sessionState = sessionState,
                    hasApiKey = hasApiKey,
                    onStartCall = {
                        if (sessionState != AudioSessionState.IDLE) {
                            onReturnToActiveCall()
                        } else {
                            requireApiKeyOrRun(onStartFreeCall)
                        }
                    },
                    onOpenSettings = onNavigateToSettings,
                    onOpenHistory = onNavigateToHistory,
                    onAiVoiceChange = onAiVoiceChange
                )
                MainTab.PROFILE -> ProfileScreen(
                    userPreferences = userPreferences,
                    sessions = sessions,
                    learnActivityTimestamps = learnActivityTimestamps,
                    bookmarkedWordsCount = bookmarkedWordsCount,
                    onUpdateUserName = onUpdateUserName,
                    onUpdateAvatarMascot = onUpdateAvatarMascot,
                    onOpenSettings = onNavigateToSettings,
                    onOpenFlashcards = onNavigateToFlashcards
                )
            }
        }

        // Active Voice Call Return Banner
        if (sessionState != AudioSessionState.IDLE) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(start = 20.dp, end = 20.dp, bottom = 86.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(FlueloChromaticBrush)
                    .tactileClickable(onClick = onReturnToActiveCall)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Call,
                        contentDescription = null,
                        tint = Color(0xFF09090B),
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (isIndonesian) "Panggilan aktif" else "Call in progress",
                        color = Color(0xFF09090B),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = Color(0xFF09090B)
                )
            }
        }

        FloatingBottomNavBar(
            selectedTab = selectedTab,
            isIndonesian = isIndonesian,
            onSelectTab = { selectedTab = it },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 12.dp)
        )
    }

    if (showByokGateDialog) {
        ByokRequiredDialog(
            isIndonesian = isIndonesian,
            onDismiss = { showByokGateDialog = false },
            onGoToSettings = {
                showByokGateDialog = false
                onNavigateToSettings()
            }
        )
    }
}

@Composable
private fun FloatingBottomNavBar(
    selectedTab: MainTab,
    isIndonesian: Boolean,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeTabInk = accentPurpleInk()
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val tabs = MainTab.entries

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(12.dp, RoundedCornerShape(32.dp)),
        shape = RoundedCornerShape(32.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = SoftPurple.copy(alpha = 0.22f)
        )
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp)
        ) {
            val slotWidth = maxWidth / tabs.size
            val indicatorOffset by animateDpAsState(
                targetValue = slotWidth * selectedTab.ordinal,
                animationSpec = spring(
                    dampingRatio = 0.78f,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "nav_pill_offset"
            )

            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(slotWidth)
                    .height(52.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(FlueloNavPillBrush)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { tab ->
                    val isSelected = tab == selectedTab
                    val iconScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.10f else 1.0f,
                        animationSpec = spring(
                            dampingRatio = 0.6f,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "tab_icon_scale"
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .clip(RoundedCornerShape(26.dp))
                            .tactileClickable(
                                pressedScale = 0.94f,
                                hapticEnabled = false,
                                role = Role.Tab
                            ) {
                                if (!isSelected) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    UiSoundEffects.playTap(context)
                                    onSelectTab(tab)
                                }
                            },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = if (isIndonesian) tab.labelId else tab.labelEn,
                            tint = if (isSelected) activeTabInk else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .size(22.dp)
                                .graphicsLayer {
                                    scaleX = iconScale
                                    scaleY = iconScale
                                }
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (isIndonesian) tab.labelId else tab.labelEn,
                            color = if (isSelected) activeTabInk else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CallTabContent(
    userPreferences: UserPreferences,
    sessionState: AudioSessionState,
    hasApiKey: Boolean,
    onStartCall: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenHistory: () -> Unit,
    onAiVoiceChange: (String) -> Unit
) {
    val context = LocalContext.current
    val isIndonesian = userPreferences.language == AppLanguage.INDONESIAN
    var showVoicePickerSheet by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        SoftPurple.copy(alpha = 0.16f),
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .statusBarsPadding()
            .padding(horizontal = 24.dp)
            .padding(top = 12.dp, bottom = 112.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(
                        1.dp,
                        if (hasApiKey) SoftPurple.copy(alpha = 0.35f) else WarningAmber.copy(alpha = 0.45f),
                        RoundedCornerShape(20.dp)
                    )
                    .tactileClickable {
                        UiSoundEffects.playTap(context)
                        if (hasApiKey) showVoicePickerSheet = true else onOpenSettings()
                    }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = if (hasApiKey) Icons.Outlined.GraphicEq else Icons.Outlined.Key,
                    contentDescription = null,
                    tint = if (hasApiKey) accentPurpleInk() else WarningAmber,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = if (hasApiKey) userPreferences.aiVoice else {
                        if (isIndonesian) "Atur API Key" else "Set API Key"
                    },
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                if (hasApiKey) {
                    Icon(
                        imageVector = Icons.Outlined.KeyboardArrowDown,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            IconButton(
                onClick = onOpenHistory,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Icon(
                    imageVector = Icons.Outlined.History,
                    contentDescription = if (isIndonesian) "Riwayat" else "History",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (isIndonesian) "Telepon Buddy" else "Call with Buddy",
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )

            Box(
                modifier = Modifier.size(188.dp),
                contentAlignment = Alignment.Center
            ) {
                ChromaticCatCharacter(
                    sessionState = sessionState,
                    audioAmplitude = 0f,
                    reducedMotion = false,
                    modifier = Modifier.size(176.dp)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Buddy",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "AI English Tutor",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp
                )
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isIndonesian) {
                        "Ngobrol bebas pakai bahasa Inggris atau campur Indonesia. Aku bantu kalau kamu bingung."
                    } else {
                        "Speak freely with me. I will support you whenever you get stuck."
                    },
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 15.dp)
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(FlueloChromaticBrush)
                .tactileClickable(role = Role.Button, onClick = onStartCall),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Call,
                    contentDescription = null,
                    tint = Color(0xFF09090B),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = if (sessionState != AudioSessionState.IDLE) {
                        if (isIndonesian) "Kembali ke Panggilan" else "Return to Call"
                    } else {
                        if (isIndonesian) "Mulai Panggilan" else "Start Call"
                    },
                    color = Color(0xFF09090B),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }

    if (showVoicePickerSheet) {
        val voiceOptions = listOf(
            Triple("Puck", "Ramah & Ceria (Pria)", "Upbeat & Friendly (Male)"),
            Triple("Aoede", "Hangat & Lembut (Wanita)", "Warm & Gentle (Female)"),
            Triple("Leda", "Ekspresif & Lincah (Wanita)", "Youthful & Lively (Female)"),
            Triple("Kore", "Jelas & Tegas (Wanita)", "Clear & Firm (Female)"),
            Triple("Charon", "Tenang & Informatif (Pria)", "Calm & Informative (Male)"),
            Triple("Fenrir", "Energik & Antusias (Pria)", "Energetic & Excitable (Male)")
        )
        ModalBottomSheet(
            onDismissRequest = { showVoicePickerSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (isIndonesian) "Pilih Suara Buddy" else "Choose Buddy Voice",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                voiceOptions.forEach { (voiceName, descId, descEn) ->
                    val isSelected = userPreferences.aiVoice.equals(voiceName, ignoreCase = true)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .then(
                                if (isSelected) {
                                    Modifier
                                        .background(FlueloChromaticSurfaceWash)
                                        .border(1.dp, FlueloChromaticBorderBrush, RoundedCornerShape(14.dp))
                                } else {
                                    Modifier.background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                                }
                            )
                            .tactileClickable(role = Role.RadioButton) {
                                UiSoundEffects.playTap(context)
                                onAiVoiceChange(voiceName)
                                showVoicePickerSheet = false
                            }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.GraphicEq,
                                contentDescription = null,
                                tint = if (isSelected) accentPurpleInk() else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(19.dp)
                            )
                            Column {
                                Text(
                                    text = voiceName,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isIndonesian) descId else descEn,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 12.sp
                                )
                            }
                        }
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                tint = accentPurpleInk(),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
