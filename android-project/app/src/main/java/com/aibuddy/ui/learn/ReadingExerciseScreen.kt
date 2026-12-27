package com.aibuddy.ui.learn

import android.Manifest
import android.content.pm.PackageManager
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.aibuddy.audio.FlashcardTtsManager
import com.aibuddy.audio.UiSoundEffects
import com.aibuddy.data.learn.PronunciationEvaluator
import com.aibuddy.data.learn.PronunciationFeedback
import com.aibuddy.data.learn.SpeechReadingRecognizer
import com.aibuddy.data.security.SecureApiKeyStore
import com.aibuddy.domain.learn.ReadingScoreEngine
import com.aibuddy.domain.learn.UnitActivity
import com.aibuddy.live.AudioSessionState
import com.aibuddy.ui.components.ByokRequiredDialog
import com.aibuddy.ui.components.EditorialTutorAvatar
import com.aibuddy.ui.components.TutorMood
import com.aibuddy.ui.components.tactileClickable
import com.aibuddy.ui.theme.ErrorRed
import com.aibuddy.ui.theme.FlueloChromaticBrush
import com.aibuddy.ui.theme.NeonLime
import com.aibuddy.ui.theme.SoftPurple
import com.aibuddy.ui.theme.WarningAmber
import com.aibuddy.ui.theme.accentLimeInk
import androidx.compose.ui.graphics.luminance
import kotlinx.coroutines.launch

/**
 * Stimuler-inspired Reading & Pronunciation Exercise screen:
 * - Segmented progress bar across 3 sentences
 * - Dark card highlighting the focus word + phonetic hint
 * - Unit tutor avatar (Kevin / Shafia / Olive) + offline US TTS audio button
 * - Live Tap-to-Speak recorder evaluated by Gemini Flash multimodal audio
 */
