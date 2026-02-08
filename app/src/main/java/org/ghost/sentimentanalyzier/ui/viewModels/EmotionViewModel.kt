package org.ghost.sentimentanalyzier.ui

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.compose.cartesian.data.lineSeries
import kotlinx.coroutines.launch
import org.ghost.sentimentanalyzier.core.AudioRecorder
import org.ghost.sentimentanalyzier.core.EmotionAnalyzer
import org.ghost.sentimentanalyzier.core.models.EmotionResult
import kotlin.math.abs

data class EmotionUiState(
    val isRecording: Boolean = false,
    val currentEmotion: String = "Ready",
    val currentConfidence: Float = 0f
)

data class ChartDataPoint(
    val timeIndex: Int,
    val confidence: Float,
    val emotionLabel: String,
    val emotionLevel: Float // Added: The numerical height for this emotion
)

class EmotionViewModel(context: Context) : ViewModel() {

    // --- State ---
    var uiState = mutableStateOf(EmotionUiState())
        private set

    // --- Chart Data ---
    val modelProducer = CartesianChartModelProducer()
    private val rawDataPoints = mutableListOf<ChartDataPoint>()
    private var timeCounter = 0

    // --- Core Dependencies ---
    private val analyzer = EmotionAnalyzer(context)
    private val recorder = AudioRecorder(analyzer) { result ->
        processResult(result)
    }

    // --- Emotion Mapping (Y-Axis Definition) ---
    // We map each emotion to a specific height on the graph
    companion object {
        val EMOTION_LEVELS = mapOf(
            "Fear" to 4f,
            "Angry" to 3f,
            "Sad" to 2f,
            "Happy" to 1f,
            "Neutral" to 0f
        )

        // Helper to convert back from number to string for the Axis Label
        // FIX: Return "-" instead of "" to prevent Vico crash
        fun getLabelForLevel(level: Float): String {
            // Find key where value is close to level (handling float imprecision)
            val match = EMOTION_LEVELS.entries.find { abs(it.value - level) < 0.1f }
            return match?.key ?: "-"
        }
    }

    private fun processResult(result: EmotionResult) {
        viewModelScope.launch {
            // Update immediate UI
            uiState.value = uiState.value.copy(
                currentEmotion = result.primaryEmotion,
                currentConfidence = result.confidence
            )

            // Add to chart history
            timeCounter++

            // Map the string emotion to its float level
            val yLevel = EMOTION_LEVELS[result.primaryEmotion] ?: 0f

            val point = ChartDataPoint(
                timeIndex = timeCounter,
                confidence = result.confidence,
                emotionLabel = result.primaryEmotion,
                emotionLevel = yLevel
            )
            rawDataPoints.add(point)

            // Keep chart scrolling (last 30 points)
            val visiblePoints = rawDataPoints.takeLast(30)

            // Push to Vico
            modelProducer.runTransaction {
                lineSeries {
                    series(
                        x = visiblePoints.map { it.timeIndex },
                        // Now plotting Emotion Level (0-4) instead of Confidence
                        y = visiblePoints.map { it.emotionLevel }
                    )
                }
            }
        }
    }

    fun toggleRecording() {
        if (uiState.value.isRecording) {
            recorder.stop()
            uiState.value = uiState.value.copy(isRecording = false, currentEmotion = "Paused")
        } else {
            recorder.start()
            uiState.value = uiState.value.copy(isRecording = true, currentEmotion = "Listening...")
        }
    }

    override fun onCleared() {
        recorder.stop()
        super.onCleared()
    }
}