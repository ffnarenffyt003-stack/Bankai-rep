package com.example.data.v2

object HunterV2Engine {
    fun validateSetup(p: HunterSetup): SetupValidation {
        val missing = buildList {
            if (p.age !in 16..100) add("Age (16–100)")
            if (p.heightCm !in 100.0..230.0) add("Height")
            if (p.weightKg !in 30.0..300.0) add("Weight")
            if (p.goal == null) add("Fitness goal")
            if (p.level == null) add("Training experience")
            if (p.difficulty !in setOf("Easy", "Normal", "Hard")) add("Workout difficulty")
            if (p.equipment.isEmpty()) add("Available equipment")
            if (p.sessionMinutes !in 10..120) add("Workout duration")
            if (p.daysPerWeek !in 1..7) add("Training days per week")
            if (p.dietaryPreferences.isBlank()) add("Dietary preference")
            if (p.sleepHours !in 0.0..24.0) add("Typical sleep hours")
        }
        return SetupValidation(missing.isEmpty(), missing)
    }

    /** Converts logged activity into capped daily game points; one workout ID can only be rewarded once. */
    fun awardDaily(status: HunterStatus, activity: DailyActivity): StatusAward {
        val id = activity.workoutId?.takeIf { it.isNotBlank() } ?: "daily:${activity.dateKey}"
        if (id in status.processedActivityIds) return StatusAward(status, emptyMap(), true)
        val raw = mutableMapOf<HunterStat, Int>()
        fun add(stat: HunterStat, value: Int) { if (value > 0) raw[stat] = (raw[stat] ?: 0) + value }
        when (activity.workoutFocus) {
            HunterStat.STRENGTH -> add(HunterStat.STRENGTH, (activity.workoutMinutes / 5).coerceAtMost(12))
            HunterStat.STAMINA -> add(HunterStat.STAMINA, (activity.workoutMinutes / 4).coerceAtMost(15))
            HunterStat.AGILITY -> add(HunterStat.AGILITY, (activity.workoutMinutes / 4).coerceAtMost(12))
            HunterStat.VITALITY -> add(HunterStat.VITALITY, (activity.workoutMinutes / 8).coerceAtMost(6))
            HunterStat.DISCIPLINE -> add(HunterStat.DISCIPLINE, 3)
            null -> Unit
        }
        add(HunterStat.STAMINA, (activity.cardioMinutes / 5).coerceAtMost(8))
        add(HunterStat.AGILITY, (activity.agilityMinutes / 5).coerceAtMost(8))
        add(HunterStat.VITALITY, (activity.mealLogs.coerceAtMost(3) * 2) + if (activity.proteinTargetMet) 2 else 0)
        add(HunterStat.VITALITY, if (activity.sleepHours >= 7.0) 3 else 0)
        add(HunterStat.VITALITY, if (activity.recoveryDone) 2 else 0)
        add(HunterStat.DISCIPLINE, (activity.habitsCompleted.size.coerceAtMost(5) * 2))
        // Daily caps keep point farming from dominating the progression system.
        val caps = mapOf(HunterStat.STRENGTH to 15, HunterStat.STAMINA to 18, HunterStat.AGILITY to 15,
            HunterStat.VITALITY to 12, HunterStat.DISCIPLINE to 12)
        val awarded = raw.mapValues { (stat, points) -> points.coerceAtMost(caps.getValue(stat)) }
        val next = status.points.toMutableMap()
        awarded.forEach { (stat, points) -> next[stat] = ((next[stat] ?: 0) + points).coerceAtMost(9999) }
        return StatusAward(HunterStatus(next, status.processedActivityIds + id), awarded, false)
    }

    fun buildWorkout(setup: HunterSetup, focus: HunterStat): WorkoutTemplate {
        require(validateSetup(setup).ready) { "Complete the required profile before generating a workout." }
        val body = Equipment.BODYWEIGHT in setup.equipment
        val beginner = setup.level == TrainingLevel.BEGINNER
        val moves = when (focus) {
            HunterStat.STRENGTH -> listOf(
                WorkoutMove(if (body) "Incline push-up" else "Dumbbell press", focus, 3, "8–12", 75, if (body) setOf(Equipment.BODYWEIGHT) else setOf(Equipment.DUMBBELLS), "Wall push-up"),
                WorkoutMove(if (body) "Bodyweight squat" else "Goblet squat", focus, 3, "10–15", 75, if (body) setOf(Equipment.BODYWEIGHT) else setOf(Equipment.DUMBBELLS), "Chair squat"),
                WorkoutMove("Glute bridge", focus, 2, "12–15", 45, setOf(Equipment.BODYWEIGHT)),
                WorkoutMove(if (body) "Backpack row" else "Dumbbell row", focus, 3, "10 each", 60, if (body) setOf(Equipment.BODYWEIGHT) else setOf(Equipment.DUMBBELLS), "Band row")
            )
            HunterStat.STAMINA -> listOf(
                WorkoutMove("Brisk walk / march", focus, 1, "8–15 min", 30, setOf(Equipment.BODYWEIGHT)),
                WorkoutMove("Low-impact step jacks", focus, 3, "40 sec", 30, setOf(Equipment.BODYWEIGHT)),
                WorkoutMove("Easy shadow boxing", focus, 3, "2 min", 45, setOf(Equipment.BODYWEIGHT))
            )
            HunterStat.AGILITY -> listOf(
                WorkoutMove("Line step-overs", focus, 3, "30 sec", 30, setOf(Equipment.BODYWEIGHT)),
                WorkoutMove("Lateral shuffle", focus, 3, "20 sec", 45, setOf(Equipment.BODYWEIGHT)),
                WorkoutMove("Single-leg balance", focus, 2, "30 sec each", 30, setOf(Equipment.BODYWEIGHT))
            )
            HunterStat.VITALITY -> listOf(
                WorkoutMove("Cat-cow mobility", focus, 2, "10 cycles", 20, setOf(Equipment.BODYWEIGHT)),
                WorkoutMove("Hip flexor stretch", focus, 2, "30 sec each", 20, setOf(Equipment.BODYWEIGHT)),
                WorkoutMove("Box breathing", focus, 1, "3 min", 0, setOf(Equipment.BODYWEIGHT))
            )
            HunterStat.DISCIPLINE -> listOf(
                WorkoutMove("Daily movement walk", focus, 1, "10 min", 30, setOf(Equipment.BODYWEIGHT)),
                WorkoutMove("Water and meal log check-in", focus, 1, "5 min", 0, setOf(Equipment.BODYWEIGHT))
            )
        }
        val adjusted = if (beginner || setup.difficulty == "Easy") moves.map { it.copy(sets = it.sets.coerceAtMost(2)) } else moves
        return WorkoutTemplate("${focus.name.lowercase().replaceFirstChar { it.uppercase() }} session", focus,
            setup.sessionMinutes, setup.level!!, adjusted, "5 minutes easy warm-up", "3–5 minutes gentle cool-down")
    }
}
