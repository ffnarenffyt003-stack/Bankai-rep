package com.example.data.ai

import android.graphics.Bitmap
import com.example.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Offline-first assistant. Online providers can be added without changing the ViewModel API. */
class HunterAiRepository {
    suspend fun streamChatReply(
        historyMessages: List<AiChatMessage>, userMessage: String, profile: UserProfile?,
        recentWorkoutSummary: String, onPartialText: (String) -> Unit
    ): String = withContext(Dispatchers.Default) {
        val q = userMessage.trim().lowercase()
        val answer = when {
            listOf("calorie", "protein", "nutrition", "diet", "food").any { it in q } ->
                "For balanced nutrition, include a protein source, vegetables or fruit, a carbohydrate source, and healthy fats. Track portions consistently and use food labels when available."
            listOf("workout", "muscle", "training", "exercise", "gym").any { it in q } ->
                "A balanced session can include a 5–10 minute warm-up, 3–5 controlled strength movements, and a cool-down. Progress gradually, keep good technique, and allow recovery between hard sessions."
            listOf("weight", "lose", "gain", "bulk", "cut").any { it in q } ->
                "Focus on sustainable habits: regular meals, adequate sleep, consistent activity, and gradual progress. Avoid extreme restriction or rapid-change plans."
            else -> "I'm HUNTER AI's offline assistant. I can offer general fitness, workout, recovery, and nutrition guidance. Online AI is not configured, so I can't provide live AI analysis yet."
        }
        onPartialText(answer)
        answer
    }

    suspend fun generateWorkoutPlan(
        profile: UserProfile?, goal: String, category: String, durationMin: Int,
        equipmentOverride: String, limitations: String
    ): AiWorkoutPlanResult = withContext(Dispatchers.Default) {
        val bodyweight = equipmentOverride.ifBlank { profile?.equipment?.joinToString().orEmpty() }.contains("body", true) || equipmentOverride.isBlank()
        val moves = if (bodyweight) listOf("Bodyweight squat", "Incline push-up", "Glute bridge", "Bird dog") else listOf("Squat variation", "Press variation", "Row variation", "Hip hinge")
        AiWorkoutPlanResult(
            title = "${category.ifBlank { "Balanced" }} Starter Session", category = category,
            durationMin = durationMin.coerceIn(10, 120), difficulty = profile?.experienceLevel ?: "Beginner",
            description = "Offline starter plan for: $goal. Adapt range and effort to your ability${if (limitations.isNotBlank()) ". Consider: $limitations" else ""}.",
            safetyNote = "Warm up first, use controlled technique, and stop if you feel pain. This is a general template, not a medical assessment.",
            exercises = moves.map { PlanExerciseLine(it, 2, "8–12", 60) }
        )
    }

    suspend fun recognizeFoodFromBitmap(bitmap: Bitmap, profile: UserProfile?): AiFoodRecognitionResult {
        throw IllegalStateException("Food image recognition is unavailable: configure an online AI provider first. No image analysis was performed.")
    }
}
