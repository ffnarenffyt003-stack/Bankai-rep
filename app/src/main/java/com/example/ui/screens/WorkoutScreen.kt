package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.DateUtils
import com.example.data.AiWorkoutPlanResult
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.WorkoutCategory
import com.example.data.WorkoutLog
import com.example.data.WorkoutPlan
import com.example.data.formatPlanExercises
import com.example.data.local.ExerciseEntity
import com.example.data.parsePlanExercises
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.TelemetryProgressRing
import com.example.ui.theme.HunterThemeTokens
import com.example.ui.viewmodel.ActiveTimerState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WorkoutScreen(
    profile: UserProfile?,
    exercises: List<ExerciseEntity>,
    workouts: List<WorkoutLog>,
    plans: List<WorkoutPlan>,
    timerState: ActiveTimerState,
    aiGenState: UiState<AiWorkoutPlanResult>?,
    onToggleWorkoutTimer: () -> Unit,
    onResetWorkoutTimer: () -> Unit,
    onStartRestTimer: (Int) -> Unit,
    onStopRestTimer: () -> Unit,
    onLogWorkout: (title: String, category: String, durationMin: Int, totalSets: Int, totalReps: Int, summary: String, notes: String) -> Unit,
    onDeleteWorkout: (String) -> Unit,
    onGenerateAiPlan: (goal: String, category: String, durationMin: Int, equipment: String, limitations: String) -> Unit,
    onSavePlan: (WorkoutPlan) -> Unit,
    onDeletePlan: (String) -> Unit,
    onClearAiGenState: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = HunterThemeTokens.colors
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Session", "Library", "Plans & AI", "History")

    // Active session draft state
    var sessionTitle by remember { mutableStateOf("Daily Strength & Mobility") }
    var sessionCategory by remember { mutableStateOf("Strength") }
    var sessionNotes by remember { mutableStateOf("") }
    val sessionItems = remember { mutableStateListOf<Triple<String, Int, Int>>() } // name, sets, reps
    var showAddExerciseDialog by remember { mutableStateOf(false) }
    var customExerciseName by remember { mutableStateOf("") }
    var customSets by remember { mutableStateOf("3") }
    var customReps by remember { mutableStateOf("10") }

    // Library search state
    var libraryQuery by remember { mutableStateOf("") }
    var libraryCategory by remember { mutableStateOf("All") }
    var selectedExerciseDetail by remember { mutableStateOf<ExerciseEntity?>(null) }

    // AI Plan Generator dialog
    var showAiGenDialog by remember { mutableStateOf(false) }
    var aiGoal by remember { mutableStateOf("Balanced strength and mobility") }
    var aiCategory by remember { mutableStateOf("Strength") }
    var aiDurationText by remember { mutableStateOf("30") }
    var aiEquipment by remember { mutableStateOf(profile?.equipment?.joinToString(", ") ?: "Bodyweight") }
    var aiLimitations by remember { mutableStateOf("") }

    Column(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 8.dp)) {
            Text(
                text = "WORKOUT SYSTEM",
                style = MaterialTheme.typography.headlineMedium.copy(letterSpacing = 1.sp),
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Safe progression, timers, offline library & AI plans",
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted
            )
        }

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = colors.background,
            contentColor = colors.primary
        ) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = {
                        Text(
                            title,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1
                        )
                    }
                )
            }
        }

        when (selectedTab) {
            0 -> {
                // ---- Active Session ----
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 100.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        GlassCard(accentBorder = true) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("SESSION TIMER", style = MaterialTheme.typography.labelSmall, color = colors.primary)
                                    Text(
                                        text = DateUtils.formatTimerSeconds(timerState.workoutSeconds),
                                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 40.sp),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    IconButton(
                                        onClick = onToggleWorkoutTimer,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(colors.primary.copy(alpha = 0.18f))
                                            .testTag("workout_timer_toggle")
                                    ) {
                                        Icon(
                                            imageVector = if (timerState.workoutRunning) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                                            contentDescription = if (timerState.workoutRunning) "Pause timer" else "Start timer",
                                            tint = colors.primary
                                        )
                                    }
                                    IconButton(
                                        onClick = onResetWorkoutTimer,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(colors.border.copy(alpha = 0.45f))
                                    ) {
                                        Icon(Icons.Outlined.Refresh, contentDescription = "Reset timer", tint = colors.silver)
                                    }
                                }
                            }
                            Spacer(Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Outlined.Timer, contentDescription = null, tint = colors.secondary, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Rest Timer", style = MaterialTheme.typography.labelMedium, color = colors.silver)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf(30, 60, 90).forEach { sec ->
                                        FilterChip(
                                            selected = timerState.restRunning && timerState.restTotalSeconds == sec,
                                            onClick = { onStartRestTimer(sec) },
                                            label = { Text("${sec}s") }
                                        )
                                    }
                                }
                            }
                            if (timerState.restRunning || timerState.restRemainingSeconds > 0) {
                                Spacer(Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    val total = timerState.restTotalSeconds.coerceAtLeast(1)
                                    TelemetryProgressRing(
                                        progress = timerState.restRemainingSeconds.toFloat() / total.toFloat(),
                                        valueText = "${timerState.restRemainingSeconds}s",
                                        label = "RESTING",
                                        accentColor = colors.secondary,
                                        size = 76.dp
                                    )
                                    Spacer(Modifier.width(16.dp))
                                    OutlinedButton(onClick = onStopRestTimer) { Text("Skip Rest") }
                                }
                            }
                        }
                    }

                    item {
                        GlassCard {
                            OutlinedTextField(
                                value = sessionTitle,
                                onValueChange = { sessionTitle = it.take(80) },
                                label = { Text("Workout Title") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(10.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                WorkoutCategory.entries.forEach { cat ->
                                    FilterChip(
                                        selected = sessionCategory == cat.label,
                                        onClick = { sessionCategory = cat.label },
                                        label = { Text(cat.label) }
                                    )
                                }
                            }
                        }
                    }

                    item {
                        SectionHeader(
                            title = "Exercises (${sessionItems.size})",
                            subtitle = "Add from below or browse the Library tab",
                            actionLabel = "+ ADD",
                            onActionClick = { showAddExerciseDialog = true }
                        )
                    }

                    if (sessionItems.isEmpty()) {
                        item {
                            EmptyStatePanel(
                                icon = Icons.Outlined.FitnessCenter,
                                title = "Build your session",
                                message = "Tap + ADD or pick exercises from the Library or a saved AI plan."
                            )
                        }
                    } else {
                        items(sessionItems.size) { idx ->
                            val (name, sets, reps) = sessionItems[idx]
                            GlassCard(padding = PaddingValues(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(name, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                        Text("$sets sets  ×  $reps reps", style = MaterialTheme.typography.bodySmall, color = colors.primary)
                                    }
                                    IconButton(onClick = { sessionItems.removeAt(idx) }) {
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Remove exercise", tint = colors.muted)
                                    }
                                }
                            }
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = sessionNotes,
                            onValueChange = { sessionNotes = it.take(500) },
                            label = { Text("Session notes (energy, form cues, recovery)") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = {
                                val mins = (timerState.workoutSeconds / 60).coerceAtLeast(15)
                                val sets = sessionItems.sumOf { it.second }.coerceAtLeast(0)
                                val reps = sessionItems.sumOf { it.second * it.third }.coerceAtLeast(0)
                                val summary = sessionItems.joinToString("; ") { "${it.first} (${it.second}x${it.third})" }
                                onLogWorkout(sessionTitle, sessionCategory, mins, sets, reps, summary, sessionNotes)
                                sessionItems.clear()
                                sessionNotes = ""
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("complete_workout_button")
                        ) {
                            Text("COMPLETE & LOG WORKOUT", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }

            1 -> {
                // ---- Exercise Library (Room offline) ----
                val categories = listOf("All") + WorkoutCategory.entries.map { it.label }
                val filtered = remember(exercises, libraryQuery, libraryCategory) {
                    exercises.filter { ex ->
                        val catMatch = libraryCategory == "All" || ex.category.equals(libraryCategory, ignoreCase = true)
                        val qMatch = libraryQuery.isBlank() ||
                            ex.name.contains(libraryQuery, ignoreCase = true) ||
                            ex.primaryMuscle.contains(libraryQuery, ignoreCase = true)
                        catMatch && qMatch
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        OutlinedTextField(
                            value = libraryQuery,
                            onValueChange = { libraryQuery = it },
                            placeholder = { Text("Search exercises or muscle group...") },
                            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            categories.forEach { cat ->
                                FilterChip(
                                    selected = libraryCategory == cat,
                                    onClick = { libraryCategory = cat },
                                    label = { Text(cat) }
                                )
                            }
                        }
                    }
                    items(filtered, key = { it.id }) { ex ->
                        GlassCard(
                            padding = PaddingValues(14.dp),
                            onClick = { selectedExerciseDetail = ex }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ex.name, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                    Text(
                                        "${ex.category} • ${ex.primaryMuscle} • ${ex.equipment}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.muted
                                    )
                                }
                                IconButton(onClick = {
                                    val repsInt = ex.defaultReps.filter { it.isDigit() }.take(2).toIntOrNull() ?: 10
                                    sessionItems.add(Triple(ex.name, ex.defaultSets, repsInt))
                                    selectedTab = 0
                                }) {
                                    Icon(Icons.Outlined.Add, contentDescription = "Add to session", tint = colors.primary)
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                // ---- Plans & AI Workout Generator ----
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 100.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        GlassCard(accentBorder = true) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = colors.primary)
                                Spacer(Modifier.width(8.dp))
                                Text("AI Workout Architect", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "Generates a safe, equipment-aware workout tailored to your experience, time, and recovery.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.silver
                            )
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = {
                                    onClearAiGenState()
                                    showAiGenDialog = true
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("open_ai_workout_generator")
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("GENERATE WITH HUNTER AI")
                            }
                        }
                    }

                    item {
                        SectionHeader(title = "Saved Plans (${plans.size})", subtitle = "Tap Load to populate your active session")
                    }

                    if (plans.isEmpty()) {
                        item {
                            EmptyStatePanel(
                                icon = Icons.Rounded.AutoAwesome,
                                title = "No saved plans yet",
                                message = "Generate a tailored plan with HUNTER AI and save it for quick offline access."
                            )
                        }
                    } else {
                        items(plans, key = { it.id }) { plan ->
                            GlassCard(padding = PaddingValues(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(plan.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                        Text(
                                            "${plan.category} • ${plan.durationMin} min • ${plan.difficulty}" +
                                                if (plan.aiGenerated) " • AI" else "",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.primary
                                        )
                                        if (plan.description.isNotBlank()) {
                                            Spacer(Modifier.height(4.dp))
                                            Text(plan.description, style = MaterialTheme.typography.bodySmall, color = colors.muted)
                                        }
                                    }
                                    IconButton(onClick = { onDeletePlan(plan.id) }) {
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete plan", tint = colors.muted)
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                OutlinedButton(
                                    onClick = {
                                        sessionTitle = plan.title
                                        sessionCategory = plan.category
                                        sessionItems.clear()
                                        parsePlanExercises(plan.exercisesText).forEach { line ->
                                            val repsNum = line.reps.filter { it.isDigit() }.take(2).toIntOrNull() ?: 10
                                            sessionItems.add(Triple(line.name, line.sets, repsNum))
                                        }
                                        selectedTab = 0
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Load into Session")
                                }
                            }
                        }
                    }
                }
            }

            3 -> {
                // ---- Workout History ----
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 100.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (workouts.isEmpty()) {
                        item {
                            EmptyStatePanel(
                                icon = Icons.Outlined.History,
                                title = "No completed workouts yet",
                                message = "Log your first session to track consistency, volume, and XP history."
                            )
                        }
                    } else {
                        items(workouts, key = { it.id }) { log ->
                            GlassCard(padding = PaddingValues(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(log.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                        Text(
                                            "${DateUtils.displayDate(log.dateKey)} • ${log.category} • ${log.durationMin} min",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.primary
                                        )
                                        if (log.exercisesSummary.isNotBlank()) {
                                            Spacer(Modifier.height(4.dp))
                                            Text(log.exercisesSummary, style = MaterialTheme.typography.bodySmall, color = colors.silver)
                                        }
                                        if (log.notes.isNotBlank()) {
                                            Text(log.notes, style = MaterialTheme.typography.bodySmall, color = colors.muted)
                                        }
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("+${log.xpEarned} XP", style = MaterialTheme.typography.labelSmall, color = colors.success)
                                        IconButton(onClick = { onDeleteWorkout(log.id) }) {
                                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete workout", tint = colors.muted)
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

    if (showAddExerciseDialog) {
        AlertDialog(
            onDismissRequest = { showAddExerciseDialog = false },
            title = { Text("Add Exercise") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = customExerciseName,
                        onValueChange = { customExerciseName = it.take(60) },
                        label = { Text("Exercise Name") },
                        singleLine = true
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = customSets,
                            onValueChange = { customSets = it.filter { c -> c.isDigit() }.take(2) },
                            label = { Text("Sets") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = customReps,
                            onValueChange = { customReps = it.filter { c -> c.isDigit() }.take(3) },
                            label = { Text("Reps") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (customExerciseName.isNotBlank()) {
                        sessionItems.add(
                            Triple(
                                customExerciseName.trim(),
                                (customSets.toIntOrNull() ?: 3).coerceIn(1, 20),
                                (customReps.toIntOrNull() ?: 10).coerceIn(1, 200)
                            )
                        )
                        customExerciseName = ""
                        showAddExerciseDialog = false
                    }
                }) { Text("Add") }
            },
            dismissButton = {
                TextButton(onClick = { showAddExerciseDialog = false }) { Text("Cancel") }
            }
        )
    }

    selectedExerciseDetail?.let { ex ->
        AlertDialog(
            onDismissRequest = { selectedExerciseDetail = null },
            title = { Text(ex.name) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${ex.category}  •  ${ex.primaryMuscle}", style = MaterialTheme.typography.labelMedium, color = colors.primary)
                    Text("Equipment: ${ex.equipment}  •  Level: ${ex.difficulty}", style = MaterialTheme.typography.bodySmall, color = colors.muted)
                    Text("Suggested: ${ex.defaultSets} sets × ${ex.defaultReps} (rest ${ex.restSeconds}s)", style = MaterialTheme.typography.bodySmall, color = colors.silver)
                    Spacer(Modifier.height(4.dp))
                    Text(ex.instructions, style = MaterialTheme.typography.bodyMedium)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val repsNum = ex.defaultReps.filter { it.isDigit() }.take(2).toIntOrNull() ?: 10
                    sessionItems.add(Triple(ex.name, ex.defaultSets, repsNum))
                    selectedExerciseDetail = null
                    selectedTab = 0
                }) { Text("Add to Session") }
            },
            dismissButton = {
                TextButton(onClick = { selectedExerciseDetail = null }) { Text("Close") }
            }
        )
    }

    if (showAiGenDialog) {
        AlertDialog(
            onDismissRequest = { showAiGenDialog = false },
            title = { Text("Generate AI Workout Plan") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    when (aiGenState) {
                        is UiState.Loading -> {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 12.dp)) {
                                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                                Spacer(Modifier.width(12.dp))
                                Text("HUNTER AI is designing your plan...")
                            }
                        }
                        is UiState.Error -> {
                            Text(aiGenState.message, color = colors.error, style = MaterialTheme.typography.bodySmall)
                            OutlinedButton(onClick = {
                                onGenerateAiPlan(
                                    aiGoal,
                                    aiCategory,
                                    (aiDurationText.toIntOrNull() ?: 30).coerceIn(10, 120),
                                    aiEquipment,
                                    aiLimitations
                                )
                            }) { Text("Retry") }
                        }
                        is UiState.Success -> {
                            val generated = aiGenState.data
                            Text(generated.title, style = MaterialTheme.typography.titleMedium, color = colors.primary)
                            Text(generated.description, style = MaterialTheme.typography.bodySmall)
                            generated.exercises.forEach { line ->
                                Text("• ${line.name}: ${line.sets} × ${line.reps} (rest ${line.restSeconds}s)", style = MaterialTheme.typography.bodySmall)
                            }
                            Text(
                                text = "Safety: ${generated.safetyNote}",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.warning
                            )
                        }
                        null -> {
                            OutlinedTextField(
                                value = aiGoal,
                                onValueChange = { aiGoal = it.take(120) },
                                label = { Text("Goal") },
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = aiCategory,
                                onValueChange = { aiCategory = it.take(30) },
                                label = { Text("Category (Strength, Mobility, etc.)") },
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = aiDurationText,
                                onValueChange = { aiDurationText = it.filter { c -> c.isDigit() }.take(3) },
                                label = { Text("Minutes available") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = aiEquipment,
                                onValueChange = { aiEquipment = it.take(120) },
                                label = { Text("Available equipment") },
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = aiLimitations,
                                onValueChange = { aiLimitations = it.take(160) },
                                label = { Text("Limitations / injuries (optional)") },
                                singleLine = true
                            )
                        }
                    }
                }
            },
            confirmButton = {
                when (aiGenState) {
                    is UiState.Success -> {
                        val gen = aiGenState.data
                        Button(onClick = {
                            onSavePlan(
                                WorkoutPlan(
                                    title = gen.title,
                                    category = gen.category,
                                    durationMin = gen.durationMin.toLong(),
                                    difficulty = gen.difficulty,
                                    description = gen.description,
                                    exercisesText = formatPlanExercises(gen.exercises),
                                    aiGenerated = true
                                )
                            )
                            showAiGenDialog = false
                            onClearAiGenState()
                        }) { Text("Save Plan") }
                    }
                    is UiState.Loading -> {}
                    else -> {
                        Button(onClick = {
                            onGenerateAiPlan(
                                aiGoal,
                                aiCategory,
                                (aiDurationText.toIntOrNull() ?: 30).coerceIn(10, 120),
                                aiEquipment,
                                aiLimitations
                            )
                        }) { Text("Generate") }
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showAiGenDialog = false
                    onClearAiGenState()
                }) { Text("Close") }
            }
        )
    }
}
