package com.example.data.remote

import android.content.Context
import com.example.data.*
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Firebase-independent local repository. JSON snapshots are stored in private app preferences. */
class HunterFirestoreRepository(context: Context, private val userId: String) {
    private val prefs = context.applicationContext.getSharedPreferences("hunter_local_data", Context.MODE_PRIVATE)
    private val gson = Gson()
    private val profileFlow = MutableStateFlow(read("profile", UserProfile::class.java))
    private val workoutsFlow = flowList<WorkoutLog>("workouts")
    private val plansFlow = flowList<WorkoutPlan>("plans")
    private val mealsFlow = flowList<MealLog>("meals")
    private val dailyFlow = flowList<DailyLog>("daily")
    private val questsFlow = flowList<QuestRecord>("quests")
    private val messagesFlow = flowList<AiChatMessage>("messages")

    private inline fun <reified T> flowList(key: String): MutableStateFlow<List<T>> =
        MutableStateFlow(readList(key))
    private inline fun <reified T> readList(key: String): List<T> = try {
        gson.fromJson(prefs.getString(k(key), "[]"), object : TypeToken<List<T>>() {}.type) ?: emptyList()
    } catch (_: Exception) { emptyList() }
    private fun k(key: String) = "${userId}_$key"
    private fun <T> read(key: String, cls: Class<T>): T? = try { prefs.getString(k(key), null)?.let { gson.fromJson(it, cls) } } catch (_: Exception) { null }
    private fun <T> write(key: String, value: T) { prefs.edit().putString(k(key), gson.toJson(value)).apply() }
    private inline fun <reified T> saveList(key: String, flow: MutableStateFlow<List<T>>, value: List<T>) { flow.value = value; write(key, value) }

    fun observeProfile(id: String): Flow<UserProfile?> = profileFlow.asStateFlow()
    fun observeWorkouts(id: String): Flow<List<WorkoutLog>> = workoutsFlow.asStateFlow()
    fun observeWorkoutPlans(id: String): Flow<List<WorkoutPlan>> = plansFlow.asStateFlow()
    fun observeMeals(id: String): Flow<List<MealLog>> = mealsFlow.asStateFlow()
    fun observeDailyLogs(id: String): Flow<List<DailyLog>> = dailyFlow.asStateFlow()
    fun observeQuests(id: String): Flow<List<QuestRecord>> = questsFlow.asStateFlow()
    fun observeAiMessages(id: String): Flow<List<AiChatMessage>> = messagesFlow.asStateFlow()

    suspend fun saveProfile(profile: UserProfile, isCreate: Boolean): Result<Unit> = runCatching {
        val updated = profile.copy(userId = userId, id = userId, updatedAt = System.currentTimeMillis(), createdAt = profile.createdAt.takeIf { it > 0 } ?: System.currentTimeMillis())
        profileFlow.value = updated; write("profile", updated)
    }
    suspend fun updateTheme(themeId: String, unlockedThemes: List<String>? = null): Result<Unit> = runCatching {
        val p = profileFlow.value ?: UserProfile(userId = userId)
        saveProfile(p.copy(themeId = themeId, unlockedThemes = unlockedThemes ?: p.unlockedThemes), false).getOrThrow()
    }
    suspend fun awardXp(currentProfile: UserProfile, deltaXp: Int): Result<Int> = runCatching {
        val total = (currentProfile.xp + deltaXp).coerceAtLeast(0); val level = (total / 1000L + 1).coerceAtLeast(1)
        saveProfile(currentProfile.copy(xp = total, level = level), false).getOrThrow(); (level - currentProfile.level).toInt()
    }
    suspend fun addWorkout(log: WorkoutLog): Result<Unit> = runCatching { saveList("workouts", workoutsFlow, workoutsFlow.value + log.copy(userId=userId, id=log.id.ifBlank { java.util.UUID.randomUUID().toString() }, createdAt=System.currentTimeMillis())) }
    suspend fun deleteWorkout(id: String): Result<Unit> = runCatching { saveList("workouts", workoutsFlow, workoutsFlow.value.filterNot { it.id == id }) }
    suspend fun saveWorkoutPlan(plan: WorkoutPlan): Result<Unit> = runCatching { saveList("plans", plansFlow, plansFlow.value.filterNot { it.id == plan.id } + plan.copy(userId=userId, id=plan.id.ifBlank { java.util.UUID.randomUUID().toString() })) }
    suspend fun deleteWorkoutPlan(id: String): Result<Unit> = runCatching { saveList("plans", plansFlow, plansFlow.value.filterNot { it.id == id }) }
    suspend fun addMeal(meal: MealLog): Result<Unit> = runCatching { saveList("meals", mealsFlow, mealsFlow.value + meal.copy(userId=userId, id=meal.id.ifBlank { java.util.UUID.randomUUID().toString() }, createdAt=System.currentTimeMillis())) }
    suspend fun deleteMeal(id: String): Result<Unit> = runCatching { saveList("meals", mealsFlow, mealsFlow.value.filterNot { it.id == id }) }
    suspend fun upsertDailyLog(log: DailyLog, exists: Boolean): Result<Unit> = runCatching { saveList("daily", dailyFlow, dailyFlow.value.filterNot { it.dateKey == log.dateKey } + log.copy(userId=userId)) }
    suspend fun seedQuestsIfMissing(existing: List<QuestRecord>, isMinor: Boolean): Result<Unit> = runCatching {
        if (questsFlow.value.isEmpty()) saveList("quests", questsFlow, existing)
    }
    suspend fun toggleQuestCompleted(quest: QuestRecord, completed: Boolean): Result<Unit> = runCatching {
        val updated = questsFlow.value.map { if (it.id == quest.id) it.copy(completed=completed) else it }; saveList("quests", questsFlow, updated)
    }
    suspend fun saveAiMessage(role: String, text: String): Result<Unit> = runCatching {
        saveList("messages", messagesFlow, messagesFlow.value + AiChatMessage(id=java.util.UUID.randomUUID().toString(), userId=userId, role=role, text=text, createdAt=System.currentTimeMillis()))
    }
    suspend fun clearAiHistory(): Result<Unit> = runCatching { saveList("messages", messagesFlow, emptyList()) }
    suspend fun deleteAllUserData(): Result<Unit> = runCatching {
        listOf("profile","workouts","plans","meals","daily","quests","messages").forEach { prefs.edit().remove(k(it)).apply() }
        profileFlow.value=null; workoutsFlow.value=emptyList(); plansFlow.value=emptyList(); mealsFlow.value=emptyList(); dailyFlow.value=emptyList(); questsFlow.value=emptyList(); messagesFlow.value=emptyList()
    }
}
