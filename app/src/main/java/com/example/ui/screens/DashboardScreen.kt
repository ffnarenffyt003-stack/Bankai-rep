package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DirectionsRun
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.DateUtils
import com.example.core.HunterRanks
import com.example.data.DailyLog
import com.example.data.MealLog
import com.example.data.QuestRecord
import com.example.data.UserProfile
import com.example.data.WorkoutLog
import com.example.ui.components.GlassCard
import com.example.ui.components.HunterLogoRing
import com.example.ui.components.RankEmblemBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.TelemetryProgressRing
import com.example.ui.components.XpProgressBar
import com.example.ui.theme.HunterThemeTokens

@Composable
fun DashboardScreen(
    profile: UserProfile?,
    workouts: List<WorkoutLog>,
    meals: List<MealLog>,
    dailyLogs: List<DailyLog>,
    quests: List<QuestRecord>,
    onNavigateWorkout: () -> Unit,
    onNavigateNutrition: () -> Unit,
    onNavigateEvolution: () -> Unit,
    onNavigateAi: () -> Unit,
    onNavigateSettings: () -> Unit,
    onAddWater: (Int) -> Unit,
    onUpdateSleep: (Double) -> Unit,
    onUpdateSteps: (Long) -> Unit,
    onToggleHabit: (String) -> Unit,
    onToggleRecovery: () -> Unit,
    onToggleQuest: (QuestRecord) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = HunterThemeTokens.colors
    val todayKey = remember { DateUtils.todayKey() }
    val todayLog = dailyLogs.firstOrNull { it.dateKey == todayKey }
    val todayWorkouts = workouts.filter { it.dateKey == todayKey }
    val todayMeals = meals.filter { it.dateKey == todayKey }
    val dailyQuests = quests.filter { !it.weekly && it.dateKey == todayKey }

    val xp = (profile?.xp ?: 0L).toInt()
    val level = HunterRanks.levelFromXp(xp)
    val rank = HunterRanks.rankForXp(xp)
    val (inLevel, levelSpan, levelProgress) = HunterRanks.xpProgressInLevel(xp)
    val isMinor = profile != null && DateUtils.isMinorAge(profile.age.toInt())

    val waterMl = (todayLog?.waterMl ?: 0L).toInt()
    val sleepHrs = todayLog?.sleepHours ?: 0.0
    val steps = (todayLog?.steps ?: 0L).toInt()
    val totalMealKcal = todayMeals.sumOf { it.estimatedCalories.toInt() }
    val totalProtein = todayMeals.sumOf { it.proteinG }

    var showSleepDialog by remember { mutableStateOf(false) }
    var showStepsDialog by remember { mutableStateOf(false) }
    var sleepInput by remember { mutableStateOf(if (sleepHrs > 0) "%.1f".format(sleepHrs) else "7.5") }
    var stepsInput by remember { mutableStateOf(if (steps > 0) steps.toString() else "5000") }

    val habitOptions = listOf(
        "Morning stretch",
        "Walk outdoors",
        "Balanced breakfast",
        "No screen before bed"
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Command Center Header + Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .border(
                        1.dp,
                        Brush.linearGradient(
                            listOf(colors.primary.copy(alpha = 0.5f), colors.border)
                        ),
                        RoundedCornerShape(22.dp)
                    )
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_command_1797646622618),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .matchParentSize()
                        .alpha(0.38f)
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    colors.surface.copy(alpha = 0.94f),
                                    colors.surface.copy(alpha = 0.7f),
                                    colors.background.copy(alpha = 0.8f)
                                )
                            )
                        )
                )
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HunterLogoRing(size = 54.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = DateUtils.greetingForHour().uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.primary,
                                letterSpacing = 1.4.sp
                            )
                            Text(
                                text = profile?.displayName ?: "Hunter",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                            Text(
                                text = DateUtils.displayDate(todayKey),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.silver
                            )
                        }
                        IconButton(
                            onClick = onNavigateSettings,
                            modifier = Modifier.testTag("dashboard_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Notifications,
                                contentDescription = "Notifications and reminders",
                                tint = colors.silver
                            )
                        }
                        IconButton(onClick = onNavigateSettings) {
                            Icon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = "Profile and settings",
                                tint = colors.primary
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onNavigateEvolution)
                            .background(colors.background.copy(alpha = 0.55f))
                            .border(1.dp, colors.border.copy(alpha = 0.8f), RoundedCornerShape(14.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RankEmblemBadge(rank = rank, level = level, size = 48.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${rank.name} Rank  •  Level $level",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Rounded.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = colors.warning,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "${profile?.streakDays ?: 0L}d",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.warning
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            XpProgressBar(
                                currentInLevel = inLevel,
                                levelSpan = levelSpan,
                                progress = levelProgress
                            )
                        }
                    }
                }
            }
        }

        // Quick Actions
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionTile(
                    icon = Icons.Outlined.FitnessCenter,
                    label = "Workout",
                    accent = colors.primary,
                    onClick = onNavigateWorkout,
                    modifier = Modifier.weight(1f).testTag("quick_workout_btn")
                )
                QuickActionTile(
                    icon = Icons.Outlined.WaterDrop,
                    label = "+250ml",
                    accent = colors.secondary,
                    onClick = { onAddWater(250) },
                    modifier = Modifier.weight(1f).testTag("quick_water_btn")
                )
                QuickActionTile(
                    icon = Icons.Outlined.Restaurant,
                    label = "Meal",
                    accent = colors.success,
                    onClick = onNavigateNutrition,
                    modifier = Modifier.weight(1f).testTag("quick_meal_btn")
                )
                QuickActionTile(
                    icon = Icons.Rounded.AutoAwesome,
                    label = "Ask AI",
                    accent = colors.tertiary,
                    onClick = onNavigateAi,
                    modifier = Modifier.weight(1f).testTag("quick_ai_btn")
                )
            }
        }

        // Telemetry Progress Rings
        item {
            GlassCard(accentBorder = true) {
                SectionHeader(
                    title = "Daily Telemetry",
                    subtitle = "Tap any ring to update your manual record"
                )
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    TelemetryProgressRing(
                        progress = (waterMl / 2500f),
                        valueText = if (waterMl >= 1000) "${"%.1f".format(waterMl / 1000f)}L" else "${waterMl}ml",
                        label = "HYDRATION",
                        accentColor = colors.primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onAddWater(250) }
                            .padding(6.dp)
                    )
                    TelemetryProgressRing(
                        progress = (sleepHrs / 8.0).toFloat(),
                        valueText = if (sleepHrs > 0) "${"%.1f".format(sleepHrs)}h" else "--",
                        label = "SLEEP",
                        accentColor = colors.tertiary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                sleepInput = if (sleepHrs > 0) "%.1f".format(sleepHrs) else "7.5"
                                showSleepDialog = true
                            }
                            .padding(6.dp)
                    )
                    TelemetryProgressRing(
                        progress = (steps / 8000f),
                        valueText = if (steps >= 1000) "${"%.1f".format(steps / 1000f)}k" else "$steps",
                        label = "STEPS",
                        accentColor = colors.success,
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                stepsInput = if (steps > 0) steps.toString() else "5000"
                                showStepsDialog = true
                            }
                            .padding(6.dp)
                    )
                }
            }
        }

        // Workout & Nutrition Dual Summary
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GlassCard(
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateWorkout
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.FitnessCenter, contentDescription = null, tint = colors.primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Workout", style = MaterialTheme.typography.labelMedium, color = colors.primary)
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = if (todayWorkouts.isNotEmpty()) "${todayWorkouts.size} done" else "Planned",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    val mins = todayWorkouts.sumOf { it.durationMin.toInt() }
                    Text(
                        text = if (mins > 0) "$mins min logged today" else "Tap to start timer or plan",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.muted
                    )
                }
                GlassCard(
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateNutrition
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Restaurant, contentDescription = null, tint = colors.success, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Nutrition", style = MaterialTheme.typography.labelMedium, color = colors.success)
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = if (isMinor) "${todayMeals.size} meals" else "$totalMealKcal kcal*",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isMinor) "Balanced growth fuel" else "${"%.0f".format(totalProtein)}g protein (est.)",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.muted
                    )
                }
            }
        }

        // Weekly Activity Chart
        item {
            GlassCard {
                SectionHeader(
                    title = "7-Day Activity",
                    subtitle = "Logged workout minutes per day"
                )
                Spacer(Modifier.height(14.dp))
                val days = remember(workouts) {
                    (6 downTo 0).map { ago ->
                        val key = DateUtils.daysAgoKey(ago)
                        val mins = workouts.filter { it.dateKey == key }.sumOf { it.durationMin.toInt() }
                        val label = DateUtils.displayDate(key).take(3)
                        label to mins
                    }
                }
                WeeklyActivityBarChart(
                    data = days,
                    barColor = colors.primary,
                    trackColor = colors.border.copy(alpha = 0.4f),
                    labelColor = colors.muted
                )
            }
        }

        // Daily Quests
        item {
            SectionHeader(
                title = "Daily Quests",
                subtitle = "${dailyQuests.count { it.completed }} / ${dailyQuests.size.coerceAtLeast(1)} completed",
                actionLabel = "ALL QUESTS",
                onActionClick = onNavigateEvolution
            )
        }
        items(dailyQuests.take(5), key = { it.id }) { quest ->
            GlassCard(
                padding = PaddingValues(14.dp),
                accentBorder = quest.completed,
                onClick = { onToggleQuest(quest) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (quest.completed) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = if (quest.completed) "Completed" else "Incomplete",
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
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(colors.primary.copy(alpha = 0.14f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "+${quest.xpReward} XP",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.primary
                        )
                    }
                }
            }
        }

        // Daily Habits & Recovery Check-In
        item {
            GlassCard {
                SectionHeader(
                    title = "Habits & Recovery",
                    subtitle = "No penalty for rest days — pace sustainably"
                )
                Spacer(Modifier.height(10.dp))
                val doneHabits = todayLog?.habitsCompleted ?: emptyList()
                habitOptions.forEach { habit ->
                    val checked = habit in doneHabits
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onToggleHabit(habit) }
                            .padding(vertical = 10.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (checked) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (checked) colors.success else colors.muted,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = habit,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (checked) colors.silver else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                val recoveryDone = todayLog?.recoveryDone ?: false
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (recoveryDone) colors.tertiary.copy(alpha = 0.18f)
                            else colors.background.copy(alpha = 0.5f)
                        )
                        .border(
                            1.dp,
                            if (recoveryDone) colors.tertiary else colors.border,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable(onClick = onToggleRecovery)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.SelfImprovement,
                        contentDescription = null,
                        tint = colors.tertiary
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (recoveryDone) "Recovery Reset Completed" else "Log Recovery Reset",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Stretching, mobility, or calm breathing (+25 XP)",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.muted
                        )
                    }
                }
            }
        }

        // AI Assistant Shortcut Card
        item {
            GlassCard(
                accentBorder = true,
                onClick = onNavigateAi
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.img_ai_avatar_1797646623387),
                        contentDescription = "HUNTER AI Assistant",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .border(1.dp, colors.primary.copy(alpha = 0.6f), CircleShape)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "HUNTER AI Assistant",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Ask for workout ideas, recovery guidance, or nutrition explanations.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.silver
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "* Estimated nutrition & manual activity values are approximate and never replace medical advice.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }

    if (showSleepDialog) {
        AlertDialog(
            onDismissRequest = { showSleepDialog = false },
            title = { Text("Log Sleep Duration") },
            text = {
                OutlinedTextField(
                    value = sleepInput,
                    onValueChange = { sleepInput = it.filter { ch -> ch.isDigit() || ch == '.' }.take(4) },
                    label = { Text("Hours slept (0–24)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    val hrs = sleepInput.toDoubleOrNull()
                    if (hrs != null) onUpdateSleep(hrs.coerceIn(0.0, 24.0))
                    showSleepDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showSleepDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showStepsDialog) {
        AlertDialog(
            onDismissRequest = { showStepsDialog = false },
            title = { Text("Log Daily Steps") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Manual entry active. Optional Health Connect sync requires device support and user consent.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.muted
                    )
                    OutlinedTextField(
                        value = stepsInput,
                        onValueChange = { stepsInput = it.filter { ch -> ch.isDigit() }.take(6) },
                        label = { Text("Steps today") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Outlined.DirectionsRun, contentDescription = null) }
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val st = stepsInput.toLongOrNull()
                    if (st != null) onUpdateSteps(st.coerceIn(0L, 150_000L))
                    showStepsDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showStepsDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    label: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = HunterThemeTokens.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(colors.surface.copy(alpha = 0.88f))
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = accent,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1
        )
    }
}

@Composable
private fun WeeklyActivityBarChart(
    data: List<Pair<String, Int>>,
    barColor: Color,
    trackColor: Color,
    labelColor: Color
) {
    val maxVal = (data.maxOfOrNull { it.second } ?: 0).coerceAtLeast(30)
    Column(modifier = Modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
        ) {
            val count = data.size.coerceAtLeast(1)
            val slotW = size.width / count
            val barW = slotW * 0.44f
            data.forEachIndexed { idx, (_, mins) ->
                val x = idx * slotW + (slotW - barW) / 2f
                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset(x, 0f),
                    size = Size(barW, size.height),
                    cornerRadius = CornerRadius(12f, 12f)
                )
                val ratio = (mins.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)
                if (ratio > 0f) {
                    val h = (size.height * ratio).coerceAtLeast(12f)
                    drawRoundRect(
                        color = barColor,
                        topLeft = Offset(x, size.height - h),
                        size = Size(barW, h),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            data.forEach { (label, mins) ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = labelColor
                    )
                    if (mins > 0) {
                        Text(
                            text = "${mins}m",
                            style = MaterialTheme.typography.labelSmall,
                            color = barColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
