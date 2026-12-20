package com.example.data.v2

/** Version 2 domain models. All status points are game progression, not medical measurements. */
enum class HunterStat { STRENGTH, STAMINA, AGILITY, VITALITY, DISCIPLINE }
enum class FitnessGoal { MUSCLE_GAIN, FAT_LOSS, STRENGTH, STAMINA, GENERAL_FITNESS }
enum class Equipment { BODYWEIGHT, DUMBBELLS, RESISTANCE_BANDS, FULL_GYM }
enum class TrainingLevel { BEGINNER, INTERMEDIATE, ADVANCED }

data class HunterSetup(
    val age: Int = 0,
    val heightCm: Double = 0.0,
    val weightKg: Double = 0.0,
    val goal: FitnessGoal? = null,
    val level: TrainingLevel? = null,
    val difficulty: String = "",
    val equipment: Set<Equipment> = emptySet(),
    val sessionMinutes: Int = 0,
    val daysPerWeek: Int = 0,
    val limitations: String = "",
    val dietaryPreferences: String = "",
    val allergies: String = "",
    val sleepHours: Double = 0.0
)

data class SetupValidation(val ready: Boolean, val missing: List<String>)

data class FoodNutrition(
    val id: String, val nameEn: String, val nameTa: String, val serving: String,
    val caloriesKcal: Int, val proteinG: Double, val carbsG: Double,
    val fatG: Double, val fibreG: Double, val notes: String = ""
)

data class WorkoutMove(
    val name: String, val focus: HunterStat, val sets: Int, val reps: String,
    val restSeconds: Int, val equipment: Set<Equipment>, val beginnerAlternative: String = ""
)

data class WorkoutTemplate(
    val title: String, val focus: HunterStat, val minutes: Int,
    val level: TrainingLevel, val moves: List<WorkoutMove>, val warmup: String,
    val cooldown: String
)

data class DailyActivity(
    val dateKey: String,
    val workoutId: String? = null,
    val workoutFocus: HunterStat? = null,
    val workoutMinutes: Int = 0,
    val cardioMinutes: Int = 0,
    val agilityMinutes: Int = 0,
    val mealLogs: Int = 0,
    val proteinTargetMet: Boolean = false,
    val sleepHours: Double = 0.0,
    val recoveryDone: Boolean = false,
    val habitsCompleted: Set<String> = emptySet()
)

data class HunterStatus(val points: Map<HunterStat, Int> = HunterStat.entries.associateWith { 0 }, val processedActivityIds: Set<String> = emptySet())
data class StatusAward(val status: HunterStatus, val awarded: Map<HunterStat, Int>, val duplicate: Boolean)
