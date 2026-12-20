package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.core.DateUtils
import com.example.data.AiFoodRecognitionResult
import com.example.data.DailyLog
import com.example.data.MealLog
import com.example.data.MealType
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.local.FoodEntity
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.HunterThemeTokens

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NutritionScreen(
    profile: UserProfile?,
    foods: List<FoodEntity>,
    meals: List<MealLog>,
    dailyLogs: List<DailyLog>,
    foodScanState: UiState<AiFoodRecognitionResult>?,
    onLogMeal: (MealLog) -> Unit,
    onDeleteMeal: (String) -> Unit,
    onAddWater: (Int) -> Unit,
    onAnalyzeFoodBitmap: (Bitmap) -> Unit,
    onClearFoodScanState: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val colors = HunterThemeTokens.colors
    val todayKey = remember { DateUtils.todayKey() }
    val todayMeals = meals.filter { it.dateKey == todayKey }
    val todayWater = (dailyLogs.firstOrNull { it.dateKey == todayKey }?.waterMl ?: 0L).toInt()
    val isMinor = profile != null && DateUtils.isMinorAge(profile.age.toInt())

    val totalCalories = todayMeals.sumOf { it.estimatedCalories.toInt() }
    val totalProtein = todayMeals.sumOf { it.proteinG }
    val totalCarbs = todayMeals.sumOf { it.carbsG }
    val totalFat = todayMeals.sumOf { it.fatG }

    var searchQuery by remember { mutableStateOf("") }
    var showManualDialog by remember { mutableStateOf(false) }
    var mealName by remember { mutableStateOf("") }
    var mealType by remember { mutableStateOf(MealType.LUNCH) }
    var portionDesc by remember { mutableStateOf("") }
    var caloriesText by remember { mutableStateOf("") }
    var proteinText by remember { mutableStateOf("") }
    var carbsText by remember { mutableStateOf("") }
    var fatText by remember { mutableStateOf("") }
    var mealNotes by remember { mutableStateOf("") }
    var pendingAiReview by remember { mutableStateOf(false) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            pendingAiReview = true
            onAnalyzeFoodBitmap(bitmap)
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            cameraLauncher.launch(null)
        } else {
            onShowMessage("Camera permission denied. You can still use Photo Picker or manual logging.")
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val bmp = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    val src = ImageDecoder.createSource(context.contentResolver, uri)
                    ImageDecoder.decodeBitmap(src) { decoder, _, _ ->
                        decoder.isMutableRequired = false
                    }
                } else {
                    @Suppress("DEPRECATION")
                    MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                }
                pendingAiReview = true
                onAnalyzeFoodBitmap(bmp)
            } catch (e: Exception) {
                onShowMessage("Could not load selected image: ${e.localizedMessage ?: "unknown error"}")
            }
        }
    }

    val filteredFoods = remember(foods, searchQuery) {
        if (searchQuery.isBlank()) foods.take(8)
        else foods.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
                it.category.contains(searchQuery, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "NUTRITION CORE",
                style = MaterialTheme.typography.headlineMedium.copy(letterSpacing = 1.sp),
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Balanced fuel, hydration & review-first AI meal scan",
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted
            )
        }

        // Age-aware safety notice
        if (isMinor) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.primary.copy(alpha = 0.12f))
                        .border(1.dp, colors.primary.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = "Growth-First Mode: Tracking focuses on balanced meals, hydration, and steady energy—never calorie deficits or weight targets. Consult a parent or healthcare professional for personal guidance.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.silver
                    )
                }
            }
        }

        // Today's Nutrition Overview
        item {
            GlassCard(accentBorder = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (isMinor) "TODAY'S LOGGED MEALS" else "ESTIMATED INTAKE TODAY",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.primary
                        )
                        Text(
                            text = if (isMinor) "${todayMeals.size} meals logged" else "$totalCalories kcal (est.)",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Button(
                        onClick = {
                            mealName = ""
                            portionDesc = ""
                            caloriesText = ""
                            proteinText = ""
                            carbsText = ""
                            fatText = ""
                            mealNotes = ""
                            showManualDialog = true
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("add_meal_manual_btn")
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Log")
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MacroBadge("Protein", "${"%.0f".format(totalProtein)}g", colors.primary, Modifier.weight(1f))
                    MacroBadge("Carbs", "${"%.0f".format(totalCarbs)}g", colors.success, Modifier.weight(1f))
                    MacroBadge("Fat", "${"%.0f".format(totalFat)}g", colors.warning, Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Values are rough estimates and vary by preparation and portion size.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted
                )
            }
        }

        // AI Food Photo Recognition Card
        item {
            GlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = colors.tertiary)
                    Spacer(Modifier.width(8.dp))
                    Text("AI Food Recognition", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "Choose a photo from Gallery or Camera. HUNTER AI estimates items with uncertainty so you can edit & confirm before anything is saved.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.silver
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.weight(1f).testTag("food_gallery_btn")
                    ) {
                        Icon(Icons.Outlined.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Gallery")
                    }
                    Button(
                        onClick = {
                            val granted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.CAMERA
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) cameraLauncher.launch(null)
                            else cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        },
                        modifier = Modifier.weight(1f).testTag("food_camera_btn")
                    ) {
                        Icon(Icons.Outlined.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Camera")
                    }
                }
            }
        }

        // Hydration Tracker
        item {
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.WaterDrop, contentDescription = null, tint = colors.primary)
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text("Hydration", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                            Text("$todayWater / 2500 ml", style = MaterialTheme.typography.labelSmall, color = colors.primary)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(onClick = { onAddWater(250) }, contentPadding = PaddingValues(horizontal = 10.dp)) { Text("+250") }
                        OutlinedButton(onClick = { onAddWater(500) }, contentPadding = PaddingValues(horizontal = 10.dp)) { Text("+500") }
                    }
                }
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { (todayWater / 2500f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50)),
                    color = colors.primary,
                    trackColor = colors.border.copy(alpha = 0.5f)
                )
            }
        }

        // Logged Meals Today
        item {
            SectionHeader(title = "Today's Meals (${todayMeals.size})")
        }

        if (todayMeals.isEmpty()) {
            item {
                EmptyStatePanel(
                    icon = Icons.Outlined.Restaurant,
                    title = "No meals logged today",
                    message = "Log manually, pick from the offline food database below, or scan a photo with review."
                )
            }
        } else {
            items(todayMeals, key = { it.id }) { meal ->
                GlassCard(padding = PaddingValues(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(meal.name, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                            Text(
                                "${MealType.fromRaw(meal.mealType).label}" +
                                    (if (meal.portionDesc.isNotBlank()) " • ${meal.portionDesc}" else "") +
                                    (if (meal.aiRecognized) " • AI-assisted" else ""),
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.primary
                            )
                            Text(
                                "~${meal.estimatedCalories} kcal • P ${"%.0f".format(meal.proteinG)}g • C ${"%.0f".format(meal.carbsG)}g • F ${"%.0f".format(meal.fatG)}g",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.silver
                            )
                        }
                        IconButton(onClick = { onDeleteMeal(meal.id) }) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete meal", tint = colors.muted)
                        }
                    }
                }
            }
        }

        // Offline Food Database
        item {
            Spacer(Modifier.height(4.dp))
            SectionHeader(title = "Food Database", subtitle = "Offline catalog • tap + to prefill a meal")
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search oats, eggs, dal, chicken, apple...") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        items(filteredFoods, key = { it.id }) { food ->
            GlassCard(padding = PaddingValues(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(food.name, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                        Text(
                            "${food.servingDesc} • ~${food.calories} kcal • P ${food.proteinG}g / C ${food.carbsG}g / F ${food.fatG}g",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.muted
                        )
                    }
                    IconButton(onClick = {
                        mealName = food.name
                        portionDesc = food.servingDesc
                        caloriesText = food.calories.toString()
                        proteinText = food.proteinG.toString()
                        carbsText = food.carbsG.toString()
                        fatText = food.fatG.toString()
                        showManualDialog = true
                    }) {
                        Icon(Icons.Outlined.Add, contentDescription = "Log ${food.name}", tint = colors.primary)
                    }
                }
            }
        }
    }

    // Manual Meal Entry Dialog
    if (showManualDialog) {
        AlertDialog(
            onDismissRequest = { showManualDialog = false },
            title = { Text("Log Meal") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = mealName,
                        onValueChange = { mealName = it.take(100) },
                        label = { Text("Food / Meal Name") },
                        singleLine = true
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        MealType.entries.forEach { t ->
                            FilterChip(
                                selected = mealType == t,
                                onClick = { mealType = t },
                                label = { Text(t.label) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = portionDesc,
                        onValueChange = { portionDesc = it.take(80) },
                        label = { Text("Portion (optional)") },
                        singleLine = true
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = caloriesText,
                            onValueChange = { caloriesText = it.filter { c -> c.isDigit() }.take(5) },
                            label = { Text("kcal (est)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = proteinText,
                            onValueChange = { proteinText = it.filter { c -> c.isDigit() || c == '.' }.take(5) },
                            label = { Text("Prot g") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = carbsText,
                            onValueChange = { carbsText = it.filter { c -> c.isDigit() || c == '.' }.take(5) },
                            label = { Text("Carbs g") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = fatText,
                            onValueChange = { fatText = it.filter { c -> c.isDigit() || c == '.' }.take(5) },
                            label = { Text("Fat g") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = mealNotes,
                        onValueChange = { mealNotes = it.take(200) },
                        label = { Text("Notes (optional)") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (mealName.isNotBlank()) {
                        onLogMeal(
                            MealLog(
                                name = mealName.trim(),
                                mealType = mealType.name,
                                portionDesc = portionDesc.trim(),
                                estimatedCalories = (caloriesText.toLongOrNull() ?: 0L).coerceIn(0L, 10_000L),
                                proteinG = (proteinText.toDoubleOrNull() ?: 0.0).coerceIn(0.0, 1000.0),
                                carbsG = (carbsText.toDoubleOrNull() ?: 0.0).coerceIn(0.0, 1500.0),
                                fatG = (fatText.toDoubleOrNull() ?: 0.0).coerceIn(0.0, 1000.0),
                                notes = mealNotes.trim(),
                                aiRecognized = false
                            )
                        )
                        showManualDialog = false
                    }
                }) { Text("Save Meal") }
            },
            dismissButton = {
                TextButton(onClick = { showManualDialog = false }) { Text("Cancel") }
            }
        )
    }

    // AI Food Recognition Review Dialog — User MUST review & confirm before saving!
    if (pendingAiReview && foodScanState != null) {
        AlertDialog(
            onDismissRequest = {
                pendingAiReview = false
                onClearFoodScanState()
            },
            title = { Text("Review AI Meal Estimate") },
            text = {
                when (foodScanState) {
                    is UiState.Loading -> {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 12.dp)) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(12.dp))
                            Text("Analyzing photo for possible foods...")
                        }
                    }
                    is UiState.Error -> {
                        Text(foodScanState.message, color = colors.error, style = MaterialTheme.typography.bodySmall)
                    }
                    is UiState.Success -> {
                        val res = foodScanState.data
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(res.summary, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = "Uncertainty: ${res.uncertaintyNotice}",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.warning
                            )
                            if (res.items.isEmpty()) {
                                Text("No food items were confidently detected.", style = MaterialTheme.typography.bodySmall, color = colors.muted)
                            } else {
                                res.items.forEach { item ->
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(colors.background.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                                            .padding(10.dp)
                                    ) {
                                        Text("${item.name} (${item.portionDesc})", style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            "~${item.estimatedCalories} kcal • P ${"%.0f".format(item.proteinG)}g • C ${"%.0f".format(item.carbsG)}g • F ${"%.0f".format(item.fatG)}g",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.primary
                                        )
                                        Text(item.confidenceNote, style = MaterialTheme.typography.labelSmall, color = colors.muted)
                                        TextButton(onClick = {
                                            mealName = item.name
                                            portionDesc = item.portionDesc
                                            caloriesText = item.estimatedCalories.toString()
                                            proteinText = item.proteinG.toString()
                                            carbsText = item.carbsG.toString()
                                            fatText = item.fatG.toString()
                                            pendingAiReview = false
                                            onClearFoodScanState()
                                            showManualDialog = true
                                        }) {
                                            Text("Edit before saving")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                if (foodScanState is UiState.Success && foodScanState.data.items.isNotEmpty()) {
                    Button(onClick = {
                        foodScanState.data.items.forEach { item ->
                            onLogMeal(
                                MealLog(
                                    name = item.name,
                                    mealType = mealType.name,
                                    portionDesc = item.portionDesc,
                                    estimatedCalories = item.estimatedCalories.toLong(),
                                    proteinG = item.proteinG,
                                    carbsG = item.carbsG,
                                    fatG = item.fatG,
                                    notes = item.confidenceNote,
                                    aiRecognized = true
                                )
                            )
                        }
                        pendingAiReview = false
                        onClearFoodScanState()
                    }) { Text("Confirm & Save All") }
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    pendingAiReview = false
                    onClearFoodScanState()
                }) { Text("Discard") }
            }
        )
    }
}

@Composable
private fun MacroBadge(label: String, value: String, color: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier) {
    val colors = HunterThemeTokens.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(colors.background.copy(alpha = 0.55f))
            .border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
            .padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = color)
        Text(label, style = MaterialTheme.typography.labelSmall, color = colors.muted)
    }
}
