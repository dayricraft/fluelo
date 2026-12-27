package com.aibuddy.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aibuddy.audio.UiSoundEffects
import com.aibuddy.data.security.ApiKeyValidationResult
import com.aibuddy.ui.theme.ErrorRed
import com.aibuddy.ui.theme.FlueloChromaticBorderBrush
import com.aibuddy.ui.theme.FlueloChromaticBrush
import com.aibuddy.ui.theme.FlueloChromaticSurfaceWash
import com.aibuddy.ui.theme.NeonLime
import com.aibuddy.ui.theme.SoftPurple
import com.aibuddy.ui.theme.WarningAmber
import com.aibuddy.ui.theme.accentLimeInk
import com.aibuddy.ui.theme.accentPurpleInk
import com.aibuddy.ui.viewmodel.ApiKeyTestUiState

const val GOOGLE_AI_STUDIO_KEY_URL = "https://aistudio.google.com/apikey"

/**
 * Concise, clean BYOK API key entry + quick Google AI Studio shortcut + instant validation.
 */
@Composable
fun ByokApiKeyPanel(
    initialKey: String,
    hasSavedKey: Boolean,
    maskedKey: String,
    testState: ApiKeyTestUiState,
    isIndonesian: Boolean,
    showMascotGuide: Boolean = true,
    onTestAndSave: (String) -> Unit,
    onClearKey: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var apiKeyInput by remember(initialKey) { mutableStateOf(initialKey) }
    var isKeyVisible by remember { mutableStateOf(false) }
    var isGuideExpanded by remember { mutableStateOf(false) }

    val bramExpression = when (testState) {
        is ApiKeyTestUiState.Testing -> MascotExpression.FOCUS
        is ApiKeyTestUiState.Completed -> when (testState.result) {
            is ApiKeyValidationResult.Valid -> MascotExpression.HAPPY
            is ApiKeyValidationResult.QuotaLimited -> MascotExpression.NORMAL
            is ApiKeyValidationResult.InvalidKey,
            is ApiKeyValidationResult.NetworkError,
            ApiKeyValidationResult.EmptyKey -> MascotExpression.SURPRISED
        }
        ApiKeyTestUiState.Idle -> if (hasSavedKey) MascotExpression.HAPPY else MascotExpression.NORMAL
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (showMascotGuide) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FlueloMascotCharacter(
                    mascot = MascotId.BRAM,
                    expression = bramExpression,
                    showShadow = false,
                    modifier = Modifier.size(62.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Gemini API Key",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (isIndonesian) {
                            "Tempel kunci dari Google AI Studio. Tersimpan terenkripsi di perangkatmu."
                        } else {
                            "Paste your key from Google AI Studio. Stored encrypted on this device."
                        },
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                }
            }
        }

        // Direct action row: Open AI Studio + quick guide toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(GOOGLE_AI_STUDIO_KEY_URL))
                    runCatching { context.startActivity(intent) }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 44.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                    contentDescription = null,
                    tint = accentPurpleInk(),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Google AI Studio",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            OutlinedButton(
                onClick = { isGuideExpanded = !isGuideExpanded },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.heightIn(min = 44.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                    contentDescription = null,
                    tint = accentPurpleInk(),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isIndonesian) "Cara" else "Guide",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        AnimatedVisibility(
            visible = isGuideExpanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.16f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    val steps = if (isIndonesian) {
                        listOf(
                            "1. Buka Google AI Studio dan login Google.",
                            "2. Pilih 'Create API key'.",
                            "3. Salin key (AIza...), tempel di bawah, lalu ketuk Simpan."
                        )
                    } else {
                        listOf(
                            "1. Open Google AI Studio and sign in.",
                            "2. Tap 'Create API key'.",
                            "3. Copy the key (AIza...), paste below, then tap Save."
                        )
                    }
                    steps.forEach { step ->
                        Text(
                            text = step,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp,
                            lineHeight = 17.sp
                        )
                    }
                }
            }
        }

        if (hasSavedKey) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .background(FlueloChromaticSurfaceWash)
                    .border(1.dp, FlueloChromaticBorderBrush, RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(FlueloChromaticBrush),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Key,
                            contentDescription = null,
                            tint = Color(0xFF09090B),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = if (isIndonesian) "API Key aktif dan tersimpan" else "API Key active and saved",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                if (onClearKey != null) {
                    TextButton(
                        onClick = {
                            apiKeyInput = ""
                            onClearKey()
                        },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                    ) {
                        Text(
                            text = if (isIndonesian) "Hapus" else "Clear",
                            color = ErrorRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        OutlinedTextField(
            value = apiKeyInput,
            onValueChange = { apiKeyInput = it },
            label = { Text("Gemini API Key") },
            placeholder = { Text("AIzaSy...") },
            singleLine = true,
            visualTransformation = if (isKeyVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Key,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            trailingIcon = {
                IconButton(
                    onClick = { isKeyVisible = !isKeyVisible },
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        imageVector = if (isKeyVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        contentDescription = if (isKeyVisible) "Hide key" else "Show key",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        val isTesting = testState is ApiKeyTestUiState.Testing
        val isReadyToSubmit = apiKeyInput.isNotBlank() && !isTesting
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .clip(RoundedCornerShape(14.dp))
                .then(
                    if (isReadyToSubmit) Modifier.background(FlueloChromaticBrush)
                    else Modifier.background(MaterialTheme.colorScheme.surfaceVariant)
                )
                .tactileClickable(enabled = isReadyToSubmit) {
                    UiSoundEffects.playTap(context)
                    onTestAndSave(apiKeyInput.trim())
                }
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            val contentTint = if (isReadyToSubmit) Color(0xFF09090B) else MaterialTheme.colorScheme.onSurfaceVariant
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (isTesting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = contentTint
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (isIndonesian) "Memeriksa..." else "Verifying...",
                        color = contentTint,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = contentTint,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isIndonesian) "Tes & Simpan" else "Test & Save",
                        color = contentTint,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = testState is ApiKeyTestUiState.Completed,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            if (testState is ApiKeyTestUiState.Completed) {
                LaunchedEffect(testState.result) {
                    when (testState.result) {
                        is ApiKeyValidationResult.Valid -> UiSoundEffects.playCorrect(context)
                        is ApiKeyValidationResult.InvalidKey,
                        ApiKeyValidationResult.EmptyKey -> UiSoundEffects.playWrong(context)
                        else -> Unit
                    }
                }
                val validInk = accentLimeInk()
                val (bgColor, iconColor, icon, msg) = when (val r = testState.result) {
                    is ApiKeyValidationResult.Valid -> Quad(
                        validInk.copy(alpha = 0.14f),
                        validInk,
                        Icons.Outlined.CheckCircle,
                        if (isIndonesian) r.messageId else r.messageEn
                    )
                    is ApiKeyValidationResult.QuotaLimited -> Quad(
                        WarningAmber.copy(alpha = 0.15f),
                        WarningAmber,
                        Icons.Outlined.WarningAmber,
                        if (isIndonesian) r.messageId else r.messageEn
                    )
                    is ApiKeyValidationResult.InvalidKey -> Quad(
                        ErrorRed.copy(alpha = 0.14f),
                        ErrorRed,
                        Icons.Outlined.ErrorOutline,
                        if (isIndonesian) r.messageId else r.messageEn
                    )
                    is ApiKeyValidationResult.NetworkError -> Quad(
                        WarningAmber.copy(alpha = 0.14f),
                        WarningAmber,
                        Icons.Outlined.WifiOff,
                        if (isIndonesian) r.messageId else r.messageEn
                    )
                    ApiKeyValidationResult.EmptyKey -> Quad(
                        ErrorRed.copy(alpha = 0.14f),
                        ErrorRed,
                        Icons.Outlined.ErrorOutline,
                        if (isIndonesian) "API Key tidak boleh kosong." else "API Key cannot be empty."
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(bgColor)
                        .padding(12.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = msg,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                }
            }
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

/**
 * Concise Soft-Gate dialog when user launches Voice or Chat before adding an API Key.
 */
@Composable
fun ByokRequiredDialog(
    isIndonesian: Boolean,
    onDismiss: () -> Unit,
    onGoToSettings: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        icon = {
            FlueloMascotCharacter(
                mascot = MascotId.BRAM,
                expression = MascotExpression.NORMAL,
                showShadow = false,
                modifier = Modifier.size(68.dp)
            )
        },
        title = {
            Text(
                text = if (isIndonesian) "Tambahkan API Key" else "Add API Key",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Text(
                text = if (isIndonesian) {
                    "Masukkan Gemini API Key di Pengaturan untuk mulai Voice dan Chat."
                } else {
                    "Add your Gemini API Key in Settings to start Voice and Chat."
                },
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp,
                lineHeight = 19.sp
            )
        },
        confirmButton = {
            Button(
                onClick = onGoToSettings,
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonLime,
                    contentColor = Color(0xFF09090B)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = if (isIndonesian) "Buka Pengaturan" else "Open Settings",
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = if (isIndonesian) "Nanti" else "Later",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    )
}
