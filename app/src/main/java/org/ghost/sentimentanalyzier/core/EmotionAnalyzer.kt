package org.ghost.sentimentanalyzier.core

import android.content.Context
import org.ghost.sentimentanalyzier.core.models.EmotionResult
import vokaturi.vokaturisdk.entities.Voice

class EmotionAnalyzer(private val context: Context) {

    fun analyze(sampleRate: Float, audioData: FloatArray): EmotionResult {
        return try {
            val voice = Voice(sampleRate, audioData.size)
            voice.fill(audioData)

            val probs = voice.extract()

            // Find the dominant emotion
            val map = mapOf(
                "Neutral" to probs.neutrality,
                "Happy" to probs.happiness,
                "Sad" to probs.sadness,
                "Angry" to probs.anger,
                "Fear" to probs.fear
            )

            val bestEntry = map.maxByOrNull { it.value }
            EmotionResult(
                primaryEmotion = bestEntry?.key ?: "Unknown",
                confidence = bestEntry?.value?.toFloat() ?: 0.0f
            )
        } catch (e: Exception) {
            EmotionResult("Listening...", 0.0f)
        }
    }
}