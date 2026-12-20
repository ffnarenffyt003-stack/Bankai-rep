package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.DateUtils
import com.example.data.ActivityLevel
import com.example.data.ExperienceLevel
import com.example.data.UserProfile
import com.example.ui.components.GlassCard
import com.example.ui.components.HunterBackground
import com.example.ui.components.HunterLogoRing
import com.example.ui.theme.HunterThemeId
import com.example.ui.theme.HunterThemeTokens

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    initialName: String,
    currentTheme: HunterThemeId,
    onPreviewTheme: (HunterThemeId) -> Unit,
    onComplete: (UserProfile) -> Unit
) {
    val colors = HunterThemeTokens.colors
    var step by remember { mutableIntStateOf(0) }

    var displayName by remember { mutableStateOf(initialName.ifBlank { "Hunter" }) }
    var ageText by remember { mutableStateOf("22") }
    var heightText by remember { mutableStateOf("") }
    var weightText by remember { mutableStateOf("") }
    var experience by remember { mutableStateOf(ExperienceLevel.BEGINNER) }
    var activity by remember { mutableStateOf(ActivityLevel.MODERATE) }
    val selectedActivities = remember { mutableStateListOf("Strength", "Mobility") }
    val selectedEquipment = remember { mutableStateListOf("Bodyweight") }
    var dietaryPref by remember { mutableStateOf("Balanced") }
    var allergies by remember { mutableStateOf("") }
    var selectedTheme by remember { mutableStateOf(currentTheme) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val activityOptions = listOf("Strength", "Bodyweight", "Cardio", "Mobility", "Flexibility", "Recovery")
    val equipmentOptions = listOf("Bodyweight", "Dumbbells", "Kettlebell", "Resistance Bands", "Pull-Up Bar", "Gym Access")
    val themesForOnboarding = listOf(
        HunterThemeId.HUNTER_SYSTEM,
        HunterThemeId.SHADOW_MODE,
        HunterThemeId.CYBER_CORE,
        HunterThemeId.MINIMAL_MODE,
        HunterThemeId.ANIME_HORIZON
    )

    HunterBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 520.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.padding(top = 8.dp, bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    repeat(4) { idx ->
                        Box(
                            modifier = Modifier
                                .height(4.dp)
                                .width(if (idx == step) 30.dp else 14.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (idx <= step) colors.primary else colors.border
                                )
                        )
                    }
                }

                AnimatedContent(targetState = step, label = "onboardingStep") { currentStep ->
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        when (currentStep) {
                            0 -> {
                                Spacer(Modifier.height(12.dp))
                                HunterLogoRing(size = 128.dp)
                                Spacer(Modifier.height(22.dp))
                                Text(
                                    text = "WELCOME TO HUNTER AI",
                                    style = MaterialTheme.typography.headlineLarge.copy(letterSpacing = 1.5.sp),
                                    color = MaterialTheme.colorScheme.onBackground,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "Your calm, strategic personal evolution system for movement, balanced nutrition, recovery, and consistent habits.",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = colors.silver,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(24.dp))
                                GlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Text(
                                            text = "SYSTEM PROTOCOL",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = colors.primary
                                        )
                                        Text(
                                            text = "•  XP rewards healthy consistency, recovery, and learning—never overtraining.\n" +
                                                "•  Age-aware guidance automatically activates Growth-First mode for users under 18.\n" +
                                                "•  Optional fields stay optional. You control your data and permissions.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = colors.silver
                                        )
                                    }
                                }
                            }

                            1 -> {
                                Text(
                                    text = "PROFILE CALIBRATION",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Only name and age are needed to tailor safe guidance.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.muted,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(18.dp))
                                GlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        OutlinedTextField(
                                            value = displayName,
                                            onValueChange = { displayName = it.take(40); errorMsg = null },
                                            label = { Text("Display Name") },
                                            singleLine = true,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("onboarding_name_input")
                                        )
                                        OutlinedTextField(
                                            value = ageText,
                                            onValueChange = { ageText = it.filter { ch -> ch.isDigit() }.take(3); errorMsg = null },
                                            label = { Text("Age (13–120)") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("onboarding_age_input")
                                        )
                                        val parsedAge = ageText.toIntOrNull()
                                        if (parsedAge != null && parsedAge in 13..17) {
                                            Text(
                                                text = "Growth-First Mode enabled: no calorie deficits or weight-loss targets will be suggested.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colors.primary,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .background(colors.primary.copy(alpha = 0.1f), RoundedCornerShape(10.dp))
                                                    .padding(10.dp)
                                            )
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            OutlinedTextField(
                                                value = heightText,
                                                onValueChange = { heightText = it.filter { ch -> ch.isDigit() }.take(3) },
                                                label = { Text("Height cm (opt)") },
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                singleLine = true,
                                                modifier = Modifier.weight(1f)
                                            )
                                            OutlinedTextField(
                                                value = weightText,
                                                onValueChange = { weightText = it.filter { ch -> ch.isDigit() || ch == '.' }.take(5) },
                                                label = { Text("Weight kg (opt)") },
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                                singleLine = true,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        Text("Experience Level", style = MaterialTheme.typography.labelMedium, color = colors.muted)
                                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            ExperienceLevel.entries.forEach { level ->
                                                FilterChip(
                                                    selected = experience == level,
                                                    onClick = { experience = level },
                                                    label = { Text(level.label) },
                                                    colors = FilterChipDefaults.filterChipColors(
                                                        selectedContainerColor = colors.primary.copy(alpha = 0.2f),
                                                        selectedLabelColor = colors.primary
                                                    )
                                                )
                                            }
                                        }
                                        Text("Daily Activity Level", style = MaterialTheme.typography.labelMedium, color = colors.muted)
                                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            ActivityLevel.entries.forEach { act ->
                                                FilterChip(
                                                    selected = activity == act,
                                                    onClick = { activity = act },
                                                    label = { Text(act.label) },
                                                    colors = FilterChipDefaults.filterChipColors(
                                                        selectedContainerColor = colors.primary.copy(alpha = 0.2f),
                                                        selectedLabelColor = colors.primary
                                                    )
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            2 -> {
                                Text(
                                    text = "TRAINING & NUTRITION",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Spacer(Modifier.height(14.dp))
                                GlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Text("Preferred Activities", style = MaterialTheme.typography.labelMedium, color = colors.primary)
                                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            activityOptions.forEach { opt ->
                                                val chosen = opt in selectedActivities
                                                FilterChip(
                                                    selected = chosen,
                                                    onClick = {
                                                        if (chosen) selectedActivities.remove(opt) else selectedActivities.add(opt)
                                                    },
                                                    label = { Text(opt) }
                                                )
                                            }
                                        }
                                        Text("Available Equipment", style = MaterialTheme.typography.labelMedium, color = colors.primary)
                                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            equipmentOptions.forEach { opt ->
                                                val chosen = opt in selectedEquipment
                                                FilterChip(
                                                    selected = chosen,
                                                    onClick = {
                                                        if (chosen) selectedEquipment.remove(opt) else selectedEquipment.add(opt)
                                                    },
                                                    label = { Text(opt) }
                                                )
                                            }
                                        }
                                        OutlinedTextField(
                                            value = dietaryPref,
                                            onValueChange = { dietaryPref = it.take(120) },
                                            label = { Text("Dietary Preference (e.g., Balanced, Vegetarian)") },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        OutlinedTextField(
                                            value = allergies,
                                            onValueChange = { allergies = it.take(160) },
                                            label = { Text("Food Allergies (optional)") },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }

                            3 -> {
                                Text(
                                    text = "THEME & PRIVACY",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Spacer(Modifier.height(14.dp))
                                GlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Text("Select Interface Theme", style = MaterialTheme.typography.labelMedium, color = colors.primary)
                                        themesForOnboarding.forEach { t ->
                                            val isSelected = selectedTheme == t
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(
                                                        if (isSelected) t.primary.copy(alpha = 0.14f)
                                                        else colors.background.copy(alpha = 0.5f)
                                                    )
                                                    .border(
                                                        1.dp,
                                                        if (isSelected) t.primary else colors.border,
                                                        RoundedCornerShape(12.dp)
                                                    )
                                                    .clickable {
                                                        selectedTheme = t
                                                        onPreviewTheme(t)
                                                    }
                                                    .padding(12.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(22.dp)
                                                        .clip(CircleShape)
                                                        .background(t.primary)
                                                )
                                                Spacer(Modifier.width(12.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(t.displayName, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                                    Text(t.description, style = MaterialTheme.typography.bodySmall, color = colors.muted)
                                                }
                                                if (isSelected) {
                                                    Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = t.primary)
                                                }
                                            }
                                        }
                                    }
                                }
                                Spacer(Modifier.height(12.dp))
                                GlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Text("ON-DEMAND PERMISSIONS", style = MaterialTheme.typography.labelMedium, color = colors.primary)
                                        PermissionNoteRow(Icons.Outlined.PhotoCamera, "Camera & Photo Picker", "Only requested when you scan a meal photo.")
                                        PermissionNoteRow(Icons.Outlined.Mic, "Microphone", "Only requested when you tap voice input.")
                                        PermissionNoteRow(Icons.Outlined.Notifications, "Notifications", "Optional reminders you enable in Settings.")
                                        PermissionNoteRow(Icons.Outlined.Lock, "AI & Data Privacy", "No hidden uploads. Delete or export data anytime.")
                                    }
                                }
                            }
                        }
                    }
                }

                if (errorMsg != null) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = errorMsg.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.error
                    )
                }
                Spacer(Modifier.height(16.dp))
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (step > 0) {
                    OutlinedButton(
                        onClick = { step--; errorMsg = null },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    ) {
                        Text("Back")
                    }
                }
                Button(
                    onClick = {
                        when (step) {
                            1 -> {
                                val age = ageText.toIntOrNull()
                                if (displayName.isBlank()) {
                                    errorMsg = "Please enter a display name."
                                } else if (age == null || age !in 13..120) {
                                    errorMsg = "Please enter a valid age between 13 and 120."
                                } else {
                                    errorMsg = null
                                    step++
                                }
                            }
                            3 -> {
                                val age = (ageText.toIntOrNull() ?: 22).coerceIn(13, 120)
                                val profile = UserProfile(
                                    displayName = displayName.trim().ifBlank { "Hunter" },
                                    age = age.toLong(),
                                    heightCm = (heightText.toLongOrNull() ?: 0L).coerceIn(0L, 280L),
                                    weightKg = (weightText.toDoubleOrNull() ?: 0.0).coerceIn(0.0, 500.0),
                                    experienceLevel = experience.name,
                                    activityLevel = activity.name,
                                    preferredActivities = selectedActivities.toList().ifEmpty { listOf("General") },
                                    equipment = selectedEquipment.toList().ifEmpty { listOf("Bodyweight") },
                                    dietaryPreferences = dietaryPref.trim(),
                                    allergies = allergies.trim(),
                                    themeId = selectedTheme.id,
                                    onboardingDone = true
                                )
                                onComplete(profile)
                            }
                            else -> step++
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .weight(1.4f)
                        .height(50.dp)
                        .testTag("onboarding_next_button")
                ) {
                    Text(
                        text = if (step == 3) "INITIALIZE SYSTEM" else "CONTINUE",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

@Composable
private fun PermissionNoteRow(icon: ImageVector, title: String, desc: String) {
    val colors = HunterThemeTokens.colors
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = colors.primary, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(desc, style = MaterialTheme.typography.bodySmall, color = colors.muted)
        }
    }
}
