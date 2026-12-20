package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.HunterRanks
import com.example.data.AchievementItem
import com.example.data.QuestRecord
import com.example.data.UserProfile
import com.example.ui.components.GlassCard
import com.example.ui.components.RankEmblemBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.XpProgressBar
import com.example.ui.theme.HunterThemeId
import com.example.ui.theme.HunterThemeTokens

@Composable
fun EvolutionScreen(
    profile: UserProfile?,
    quests: List<QuestRecord>,
    achievements: List<AchievementItem>,
    activeTheme: HunterThemeId,
    onToggleQuest: (QuestRecord) -> Unit,
    onSelectTheme: (HunterThemeId) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = HunterThemeTokens.colors
    val totalXp = (profile?.xp ?: 0L).toInt()
    val currentLevel = HunterRanks.levelFromXp(totalXp)
    val currentRank = HunterRanks.rankForXp(totalXp)
    val nextTier = HunterRanks.nextRank(currentRank)
    val (xpInLevel, xpSpan, xpFraction) = HunterRanks.xpProgressInLevel(totalXp)

    val dailyItems = quests.filter { !it.weekly }
    val weeklyItems = quests.filter { it.weekly }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "PROGRESSION HUB",
                style = MaterialTheme.typography.headlineMedium.copy(letterSpacing = 1.sp),
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Ranks, habits, milestones, and interface themes",
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted
            )
        }

        item {
            GlassCard(accentBorder = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RankEmblemBadge(rank = currentRank, level = currentLevel, size = 64.dp)
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = currentRank.code,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(currentRank.accentHex)
                        )
                        Text(
                            text = "${currentRank.name}  •  Lv $currentLevel",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = currentRank.title,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.silver
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = colors.warning,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "${profile?.streakDays ?: 0L}d",
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.warning
                            )
                        }
                        Text(
                            text = "$totalXp XP",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.primary
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                XpProgressBar(xpInLevel, xpSpan, xpFraction)
                if (nextTier != null) {
                    Spacer(Modifier.height(8.dp))
                    val xpNeeded = (nextTier.minXp - totalXp).coerceAtLeast(0)
                    Text(
                        text = "$xpNeeded XP remaining for ${nextTier.name} (${nextTier.code})",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.muted
                    )
                }
            }
        }

        item {
            SectionHeader(title = "Daily Objectives", subtitle = "Rest days are never penalized")
        }
        items(dailyItems.take(6), key = { it.id }) { item ->
            ObjectiveCard(quest = item, onClick = { onToggleQuest(item) })
        }

        if (weeklyItems.isNotEmpty()) {
            item {
                SectionHeader(title = "Weekly Objectives", subtitle = "Steady multi-day focus")
            }
            items(weeklyItems, key = { it.id }) { item ->
                ObjectiveCard(quest = item, onClick = { onToggleQuest(item) })
            }
        }

        item {
            val doneCount = achievements.count { it.unlocked }
            SectionHeader(title = "Milestones", subtitle = "$doneCount of ${achievements.size} earned")
        }
        items(achievements, key = { it.id }) { milestone ->
            GlassCard(padding = PaddingValues(12.dp), accentBorder = milestone.unlocked) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (milestone.unlocked) colors.primary.copy(alpha = 0.16f)
                                else colors.border.copy(alpha = 0.3f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (milestone.unlocked) Icons.Outlined.EmojiEvents else Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = if (milestone.unlocked) colors.primary else colors.muted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = milestone.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = milestone.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.muted
                        )
                    }
                    Text(
                        text = milestone.progressLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (milestone.unlocked) colors.success else colors.muted
                    )
                }
            }
        }

        item {
            SectionHeader(title = "Rank Tiers", subtitle = "Ten progression levels")
        }
        item {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HunterRanks.ALL.forEach { tier ->
                        val reached = totalXp >= tier.minXp
                        val accent = Color(tier.accentHex)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (tier.index == currentRank.index) accent.copy(alpha = 0.14f)
                                    else Color.Transparent
                                )
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(if (reached) accent else colors.border)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = tier.name,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = if (tier.index == currentRank.index) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (reached) MaterialTheme.colorScheme.onSurface else colors.muted,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${tier.minXp} XP",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (reached) accent else colors.muted
                            )
                        }
                    }
                }
            }
        }

        item {
            SectionHeader(title = "Appearance Themes", subtitle = "Eight lightweight dark palettes")
        }
        item {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HunterThemeId.entries.forEach { palette ->
                        val isSelected = activeTheme == palette
                        val isAvailable = currentLevel >= palette.unlockLevel ||
                            palette.id in (profile?.unlockedThemes ?: emptyList())
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isSelected) palette.primary.copy(alpha = 0.14f)
                                    else colors.background.copy(alpha = 0.45f)
                                )
                                .border(
                                    1.dp,
                                    if (isSelected) palette.primary else colors.border,
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable(enabled = isAvailable) { onSelectTheme(palette) }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(palette.primary)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = palette.displayName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = palette.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.muted
                                )
                            }
                            Text(
                                text = when {
                                    isSelected -> "ACTIVE"
                                    !isAvailable -> "LV ${palette.unlockLevel}"
                                    else -> "SELECT"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = when {
                                    isSelected -> palette.primary
                                    !isAvailable -> colors.muted
                                    else -> colors.silver
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ObjectiveCard(quest: QuestRecord, onClick: () -> Unit) {
    val colors = HunterThemeTokens.colors
    GlassCard(
        padding = PaddingValues(14.dp),
        accentBorder = quest.completed,
        onClick = onClick
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = if (quest.completed) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (quest.completed) colors.success else colors.primary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = quest.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        textDecoration = if (quest.completed) TextDecoration.LineThrough else TextDecoration.None
                    ),
                    color = if (quest.completed) colors.muted else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = quest.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = "+${quest.xpReward} XP",
                style = MaterialTheme.typography.labelSmall,
                color = colors.primary
            )
        }
    }
}
