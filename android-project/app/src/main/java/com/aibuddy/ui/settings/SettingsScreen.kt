package com.aibuddy.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aibuddy.BuildConfig
import com.aibuddy.audio.UiSoundEffects
import com.aibuddy.data.app.AppFeedbackClient
import com.aibuddy.data.app.AppUpdateManager
import com.aibuddy.data.app.UpdateCheckResult
import com.aibuddy.data.mode.CorrectionPolicy
import com.aibuddy.data.preferences.AppLanguage
import com.aibuddy.data.preferences.EnglishLevel
import com.aibuddy.data.preferences.LearningGoal
import com.aibuddy.data.preferences.ThemeMode
import com.aibuddy.data.preferences.UserPreferences
import com.aibuddy.ui.components.ByokApiKeyPanel
import com.aibuddy.ui.components.InstagramVectorIcon
import com.aibuddy.ui.components.PortfolioGlobeVectorIcon
import com.aibuddy.ui.components.WhatsAppVectorIcon
import com.aibuddy.ui.components.tactileClickable
import com.aibuddy.ui.theme.ErrorRed
import com.aibuddy.ui.theme.FlueloChromaticBorderBrush
import com.aibuddy.ui.theme.FlueloChromaticBrush
import com.aibuddy.ui.theme.FlueloChromaticSurfaceWash
import com.aibuddy.ui.theme.SoftPurple
import com.aibuddy.ui.theme.WarningAmber
import com.aibuddy.ui.theme.accentPurpleInk
import com.aibuddy.ui.viewmodel.ApiKeyTestUiState
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    userPreferences: UserPreferences,
    hasSavedApiKey: Boolean,
    maskedApiKey: String,
    initialUserKey: String,
    apiKeyTestState: ApiKeyTestUiState,
    onTestAndSaveApiKey: (String) -> Unit,
    onClearApiKey: () -> Unit,
    onEnglishLevelChange: (EnglishLevel) -> Unit,
    onLearningGoalChange: (LearningGoal) -> Unit,
    onCorrectionPolicyChange: (CorrectionPolicy) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onAiVoiceChange: (String) -> Unit,
    onClearAllHistory: () -> Unit = {},
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val isIndonesian = userPreferences.language == AppLanguage.INDONESIAN
    var showClearHistoryDialog by remember { mutableStateOf(false) }
    var showApiKeySheet by remember { mutableStateOf(false) }
    var showRateFeedbackDialog by remember { mutableStateOf(false) }
    var showUpdateDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = Color.Transparent,
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        SoftPurple.copy(alpha = 0.08f),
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
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.16f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = if (isIndonesian) "Kembali" else "Back",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Text(
                    text = if (isIndonesian) "Pengaturan" else "Settings",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .imePadding(),
            contentPadding = PaddingValues(top = 8.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // 1. Gemini API Key (hidden inside modal sheet)
            item {
                SettingsSectionHeader(
                    title = "Gemini API Key",
                    icon = Icons.Outlined.Key
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .then(
                            if (hasSavedApiKey) {
                                Modifier
                                    .background(FlueloChromaticSurfaceWash)
                                    .border(1.dp, FlueloChromaticBorderBrush, RoundedCornerShape(20.dp))
                            } else {
                                Modifier.border(
                                    1.dp,
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.14f),
                                    RoundedCornerShape(20.dp)
                                )
                            }
                        )
                        .tactileClickable {
                            UiSoundEffects.playTap(context)
                            showApiKeySheet = true
                        }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .then(
                                    if (hasSavedApiKey) Modifier.background(FlueloChromaticBrush)
                                    else Modifier.background(SoftPurple.copy(alpha = 0.16f))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Key,
                                contentDescription = null,
                                tint = if (hasSavedApiKey) Color(0xFF09090B) else accentPurpleInk(),
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Column {
                            Text(
                                text = if (isIndonesian) "Kelola API Key" else "Manage API Key",
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (hasSavedApiKey) {
                                    if (isIndonesian) "Aktif dan tersimpan" else "Active and saved"
                                } else {
                                    if (isIndonesian) "Belum diatur" else "Not configured"
                                },
                                color = if (hasSavedApiKey) accentPurpleInk() else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 2. Learning Profile
            item {
                SettingsSectionHeader(
                    title = if (isIndonesian) "Belajar" else "Learning",
                    icon = Icons.Outlined.School
                )
                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.14f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = if (isIndonesian) "Level" else "English Level",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            EnglishLevel.entries.forEach { level ->
                                val selected = userPreferences.englishLevel == level
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 42.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .then(
                                            if (selected) Modifier.background(FlueloChromaticBrush)
                                            else Modifier.background(MaterialTheme.colorScheme.surfaceVariant)
                                        )
                                        .tactileClickable(role = Role.RadioButton) {
                                            UiSoundEffects.playTap(context)
                                            onEnglishLevelChange(level)
                                        }
                                        .padding(horizontal = 6.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (isIndonesian) level.labelId else level.labelEn,
                                        color = if (selected) Color(0xFF09090B) else MaterialTheme.colorScheme.onSurface,
                                        fontSize = 12.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.12f))

                        Text(
                            text = if (isIndonesian) "Tujuan" else "Goal",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            LearningGoal.entries.forEach { goal ->
                                val selected = userPreferences.learningGoal == goal
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .then(
                                            if (selected) {
                                                Modifier
                                                    .background(FlueloChromaticSurfaceWash)
                                                    .border(1.dp, FlueloChromaticBorderBrush, RoundedCornerShape(12.dp))
                                            } else {
                                                Modifier.background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                                            }
                                        )
                                        .tactileClickable(role = Role.RadioButton) {
                                            UiSoundEffects.playTap(context)
                                            onLearningGoalChange(goal)
                                        }
                                        .padding(horizontal = 12.dp, vertical = 11.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isIndonesian) goal.labelId else goal.labelEn,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 13.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                    if (selected) {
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
            }

            // 3. Gaya Koreksi
            item {
                SettingsSectionHeader(
                    title = if (isIndonesian) "Koreksi Tutor" else "Tutor Corrections",
                    icon = Icons.Outlined.Spellcheck
                )
                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.14f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val selectedInk = accentPurpleInk()
                        CorrectionPolicy.entries.forEach { policy ->
                            val isSelected = userPreferences.correctionPolicy == policy
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(13.dp))
                                    .then(
                                        if (isSelected) {
                                            Modifier
                                                .background(FlueloChromaticSurfaceWash)
                                                .border(1.dp, FlueloChromaticBorderBrush, RoundedCornerShape(13.dp))
                                        } else {
                                            Modifier.background(Color.Transparent)
                                        }
                                    )
                                    .tactileClickable(role = Role.RadioButton) {
                                        UiSoundEffects.playTap(context)
                                        onCorrectionPolicyChange(policy)
                                    }
                                    .padding(horizontal = 12.dp, vertical = 11.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = policy.labelId,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 13.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    modifier = Modifier.weight(1f)
                                )
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = selectedInk,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Bahasa
            item {
                SettingsSectionHeader(
                    title = if (isIndonesian) "Bahasa" else "Language",
                    icon = Icons.Outlined.Language
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.14f), RoundedCornerShape(18.dp))
                        .padding(5.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    AppLanguage.entries.forEach { lang ->
                        ThemeOptionButton(
                            label = lang.displayName,
                            selected = userPreferences.language == lang,
                            icon = Icons.Outlined.Translate,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                UiSoundEffects.playTap(context)
                                onLanguageChange(lang)
                            }
                        )
                    }
                }
            }

            // 5. Tampilan
            item {
                SettingsSectionHeader(
                    title = if (isIndonesian) "Tampilan" else "Appearance",
                    icon = Icons.Outlined.DarkMode
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.14f), RoundedCornerShape(18.dp))
                        .padding(5.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    ThemeOptionButton(
                        label = if (isIndonesian) "Gelap" else "Dark",
                        selected = userPreferences.themeMode == ThemeMode.DARK,
                        icon = Icons.Outlined.DarkMode,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            UiSoundEffects.playTap(context)
                            onThemeModeChange(ThemeMode.DARK)
                        }
                    )
                    ThemeOptionButton(
                        label = if (isIndonesian) "Terang" else "Light",
                        selected = userPreferences.themeMode == ThemeMode.LIGHT,
                        icon = Icons.Outlined.LightMode,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            UiSoundEffects.playTap(context)
                            onThemeModeChange(ThemeMode.LIGHT)
                        }
                    )
                    ThemeOptionButton(
                        label = if (isIndonesian) "Sistem" else "System",
                        selected = userPreferences.themeMode == ThemeMode.SYSTEM,
                        icon = Icons.Outlined.SettingsBrightness,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            UiSoundEffects.playTap(context)
                            onThemeModeChange(ThemeMode.SYSTEM)
                        }
                    )
                }
            }

            // 6. Aplikasi (Rate & Saran + Check for Updates)
            item {
                SettingsSectionHeader(
                    title = if (isIndonesian) "Aplikasi" else "App",
                    icon = Icons.Outlined.Apps
                )
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.14f)
                    )
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .tactileClickable {
                                    UiSoundEffects.playTap(context)
                                    showRateFeedbackDialog = true
                                }
                                .padding(horizontal = 16.dp, vertical = 15.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.StarOutline,
                                    contentDescription = null,
                                    tint = accentPurpleInk(),
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = if (isIndonesian) "Beri Nilai & Saran" else "Rate App & Feedback",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.12f),
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .tactileClickable {
                                    UiSoundEffects.playTap(context)
                                    showUpdateDialog = true
                                }
                                .padding(horizontal = 16.dp, vertical = 15.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.SystemUpdate,
                                    contentDescription = null,
                                    tint = accentPurpleInk(),
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = if (isIndonesian) "Cek Pembaruan" else "Check for Updates",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // 7. Hubungi Kami (WhatsApp, Instagram, Portfolio)
            item {
                SettingsSectionHeader(
                    title = if (isIndonesian) "Hubungi Kami" else "Contact Us",
                    icon = Icons.Outlined.AlternateEmail
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ContactLogoButton(
                        label = "WhatsApp",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            UiSoundEffects.playTap(context)
                            AppFeedbackClient.openWhatsAppChat(context)
                        }
                    ) {
                        WhatsAppVectorIcon(tint = accentPurpleInk(), size = 24.dp)
                    }

                    ContactLogoButton(
                        label = "Instagram",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            UiSoundEffects.playTap(context)
                            AppFeedbackClient.openInstagram(context)
                        }
                    ) {
                        InstagramVectorIcon(tint = accentPurpleInk(), size = 24.dp)
                    }

                    ContactLogoButton(
                        label = "Website",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            UiSoundEffects.playTap(context)
                            AppFeedbackClient.openPortfolio(context)
                        }
                    ) {
                        PortfolioGlobeVectorIcon(tint = accentPurpleInk(), size = 24.dp)
                    }
                }
            }

            // 7. Data Lokal
            item {
                SettingsSectionHeader(
                    title = if (isIndonesian) "Data Lokal" else "Local Data",
                    icon = Icons.Outlined.Storage
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { showClearHistoryDialog = true },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRed),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ErrorRed.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isIndonesian) "Hapus Riwayat Latihan" else "Clear Practice History",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }

            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Fluelo v${BuildConfig.VERSION_NAME}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        fontSize = 12.sp
                    )
                }
            }
        }
    }

    if (showRateFeedbackDialog) {
        RateAndFeedbackDialog(
            userName = userPreferences.userName,
            isIndonesian = isIndonesian,
            onDismiss = { showRateFeedbackDialog = false }
        )
    }

    if (showUpdateDialog) {
        CheckForUpdatesDialog(
            isIndonesian = isIndonesian,
            onDismiss = { showUpdateDialog = false }
        )
    }

    if (showApiKeySheet) {
        ModalBottomSheet(
            onDismissRequest = { showApiKeySheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp)
                    .imePadding(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Gemini API Key",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                ByokApiKeyPanel(
                    initialKey = "",
                    hasSavedKey = hasSavedApiKey,
                    maskedKey = "",
                    testState = apiKeyTestState,
                    isIndonesian = isIndonesian,
                    showMascotGuide = false,
                    onTestAndSave = onTestAndSaveApiKey,
                    onClearKey = onClearApiKey
                )
            }
        }
    }

    if (showClearHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showClearHistoryDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = if (isIndonesian) "Hapus Riwayat?" else "Clear History?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = if (isIndonesian) {
                        "Riwayat sesi dan kalender streak akan dihapus. Bookmark Flashcards tetap tersimpan."
                    } else {
                        "Practice history and streak logs will be cleared. Flashcards bookmarks stay saved."
                    },
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onClearAllHistory()
                        showClearHistoryDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed, contentColor = Color.White)
                ) {
                    Text(if (isIndonesian) "Hapus" else "Clear", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearHistoryDialog = false }) {
                    Text(if (isIndonesian) "Batal" else "Cancel")
                }
            }
        )
    }
}

