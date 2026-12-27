package com.aibuddy.ui.learn

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aibuddy.audio.UiSoundEffects
import com.aibuddy.data.preferences.AppLanguage
import com.aibuddy.data.preferences.UserPreferences
import com.aibuddy.domain.learn.ActivityType
import com.aibuddy.domain.learn.LearnCurriculum
import com.aibuddy.domain.learn.LearnUnit
import com.aibuddy.domain.learn.UnitActivity
import com.aibuddy.ui.components.EditorialTutorAvatar
import com.aibuddy.ui.components.EditorialTutorPortrait
import com.aibuddy.ui.components.FlueloBrandMark
import com.aibuddy.ui.components.TutorMood
import com.aibuddy.ui.components.computeGreetingName
import com.aibuddy.ui.components.tactileClickable
import com.aibuddy.ui.theme.ChromaticLavender
import com.aibuddy.ui.theme.ChromaticMint
import com.aibuddy.ui.theme.FlueloChromaticBorderBrush
import com.aibuddy.ui.theme.FlueloChromaticBrush
import com.aibuddy.ui.theme.FlueloChromaticSurfaceWash
import com.aibuddy.ui.theme.FlueloChromaticVerticalBrush
import com.aibuddy.ui.theme.NeonLime
import com.aibuddy.ui.theme.SoftPurple
import com.aibuddy.ui.theme.WarningAmber
import com.aibuddy.ui.theme.accentLimeInk
import com.aibuddy.ui.theme.accentPurpleInk