@Composable
fun ReadingExerciseScreen(
    activity: UnitActivity,
    isIndonesian: Boolean,
    hasApiKey: Boolean,
    onCompleted: () -> Unit,
    onOpenSettings: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val apiKeyStore = remember { SecureApiKeyStore.getInstance(context) }
    val speechRecognizer = remember { SpeechReadingRecognizer(context) }
    val fallbackEvaluator = remember { PronunciationEvaluator(apiKeyProvider = { apiKeyStore.getApiKey() }) }
    val ttsManager = remember {
        FlashcardTtsManager(
            context = context,
            getCurrentSessionState = { AudioSessionState.IDLE }
        )
    }

    DisposableEffect(Unit) {
        onDispose {
            speechRecognizer.release()
            fallbackEvaluator.stopRecording()
            ttsManager.release()
        }
    }

    val items = activity.readingItems
    var currentIndex by remember { mutableIntStateOf(0) }
    var isRecording by remember { mutableStateOf(false) }
    var isEvaluating by remember { mutableStateOf(false) }
    var liveMicLevel by remember { mutableFloatStateOf(0f) }
    var livePartialText by remember { mutableStateOf("") }
    var feedback by remember { mutableStateOf<PronunciationFeedback?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var isFinished by remember { mutableStateOf(false) }
    var showByokDialog by remember { mutableStateOf(false) }

    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    fun startRecordingFlow() {
        val item = items.getOrNull(currentIndex) ?: return
        ttsManager.stop()
        errorMsg = null
        feedback = null
        livePartialText = ""

        // Primary path: Android native SpeechRecognizer -> instant auto-stop + <0.5s scoring, zero 503!
        if (speechRecognizer.isAvailable()) {
            isRecording = true
            speechRecognizer.startListening(
                onReady = { isRecording = true },
                onRmsChanged = { level -> liveMicLevel = level },
                onPartialResult = { partial -> livePartialText = partial },
                onFinalResult = { text, confidence ->
                    isRecording = false
                    liveMicLevel = 0f
                    livePartialText = ""
                    val scored = ReadingScoreEngine.score(
                        expectedSentence = item.sentence,
                        focusWord = item.focusWord,
                        phoneticHint = item.phoneticHint,
                        recognizedText = text,
                        confidence = confidence,
                        isIndonesian = isIndonesian
                    )
                    feedback = scored
                    if (scored.score >= 70) {
                        UiSoundEffects.playCorrect(context)
                    } else {
                        UiSoundEffects.playWrong(context)
                    }
                },
                onError = { errCode ->
                    isRecording = false
                    liveMicLevel = 0f
                    livePartialText = ""
                    errorMsg = when (errCode) {
                        SpeechRecognizer.ERROR_NO_MATCH,
                        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> if (isIndonesian) {
                            "Suara belum terdengar jelas. Ketuk lagi lalu ucapkan kalimatnya."
                        } else {
                            "Didn't catch that. Tap again and read the sentence clearly."
                        }
                        SpeechRecognizer.ERROR_NETWORK,
                        SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> if (isIndonesian) {
                            "Koneksi jaringan sedang lemah. Coba ulangi sebentar lagi."
                        } else {
                            "Weak network connection. Please try again."
                        }
                        else -> if (isIndonesian) {
                            "Coba ucapkan sekali lagi."
                        } else {
                            "Please try speaking again."
                        }
                    }
                }
            )
            return
        }

        // Fallback path only if device lacks Android SpeechRecognizer
        if (!hasApiKey) {
            showByokDialog = true
            return
        }
        isRecording = true
        scope.launch {
            val pcm = fallbackEvaluator.recordWithAutoStop(
                maxDurationMs = 7000L,
                noSpeechTimeoutMs = 4000L,
                trailingSilenceMs = 900L,
                onAmplitude = { amp -> liveMicLevel = amp }
            )
            isRecording = false
            liveMicLevel = 0f
            isEvaluating = true
            val result = fallbackEvaluator.evaluateReading(
                pcmBytes = pcm,
                expectedSentence = item.sentence,
                focusWord = item.focusWord,
                isIndonesian = isIndonesian
            )
            isEvaluating = false
            result.onSuccess { fb ->
                feedback = fb
                if (fb.score >= 70) {
                    UiSoundEffects.playCorrect(context)
                } else {
                    UiSoundEffects.playWrong(context)
                }
            }.onFailure { err ->
                UiSoundEffects.playWrong(context)
                errorMsg = err.localizedMessage ?: if (isIndonesian) "Gagal menilai audio." else "Failed to evaluate audio."
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasMicPermission = granted
        if (granted) startRecordingFlow()
    }

    val tutorMood = when {
        isFinished -> TutorMood.HAPPY
        isRecording -> TutorMood.LISTENING
        isEvaluating -> TutorMood.THINKING
        (feedback?.score ?: 0) >= 70 -> TutorMood.HAPPY
        else -> TutorMood.IDLE
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = if (isIndonesian) "Kembali" else "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Text(
                        text = if (isIndonesian) activity.titleId else activity.titleEn,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Segmented progress bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items.indices.forEach { idx ->
                        val filled = isFinished || idx < currentIndex || (idx == currentIndex && feedback != null)
                        val isCurrent = !isFinished && idx == currentIndex
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .then(
                                    when {
                                        filled -> Modifier.background(FlueloChromaticBrush)
                                        isCurrent -> Modifier.background(SoftPurple)
                                        else -> Modifier.background(MaterialTheme.colorScheme.surfaceVariant)
                                    }
                                )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        if (isFinished) {
            LaunchedEffect(Unit) { UiSoundEffects.playComplete(context) }
            LessonCompleteView(
                tutor = activity.tutor,
                title = if (isIndonesian) "Latihan Selesai!" else "Exercise Complete!",
                subtitle = if (isIndonesian) "Langkah berikutnya di Unit sudah terbuka." else "The next step in this Unit is now unlocked.",
                ctaLabel = if (isIndonesian) "Kembali ke Belajar" else "Back to Learn",
                onDone = {
                    onCompleted()
                    onBack()
                },
                modifier = Modifier.padding(innerPadding)
            )
            return@Scaffold
        }

        val currentItem = items.getOrNull(currentIndex) ?: return@Scaffold

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Sentence Card with highlighted target word
            AnimatedContent(
                targetState = currentIndex,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "reading_card"
            ) { idx ->
                val item = items[idx]
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.16f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 190.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        val annotated = buildHighlightedSentence(item.sentence, item.focusWord)
                        Text(
                            text = annotated,
                            fontSize = 24.sp,
                            lineHeight = 34.sp,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "${item.focusWord}  ${item.phoneticHint}",
                            color = SoftPurple,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (isIndonesian) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = item.translationId,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // Prompt label + feedback area
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isIndonesian) "UCAPKAN DENGAN LANTANG" else "READ THE SENTENCE OUT LOUD",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )

                AnimatedVisibility(visible = isRecording && livePartialText.isNotBlank()) {
                    Text(
                        text = "\"$livePartialText\"",
                        color = SoftPurple,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                }

                AnimatedVisibility(visible = feedback != null) {
                    feedback?.let { fb ->
                        val good = fb.score >= 70
                        val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
                        val retryAccent = if (isDark) WarningAmber else Color(0xFFB46900)
                        val accentColor = if (good) accentLimeInk() else retryAccent
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                accentColor.copy(alpha = 0.35f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(accentColor.copy(alpha = 0.14f))
                                        .border(1.5.dp, accentColor.copy(alpha = 0.65f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${fb.score}",
                                        color = accentColor,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (good) {
                                            if (isIndonesian) "Pelafalan jelas!" else "Clear pronunciation!"
                                        } else {
                                            if (isIndonesian) "Hampir pas, coba lagi!" else "Almost there, try once more!"
                                        },
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (fb.heardText.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "\"${fb.heardText}\"",
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontSize = 11.sp
                                        )
                                    }
                                    if (fb.tip.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = fb.tip,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontSize = 12.sp,
                                            lineHeight = 17.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = errorMsg != null) {
                    errorMsg?.let { err ->
                        Text(
                            text = err,
                            color = ErrorRed,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Bottom Control Card (Focus Word + Tutor Avatar + Listen TTS + Tap to Speak / Next)
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = currentItem.focusWord.replaceFirstChar { it.uppercase() },
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )

                        // Tutor portrait + personalized offline US TTS audio pill
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(28.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .tactileClickable {
                                    ttsManager.speak(
                                        text = currentItem.sentence,
                                        tutorId = activity.tutor.id
                                    )
                                }
                                .padding(start = 4.dp, end = 12.dp, top = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            EditorialTutorAvatar(
                                tutor = activity.tutor,
                                size = 38.dp,
                                mood = tutorMood,
                                borderWidth = 1.5.dp
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = if (isIndonesian) "Dengarkan" else "Listen",
                                tint = accentLimeInk(),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .then(
                                    if (isRecording) Modifier.background(ErrorRed)
                                    else Modifier.background(FlueloChromaticBrush)
                                )
                                .tactileClickable(enabled = !isEvaluating) {
                                    if (isRecording) {
                                        speechRecognizer.stop()
                                        fallbackEvaluator.stopRecording()
                                        isRecording = false
                                    } else if (!isEvaluating) {
                                        if (hasMicPermission) {
                                            startRecordingFlow()
                                        } else {
                                            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            val contentTint = if (isRecording) Color.White else Color(0xFF09090B)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                when {
                                    isEvaluating -> {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp,
                                            color = contentTint
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (isIndonesian) "Menilai..." else "Scoring...",
                                            color = contentTint,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    isRecording -> {
                                        Icon(Icons.Filled.Mic, contentDescription = null, tint = contentTint, modifier = Modifier.size(20.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (liveMicLevel > 0.12f) {
                                                if (isIndonesian) "Mendengarkan..." else "Listening..."
                                            } else {
                                                if (isIndonesian) "Silakan bicara..." else "Speak now..."
                                            },
                                            color = contentTint,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    else -> {
                                        Icon(Icons.Filled.Mic, contentDescription = null, tint = contentTint, modifier = Modifier.size(20.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (feedback == null) {
                                                if (isIndonesian) "Ketuk untuk Bicara" else "Tap to Speak"
                                            } else {
                                                if (isIndonesian) "Ulangi" else "Retry"
                                            },
                                            color = contentTint,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        if (feedback != null) {
                            Button(
                                onClick = {
                                    UiSoundEffects.playTap(context)
                                    if (currentIndex < items.lastIndex) {
                                        currentIndex++
                                        feedback = null
                                        errorMsg = null
                                    } else {
                                        isFinished = true
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SoftPurple,
                                    contentColor = Color(0xFF09090B)
                                ),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.height(52.dp)
                            ) {
                                Text(
                                    text = if (currentIndex < items.lastIndex) {
                                        if (isIndonesian) "Lanjut" else "Next"
                                    } else {
                                        if (isIndonesian) "Selesai" else "Finish"
                                    },
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showByokDialog) {
        ByokRequiredDialog(
            isIndonesian = isIndonesian,
            onDismiss = { showByokDialog = false },
            onGoToSettings = {
                showByokDialog = false
                onOpenSettings()
            }
        )
    }
}

private fun buildHighlightedSentence(sentence: String, focusWord: String) = buildAnnotatedString {
    val startIdx = sentence.indexOf(focusWord, ignoreCase = true)
    if (startIdx == -1) {
        append(sentence)
    } else {
        append(sentence.substring(0, startIdx))
        withStyle(
            SpanStyle(
                color = Color(0xFFFF8A7A),
                fontWeight = FontWeight.ExtraBold,
                background = Color(0x33FF8A7A)
            )
        ) {
            append(" ${sentence.substring(startIdx, startIdx + focusWord.length)} ")
        }
        append(sentence.substring(startIdx + focusWord.length))
    }
}

@Composable
internal fun LessonCompleteView(
    tutor: com.aibuddy.ui.components.TutorCharacter,
    title: String,
    subtitle: String,
    ctaLabel: String,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        EditorialTutorAvatar(
            tutor = tutor,
            size = 132.dp,
            mood = TutorMood.HAPPY,
            borderColor = NeonLime,
            borderWidth = 3.dp
        )
        Spacer(modifier = Modifier.height(22.dp))
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(NeonLime),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                tint = Color(0xFF09090B),
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = title,
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(28.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(FlueloChromaticBrush)
                .tactileClickable(onClick = onDone),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = ctaLabel,
                color = Color(0xFF09090B),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
