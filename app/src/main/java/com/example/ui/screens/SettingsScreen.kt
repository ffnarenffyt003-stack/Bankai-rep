package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.AppPreferences
import com.example.core.DataExporter
import com.example.core.NotificationHelper
import com.example.data.ActivityLevel
import com.example.data.DailyLog
import com.example.data.ExperienceLevel
import com.example.data.MealLog
import com.example.data.QuestRecord
import com.example.data.UserProfile
import com.example.data.WorkoutLog
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.HunterThemeId
import com.example.ui.theme.HunterThemeTokens

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    userEmail: String,
    profile: UserProfile?,
    workouts: List<WorkoutLog>,
    meals: List<MealLog>,
    dailyLogs: List<DailyLog>,
    quests: List<QuestRecord>,
    prefs: AppPreferences,
    activeTheme: HunterThemeId,
    onBack: () -> Unit,
    onUpdateProfile: (UserProfile) -> Unit,
    onSelectTheme: (HunterThemeId) -> Unit,
    onSetReducedMotion: (Boolean) -> Unit,
    onSetSoundEnabled: (Boolean) -> Unit,
    onSetTtsEnabled: (Boolean) -> Unit,
    onSetNotificationsEnabled: (Boolean) -> Unit,
    onSetReminderCategory: (String, Boolean) -> Unit,
    onClearAiHistory: () -> Unit,
    onDeleteAllData: () -> Unit,
    onSignOut: () -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val colors = HunterThemeTokens.colors
    var showProfileDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showClearAiConfirm by remember { mutableStateOf(false) }

    val notifPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onSetNotificationsEnabled(true)
            NotificationHelper.sendReminder(
                context,
                "Hunter AI",
                "Optional reminders are enabled.",
                1001
            )
            onNotify("Reminder notifications enabled.")
        } else {
            onSetNotificationsEnabled(false)
            onNotify("Notification permission denied. You can enable it later in Android settings.")
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_btn")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Spacer(Modifier.width(4.dp))
                Column {
                    Text(
                        text = "PROFILE & SETTINGS",
                        style = MaterialTheme.typography.headlineMedium.copy(letterSpacing = 1.sp),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Controls, privacy, themes & data export",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.muted
                    )
                }
            }
        }

        // Account Card
        item {
            GlassCard(accentBorder = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile?.displayName ?: "Hunter",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = userEmail.ifBlank { "Google account connected" },
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.silver
                        )
                        if (profile != null) {
                            Text(
                                text = "Age ${profile.age} • ${ExperienceLevel.fromRaw(profile.experienceLevel).label} • ${ActivityLevel.fromRaw(profile.activityLevel).label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.primary
                            )
                        }
                    }
                    IconButton(
                        onClick = { showProfileDialog = true },
                        modifier = Modifier.testTag("edit_profile_btn")
                    ) {
                        Icon(Icons.Outlined.Edit, contentDescription = "Edit profile", tint = colors.primary)
                    }
                }
                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onSignOut,
                    modifier = Modifier.fillMaxWidth().testTag("sign_out_btn")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Sign Out")
                }
            }
        }

        // Appearance & Motion
        item {
            SectionHeader(title = "Experience & Motion")
        }
        item {
            GlassCard {
                SettingToggleRow(
                    title = "Reduced Motion",
                    subtitle = "Disables continuous decorative animations for battery & comfort",
                    checked = prefs.reducedMotion,
                    onCheckedChange = onSetReducedMotion
                )
                Spacer(Modifier.height(10.dp))
                SettingToggleRow(
                    title = "Sound Effects",
                    subtitle = "Subtle audio cues for completed quests, timers, and level-ups",
                    checked = prefs.soundEnabled,
                    onCheckedChange = onSetSoundEnabled
                )
                Spacer(Modifier.height(10.dp))
                SettingToggleRow(
                    title = "Read AI Replies Aloud",
                    subtitle = "Optional device text-to-speech playback in chat",
                    checked = prefs.ttsEnabled,
                    onCheckedChange = onSetTtsEnabled
                )
            }
        }

        // Themes
        item {
            SectionHeader(title = "Interface Theme", subtitle = "${activeTheme.displayName} active")
        }
        item {
            GlassCard {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HunterThemeId.entries.forEach { t ->
                        val selected = t == activeTheme
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (selected) t.primary.copy(alpha = 0.2f)
                                    else colors.background.copy(alpha = 0.5f)
                                )
                                .border(
                                    1.dp,
                                    if (selected) t.primary else colors.border,
                                    RoundedCornerShape(50)
                                )
                                .clickable { onSelectTheme(t) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(t.primary)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(t.displayName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
        }

        // Notifications
        item {
            SectionHeader(title = "Optional Reminders")
        }
        item {
            GlassCard {
                SettingToggleRow(
                    title = "Enable Notifications",
                    subtitle = "Requests notification permission only when turned on",
                    checked = prefs.notificationsEnabled,
                    onCheckedChange = { enable ->
                        if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            !NotificationHelper.canPostNotifications(context)
                        ) {
                            notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            onSetNotificationsEnabled(enable)
                        }
                    }
                )
                if (prefs.notificationsEnabled) {
                    Spacer(Modifier.height(10.dp))
                    SettingToggleRow("Workout reminders", "Planned session prompts", prefs.reminderWorkout) {
                        onSetReminderCategory("workout", it)
                    }
                    Spacer(Modifier.height(6.dp))
                    SettingToggleRow("Hydration check-ins", "Water intake reminders", prefs.reminderHydration) {
                        onSetReminderCategory("hydration", it)
                    }
                    Spacer(Modifier.height(6.dp))
                    SettingToggleRow("Sleep routine", "Evening wind-down cues", prefs.reminderSleep) {
                        onSetReminderCategory("sleep", it)
                    }
                    Spacer(Modifier.height(6.dp))
                    SettingToggleRow("Daily habits", "Recovery & quest nudges", prefs.reminderHabits) {
                        onSetReminderCategory("habits", it)
                    }
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = {
                            val sent = NotificationHelper.sendReminder(
                                context,
                                "Hunter AI Check-in",
                                "Time for water or a gentle stretch reset.",
                                1002
                            )
                            onNotify(if (sent) "Test reminder sent." else "Enable notifications in Android system settings.")
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Outlined.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Send Test Reminder")
                    }
                }
            }
        }

        // Data & Privacy
        item {
            SectionHeader(title = "Data, Privacy & Export")
        }
        item {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = {
                            val json = DataExporter.buildJsonExport(profile, workouts, meals, dailyLogs, quests)
                            DataExporter.shareJson(context, json)
                        },
                        modifier = Modifier.fillMaxWidth().testTag("export_data_btn")
                    ) {
                        Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Export Personal Data (JSON)")
                    }
                    OutlinedButton(
                        onClick = { showClearAiConfirm = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Clear AI Conversation History")
                    }
                    Button(
                        onClick = { showDeleteConfirm = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.error.copy(alpha = 0.2f),
                            contentColor = colors.error
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Outlined.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Delete Account Data")
                    }
                }
            }
        }

        // Honest Scope & About Card
        item {
            GlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Shield, contentDescription = null, tint = colors.primary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Platform Capabilities & Safety", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "• Manual tracking is active for steps, water, and sleep. Optional Android Health Connect sync requires explicit setup on supported hardware.\n" +
                        "• Offline exercise and food catalogs are stored locally via Room; user logs sync privately to your account with offline cache.\n" +
                        "• AI features require an active internet connection and never invent medical diagnoses or restrictive diets.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted
                )
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Info, contentDescription = null, tint = colors.silver, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Hunter AI v1.0 • Built for smooth performance on Android 10+", style = MaterialTheme.typography.labelSmall, color = colors.silver)
                }
            }
        }
    }

    if (showProfileDialog && profile != null) {
        var name by remember { mutableStateOf(profile.displayName) }
        var ageText by remember { mutableStateOf(profile.age.toString()) }
        var heightText by remember { mutableStateOf(if (profile.heightCm > 0) profile.heightCm.toString() else "") }
        var weightText by remember { mutableStateOf(if (profile.weightKg > 0) profile.weightKg.toString() else "") }
        var experience by remember { mutableStateOf(ExperienceLevel.fromRaw(profile.experienceLevel)) }
        var activity by remember { mutableStateOf(ActivityLevel.fromRaw(profile.activityLevel)) }
        var diet by remember { mutableStateOf(profile.dietaryPreferences) }
        var allergies by remember { mutableStateOf(profile.allergies) }
        var sleepSched by remember { mutableStateOf(profile.sleepSchedule) }

        AlertDialog(
            onDismissRequest = { showProfileDialog = false },
            title = { Text("Edit Profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it.take(40) }, label = { Text("Display Name") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = ageText,
                            onValueChange = { ageText = it.filter { c -> c.isDigit() }.take(3) },
                            label = { Text("Age") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = heightText,
                            onValueChange = { heightText = it.filter { c -> c.isDigit() }.take(3) },
                            label = { Text("Height cm") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = weightText,
                            onValueChange = { weightText = it.filter { c -> c.isDigit() || c == '.' }.take(5) },
                            label = { Text("Weight kg") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = sleepSched,
                            onValueChange = { sleepSched = it.take(40) },
                            label = { Text("Sleep window") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ExperienceLevel.entries.forEach { lvl ->
                            FilterChip(selected = experience == lvl, onClick = { experience = lvl }, label = { Text(lvl.label) })
                        }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ActivityLevel.entries.forEach { act ->
                            FilterChip(selected = activity == act, onClick = { activity = act }, label = { Text(act.label) })
                        }
                    }
                    OutlinedTextField(value = diet, onValueChange = { diet = it.take(120) }, label = { Text("Dietary preference") }, singleLine = true)
                    OutlinedTextField(value = allergies, onValueChange = { allergies = it.take(160) }, label = { Text("Food allergies (opt)") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val safeAge = (ageText.toLongOrNull() ?: profile.age).coerceIn(13L, 120L)
                    onUpdateProfile(
                        profile.copy(
                            displayName = name.trim().ifBlank { profile.displayName },
                            age = safeAge,
                            heightCm = (heightText.toLongOrNull() ?: 0L).coerceIn(0L, 280L),
                            weightKg = (weightText.toDoubleOrNull() ?: 0.0).coerceIn(0.0, 500.0),
                            experienceLevel = experience.name,
                            activityLevel = activity.name,
                            dietaryPreferences = diet.trim(),
                            allergies = allergies.trim(),
                            sleepSchedule = sleepSched.trim()
                        )
                    )
                    showProfileDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showProfileDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showClearAiConfirm) {
        AlertDialog(
            onDismissRequest = { showClearAiConfirm = false },
            title = { Text("Clear AI History?") },
            text = { Text("Deletes all saved AI conversation messages from your cloud record.") },
            confirmButton = {
                Button(onClick = {
                    onClearAiHistory()
                    showClearAiConfirm = false
                }) { Text("Clear") }
            },
            dismissButton = {
                TextButton(onClick = { showClearAiConfirm = false }) { Text("Cancel") }
            }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete All Account Data?") },
            text = { Text("This permanently deletes your Hunter profile, workouts, meals, daily logs, quests, and AI messages.") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = colors.error),
                    onClick = {
                        onDeleteAllData()
                        showDeleteConfirm = false
                    }
                ) { Text("Delete Permanently", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = HunterThemeTokens.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = colors.muted)
        }
        Spacer(Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
