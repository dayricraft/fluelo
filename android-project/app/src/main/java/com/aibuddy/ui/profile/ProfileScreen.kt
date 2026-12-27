package com.aibuddy.ui.profile

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aibuddy.audio.UiSoundEffects
import com.aibuddy.data.history.model.ConversationSessionEntity
import com.aibuddy.data.preferences.AppLanguage
import com.aibuddy.data.preferences.UserPreferences
import com.aibuddy.domain.profile.ProfileStatsCalculator
import com.aibuddy.ui.components.FlueloMascotCharacter
import com.aibuddy.ui.components.MascotExpression
import com.aibuddy.ui.components.MascotId
import com.aibuddy.ui.components.UserProfileAvatar
import com.aibuddy.ui.components.computeInitials
import com.aibuddy.ui.components.tactileClickable
import com.aibuddy.ui.theme.FlueloChromaticBrush
import com.aibuddy.ui.theme.NeonLime
import com.aibuddy.ui.theme.SoftPurple
import com.aibuddy.ui.theme.WarningAmber
import com.aibuddy.ui.theme.accentPurpleInk
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

/**
 * Clean Profile tab:
 * - Avatar (initials or any of the 11 vector mascots) + Name + Joined date
 * - Day Streak & Words Saved cards
 * - Interactive monthly Streak Calendar with animated month transitions
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    userPreferences: UserPreferences,
    sessions: List<ConversationSessionEntity>,
    learnActivityTimestamps: List<Long> = emptyList(),
    bookmarkedWordsCount: Int,
    onUpdateUserName: (String) -> Unit,
    onUpdateAvatarMascot: (String?) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenFlashcards: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isIndonesian = userPreferences.language == AppLanguage.INDONESIAN
    val locale = if (isIndonesian) Locale("id", "ID") else Locale.ENGLISH

    val streakStats = remember(sessions, learnActivityTimestamps) {
        ProfileStatsCalculator.calculateStreak(
            sessions.map { it.startTimeEpochMs } + learnActivityTimestamps
        )
    }

    var displayedMonth by remember { mutableStateOf(YearMonth.now()) }
    var showEditProfileSheet by remember { mutableStateOf(false) }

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
            start = 20.dp,
            end = 20.dp,
            top = 12.dp,
            bottom = 112.dp
        ),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isIndonesian) "Profil" else "Profile",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = if (isIndonesian) "Pengaturan" else "Settings",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // User Header Card
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .tactileClickable { showEditProfileSheet = true }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                UserProfileAvatar(
                    userName = userPreferences.userName,
                    mascotId = userPreferences.avatarMascotId,
                    size = 64.dp,
                    expression = if (streakStats.currentStreakDays > 0) MascotExpression.HAPPY else MascotExpression.NORMAL
                )

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = userPreferences.userName,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    val levelLabel = if (isIndonesian) userPreferences.englishLevel.labelId else userPreferences.englishLevel.labelEn
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(SoftPurple.copy(alpha = 0.16f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = levelLabel,
                            color = accentPurpleInk(),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = if (isIndonesian) "Edit profil" else "Edit profile",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Day Streak & Words Saved
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${streakStats.currentStreakDays}",
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(WarningAmber.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = WarningAmber,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (isIndonesian) "Hari Beruntun" else "Day Streak",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .tactileClickable(onClick = onOpenFlashcards)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "$bookmarkedWordsCount",
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(FlueloChromaticBrush),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Bookmark,
                                    contentDescription = null,
                                    tint = Color(0xFF09090B),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (isIndonesian) "Kata Tersimpan" else "Words Saved",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // Streak Calendar Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isIndonesian) "Kalender Streak" else "Streak Calendar",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LocalFireDepartment,
                        contentDescription = null,
                        tint = if (streakStats.currentStreakDays > 0) WarningAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${streakStats.currentStreakDays}",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Monthly Calendar Card with animated month switching
        item {
            StreakCalendarCard(
                yearMonth = displayedMonth,
                activeDates = streakStats.activeDates,
                locale = locale,
                isIndonesian = isIndonesian,
                onPreviousMonth = {
                    UiSoundEffects.playTap(context)
                    displayedMonth = displayedMonth.minusMonths(1)
                },
                onNextMonth = {
                    if (displayedMonth < YearMonth.now()) {
                        UiSoundEffects.playTap(context)
                        displayedMonth = displayedMonth.plusMonths(1)
                    }
                }
            )
        }
    }

    if (showEditProfileSheet) {
        EditProfileModalSheet(
            currentName = userPreferences.userName,
            currentMascotId = userPreferences.avatarMascotId,
            isIndonesian = isIndonesian,
            onDismiss = { showEditProfileSheet = false },
            onSave = { newName, newMascotId ->
                onUpdateUserName(newName)
                onUpdateAvatarMascot(newMascotId)
                showEditProfileSheet = false
            }
        )
    }
}

@Composable
private fun StreakCalendarCard(
    yearMonth: YearMonth,
    activeDates: Set<LocalDate>,
    locale: Locale,
    isIndonesian: Boolean,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit
) {
    val today = LocalDate.now()
    val monthTitle = remember(yearMonth, locale) {
        val monthName = yearMonth.month.getDisplayName(TextStyle.FULL, locale)
        "${monthName.replaceFirstChar { it.uppercase(locale) }} ${yearMonth.year}"
    }
    val dayHeaders = if (isIndonesian) {
        listOf("M", "S", "S", "R", "K", "J", "S")
    } else {
        listOf("S", "M", "T", "W", "T", "F", "S")
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = monthTitle,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = onPreviousMonth,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = if (isIndonesian) "Bulan sebelumnya" else "Previous month",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    val canGoNext = yearMonth < YearMonth.now()
                    IconButton(
                        onClick = onNextMonth,
                        enabled = canGoNext,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (canGoNext) 1f else 0.4f))
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = if (isIndonesian) "Bulan berikutnya" else "Next month",
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = if (canGoNext) 1f else 0.4f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                dayHeaders.forEach { label ->
                    Text(
                        text = label,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            AnimatedContent(
                targetState = yearMonth,
                transitionSpec = {
                    val forward = targetState > initialState
                    val slideIn = slideInHorizontally(
                        initialOffsetX = { if (forward) it / 4 else -it / 4 },
                        animationSpec = tween(220, easing = FastOutSlowInEasing)
                    ) + fadeIn(tween(180))
                    val slideOut = slideOutHorizontally(
                        targetOffsetX = { if (forward) -it / 4 else it / 4 },
                        animationSpec = tween(180, easing = FastOutSlowInEasing)
                    ) + fadeOut(tween(140))
                    slideIn togetherWith slideOut
                },
                label = "calendar_month"
            ) { month ->
                val firstOfMonth = month.atDay(1)
                val leadingBlanks = firstOfMonth.dayOfWeek.value % 7
                val daysInMonth = month.lengthOfMonth()
                val rows = (leadingBlanks + daysInMonth + 6) / 7

                Column {
                    for (row in 0 until rows) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            for (col in 0 until 7) {
                                val dayNum = (row * 7 + col) - leadingBlanks + 1
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(36.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (dayNum in 1..daysInMonth) {
                                        val date = month.atDay(dayNum)
                                        val isActive = date in activeDates
                                        val isToday = date == today

                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clip(CircleShape)
                                                .then(
                                                    if (isActive) Modifier.background(FlueloChromaticBrush)
                                                    else Modifier.background(Color.Transparent)
                                                )
                                                .then(
                                                    if (isToday && !isActive) {
                                                        Modifier.border(
                                                            width = 1.5.dp,
                                                            color = accentPurpleInk(),
                                                            shape = CircleShape
                                                        )
                                                    } else {
                                                        Modifier
                                                    }
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "$dayNum",
                                                color = when {
                                                    isActive -> Color(0xFF09090B)
                                                    isToday -> MaterialTheme.colorScheme.onSurface
                                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                                },
                                                fontSize = 12.sp,
                                                fontWeight = if (isActive || isToday) FontWeight.Bold else FontWeight.Medium
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditProfileModalSheet(
    currentName: String,
    currentMascotId: String?,
    isIndonesian: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String?) -> Unit
) {
    var nameInput by remember { mutableStateOf(currentName) }
    var selectedMascotId by remember { mutableStateOf(currentMascotId) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = if (isIndonesian) "Edit Profil" else "Edit Profile",
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = nameInput,
                onValueChange = { if (it.length <= 32) nameInput = it },
                label = { Text(if (isIndonesian) "Nama" else "Name") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = if (isIndonesian) "Avatar" else "Avatar",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )

            val avatarOptions: List<MascotId?> = listOf(null) + MascotId.entries
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
            ) {
                items(avatarOptions) { mascot ->
                    val isSelected = selectedMascotId == mascot?.id
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (isSelected) NeonLime.copy(alpha = 0.16f)
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                            .border(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) NeonLime else Color.Transparent,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .tactileClickable { selectedMascotId = mascot?.id }
                            .padding(vertical = 8.dp, horizontal = 4.dp)
                    ) {
                        if (mascot == null) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(NeonLime),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = computeInitials(nameInput.ifBlank { currentName }),
                                    color = Color(0xFF09090B),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isIndonesian) "Inisial" else "Initials",
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        } else {
                            FlueloMascotCharacter(
                                mascot = mascot,
                                expression = if (isSelected) MascotExpression.HAPPY else MascotExpression.NORMAL,
                                showShadow = false,
                                modifier = Modifier.size(46.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = mascot.displayName,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            Button(
                onClick = { onSave(nameInput.trim().ifBlank { currentName }, selectedMascotId) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonLime,
                    contentColor = Color(0xFF09090B)
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = if (isIndonesian) "Simpan" else "Save",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }
}
