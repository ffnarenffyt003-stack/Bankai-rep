package com.example.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.core.HunterPreferences
import com.example.data.DailyLog
import com.example.data.MealLog
import com.example.data.QuestRecord
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.WorkoutLog
import com.example.data.WorkoutPlan
import com.example.data.ai.HunterAiRepository
import com.example.data.local.CatalogRepository
import com.example.data.local.HunterDatabase
import com.example.data.remote.HunterFirestoreRepository
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOutUser
import com.example.ui.components.HunterBackground
import com.example.ui.components.LevelUpOverlay
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.EvolutionScreen
import com.example.ui.screens.NutritionScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.WorkoutScreen
import com.example.ui.theme.HunterAITheme
import com.example.ui.theme.HunterThemeId
import com.example.ui.theme.HunterThemeTokens
import com.example.ui.viewmodel.AiAssistantViewModel
import com.example.ui.viewmodel.HunterViewModel

enum class HunterDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("home", "Home", Icons.Rounded.Home, Icons.Outlined.Home),
    WORKOUT("workout", "Workout", Icons.Rounded.FitnessCenter, Icons.Outlined.FitnessCenter),
    NUTRITION("nutrition", "Nutrition", Icons.Rounded.Restaurant, Icons.Outlined.Restaurant),
    EVOLUTION("evolution", "Evolution", Icons.Rounded.EmojiEvents, Icons.Outlined.EmojiEvents),
    AI("ai", "AI", Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome)
}

@Composable
fun HunterAppRoot() {
    val context = LocalContext.current
    var localUserId by remember { mutableStateOf(context.getSharedPreferences("hunter_session", 0).getString("user_id", null)) }
    val prefsStore = remember(context) { HunterPreferences(context.applicationContext) }
    val appPrefs by prefsStore.preferences.collectAsStateWithLifecycle(initialValue = com.example.core.AppPreferences())
    val activeTheme = HunterThemeId.fromId(appPrefs.themeId)
    HunterAITheme(themeId = activeTheme, reducedMotion = appPrefs.reducedMotion) {
        if (localUserId == null) {
            AuthScreen(onAuthSuccess = {
                val id = "local_hunter"
                context.getSharedPreferences("hunter_session", 0).edit().putString("user_id", id).apply()
                localUserId = id
            })
        } else {
            key(localUserId) {
                AuthenticatedHunterShell(userId = localUserId!!, userDisplayName = "Hunter", userEmail = "", onSignOut = { context.getSharedPreferences("hunter_session", 0).edit().clear().apply(); localUserId = null })
            }
        }
    }
}

