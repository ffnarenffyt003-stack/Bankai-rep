package com.example.ui.viewmodel

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiChatMessage
import com.example.data.AiFoodRecognitionResult
import com.example.data.AiWorkoutPlanResult
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.ai.HunterAiRepository
import com.example.data.remote.HunterFirestoreRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private const val TAG = "AiAssistantVM"

class AiAssistantViewModel(
    private val aiRepository: HunterAiRepository,
    private val firestoreRepository: HunterFirestoreRepository
) : ViewModel() {

    private val _chatState = MutableStateFlow<UiState<String>>(UiState.Success(""))
    val chatState: StateFlow<UiState<String>> = _chatState.asStateFlow()

    private val _isStreaming = MutableStateFlow(false)
    val isStreaming: StateFlow<Boolean> = _isStreaming.asStateFlow()

    private val _streamingReply = MutableStateFlow("")
    val streamingReply: StateFlow<String> = _streamingReply.asStateFlow()

    private val _chatError = MutableStateFlow<String?>(null)
    val chatError: StateFlow<String?> = _chatError.asStateFlow()

    private val _workoutGenState = MutableStateFlow<UiState<AiWorkoutPlanResult>?>(null)
    val workoutGenState: StateFlow<UiState<AiWorkoutPlanResult>?> = _workoutGenState.asStateFlow()

    private val _foodScanState = MutableStateFlow<UiState<AiFoodRecognitionResult>?>(null)
    val foodScanState: StateFlow<UiState<AiFoodRecognitionResult>?> = _foodScanState.asStateFlow()

    fun dismissChatError() {
        _chatError.value = null
    }

    fun sendMessage(
        userText: String,
        history: List<AiChatMessage>,
        profile: UserProfile?,
        recentWorkoutSummary: String,
        onAssistantReply: (String) -> Unit = {}
    ) {
        val clean = userText.trim()
        if (clean.isEmpty() || _isStreaming.value) return

        viewModelScope.launch {
            _chatError.value = null
            _isStreaming.value = true
            _streamingReply.value = ""
            _chatState.value = UiState.Loading

            firestoreRepository.saveAiMessage("USER", clean)

            try {
                val reply = aiRepository.streamChatReply(
                    historyMessages = history,
                    userMessage = clean,
                    profile = profile,
                    recentWorkoutSummary = recentWorkoutSummary,
                    onPartialText = { partial ->
                        _streamingReply.value = partial
                        _chatState.value = UiState.Success(partial)
                    }
                )
                firestoreRepository.saveAiMessage("MODEL", reply)
                _streamingReply.value = ""
                _chatState.value = UiState.Success(reply)
                onAssistantReply(reply)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI chat timed out", e)
                val msg = "HUNTER AI timed out. Please check your connection and retry."
                _chatError.value = msg
                _chatState.value = UiState.Error(msg)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI chat failed", e)
                val msg = e.localizedMessage ?: "Unable to reach HUNTER AI right now."
                _chatError.value = msg
                _chatState.value = UiState.Error(msg)
            } finally {
                _isStreaming.value = false
            }
        }
    }

    fun generateWorkoutPlan(
        profile: UserProfile?,
        goal: String,
        category: String,
        durationMin: Int,
        equipmentOverride: String,
        limitations: String
    ) {
        viewModelScope.launch {
            _workoutGenState.value = UiState.Loading
            try {
                val plan = aiRepository.generateWorkoutPlan(
                    profile = profile,
                    goal = goal,
                    category = category,
                    durationMin = durationMin,
                    equipmentOverride = equipmentOverride,
                    limitations = limitations
                )
                _workoutGenState.value = UiState.Success(plan)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Workout generation timed out", e)
                _workoutGenState.value = UiState.Error("Workout generation timed out. Please retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Workout generation failed", e)
                _workoutGenState.value = UiState.Error(
                    e.localizedMessage ?: "Could not generate a workout plan right now."
                )
            }
        }
    }

    fun clearWorkoutGenState() {
        _workoutGenState.value = null
    }

    fun analyzeFoodPhoto(bitmap: Bitmap, profile: UserProfile?) {
        viewModelScope.launch {
            _foodScanState.value = UiState.Loading
            try {
                val result = aiRepository.recognizeFoodFromBitmap(bitmap, profile)
                _foodScanState.value = UiState.Success(result)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Food photo analysis timed out", e)
                _foodScanState.value = UiState.Error("Food scan timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Food photo analysis failed", e)
                _foodScanState.value = UiState.Error(
                    e.localizedMessage ?: "Food analysis failed. Check connection and try again."
                )
            }
        }
    }

    fun clearFoodScanState() {
        _foodScanState.value = null
    }
}