/**
 * Progressive Unit-by-Unit Learn tab modeled on Stimuler's vertical timeline,
 * featuring half-body editorial portraits of Shafia, Kevin, and Olive.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearnScreen(
    userPreferences: UserPreferences,
    streakDays: Int,
    bookmarkedWordsCount: Int,
    completedActivityIds: Set<String>,
    onOpenFlashcards: () -> Unit,
    onOpenReading: (UnitActivity) -> Unit,
    onOpenGrammar: (UnitActivity) -> Unit,
    onStartRoleplayVoice: (UnitActivity) -> Unit,
    onStartRoleplayChat: (UnitActivity) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isIndonesian = userPreferences.language == AppLanguage.INDONESIAN
    val shortName = computeGreetingName(userPreferences.userName)
    var roleplayActivityForSheet by remember { mutableStateOf<UnitActivity?>(null) }

    fun launchActivity(activity: UnitActivity) {
        UiSoundEffects.playTap(context)
        when (activity.type) {
            ActivityType.READING -> onOpenReading(activity)
            ActivityType.GRAMMAR -> onOpenGrammar(activity)
            ActivityType.ROLEPLAY -> roleplayActivityForSheet = activity
        }
    }

    LazyColumn(
        modifier = modifier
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
        contentPadding = PaddingValues(
            start = 18.dp,
            end = 18.dp,
            top = 12.dp,
            bottom = 116.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header: Frameless Cat Brand Mark + Halo <ShortName>! + Streak
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FlueloBrandMark(
                        size = 36.dp,
                        contentDesc = "Fluelo"
                    )
                    Text(
                        text = if (isIndonesian) "Halo $shortName!" else "Hey $shortName!",
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .tactileClickable {
                            if (streakDays > 0) UiSoundEffects.playStreak(context)
                            else UiSoundEffects.playTap(context)
                        }
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LocalFireDepartment,
                        contentDescription = null,
                        tint = if (streakDays > 0) WarningAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "$streakDays",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Compact Flashcards Banner (Opsi 2: 3-Stop Pastel Chromatic wash + gradient border)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .background(FlueloChromaticSurfaceWash)
                    .border(
                        width = 1.dp,
                        brush = FlueloChromaticBorderBrush,
                        shape = RoundedCornerShape(22.dp)
                    )
                    .tactileClickable {
                        UiSoundEffects.playTap(context)
                        onOpenFlashcards()
                    }
                    .padding(horizontal = 18.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(FlueloChromaticBrush),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Style,
                                contentDescription = null,
                                tint = Color(0xFF09090B),
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Flashcards",
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (isIndonesian) "$bookmarkedWordsCount tersimpan" else "$bookmarkedWordsCount saved",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = accentPurpleInk(),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        // Compact Learning Progress Bar (real completed activities across 10 Units)
        item {
            val totalActivities = LearnCurriculum.allActivitiesOrdered.size
            val completedCount = completedActivityIds.count { id ->
                LearnCurriculum.allActivitiesOrdered.any { it.id == id }
            }
            val progressFraction = if (totalActivities > 0) {
                (completedCount.toFloat() / totalActivities.toFloat()).coerceIn(0f, 1f)
            } else 0f

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp, vertical = 2.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isIndonesian) "Progres Kurikulum" else "Curriculum Progress",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "$completedCount / $totalActivities",
                        color = accentPurpleInk(),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    if (progressFraction > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(progressFraction.coerceAtLeast(0.04f))
                                .clip(RoundedCornerShape(3.dp))
                                .background(FlueloChromaticBrush)
                        )
                    }
                }
            }
        }

        // 10 Progressive Units with Vertical Timeline
        LearnCurriculum.units.forEach { unit ->
            val unitUnlocked = LearnCurriculum.isUnitUnlocked(unit.number, completedActivityIds)
            val unitCompleted = LearnCurriculum.isUnitCompleted(unit, completedActivityIds)
            val nextActivity = LearnCurriculum.nextActivityForUnit(unit, completedActivityIds)

            // Unit Section Header
            item(key = "unit_hdr_${unit.number}") {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f)
                    )
                    Text(
                        text = if (isIndonesian) unit.headerId else unit.headerEn,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f)
                    )
                }
            }

            // Unit Hero Card with Half-Body Editorial Portrait (Shafia / Kevin / Olive)
            item(key = "unit_hero_${unit.number}") {
                UnitHeroTimelineRow(
                    unit = unit,
                    isUnlocked = unitUnlocked,
                    isCompleted = unitCompleted,
                    isIndonesian = isIndonesian,
                    onStartClick = { launchActivity(nextActivity) }
                )
            }

            // Unit Activities along Vertical Timeline
            unit.activities.forEachIndexed { idx, activity ->
                item(key = "act_${activity.id}") {
                    val isDone = activity.id in completedActivityIds
                    val isUnlocked = LearnCurriculum.isActivityUnlocked(activity.id, completedActivityIds)
                    val isCurrent = isUnlocked && !isDone
                    val showLineBelow = idx < unit.activities.lastIndex

                    ActivityTimelineRow(
                        activity = activity,
                        isDone = isDone,
                        isUnlocked = isUnlocked,
                        isCurrent = isCurrent,
                        showLineBelow = showLineBelow,
                        isIndonesian = isIndonesian,
                        onClick = { launchActivity(activity) }
                    )
                }
            }
        }
    }

    // Roleplay Launch Bottom Sheet (Voice or Chat with the Unit's Tutor)
    roleplayActivityForSheet?.let { activity ->
        ModalBottomSheet(
            onDismissRequest = { roleplayActivityForSheet = null },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp)
                    .padding(bottom = 30.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                EditorialTutorAvatar(
                    tutor = activity.tutor,
                    size = 86.dp,
                    mood = TutorMood.HAPPY,
                    borderColor = NeonLime,
                    borderWidth = 2.5.dp
                )
                Text(
                    text = if (isIndonesian) activity.titleId else activity.titleEn,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${activity.tutor.displayName} • Unit ${activity.unitNumber}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(FlueloChromaticBrush)
                            .tactileClickable {
                                roleplayActivityForSheet = null
                                onStartRoleplayVoice(activity)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.Call,
                                contentDescription = null,
                                tint = Color(0xFF09090B),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                if (isIndonesian) "Suara" else "Voice",
                                color = Color(0xFF09090B),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            roleplayActivityForSheet = null
                            onStartRoleplayChat(activity)
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                    ) {
                        Icon(Icons.Outlined.Forum, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Chat", color = MaterialTheme.colorScheme.onSurface, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun UnitHeroTimelineRow(
    unit: LearnUnit,
    isUnlocked: Boolean,
    isCompleted: Boolean,
    isIndonesian: Boolean,
    onStartClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        // Left Timeline Column
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(30.dp)
        ) {
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .then(
                        if (isCompleted || isUnlocked) Modifier.background(FlueloChromaticBrush)
                        else Modifier.background(MaterialTheme.colorScheme.surfaceVariant)
                    )
                    .border(
                        width = if (isUnlocked) 0.dp else 1.5.dp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isCompleted) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = Color(0xFF09090B),
                        modifier = Modifier.size(16.dp)
                    )
                } else {
                    Text(
                        text = "${unit.number}",
                        color = if (isUnlocked) Color(0xFF09090B) else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
            Box(
                modifier = Modifier
                    .padding(top = 6.dp)
                    .width(2.dp)
                    .height(174.dp)
                    .then(
                        if (isUnlocked) Modifier.background(FlueloChromaticVerticalBrush)
                        else Modifier.background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f))
                    )
            )
        }

        // Right Editorial Portrait Hero Card
        Box(
            modifier = Modifier
                .weight(1f)
                .height(210.dp)
                .alpha(if (isUnlocked) 1f else 0.62f)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(listOf(unit.tutor.backdropTop, unit.tutor.backdropBottom))
                )
                .border(
                    width = if (isUnlocked) 1.2.dp else 1.dp,
                    color = if (isUnlocked) unit.tutor.ringColor.copy(alpha = 0.55f) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(24.dp)
                )
                .then(if (isUnlocked) Modifier.tactileClickable(onClick = onStartClick) else Modifier)
        ) {
            // Half-body editorial portrait of Shafia, Kevin, or Olive
            EditorialTutorPortrait(
                tutor = unit.tutor,
                mood = if (isUnlocked) TutorMood.IDLE else TutorMood.IDLE,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 6.dp)
            )

            // Scrim for crisp WCAG AA readability over portrait
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to Color.Transparent,
                                0.45f to Color.Transparent,
                                0.78f to Color(0xCC09090B),
                                1.0f to Color(0xF009090B)
                            )
                        )
                    )
            )

            // Top-left Tutor pill
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xB309090B))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = unit.tutor.displayName,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Bottom title + Start/Locked button
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (isIndonesian) unit.heroTitleId else unit.heroTitleEn,
                    color = Color.White,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .then(
                            if (isUnlocked) Modifier.background(FlueloChromaticBrush)
                            else Modifier.background(Color(0xCC222227))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (!isUnlocked) {
                            Icon(
                                imageVector = Icons.Outlined.Lock,
                                contentDescription = null,
                                tint = Color(0xFFD0D0D6),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = when {
                                isCompleted -> if (isIndonesian) "Ulangi Unit" else "Review Unit"
                                isUnlocked -> if (isIndonesian) "Mulai Pelajaran" else "Start Lesson"
                                else -> if (isIndonesian) "Selesaikan Unit ${unit.number - 1}" else "Finish Unit ${unit.number - 1}"
                            },
                            color = if (isUnlocked) Color(0xFF09090B) else Color(0xFFD0D0D6),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ActivityTimelineRow(
    activity: UnitActivity,
    isDone: Boolean,
    isUnlocked: Boolean,
    isCurrent: Boolean,
    showLineBelow: Boolean,
    isIndonesian: Boolean,
    onClick: () -> Unit
) {
    val icon = when (activity.type) {
        ActivityType.READING -> Icons.Outlined.RecordVoiceOver
        ActivityType.GRAMMAR -> Icons.Outlined.Abc
        ActivityType.ROLEPLAY -> Icons.Outlined.Forum
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        // Timeline connector node
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(30.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .then(
                        when {
                            isDone -> Modifier.background(FlueloChromaticBrush)
                            isCurrent -> Modifier.background(ChromaticLavender)
                            else -> Modifier.background(Color.Transparent)
                        }
                    )
                    .border(
                        width = if (isDone || isCurrent) 0.dp else 1.5.dp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isDone) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = Color(0xFF09090B),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            if (showLineBelow) {
                Box(
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .width(2.dp)
                        .height(34.dp)
                        .then(
                            if (isDone) Modifier.background(FlueloChromaticVerticalBrush)
                            else Modifier.background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f))
                        )
                )
            }
        }

        // Activity Row Card
        Row(
            modifier = Modifier
                .weight(1f)
                .alpha(if (isUnlocked) 1f else 0.52f)
                .clip(RoundedCornerShape(18.dp))
                .background(MaterialTheme.colorScheme.surface)
                .then(
                    when {
                        isCurrent -> Modifier.border(1.2.dp, FlueloChromaticBorderBrush, RoundedCornerShape(18.dp))
                        isDone -> Modifier.border(1.dp, ChromaticMint.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                        else -> Modifier.border(1.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.12f), RoundedCornerShape(18.dp))
                    }
                )
                .then(if (isUnlocked) Modifier.tactileClickable(onClick = onClick) else Modifier)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = when {
                    isDone -> accentLimeInk()
                    isCurrent -> SoftPurple
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = if (isIndonesian) activity.titleId else activity.titleEn,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 15.sp,
                fontWeight = if (isCurrent || isDone) FontWeight.Bold else FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = when {
                    isDone -> Icons.Filled.Check
                    isUnlocked -> Icons.AutoMirrored.Filled.KeyboardArrowRight
                    else -> Icons.Outlined.Lock
                },
                contentDescription = null,
                tint = if (isDone) accentLimeInk() else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
