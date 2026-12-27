package com.aibuddy.ui.practice

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.History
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aibuddy.audio.UiSoundEffects
import com.aibuddy.domain.practice.PracticeCatalog
import com.aibuddy.domain.practice.PracticeCategory
import com.aibuddy.domain.practice.PracticeScenarioItem
import com.aibuddy.ui.components.EditorialTutorAvatar
import com.aibuddy.ui.components.TutorMood
import com.aibuddy.ui.components.tactileClickable
import com.aibuddy.ui.theme.FlueloChromaticBorderBrush
import com.aibuddy.ui.theme.FlueloChromaticBrush
import com.aibuddy.ui.theme.FlueloChromaticSurfaceWash
import com.aibuddy.ui.theme.NeonLime
import com.aibuddy.ui.theme.SoftPurple
import com.aibuddy.ui.theme.accentPurpleInk

/**
 * Stimuler-inspired Practice tab adapted to Fluelo's dark chromatic design:
 * - Clean header + top-right History shortcut
 * - Free Chat with Buddy hero card
 * - Category filter bar + circular mascot scenario rows across 6 real-life categories
 * - Scenario bottom sheet letting user pick Voice Call or Text Chat with contextual Roleplay injection
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PracticeScreen(
    isIndonesian: Boolean,
    onOpenHistory: () -> Unit,
    onStartFreeChat: () -> Unit,
    onStartScenarioVoice: (PracticeScenarioItem) -> Unit,
    onStartScenarioChat: (PracticeScenarioItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedCategory by remember { mutableStateOf<PracticeCategory?>(null) }
    var activeScenarioForSheet by remember { mutableStateOf<PracticeScenarioItem?>(null) }

    val groupedCatalog = remember { PracticeCatalog.groupedByCategory() }
    val visibleCategories = remember(selectedCategory) {
        if (selectedCategory == null) PracticeCategory.entries else listOf(selectedCategory!!)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        SoftPurple.copy(alpha = 0.09f),
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.background
                    )
                )
            )
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 12.dp,
                bottom = 112.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top bar: Title + History icon button
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isIndonesian) "Latihan" else "Practice",
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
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
            }

            // Free Chat with Buddy card (Opsi 2: 3-Stop Pastel Chromatic wash + gradient border)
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
                        .tactileClickable(onClick = onStartFreeChat)
                        .padding(horizontal = 18.dp, vertical = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.weight(1f).padding(end = 10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(FlueloChromaticBrush),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Forum,
                                    contentDescription = null,
                                    tint = Color(0xFF09090B)
                                )
                            }
                            Column {
                                Text(
                                    text = if (isIndonesian) "Chat dengan Buddy" else "Chat with Buddy",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (isIndonesian) "Grammar, koreksi, & obrolan teks" else "Grammar, corrections, & text chat",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 12.sp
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

            // Horizontal Category Filter Pills
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    item {
                        CategoryFilterPill(
                            label = if (isIndonesian) "Semua" else "All",
                            selected = selectedCategory == null,
                            onClick = {
                                UiSoundEffects.playTap(context)
                                selectedCategory = null
                            }
                        )
                    }
                    items(PracticeCategory.entries) { category ->
                        CategoryFilterPill(
                            label = if (isIndonesian) category.labelId else category.labelEn,
                            selected = selectedCategory == category,
                            onClick = {
                                UiSoundEffects.playTap(context)
                                selectedCategory = category
                            }
                        )
                    }
                }
            }

            // Grouped Scenarios
            visibleCategories.forEach { category ->
                val scenarios = groupedCatalog[category].orEmpty()
                if (scenarios.isNotEmpty()) {
                    item(key = "cat_header_${category.name}") {
                        Text(
                            text = if (isIndonesian) category.labelId else category.labelEn,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
                        )
                    }

                    items(scenarios, key = { it.id }) { scenario ->
                        val isFeaturedIntro = scenario.id == "intro_about_you"
                        ScenarioRowItem(
                            scenario = scenario,
                            isIndonesian = isIndonesian,
                            isFeatured = isFeaturedIntro,
                            onClick = { activeScenarioForSheet = scenario }
                        )
                    }
                }
            }
        }
    }

    activeScenarioForSheet?.let { scenario ->
        ScenarioLaunchBottomSheet(
            scenario = scenario,
            isIndonesian = isIndonesian,
            onDismiss = { activeScenarioForSheet = null },
            onStartVoice = {
                activeScenarioForSheet = null
                onStartScenarioVoice(scenario)
            },
            onStartChat = {
                activeScenarioForSheet = null
                onStartScenarioChat(scenario)
            }
        )
    }
}

@Composable
private fun CategoryFilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .heightIn(min = 38.dp)
            .clip(RoundedCornerShape(20.dp))
            .then(
                if (selected) Modifier.background(FlueloChromaticBrush)
                else Modifier.background(MaterialTheme.colorScheme.surfaceVariant)
            )
            .tactileClickable(role = Role.Tab, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) Color(0xFF09090B) else MaterialTheme.colorScheme.onSurface,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
private fun ScenarioRowItem(
    scenario: PracticeScenarioItem,
    isIndonesian: Boolean,
    isFeatured: Boolean,
    onClick: () -> Unit
) {
    val ringColor = if (isFeatured) SoftPurple else scenario.tutor.ringColor.copy(alpha = 0.7f)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                if (isFeatured) MaterialTheme.colorScheme.surface
                else MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
            )
            .border(
                width = if (isFeatured) 1.2.dp else 0.dp,
                color = if (isFeatured) SoftPurple.copy(alpha = 0.45f) else Color.Transparent,
                shape = RoundedCornerShape(20.dp)
            )
            .tactileClickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        EditorialTutorAvatar(
            tutor = scenario.tutor,
            size = 62.dp,
            mood = if (isFeatured) TutorMood.HAPPY else TutorMood.IDLE,
            borderColor = ringColor,
            borderWidth = 2.dp
        )

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (isIndonesian) scenario.titleId else scenario.titleEn,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = "${scenario.tutor.displayName} • ${if (isIndonesian) scenario.buddyRoleId else scenario.buddyRoleEn}",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ScenarioLaunchBottomSheet(
    scenario: PracticeScenarioItem,
    isIndonesian: Boolean,
    onDismiss: () -> Unit,
    onStartVoice: () -> Unit,
    onStartChat: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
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
                tutor = scenario.tutor,
                size = 86.dp,
                mood = TutorMood.HAPPY,
                borderColor = NeonLime,
                borderWidth = 2.5.dp
            )

            Text(
                text = if (isIndonesian) scenario.titleId else scenario.titleEn,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            // Compact Role Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RoleInfoBox(
                    label = if (isIndonesian) "Kamu" else "You",
                    value = if (isIndonesian) scenario.userRoleId else scenario.userRoleEn,
                    accent = accentPurpleInk(),
                    modifier = Modifier.weight(1f)
                )
                RoleInfoBox(
                    label = scenario.tutor.displayName,
                    value = if (isIndonesian) scenario.buddyRoleId else scenario.buddyRoleEn,
                    accent = accentPurpleInk(),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            // Voice & Chat Launch Buttons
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
                        .tactileClickable(onClick = onStartVoice),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Call,
                            contentDescription = null,
                            tint = Color(0xFF09090B),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isIndonesian) "Suara" else "Voice",
                            color = Color(0xFF09090B),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                OutlinedButton(
                    onClick = onStartChat,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Forum,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Chat",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun RoleInfoBox(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(
            text = label,
            color = accent,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