@Composable
private fun AuthenticatedHunterShell(
    userId: String,
    userDisplayName: String,
    userEmail: String,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val hunterViewModel: HunterViewModel = viewModel(
        key = "hunter_$userId",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val repo = HunterFirestoreRepository(app, userId)
                val catalog = CatalogRepository(HunterDatabase.getInstance(app))
                val prefs = HunterPreferences(app)
                HunterViewModel(repo, catalog, prefs, userId)
            }
        }
    )

    val aiViewModel: AiAssistantViewModel = viewModel(
        key = "ai_$userId",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                AiAssistantViewModel(HunterAiRepository(), HunterFirestoreRepository(app, userId))
            }
        }
    )

    val profileState by hunterViewModel.profileState.collectAsStateWithLifecycle()
    val workoutsState by hunterViewModel.workoutsState.collectAsStateWithLifecycle()
    val plansState by hunterViewModel.plansState.collectAsStateWithLifecycle()
    val mealsState by hunterViewModel.mealsState.collectAsStateWithLifecycle()
    val dailyLogsState by hunterViewModel.dailyLogsState.collectAsStateWithLifecycle()
    val questsState by hunterViewModel.questsState.collectAsStateWithLifecycle()
    val aiMessagesState by hunterViewModel.aiMessagesState.collectAsStateWithLifecycle()
    val appPrefs by hunterViewModel.appPrefs.collectAsStateWithLifecycle()
    val exerciseCatalog by hunterViewModel.exerciseCatalog.collectAsStateWithLifecycle()
    val foodCatalog by hunterViewModel.foodCatalog.collectAsStateWithLifecycle()
    val timerState by hunterViewModel.timerState.collectAsStateWithLifecycle()
    val bannerMessage by hunterViewModel.bannerMessage.collectAsStateWithLifecycle()
    val levelUpEvent by hunterViewModel.levelUpEvent.collectAsStateWithLifecycle()

    val streamingReply by aiViewModel.streamingReply.collectAsStateWithLifecycle()
    val isStreaming by aiViewModel.isStreaming.collectAsStateWithLifecycle()
    val chatError by aiViewModel.chatError.collectAsStateWithLifecycle()
    val workoutGenState by aiViewModel.workoutGenState.collectAsStateWithLifecycle()
    val foodScanState by aiViewModel.foodScanState.collectAsStateWithLifecycle()

    val profile: UserProfile? = (profileState as? UiState.Success)?.data
    val workouts: List<WorkoutLog> = (workoutsState as? UiState.Success)?.data.orEmpty()
    val plans: List<WorkoutPlan> = (plansState as? UiState.Success)?.data.orEmpty()
    val meals: List<MealLog> = (mealsState as? UiState.Success)?.data.orEmpty()
    val dailyLogs: List<DailyLog> = (dailyLogsState as? UiState.Success)?.data.orEmpty()
    val quests: List<QuestRecord> = (questsState as? UiState.Success)?.data.orEmpty()
    val aiMessages = (aiMessagesState as? UiState.Success)?.data.orEmpty()

    val activeTheme = HunterThemeId.fromId(profile?.themeId ?: appPrefs.themeId)

    var splashFinished by remember { mutableStateOf(false) }
    var currentDest by remember { mutableStateOf(HunterDestination.HOME) }
    var showSettings by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(bannerMessage) {
        val msg = bannerMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        hunterViewModel.clearBannerMessage()
    }

    // Seed quests once profile & quests stream resolve
    LaunchedEffect(profile?.userId, questsState is UiState.Success) {
        if (profile != null && profile.onboardingDone && questsState is UiState.Success) {
            hunterViewModel.ensureQuestsSeeded(profile, quests)
        }
    }

    val needsOnboarding = profileState is UiState.Success && (profile == null || !profile.onboardingDone)

    HunterAITheme(
        themeId = activeTheme,
        reducedMotion = appPrefs.reducedMotion
    ) {
        when {
            !splashFinished -> {
                SplashScreen(
                    isProfileLoaded = profileState !is UiState.Loading,
                    isCatalogLoaded = exerciseCatalog.isNotEmpty(),
                    onFinished = { splashFinished = true }
                )
            }

            needsOnboarding -> {
                OnboardingScreen(
                    initialName = userDisplayName.ifBlank { "Hunter" },
                    currentTheme = activeTheme,
                    onPreviewTheme = { hunterViewModel.selectTheme(it) },
                    onComplete = { createdProfile ->
                        hunterViewModel.completeOnboarding(createdProfile)
                    }
                )
            }

            else -> {
                val colors = HunterThemeTokens.colors
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val isExpanded = maxWidth >= 600.dp

                    HunterBackground {
                        Scaffold(
                            containerColor = Color.Transparent,
                            contentWindowInsets = WindowInsets.safeDrawing,
                            snackbarHost = { SnackbarHost(snackbarHostState) },
                            bottomBar = {
                                if (!isExpanded && !showSettings) {
                                    NavigationBar(
                                        containerColor = colors.surface.copy(alpha = 0.96f),
                                        windowInsets = WindowInsets.navigationBars
                                    ) {
                                        HunterDestination.entries.forEach { dest ->
                                            val selected = currentDest == dest
                                            NavigationBarItem(
                                                selected = selected,
                                                onClick = { currentDest = dest },
                                                icon = {
                                                    Icon(
                                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                        contentDescription = dest.label
                                                    )
                                                },
                                                label = { Text(dest.label, maxLines = 1) },
                                                colors = NavigationBarItemDefaults.colors(
                                                    selectedIconColor = colors.primary,
                                                    selectedTextColor = colors.primary,
                                                    indicatorColor = colors.primary.copy(alpha = 0.16f),
                                                    unselectedIconColor = colors.muted,
                                                    unselectedTextColor = colors.muted
                                                ),
                                                modifier = Modifier.testTag("nav_${dest.route}")
                                            )
                                        }
                                    }
                                }
                            }
                        ) { innerPadding ->
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) {
                                if (isExpanded && !showSettings) {
                                    NavigationRail(
                                        containerColor = colors.surface.copy(alpha = 0.94f),
                                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                                    ) {
                                        HunterDestination.entries.forEach { dest ->
                                            val selected = currentDest == dest
                                            NavigationRailItem(
                                                selected = selected,
                                                onClick = { currentDest = dest },
                                                icon = {
                                                    Icon(
                                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                        contentDescription = dest.label
                                                    )
                                                },
                                                label = { Text(dest.label) },
                                                colors = NavigationRailItemDefaults.colors(
                                                    selectedIconColor = colors.primary,
                                                    selectedTextColor = colors.primary,
                                                    indicatorColor = colors.primary.copy(alpha = 0.16f),
                                                    unselectedIconColor = colors.muted,
                                                    unselectedTextColor = colors.muted
                                                )
                                            )
                                        }
                                    }
                                }

                                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                                    if (showSettings) {
                                        SettingsScreen(
                                            userEmail = userEmail,
                                            profile = profile,
                                            workouts = workouts,
                                            meals = meals,
                                            dailyLogs = dailyLogs,
                                            quests = quests,
                                            prefs = appPrefs,
                                            activeTheme = activeTheme,
                                            onBack = { showSettings = false },
                                            onUpdateProfile = { hunterViewModel.updateProfile(it) },
                                            onSelectTheme = { hunterViewModel.selectTheme(it) },
                                            onSetReducedMotion = { hunterViewModel.setReducedMotion(it) },
                                            onSetSoundEnabled = { hunterViewModel.setSoundEnabled(it) },
                                            onSetTtsEnabled = { hunterViewModel.setTtsEnabled(it) },
                                            onSetNotificationsEnabled = { hunterViewModel.setNotificationsEnabled(it) },
                                            onSetReminderCategory = { cat, en -> hunterViewModel.setReminderCategory(cat, en) },
                                            onClearAiHistory = { hunterViewModel.clearAiHistory() },
                                            onDeleteAllData = {
                                                hunterViewModel.deleteAllData {
                                                    signOutUser(onSignOut)
                                                }
                                            },
                                            onSignOut = {
                                                signOutUser(onSignOut)
                                            },
                                            onNotify = { hunterViewModel.showMessage(it) }
                                        )
                                    } else {
                                        when (currentDest) {
                                            HunterDestination.HOME -> DashboardScreen(
                                                profile = profile,
                                                workouts = workouts,
                                                meals = meals,
                                                dailyLogs = dailyLogs,
                                                quests = quests,
                                                onNavigateWorkout = { currentDest = HunterDestination.WORKOUT },
                                                onNavigateNutrition = { currentDest = HunterDestination.NUTRITION },
                                                onNavigateEvolution = { currentDest = HunterDestination.EVOLUTION },
                                                onNavigateAi = { currentDest = HunterDestination.AI },
                                                onNavigateSettings = { showSettings = true },
                                                onAddWater = { hunterViewModel.addWater(it) },
                                                onUpdateSleep = { hunterViewModel.updateSleep(it) },
                                                onUpdateSteps = { hunterViewModel.updateSteps(it) },
                                                onToggleHabit = { hunterViewModel.toggleHabit(it) },
                                                onToggleRecovery = { hunterViewModel.toggleRecoveryDone() },
                                                onToggleQuest = { hunterViewModel.toggleQuest(it) }
                                            )

                                            HunterDestination.WORKOUT -> WorkoutScreen(
                                                profile = profile,
                                                exercises = exerciseCatalog,
                                                workouts = workouts,
                                                plans = plans,
                                                timerState = timerState,
                                                aiGenState = workoutGenState,
                                                onToggleWorkoutTimer = { hunterViewModel.toggleWorkoutTimer() },
                                                onResetWorkoutTimer = { hunterViewModel.resetWorkoutTimer() },
                                                onStartRestTimer = { hunterViewModel.startRestTimer(it) },
                                                onStopRestTimer = { hunterViewModel.stopRestTimer() },
                                                onLogWorkout = { title, cat, mins, sets, reps, summary, notes ->
                                                    hunterViewModel.logWorkout(title, cat, mins, sets, reps, summary, notes)
                                                },
                                                onDeleteWorkout = { hunterViewModel.deleteWorkout(it) },
                                                onGenerateAiPlan = { goal, cat, mins, eq, lim ->
                                                    aiViewModel.generateWorkoutPlan(profile, goal, cat, mins, eq, lim)
                                                },
                                                onSavePlan = { hunterViewModel.saveWorkoutPlan(it) },
                                                onDeletePlan = { hunterViewModel.deleteWorkoutPlan(it) },
                                                onClearAiGenState = { aiViewModel.clearWorkoutGenState() }
                                            )

                                            HunterDestination.NUTRITION -> NutritionScreen(
                                                profile = profile,
                                                foods = foodCatalog,
                                                meals = meals,
                                                dailyLogs = dailyLogs,
                                                foodScanState = foodScanState,
                                                onLogMeal = { hunterViewModel.logMeal(it) },
                                                onDeleteMeal = { hunterViewModel.deleteMeal(it) },
                                                onAddWater = { hunterViewModel.addWater(it) },
                                                onAnalyzeFoodBitmap = { bmp ->
                                                    aiViewModel.analyzeFoodPhoto(bmp, profile)
                                                },
                                                onClearFoodScanState = { aiViewModel.clearFoodScanState() },
                                                onShowMessage = { hunterViewModel.showMessage(it) }
                                            )

                                            HunterDestination.EVOLUTION -> EvolutionScreen(
                                                profile = profile,
                                                quests = quests,
                                                achievements = hunterViewModel.computeAchievements(
                                                    profile, workouts, meals, dailyLogs, quests
                                                ),
                                                activeTheme = activeTheme,
                                                onToggleQuest = { hunterViewModel.toggleQuest(it) },
                                                onSelectTheme = { hunterViewModel.selectTheme(it) }
                                            )

                                            HunterDestination.AI -> {
                                                val recentSummary = workouts.take(3).joinToString("; ") {
                                                    "${it.dateKey}: ${it.title} (${it.durationMin}m)"
                                                }
                                                AiAssistantScreen(
                                                    messages = aiMessages,
                                                    streamingReply = streamingReply,
                                                    isStreaming = isStreaming,
                                                    errorText = chatError,
                                                    ttsEnabled = appPrefs.ttsEnabled,
                                                    onToggleTts = { hunterViewModel.setTtsEnabled(it) },
                                                    onSendText = { text, onReply ->
                                                        aiViewModel.sendMessage(
                                                            userText = text,
                                                            history = aiMessages,
                                                            profile = profile,
                                                            recentWorkoutSummary = recentSummary,
                                                            onAssistantReply = onReply
                                                        )
                                                    },
                                                    onClearHistory = { hunterViewModel.clearAiHistory() },
                                                    onDismissError = { aiViewModel.dismissChatError() },
                                                    onNotify = { hunterViewModel.showMessage(it) }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        levelUpEvent?.let { evt ->
                            LevelUpOverlay(
                                event = evt,
                                onDismiss = { hunterViewModel.dismissLevelUp() }
                            )
                        }
                    }
                }
            }
        }
    }
}
