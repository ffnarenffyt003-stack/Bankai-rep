package com.example.data


sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class ExperienceLevel(val label: String) {
    BEGINNER("Beginner"),
    INTERMEDIATE("Intermediate"),
    ADVANCED("Advanced");

    companion object {
        fun fromRaw(raw: String?): ExperienceLevel =
            entries.firstOrNull { it.name == raw } ?: BEGINNER
    }
}

enum class ActivityLevel(val label: String) {
    LIGHT("Light"),
    MODERATE("Moderate"),
    ACTIVE("Active"),
    ATHLETE("Athlete");

    companion object {
        fun fromRaw(raw: String?): ActivityLevel =
            entries.firstOrNull { it.name == raw } ?: MODERATE
    }
}

enum class MealType(val label: String) {
    BREAKFAST("Breakfast"),
    LUNCH("Lunch"),
    DINNER("Dinner"),
    SNACK("Snack");

    companion object {
        fun fromRaw(raw: String?): MealType =
            entries.firstOrNull { it.name == raw } ?: SNACK
    }
}

enum class WorkoutCategory(val label: String) {
    STRENGTH("Strength"),
    BODYWEIGHT("Bodyweight"),
    CARDIO("Cardio"),
    MOBILITY("Mobility"),
    FLEXIBILITY("Flexibility"),
    RECOVERY("Recovery"),
    GENERAL("General")
}

data class UserProfile(
    val id: String = "",
    val userId: String = "",
    val displayName: String = "Hunter",
    val age: Long = 22L,
    val heightCm: Long = 0L,
    val weightKg: Double = 0.0,
    val experienceLevel: String = ExperienceLevel.BEGINNER.name,
    val preferredActivities: List<String> = listOf("Strength", "Mobility"),
    val equipment: List<String> = listOf("Bodyweight"),
    val workoutPreferences: String = "",
    val dietaryPreferences: String = "Balanced",
    val allergies: String = "",
    val activityLevel: String = ActivityLevel.MODERATE.name,
    val sleepSchedule: String = "23:00 - 07:00",
    val xp: Long = 0L,
    val level: Long = 1L,
    val streakDays: Long = 0L,
    val themeId: String = "hunter_system",
    val onboardingDone: Boolean = false,
    val unlockedThemes: List<String> = listOf("hunter_system", "shadow_mode", "cyber_core", "minimal_mode", "anime_horizon"),
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
)

data class WorkoutLog(
    val id: String = "",
    val userId: String = "",
    val title: String = "",
    val category: String = "Strength",
    val durationMin: Long = 30L,
    val exercisesSummary: String = "",
    val totalSets: Long = 0L,
    val totalReps: Long = 0L,
    val notes: String = "",
    val xpEarned: Long = 0L,
    val dateKey: String = "",
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
)

data class WorkoutPlan(
    val id: String = "",
    val userId: String = "",
    val title: String = "",
    val category: String = "Strength",
    val durationMin: Long = 30L,
    val difficulty: String = "Beginner",
    val description: String = "",
    val exercisesText: String = "",
    val aiGenerated: Boolean = false,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
)

data class MealLog(
    val id: String = "",
    val userId: String = "",
    val name: String = "",
    val mealType: String = MealType.BREAKFAST.name,
    val portionDesc: String = "",
    val estimatedCalories: Long = 0L,
    val proteinG: Double = 0.0,
    val carbsG: Double = 0.0,
    val fatG: Double = 0.0,
    val notes: String = "",
    val aiRecognized: Boolean = false,
    val dateKey: String = "",
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
)

data class DailyLog(
    val id: String = "",
    val userId: String = "",
    val dateKey: String = "",
    val waterMl: Long = 0L,
    val sleepHours: Double = 0.0,
    val steps: Long = 0L,
    val recoveryNote: String = "",
    val recoveryDone: Boolean = false,
    val habitsCompleted: List<String> = emptyList(),
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
)

data class QuestRecord(
    val id: String = "",
    val userId: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "Habit",
    val xpReward: Long = 40L,
    val completed: Boolean = false,
    val weekly: Boolean = false,
    val dateKey: String = "",
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
)

data class AiChatMessage(
    val id: String = "",
    val userId: String = "",
    val role: String = "USER",
    val text: String = "",
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
)

// Domain models for AI structured outputs and local catalog
data class RecognizedFoodCandidate(
    val name: String,
    val portionDesc: String,
    val estimatedCalories: Int,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val confidenceNote: String
)

data class AiFoodRecognitionResult(
    val summary: String,
    val uncertaintyNotice: String,
    val items: List<RecognizedFoodCandidate>
)

data class PlanExerciseLine(
    val name: String,
    val sets: Int,
    val reps: String,
    val restSeconds: Int
)

data class AiWorkoutPlanResult(
    val title: String,
    val category: String,
    val durationMin: Int,
    val difficulty: String,
    val description: String,
    val safetyNote: String,
    val exercises: List<PlanExerciseLine>
)

data class AchievementItem(
    val id: String,
    val title: String,
    val description: String,
    val unlocked: Boolean,
    val progressLabel: String,
    val iconKey: String
)

data class LevelUpEvent(
    val newLevel: Int,
    val rankName: String,
    val rankCode: String,
    val xpTotal: Int,
    val message: String
)

fun parsePlanExercises(exercisesText: String): List<PlanExerciseLine> {
    if (exercisesText.isBlank()) return emptyList()
    return exercisesText.lines()
        .map { it.trim() }
        .filter { it.isNotBlank() }
        .mapNotNull { line ->
            val parts = line.split("|").map { it.trim() }
            if (parts.isEmpty() || parts[0].isBlank()) return@mapNotNull null
            PlanExerciseLine(
                name = parts[0],
                sets = parts.getOrNull(1)?.filter { it.isDigit() }?.toIntOrNull()?.coerceIn(1, 20) ?: 3,
                reps = parts.getOrNull(2)?.ifBlank { "10-12" } ?: "10-12",
                restSeconds = parts.getOrNull(3)?.filter { it.isDigit() }?.toIntOrNull()?.coerceIn(15, 300) ?: 60
            )
        }
}

fun formatPlanExercises(items: List<PlanExerciseLine>): String =
    items.joinToString("\n") { "${it.name} | ${it.sets} | ${it.reps} | ${it.restSeconds}" }
