package com.example.core

import android.content.Context
import android.content.Intent
import com.example.data.DailyLog
import com.example.data.MealLog
import com.example.data.QuestRecord
import com.example.data.UserProfile
import com.example.data.WorkoutLog
import org.json.JSONArray
import org.json.JSONObject

/**
 * Exports personal Hunter AI records via Android share sheet (zero storage permissions required).
 */
object DataExporter {
    fun buildJsonExport(
        profile: UserProfile?,
        workouts: List<WorkoutLog>,
        meals: List<MealLog>,
        dailyLogs: List<DailyLog>,
        quests: List<QuestRecord>
    ): String {
        val root = JSONObject()
        root.put("app", "HUNTER AI")
        root.put("exportedAt", DateUtils.todayKey())

        profile?.let { p ->
            root.put("profile", JSONObject().apply {
                put("displayName", p.displayName)
                put("age", p.age)
                put("heightCm", p.heightCm)
                put("weightKg", p.weightKg)
                put("experienceLevel", p.experienceLevel)
                put("activityLevel", p.activityLevel)
                put("xp", p.xp)
                put("level", p.level)
                put("streakDays", p.streakDays)
                put("themeId", p.themeId)
                put("preferredActivities", JSONArray(p.preferredActivities))
                put("equipment", JSONArray(p.equipment))
                put("dietaryPreferences", p.dietaryPreferences)
                put("allergies", p.allergies)
            })
        }

        root.put("workouts", JSONArray().apply {
            workouts.forEach { w ->
                put(JSONObject().apply {
                    put("dateKey", w.dateKey)
                    put("title", w.title)
                    put("category", w.category)
                    put("durationMin", w.durationMin)
                    put("totalSets", w.totalSets)
                    put("totalReps", w.totalReps)
                    put("notes", w.notes)
                    put("xpEarned", w.xpEarned)
                })
            }
        })

        root.put("meals", JSONArray().apply {
            meals.forEach { m ->
                put(JSONObject().apply {
                    put("dateKey", m.dateKey)
                    put("name", m.name)
                    put("mealType", m.mealType)
                    put("portionDesc", m.portionDesc)
                    put("estimatedCalories", m.estimatedCalories)
                    put("proteinG", m.proteinG)
                    put("carbsG", m.carbsG)
                    put("fatG", m.fatG)
                    put("aiRecognized", m.aiRecognized)
                })
            }
        })

        root.put("dailyLogs", JSONArray().apply {
            dailyLogs.forEach { d ->
                put(JSONObject().apply {
                    put("dateKey", d.dateKey)
                    put("waterMl", d.waterMl)
                    put("sleepHours", d.sleepHours)
                    put("steps", d.steps)
                    put("recoveryDone", d.recoveryDone)
                    put("recoveryNote", d.recoveryNote)
                    put("habitsCompleted", JSONArray(d.habitsCompleted))
                })
            }
        })

        root.put("quests", JSONArray().apply {
            quests.forEach { q ->
                put(JSONObject().apply {
                    put("dateKey", q.dateKey)
                    put("title", q.title)
                    put("category", q.category)
                    put("xpReward", q.xpReward)
                    put("completed", q.completed)
                    put("weekly", q.weekly)
                })
            }
        })

        return root.toString(2)
    }

    fun shareJson(context: Context, json: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/json"
            putExtra(Intent.EXTRA_SUBJECT, "HUNTER AI Personal Data Export")
            putExtra(Intent.EXTRA_TEXT, json)
        }
        context.startActivity(Intent.createChooser(intent, "Export HUNTER AI Data"))
    }
}
