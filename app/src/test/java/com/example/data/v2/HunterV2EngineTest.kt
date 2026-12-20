package com.example.data.v2

import org.junit.Assert.*
import org.junit.Test

class HunterV2EngineTest {
    private val setup = HunterSetup(22, 170.0, 65.0, FitnessGoal.MUSCLE_GAIN, TrainingLevel.BEGINNER,
        "Normal", setOf(Equipment.BODYWEIGHT), 45, 5, dietaryPreferences = "Balanced", sleepHours = 7.5)

    @Test fun setupRequiresAllCoreFields() { assertTrue(HunterV2Engine.validateSetup(setup).ready) }
    @Test fun workoutCannotGenerateBeforeSetupComplete() {
        try { HunterV2Engine.buildWorkout(HunterSetup(), HunterStat.STRENGTH); fail("Expected validation") }
        catch (_: IllegalArgumentException) { }
    }
    @Test fun duplicateWorkoutDoesNotAwardTwice() {
        val first = HunterV2Engine.awardDaily(HunterStatus(), DailyActivity("2026-12-19", "w1", HunterStat.STRENGTH, 45))
        val second = HunterV2Engine.awardDaily(first.status, DailyActivity("2026-12-19", "w1", HunterStat.STRENGTH, 45))
        assertTrue(second.duplicate)
        assertEquals(first.status.points, second.status.points)
    }
    @Test fun tamilFoodSearchWorks() { assertEquals("Idli", TamilFoodCatalogV2.search("இட்லி").first().nameEn) }
}
