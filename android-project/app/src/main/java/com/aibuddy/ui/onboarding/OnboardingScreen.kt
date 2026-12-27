package com.aibuddy.ui.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aibuddy.audio.UiSoundEffects
import com.aibuddy.data.preferences.AppLanguage
import com.aibuddy.data.preferences.EnglishLevel
import com.aibuddy.data.preferences.LearningGoal
import com.aibuddy.data.security.ApiKeyValidationResult
import com.aibuddy.ui.components.ByokApiKeyPanel
import com.aibuddy.ui.components.FlueloBrandMark
import com.aibuddy.ui.components.tactileClickable
import com.aibuddy.ui.theme.FlueloChromaticBorderBrush
import com.aibuddy.ui.theme.FlueloChromaticBrush
import com.aibuddy.ui.theme.FlueloChromaticSurfaceWash
import com.aibuddy.ui.theme.SoftPurple
import com.aibuddy.ui.theme.accentPurpleInk
import com.aibuddy.ui.viewmodel.ApiKeyTestUiState

/**
 * Crisp 3-step onboarding with directional horizontal slide transitions:
 * 1. Welcome + Language + Name
 * 2. English Level & Goal
 * 3. Gemini API Key (optional skip)
 */
@Composable
fun OnboardingScreen(
    initialName: String,
    initialLanguage: AppLanguage,
    initialLevel: EnglishLevel,
    initialGoal: LearningGoal,
    hasSavedKey: Boolean,
    maskedKey: String,
    apiKeyTestState: ApiKeyTestUiState,
    onTestAndSaveKey: (String) -> Unit,
    onComplete: (name: String, language: AppLanguage, level: EnglishLevel, goal: LearningGoal) -> Unit
) {
    val context = LocalContext.current
    var step by remember { mutableIntStateOf(0) }
    var nameInput by remember { mutableStateOf(if (initialName == "Teman") "" else initialName) }
    var selectedLanguage by remember { mutableStateOf(initialLanguage) }
    var selectedLevel by remember { mutableStateOf(initialLevel) }
    var selectedGoal by remember { mutableStateOf(initialGoal) }

    val isIndonesian = selectedLanguage == AppLanguage.INDONESIAN
    val keyVerified = hasSavedKey || (apiKeyTestState is ApiKeyTestUiState.Completed &&
        (apiKeyTestState.result is ApiKeyValidationResult.Valid || apiKeyTestState.result is ApiKeyValidationResult.QuotaLimited))

    val animatedProgress by animateFloatAsState(
        targetValue = (step + 1) / 3f,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow),
        label = "onboarding_progress"
    )

    Scaffold(
        containerColor = Color.Transparent,
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        SoftPurple.copy(alpha = 0.12f),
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
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (step > 0) {
                    IconButton(
                        onClick = {
                            UiSoundEffects.playTap(context)
                            step--
                        },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.16f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = if (isIndonesian) "Kembali" else "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.size(44.dp))
                }

                // Smooth animated progress track
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(animatedProgress)
                            .clip(RoundedCornerShape(3.dp))
                            .background(FlueloChromaticBrush)
                    )
                }

                Text(
                    text = "${step + 1}/3",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .navigationBarsPadding()
        ) {
            AnimatedContent(
                targetState = step,
                transitionSpec = {
                    val forward = targetState > initialState
                    val slideIn = slideInHorizontally(
                        initialOffsetX = { full -> if (forward) full / 4 else -full / 4 },
                        animationSpec = tween(260, easing = FastOutSlowInEasing)
                    ) + fadeIn(tween(200))
                    val slideOut = slideOutHorizontally(
                        targetOffsetX = { full -> if (forward) -full / 4 else full / 4 },
                        animationSpec = tween(220, easing = FastOutSlowInEasing)
                    ) + fadeOut(tween(160))
                    slideIn togetherWith slideOut
                },
                modifier = Modifier.weight(1f),
                label = "onboarding_step"
            ) { currentStep ->
                when (currentStep) {
                    0 -> StepWelcomeAndIdentity(
                        nameInput = nameInput,
                        onNameChange = { nameInput = it },
                        selectedLanguage = selectedLanguage,
                        onLanguageChange = { selectedLanguage = it }
                    )
                    1 -> StepLevelAndGoal(
                        isIndonesian = isIndonesian,
                        selectedLevel = selectedLevel,
                        onLevelChange = { selectedLevel = it },
                        selectedGoal = selectedGoal,
                        onGoalChange = { selectedGoal = it }
                    )
                    else -> StepByokSetup(
                        isIndonesian = isIndonesian,
                        hasSavedKey = hasSavedKey,
                        maskedKey = maskedKey,
                        apiKeyTestState = apiKeyTestState,
                        onTestAndSaveKey = onTestAndSaveKey
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                if (step < 2) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(FlueloChromaticBrush)
                            .tactileClickable(role = Role.Button) {
                                UiSoundEffects.playTap(context)
                                step++
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isIndonesian) "Lanjut" else "Continue",
                            color = Color(0xFF09090B),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .then(
                                if (keyVerified) Modifier.background(FlueloChromaticBrush)
                                else Modifier
                                    .background(MaterialTheme.colorScheme.surface)
                                    .border(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f), RoundedCornerShape(18.dp))
                            )
                            .tactileClickable(role = Role.Button) {
                                if (keyVerified) UiSoundEffects.playComplete(context) else UiSoundEffects.playTap(context)
                                onComplete(
                                    nameInput.trim().ifBlank { if (isIndonesian) "Teman" else "Friend" },
                                    selectedLanguage,
                                    selectedLevel,
                                    selectedGoal
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (keyVerified) {
                                if (isIndonesian) "Mulai Belajar" else "Start Learning"
                            } else {
                                if (isIndonesian) "Lewati Dulu" else "Skip for Now"
                            },
                            color = if (keyVerified) Color(0xFF09090B) else MaterialTheme.colorScheme.onSurface,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StepWelcomeAndIdentity(
    nameInput: String,
    onNameChange: (String) -> Unit,
    selectedLanguage: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit
) {
    val context = LocalContext.current
    val isIndonesian = selectedLanguage == AppLanguage.INDONESIAN

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(14.dp))

        // Frameless aesthetic shadow-cat brand mark (matches Learn header)
        FlueloBrandMark(
            size = 86.dp,
            contentDesc = "Fluelo"
        )

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = if (isIndonesian) "Halo, selamat datang" else "Welcome to Fluelo",
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 26.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = if (isIndonesian) {
                "Teman latihan bahasa Inggris bilingual."
            } else {
                "Your bilingual English speaking companion."
            },
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(30.dp))

        Text(
            text = if (isIndonesian) "Bahasa" else "Language",
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.14f), RoundedCornerShape(16.dp))
                .padding(5.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            AppLanguage.entries.forEach { lang ->
                val selected = lang == selectedLanguage
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .then(
                            if (selected) Modifier.background(FlueloChromaticBrush)
                            else Modifier.background(Color.Transparent)
                        )
                        .tactileClickable(role = Role.RadioButton) {
                            UiSoundEffects.playTap(context)
                            onLanguageChange(lang)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = lang.displayName,
                        color = if (selected) Color(0xFF09090B) else MaterialTheme.colorScheme.onSurface,
                        fontSize = 13.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = if (isIndonesian) "Nama panggilan" else "Your name",
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = nameInput,
            onValueChange = { if (it.length <= 32) onNameChange(it) },
            placeholder = {
                Text(if (isIndonesian) "Tulis nama panggilanmu" else "Enter your nickname")
            },
            singleLine = true,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Person,
                    contentDescription = null,
                    tint = accentPurpleInk()
                )
            },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun StepLevelAndGoal(
    isIndonesian: Boolean,
    selectedLevel: EnglishLevel,
    onLevelChange: (EnglishLevel) -> Unit,
    selectedGoal: LearningGoal,
    onGoalChange: (LearningGoal) -> Unit
) {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(
            text = if (isIndonesian) "Level & tujuanmu" else "Your level & goal",
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 23.sp,
            fontWeight = FontWeight.ExtraBold
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = if (isIndonesian) "Level Bahasa Inggris" else "English Level",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            EnglishLevel.entries.forEach { level ->
                val isSelected = level == selectedLevel
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .then(
                            if (isSelected) {
                                Modifier
                                    .background(FlueloChromaticSurfaceWash)
                                    .border(1.2.dp, FlueloChromaticBorderBrush, RoundedCornerShape(16.dp))
                            } else {
                                Modifier.border(
                                    1.dp,
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.14f),
                                    RoundedCornerShape(16.dp)
                                )
                            }
                        )
                        .tactileClickable(role = Role.RadioButton) {
                            UiSoundEffects.playTap(context)
                            onLevelChange(level)
                        }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isIndonesian) level.labelId else level.labelEn,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 15.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = accentPurpleInk(),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = if (isIndonesian) "Tujuan Utama" else "Main Goal",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            LearningGoal.entries.forEach { goal ->
                val isSelected = goal == selectedGoal
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .then(
                            if (isSelected) {
                                Modifier
                                    .background(FlueloChromaticSurfaceWash)
                                    .border(1.2.dp, FlueloChromaticBorderBrush, RoundedCornerShape(16.dp))
                            } else {
                                Modifier.border(
                                    1.dp,
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.14f),
                                    RoundedCornerShape(16.dp)
                                )
                            }
                        )
                        .tactileClickable(role = Role.RadioButton) {
                            UiSoundEffects.playTap(context)
                            onGoalChange(goal)
                        }
                        .padding(horizontal = 16.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isIndonesian) goal.labelId else goal.labelEn,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 14.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = accentPurpleInk(),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StepByokSetup(
    isIndonesian: Boolean,
    hasSavedKey: Boolean,
    maskedKey: String,
    apiKeyTestState: ApiKeyTestUiState,
    onTestAndSaveKey: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = if (isIndonesian) "Hubungkan Gemini AI" else "Connect Gemini AI",
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold
        )

        ByokApiKeyPanel(
            initialKey = "",
            hasSavedKey = hasSavedKey,
            maskedKey = maskedKey,
            testState = apiKeyTestState,
            isIndonesian = isIndonesian,
            showMascotGuide = true,
            onTestAndSave = onTestAndSaveKey
        )
    }
}