@Composable
private fun SettingsSectionHeader(
    title: String,
    icon: ImageVector
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accentPurpleInk(),
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = title,
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun ThemeOptionButton(
    label: String,
    selected: Boolean,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .heightIn(min = 42.dp)
            .clip(RoundedCornerShape(13.dp))
            .then(
                if (selected) Modifier.background(FlueloChromaticBrush)
                else Modifier.background(Color.Transparent)
            )
            .tactileClickable(role = Role.RadioButton, onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) Color(0xFF09090B) else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            color = if (selected) Color(0xFF09090B) else MaterialTheme.colorScheme.onSurface,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
private fun ContactLogoButton(
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    icon: @Composable () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.14f), RoundedCornerShape(18.dp))
            .tactileClickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 14.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(FlueloChromaticSurfaceWash)
                .border(1.dp, FlueloChromaticBorderBrush, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            icon()
        }
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

@Composable
private fun RateAndFeedbackDialog(
    userName: String,
    isIndonesian: Boolean,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var rating by remember { mutableIntStateOf(5) }
    var suggestion by remember { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }
    var submittedSuccess by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = if (isIndonesian) "Beri Nilai & Saran" else "Rate App & Feedback",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            if (submittedSuccess) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(FlueloChromaticBrush),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Color(0xFF09090B),
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Text(
                        text = if (isIndonesian) "Terima kasih atas masukanmu!" else "Thank you for your feedback!",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        (1..5).forEach { star ->
                            val active = star <= rating
                            IconButton(
                                onClick = {
                                    rating = star
                                    UiSoundEffects.playTap(context)
                                },
                                modifier = Modifier.size(44.dp)
                            ) {
                                Icon(
                                    imageVector = if (active) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                    contentDescription = "$star",
                                    tint = if (active) WarningAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = suggestion,
                        onValueChange = { if (it.length <= 400) suggestion = it },
                        placeholder = {
                            Text(
                                if (isIndonesian) "Tulis saran atau fitur yang kamu inginkan..."
                                else "Share suggestions or feature ideas..."
                            )
                        },
                        minLines = 3,
                        maxLines = 4,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            if (submittedSuccess) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(FlueloChromaticBrush)
                        .tactileClickable(onClick = onDismiss)
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = if (isIndonesian) "Selesai" else "Done",
                        color = Color(0xFF09090B),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(FlueloChromaticBrush)
                        .tactileClickable(enabled = !isSubmitting) {
                            isSubmitting = true
                            scope.launch {
                                val res = AppFeedbackClient.submitFeedback(
                                    rating = rating,
                                    suggestion = suggestion,
                                    userName = userName
                                )
                                isSubmitting = false
                                when (res) {
                                    AppFeedbackClient.FeedbackResult.SentToGoogleForm -> {
                                        UiSoundEffects.playComplete(context)
                                        submittedSuccess = true
                                    }
                                    AppFeedbackClient.FeedbackResult.FallbackToWhatsApp -> {
                                        UiSoundEffects.playTap(context)
                                        AppFeedbackClient.openWhatsAppFeedback(context, rating, suggestion, isIndonesian)
                                        onDismiss()
                                    }
                                }
                            }
                        }
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = Color(0xFF09090B)
                        )
                    } else {
                        Text(
                            text = if (isIndonesian) "Kirim" else "Send",
                            color = Color(0xFF09090B),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        },
        dismissButton = {
            if (!submittedSuccess && !isSubmitting) {
                TextButton(onClick = onDismiss) {
                    Text(if (isIndonesian) "Batal" else "Cancel")
                }
            }
        }
    )
}

@Composable
private fun CheckForUpdatesDialog(
    isIndonesian: Boolean,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isChecking by remember { mutableStateOf(true) }
    var checkResult by remember { mutableStateOf<UpdateCheckResult?>(null) }
    var isDownloading by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableFloatStateOf(0f) }
    var downloadedApk by remember { mutableStateOf<File?>(null) }
    var downloadError by remember { mutableStateOf<String?>(null) }
    var needsInstallPermission by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isChecking = true
        checkResult = AppUpdateManager.checkForUpdates(BuildConfig.VERSION_NAME)
        isChecking = false
    }

    AlertDialog(
        onDismissRequest = { if (!isDownloading) onDismiss() },
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = if (isIndonesian) "Pembaruan Aplikasi" else "App Updates",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when {
                    isChecking -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.5.dp,
                                color = SoftPurple
                            )
                            Text(
                                text = if (isIndonesian) "Memeriksa versi terbaru..." else "Checking for updates...",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 13.sp
                            )
                        }
                    }

                    checkResult is UpdateCheckResult.UpToDate -> {
                        Text(
                            text = if (isIndonesian) {
                                "Fluelo v${BuildConfig.VERSION_NAME} sudah versi terbaru."
                            } else {
                                "Fluelo v${BuildConfig.VERSION_NAME} is already up to date."
                            },
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 14.sp
                        )
                    }

                    checkResult is UpdateCheckResult.Error -> {
                        val err = checkResult as UpdateCheckResult.Error
                        Text(
                            text = if (isIndonesian) err.messageId else err.messageEn,
                            color = ErrorRed,
                            fontSize = 13.sp
                        )
                    }

                    checkResult is UpdateCheckResult.UpdateAvailable -> {
                        val rel = (checkResult as UpdateCheckResult.UpdateAvailable).release
                        Text(
                            text = if (isIndonesian) {
                                "Versi baru ${rel.versionTag} tersedia (saat ini v${BuildConfig.VERSION_NAME})."
                            } else {
                                "New version ${rel.versionTag} is available (current v${BuildConfig.VERSION_NAME})."
                            },
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        if (rel.changelog.isNotBlank()) {
                            Text(
                                text = rel.changelog.take(360),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 12.sp,
                                lineHeight = 17.sp
                            )
                        }
                        if (isDownloading) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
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
                                            .fillMaxWidth(downloadProgress.coerceIn(0.05f, 1f))
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(FlueloChromaticBrush)
                                    )
                                }
                                Text(
                                    text = if (isIndonesian) {
                                        "Mengunduh pembaruan... ${(downloadProgress * 100).toInt()}%"
                                    } else {
                                        "Downloading update... ${(downloadProgress * 100).toInt()}%"
                                    },
                                    color = accentPurpleInk(),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        if (needsInstallPermission) {
                            Text(
                                text = if (isIndonesian) {
                                    "Aktifkan izin 'Install aplikasi tidak dikenal' lalu ketuk Pasang Sekarang."
                                } else {
                                    "Allow 'Install unknown apps' then tap Install Now."
                                },
                                color = WarningAmber,
                                fontSize = 12.sp
                            )
                        }
                        if (downloadError != null) {
                            Text(text = downloadError!!, color = ErrorRed, fontSize = 12.sp)
                        }
                    }
                }
            }
        },
        confirmButton = {
            val avail = checkResult as? UpdateCheckResult.UpdateAvailable
            if (avail != null && !isDownloading) {
                val apkReady = downloadedApk
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(FlueloChromaticBrush)
                        .tactileClickable {
                            UiSoundEffects.playTap(context)
                            if (apkReady != null && apkReady.exists()) {
                                val launched = AppUpdateManager.launchApkInstaller(context, apkReady)
                                needsInstallPermission = !launched
                            } else if (!avail.release.apkDownloadUrl.isNullOrBlank()) {
                                isDownloading = true
                                downloadError = null
                                scope.launch {
                                    val result = AppUpdateManager.downloadApk(
                                        context = context,
                                        downloadUrl = avail.release.apkDownloadUrl,
                                        onProgress = { p -> downloadProgress = p }
                                    )
                                    isDownloading = false
                                    result.onSuccess { file ->
                                        downloadedApk = file
                                        UiSoundEffects.playComplete(context)
                                        val launched = AppUpdateManager.launchApkInstaller(context, file)
                                        needsInstallPermission = !launched
                                    }.onFailure {
                                        downloadError = if (isIndonesian) "Gagal mengunduh APK." else "Failed to download APK."
                                    }
                                }
                            } else {
                                AppFeedbackClient.openUrl(context, avail.release.releasePageUrl)
                            }
                        }
                        .padding(horizontal = 18.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = when {
                            apkReady != null -> if (isIndonesian) "Pasang Sekarang" else "Install Now"
                            else -> if (isIndonesian) "Unduh & Perbarui" else "Download & Update"
                        },
                        color = Color(0xFF09090B),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            } else if (!isChecking && !isDownloading) {
                TextButton(onClick = onDismiss) {
                    Text(if (isIndonesian) "Tutup" else "Close")
                }
            }
        },
        dismissButton = {
            if (checkResult is UpdateCheckResult.UpdateAvailable && !isDownloading) {
                TextButton(onClick = onDismiss) {
                    Text(if (isIndonesian) "Nanti" else "Later")
                }
            }
        }
    )
}
