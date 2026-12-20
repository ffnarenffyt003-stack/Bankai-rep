package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.AppPreferences
import com.example.core.DateUtils
import com.example.core.HunterPreferences
import com.example.core.HunterRanks
import com.example.core.SoundEffects
import com.example.data.AchievementItem
import com.example.data.AiChatMessage
import com.example.data.DailyLog
import com.example.data.LevelUpEvent
import com.example.data.MealLog
import com.example.data.QuestRecord
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.WorkoutLog
import com.example.data.WorkoutPlan
import com.example.data.local.CatalogRepository
import com.example.data.local.ExerciseEntity
import com.example.data.local.FoodEntity
import com.example.data.remote.HunterFirestoreRepository
import com.example.ui.theme.HunterThemeId
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "HunterViewModel"
private const val STOP_TIMEOUT_MS = 5000L

data class ActiveTimerState(
    val workoutSeconds: Int = 0,
    val workoutRunning: Boolean = false,
    val restRemainingSeconds: Int = 0,
    val restTotalSeconds: Int = 0,
    val restRunning: Boolean = false
)

class HunterViewModel(
    private val repository: HunterFirestoreRepository,
    private val catalogRepository: CatalogRepository,
    private val preferences: HunterPreferences,
    private val currentUserId: String
) : ViewModel() {

    private fun <T> Flow<T>.toSafeUiState(label: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                if (error is CancellationException) throw error
                Log.w(TAG, "Error observing $label", error)
                emit(UiState.Error(error.message ?: "Unable to load $label"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val profileState: StateFlow<UiState<UserProfile?>> =
        repository.observeProfile(currentUserId).toSafeUiState("profile")

    val workoutsState: StateFlow<UiState<List<WorkoutLog>>> =
        repository.observeWorkouts(currentUserId).toSafeUiState("workouts")

    val plansState: StateFlow<UiState<List<WorkoutPlan>>> =
        repository.observeWorkoutPlans(currentUserId).toSafeUiState("workout plans")

    val mealsState: StateFlow<UiState<List<MealLog>>> =
        repository.observeMeals(currentUserId).toSafeUiState("meals")

    val dailyLogsState: StateFlow<UiState<List<DailyLog>>> =
        repository.observeDailyLogs(currentUserId).toSafeUiState("daily logs")

    val questsState: StateFlow<UiState<List<QuestRecord>>> =
        repository.observeQuests(currentUserId).toSafeUiState("quests")

    val aiMessagesState: StateFlow<UiState<List<AiChatMessage>>> =
        repository.observeAiMessages(currentUserId).toSafeUiState("AI history")

    val appPrefs: StateFlow<AppPreferences> = preferences.preferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), AppPreferences())

    val exerciseCatalog: StateFlow<List<ExerciseEntity>> = catalogRepository.exercises
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    val foodCatalog: StateFlow<List<FoodEntity>> = catalogRepository.foods
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    private val _timerState = MutableStateFlow(ActiveTimerState())
    val timerState: StateFlow<ActiveTimerState> = _timerState.asStateFlow()

    private val _bannerMessage = MutableStateFlow<String?>(null)
    val bannerMessage: StateFlow<String?> = _bannerMessage.asStateFlow()

    private val _levelUpEvent = MutableStateFlow<LevelUpEvent?>(null)
    val levelUpEvent: StateFlow<LevelUpEvent?> = _levelUpEvent.asStateFlow()

    private var workoutTimerJob: Job? = null
    private var restTimerJob: Job? = null
    private var questSeedAttemptedForDay: String? = null

    init {
        viewModelScope.launch {
            try {
                catalogRepository.ensureSeeded()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Failed to seed local Room catalog", e)
            }
        }
    }

    fun clearBannerMessage() {
        _bannerMessage.value = null
    }

    fun dismissLevelUp() {
        _levelUpEvent.value = null
    }

    fun showMessage(message: String) {
        _bannerMessage.value = message
    }

    fun currentProfileOrNull(): UserProfile? =
        (profileState.value as? UiState.Success)?.data

    fun currentTodayLog(): DailyLog? {
        val list = (dailyLogsState.value as? UiState.Success)?.data ?: return null
        return list.firstOrNull { it.dateKey == DateUtils.todayKey() }
    }

    fun ensureQuestsSeeded(profile: UserProfile, existingQuests: List<QuestRecord>) {
        val today = DateUtils.todayKey()
        if (questSeedAttemptedForDay == today && existingQuests.any { !it.weekly && it.dateKey == today }) {
            return
        }
        questSeedAttemptedForDay = today
        viewModelScope.launch {
            val isMinor = DateUtils.isMinorAge(profile.age.toInt())
            repository.seedQuestsIfMissing(existingQuests, isMinor)
        }
    }

    // ---- Profile & Onboarding ----

    fun completeOnboarding(profile: UserProfile, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            val isCreate = currentProfileOrNull() == null
            val target = profile.copy(
                userId = currentUserId,
                onboardingDone = true,
                level = HunterRanks.levelFromXp(profile.xp.toInt()).toLong()
            )
            repository.saveProfile(target, isCreate)
                .onSuccess {
                    preferences.setThemeId(target.themeId)
                    SoundEffects.playQuestComplete(appPrefs.value.soundEnabled)
                    _bannerMessage.value = "System initialized for ${target.displayName}."
                    onSuccess()
                }
                .onFailure {
                    _bannerMessage.value = it.localizedMessage ?: "Failed to save profile."
                }
        }
    }

    fun updateProfile(profile: UserProfile, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            val isCreate = currentProfileOrNull() == null
            repository.saveProfile(profile.copy(userId = currentUserId), isCreate)
                .onSuccess {
                    _bannerMessage.value = "Profile updated."
                    onSuccess()
                }
                .onFailure {
                    _bannerMessage.value = it.localizedMessage ?: "Could not update profile."
                }
        }
    }

    // ---- Themes & Preferences ----

    fun selectTheme(themeId: HunterThemeId) {
        viewModelScope.launch {
            val profile = currentProfileOrNull()
            val unlocked = profile?.unlockedThemes?.toMutableList() ?: mutableListOf()
            if (themeId.id !in unlocked) unlocked.add(themeId.id)
            preferences.setThemeId(themeId.id)
            if (profile != null) {
                repository.updateTheme(themeId.id, unlocked)
                    .onSuccess { _bannerMessage.value = "${themeId.displayName} theme applied." }
                    .onFailure { _bannerMessage.value = it.localizedMessage ?: "Theme sync failed." }
            }
        }
    }

    fun setReducedMotion(enabled: Boolean) {
        viewModelScope.launch { preferences.setReducedMotion(enabled) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { preferences.setSoundEnabled(enabled) }
    }

    fun setTtsEnabled(enabled: Boolean) {
        viewModelScope.launch { preferences.setTtsEnabled(enabled) }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { preferences.setNotificationsEnabled(enabled) }
    }

    fun setReminderCategory(category: String, enabled: Boolean) {
        viewModelScope.launch {
            when (category) {
                "workout" -> preferences.setReminderWorkout(enabled)
                "hydration" -> preferences.setReminderHydration(enabled)
                "sleep" -> preferences.setReminderSleep(enabled)
                "habits" -> preferences.setReminderHabits(enabled)
            }
        }
    }

    // ---- XP & Level Up ----

    private suspend fun grantXp(delta: Int, reason: String) {
        val profile = currentProfileOrNull() ?: return
        if (delta <= 0) return
        val oldLevel = profile.level.toInt()
        val newXp = profile.xp.toInt() + delta
        repository.awardXp(profile, delta).onSuccess { newLevel ->
            if (newLevel > oldLevel) {
                val rank = HunterRanks.rankForXp(newXp)
                SoundEffects.playLevelUp(appPrefs.value.soundEnabled)
                _levelUpEvent.value = LevelUpEvent(
                    newLevel = newLevel,
                    rankName = rank.name,
                    rankCode = rank.code,
                    xpTotal = newXp,
                    message = "Consistent effort unlocked Level $newLevel (${rank.title}). Keep pacing safely with recovery."
                )
            } else {
                SoundEffects.playQuestComplete(appPrefs.value.soundEnabled)
                _bannerMessage.value = "+$delta XP — $reason"
            }
        }
    }

    // ---- Workouts & Timers ----

    fun toggleWorkoutTimer() {
        val current = _timerState.value
        if (current.workoutRunning) {
            workoutTimerJob?.cancel()
            _timerState.value = current.copy(workoutRunning = false)
        } else {
            _timerState.value = current.copy(workoutRunning = true)
            workoutTimerJob?.cancel()
            workoutTimerJob = viewModelScope.launch {
                while (true) {
                    delay(1000L)
                    _timerState.value = _timerState.value.copy(
                        workoutSeconds = _timerState.value.workoutSeconds + 1
                    )
                }
            }
        }
    }

    fun resetWorkoutTimer() {
        workoutTimerJob?.cancel()
        _timerState.value = _timerState.value.copy(workoutSeconds = 0, workoutRunning = false)
    }

    fun startRestTimer(seconds: Int) {
        val safeSec = seconds.coerceIn(10, 300)
        restTimerJob?.cancel()
        _timerState.value = _timerState.value.copy(
            restRemainingSeconds = safeSec,
            restTotalSeconds = safeSec,
            restRunning = true
        )
        restTimerJob = viewModelScope.launch {
            while (_timerState.value.restRemainingSeconds > 0) {
                delay(1000L)
                val next = (_timerState.value.restRemainingSeconds - 1).coerceAtLeast(0)
                _timerState.value = _timerState.value.copy(
                    restRemainingSeconds = next,
                    restRunning = next > 0
                )
            }
            SoundEffects.playTimerDone(appPrefs.value.soundEnabled)
            _bannerMessage.value = "Rest timer complete — ready when you are."
        }
    }

    fun stopRestTimer() {
        restTimerJob?.cancel()
        _timerState.value = _timerState.value.copy(restRemainingSeconds = 0, restRunning = false)
    }

    fun logWorkout(
        title: String,
        category: String,
        durationMin: Int,
        totalSets: Int,
        totalReps: Int,
        exercisesSummary: String,
        notes: String,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            // XP rewards consistency rather than extreme intensity (capped at 120 XP/session)
            val xp = (40 + (durationMin.coerceIn(5, 60))).coerceIn(45, 100)
            val log = WorkoutLog(
                userId = currentUserId,
                title = title.ifBlank { "$category Session" },
                category = category,
                durationMin = durationMin.toLong(),
                exercisesSummary = exercisesSummary,
                totalSets = totalSets.toLong(),
                totalReps = totalReps.toLong(),
                notes = notes,
                xpEarned = xp.toLong(),
                dateKey = DateUtils.todayKey()
            )
            repository.addWorkout(log)
                .onSuccess {
                    resetWorkoutTimer()
                    grantXp(xp, "Workout logged")
                    onComplete()
                }
                .onFailure {
                    _bannerMessage.value = it.localizedMessage ?: "Failed to save workout."
                }
        }
    }

    fun deleteWorkout(workoutId: String) {
        viewModelScope.launch {
            repository.deleteWorkout(workoutId)
                .onSuccess { _bannerMessage.value = "Workout record removed." }
                .onFailure { _bannerMessage.value = it.localizedMessage ?: "Failed to delete workout." }
        }
    }

    fun saveWorkoutPlan(plan: WorkoutPlan, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            repository.saveWorkoutPlan(plan.copy(userId = currentUserId))
                .onSuccess {
                    _bannerMessage.value = "Saved plan: ${plan.title}"
                    onSuccess()
                }
                .onFailure {
                    _bannerMessage.value = it.localizedMessage ?: "Could not save plan."
                }
        }
    }

    fun deleteWorkoutPlan(planId: String) {
        viewModelScope.launch {
            repository.deleteWorkoutPlan(planId)
                .onSuccess { _bannerMessage.value = "Plan removed." }
                .onFailure { _bannerMessage.value = it.localizedMessage ?: "Could not remove plan." }
        }
    }

    // ---- Nutrition ----

    fun logMeal(meal: MealLog, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            repository.addMeal(meal.copy(userId = currentUserId, dateKey = DateUtils.todayKey()))
                .onSuccess {
                    grantXp(20, "Meal recorded")
                    onComplete()
                }
                .onFailure {
                    _bannerMessage.value = it.localizedMessage ?: "Could not save meal."
                }
        }
    }

    fun deleteMeal(mealId: String) {
        viewModelScope.launch {
            repository.deleteMeal(mealId)
                .onSuccess { _bannerMessage.value = "Meal removed." }
                .onFailure { _bannerMessage.value = it.localizedMessage ?: "Could not delete meal." }
        }
    }

    // ---- Hydration, Sleep, Steps, Recovery & Habits ----

    fun addWater(deltaMl: Int) {
        viewModelScope.launch {
            val existing = currentTodayLog()
            val updated = (existing ?: DailyLog(userId = currentUserId, dateKey = DateUtils.todayKey())).copy(
                waterMl = ((existing?.waterMl ?: 0L) + deltaMl).coerceIn(0L, 15_000L)
            )
            repository.upsertDailyLog(updated, exists = existing != null)
                .onSuccess {
                    if (deltaMl > 0) {
                        SoundEffects.playQuestComplete(appPrefs.value.soundEnabled)
                    }
                    _bannerMessage.value = "Hydration updated: ${updated.waterMl} ml"
                }
                .onFailure { _bannerMessage.value = it.localizedMessage ?: "Could not update hydration." }
        }
    }

    fun updateSleep(hours: Double) {
        viewModelScope.launch {
            val existing = currentTodayLog()
            val safeHours = hours.coerceIn(0.0, 24.0)
            val updated = (existing ?: DailyLog(userId = currentUserId, dateKey = DateUtils.todayKey())).copy(
                sleepHours = safeHours
            )
            repository.upsertDailyLog(updated, exists = existing != null)
                .onSuccess { _bannerMessage.value = "Sleep logged: ${"%.1f".format(safeHours)} hrs" }
                .onFailure { _bannerMessage.value = it.localizedMessage ?: "Could not update sleep." }
        }
    }

    fun updateSteps(steps: Long) {
        viewModelScope.launch {
            val existing = currentTodayLog()
            val safeSteps = steps.coerceIn(0L, 150_000L)
            val updated = (existing ?: DailyLog(userId = currentUserId, dateKey = DateUtils.todayKey())).copy(
                steps = safeSteps
            )
            repository.upsertDailyLog(updated, exists = existing != null)
                .onSuccess { _bannerMessage.value = "Activity updated: $safeSteps steps" }
                .onFailure { _bannerMessage.value = it.localizedMessage ?: "Could not update steps." }
        }
    }

    fun toggleHabit(habit: String) {
        viewModelScope.launch {
            val existing = currentTodayLog()
            val currentList = existing?.habitsCompleted?.toMutableList() ?: mutableListOf()
            val added = if (habit in currentList) {
                currentList.remove(habit); false
            } else {
                currentList.add(habit); true
            }
            val updated = (existing ?: DailyLog(userId = currentUserId, dateKey = DateUtils.todayKey())).copy(
                habitsCompleted = currentList.take(20)
            )
            repository.upsertDailyLog(updated, exists = existing != null)
                .onSuccess {
                    if (added) SoundEffects.playQuestComplete(appPrefs.value.soundEnabled)
                }
                .onFailure { _bannerMessage.value = it.localizedMessage ?: "Could not update habit." }
        }
    }

    fun toggleRecoveryDone(note: String = "") {
        viewModelScope.launch {
            val existing = currentTodayLog()
            val newDone = !(existing?.recoveryDone ?: false)
            val updated = (existing ?: DailyLog(userId = currentUserId, dateKey = DateUtils.todayKey())).copy(
                recoveryDone = newDone,
                recoveryNote = note.ifBlank { existing?.recoveryNote.orEmpty() }
            )
            repository.upsertDailyLog(updated, exists = existing != null)
                .onSuccess {
                    if (newDone) grantXp(25, "Recovery check-in")
                }
                .onFailure { _bannerMessage.value = it.localizedMessage ?: "Could not save recovery." }
        }
    }

    // ---- Quests ----

    fun toggleQuest(quest: QuestRecord) {
        viewModelScope.launch {
            val newCompleted = !quest.completed
            repository.toggleQuestCompleted(quest, newCompleted)
                .onSuccess {
                    if (newCompleted) {
                        grantXp(quest.xpReward.toInt(), quest.title)
                    }
                }
                .onFailure { _bannerMessage.value = it.localizedMessage ?: "Could not update quest." }
        }
    }

    // ---- Data Management ----

    fun clearAiHistory() {
        viewModelScope.launch {
            repository.clearAiHistory()
                .onSuccess { _bannerMessage.value = "AI conversation history cleared." }
                .onFailure { _bannerMessage.value = it.localizedMessage ?: "Could not clear history." }
        }
    }

    fun deleteAllData(onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.deleteAllUserData()
                .onSuccess {
                    _bannerMessage.value = "Account data deleted."
                    onComplete()
                }
                .onFailure { _bannerMessage.value = it.localizedMessage ?: "Could not delete account data." }
        }
    }

    fun computeAchievements(
        profile: UserProfile?,
        workouts: List<WorkoutLog>,
        meals: List<MealLog>,
        dailyLogs: List<DailyLog>,
        quests: List<QuestRecord>
    ): List<AchievementItem> {
        val completedQuests = quests.count { it.completed }
        val hydrationDays = dailyLogs.count { it.waterMl >= 1500L }
        val sleepDays = dailyLogs.count { it.sleepHours >= 7.0 }
        val recoveryDays = dailyLogs.count { it.recoveryDone }
        val totalXp = (profile?.xp ?: 0L).toInt()
        return listOf(
            AchievementItem("ach_first_workout", "First Transmission", "Complete your first logged workout", workouts.isNotEmpty(), "${workouts.size.coerceAtMost(1)}/1", "workout"),
            AchievementItem("ach_five_workouts", "Momentum Builder", "Log 5 workout or movement sessions", workouts.size >= 5, "${workouts.size.coerceAtMost(5)}/5", "streak"),
            AchievementItem("ach_meals", "Fuel Tactician", "Record 5 balanced meals", meals.size >= 5, "${meals.size.coerceAtMost(5)}/5", "nutrition"),
            AchievementItem("ach_hydration", "Hydration Protocol", "Reach 1,500 ml+ water on 3 days", hydrationDays >= 3, "${hydrationDays.coerceAtMost(3)}/3", "water"),
            AchievementItem("ach_sleep", "Recovery Architect", "Log 7+ hours sleep on 3 days", sleepDays >= 3, "${sleepDays.coerceAtMost(3)}/3", "sleep"),
            AchievementItem("ach_recovery", "Calm Reset", "Complete 3 recovery check-ins", recoveryDays >= 3, "${recoveryDays.coerceAtMost(3)}/3", "recovery"),
            AchievementItem("ach_quests", "Quest Specialist", "Complete 10 evolution quests", completedQuests >= 10, "${completedQuests.coerceAtMost(10)}/10", "quest"),
            AchievementItem("ach_xp", "Bronze Ascent", "Reach 250 total XP", totalXp >= 250, "${totalXp.coerceAtMost(250)}/250", "rank")
        )
    }
}
