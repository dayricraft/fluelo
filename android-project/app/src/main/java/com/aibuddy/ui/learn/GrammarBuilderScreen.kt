package com.aibuddy.ui.learn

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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aibuddy.audio.UiSoundEffects
import com.aibuddy.domain.learn.UnitActivity
import com.aibuddy.ui.components.EditorialTutorAvatar
import com.aibuddy.ui.components.TutorMood
import com.aibuddy.ui.components.tactileClickable
import com.aibuddy.ui.theme.ErrorRed
import com.aibuddy.ui.theme.FlueloChromaticBrush
import com.aibuddy.ui.theme.NeonLime
import com.aibuddy.ui.theme.SoftPurple
import com.aibuddy.ui.theme.accentLimeInk

/**
 * Interactive offline Grammar Builder exercise featuring the Unit's editorial tutor
 * (Kevin, Shafia, or Olive) with immediate bilingual feedback and unit progression.
 */
@Composable
fun GrammarBuilderScreen(
    activity: UnitActivity,
    isIndonesian: Boolean,
    onCompleted: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val questions = activity.grammarItems
    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var correctCount by remember { mutableIntStateOf(0) }
    var isFinished by remember { mutableStateOf(false) }

    val currentQuestion = questions.getOrNull(currentIndex)
    val isAnswered = selectedOption != null
    val isCorrect = selectedOption != null && currentQuestion != null && selectedOption == currentQuestion.correctIndex

    val tutorMood = when {
        isFinished -> TutorMood.HAPPY
        !isAnswered -> TutorMood.THINKING
        isCorrect -> TutorMood.HAPPY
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

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    questions.indices.forEach { idx ->
                        val filled = isFinished || idx < currentIndex || (idx == currentIndex && isAnswered)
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
        if (isFinished || currentQuestion == null) {
            LaunchedEffect(Unit) { UiSoundEffects.playComplete(context) }
            LessonCompleteView(
                tutor = activity.tutor,
                title = if (isIndonesian) "Grammar Selesai!" else "Grammar Complete!",
                subtitle = if (isIndonesian) {
                    "Skor: $correctCount/${questions.size} benar."
                } else {
                    "Score: $correctCount/${questions.size} correct."
                },
                ctaLabel = if (isIndonesian) "Lanjut" else "Continue",
                onDone = {
                    onCompleted()
                    onBack()
                },
                modifier = Modifier.padding(innerPadding)
            )
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Tutor header + Question card
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                EditorialTutorAvatar(
                    tutor = activity.tutor,
                    size = 90.dp,
                    mood = tutorMood,
                    borderColor = if (isAnswered && isCorrect) NeonLime else activity.tutor.ringColor,
                    borderWidth = 2.5.dp
                )

                AnimatedContent(
                    targetState = currentIndex,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "grammar_question"
                ) { idx ->
                    val q = questions[idx]
                    val filledWord = selectedOption?.let { q.options.getOrNull(it) } ?: "_____"
                    val blankColor = when {
                        !isAnswered -> SoftPurple
                        isCorrect -> accentLimeInk()
                        else -> ErrorRed
                    }

                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val sentence = buildAnnotatedString {
                            if (q.promptBeforeBlank.isNotBlank()) {
                                append(q.promptBeforeBlank)
                                append(" ")
                            }
                            withStyle(
                                SpanStyle(
                                    color = blankColor,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            ) {
                                append(filledWord)
                            }
                            if (q.promptAfterBlank.isNotBlank()) {
                                append(" ")
                                append(q.promptAfterBlank)
                            }
                        }
                        Text(
                            text = sentence,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 21.sp,
                            lineHeight = 30.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp)
                        )
                    }
                }
            }

            // Options & Feedback
            val correctAccent = accentLimeInk()
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                currentQuestion.options.forEachIndexed { idx, option ->
                    val picked = selectedOption == idx
                    val rightOption = idx == currentQuestion.correctIndex
                    val bgColor = when {
                        !isAnswered -> MaterialTheme.colorScheme.surface
                        rightOption -> correctAccent.copy(alpha = 0.12f)
                        picked && !rightOption -> ErrorRed.copy(alpha = 0.14f)
                        else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
                    }
                    val borderColor = when {
                        !isAnswered -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f)
                        rightOption -> correctAccent.copy(alpha = 0.7f)
                        picked && !rightOption -> ErrorRed.copy(alpha = 0.75f)
                        else -> Color.Transparent
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(bgColor)
                            .border(1.5.dp, borderColor, RoundedCornerShape(16.dp))
                            .tactileClickable(enabled = !isAnswered, role = Role.RadioButton) {
                                selectedOption = idx
                                if (idx == currentQuestion.correctIndex) {
                                    correctCount++
                                    UiSoundEffects.playCorrect(context)
                                } else {
                                    UiSoundEffects.playWrong(context)
                                }
                            }
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = option,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        if (isAnswered && rightOption) {
                            Icon(Icons.Filled.Check, contentDescription = null, tint = correctAccent, modifier = Modifier.size(20.dp))
                        } else if (isAnswered && picked && !rightOption) {
                            Icon(Icons.Filled.Close, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(20.dp))
                        }
                    }
                }

                AnimatedVisibility(visible = isAnswered) {
                    val feedbackAccent = if (isCorrect) correctAccent else ErrorRed
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = androidx.compose.foundation.BorderStroke(1.dp, feedbackAccent.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (isIndonesian) currentQuestion.explanationId else currentQuestion.explanationEn,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .then(
                            if (isAnswered) Modifier.background(FlueloChromaticBrush)
                            else Modifier.background(MaterialTheme.colorScheme.surfaceVariant)
                        )
                        .tactileClickable(enabled = isAnswered, role = Role.Button) {
                            UiSoundEffects.playTap(context)
                            if (currentIndex < questions.lastIndex) {
                                currentIndex++
                                selectedOption = null
                            } else {
                                isFinished = true
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (currentIndex < questions.lastIndex) {
                            if (isIndonesian) "Lanjut" else "Next"
                        } else {
                            if (isIndonesian) "Selesai" else "Finish"
                        },
                        color = if (isAnswered) Color(0xFF09090B) else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
