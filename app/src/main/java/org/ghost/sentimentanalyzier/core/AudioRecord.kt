package org.ghost.sentimentanalyzier.core

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import kotlinx.coroutines.*
import org.ghost.sentimentanalyzier.core.models.EmotionResult
import kotlin.math.sqrt

class AudioRecorder(
    private val analyzer: EmotionAnalyzer,
    private val onResult: (EmotionResult) -> Unit
) {
    private var audioRecord: AudioRecord? = null
    private var isRecording = false
    private val job = Job()
    private val scope = CoroutineScope(Dispatchers.IO + job)

    // Using 16-bit PCM is safer for device compatibility than direct Float
    private val sampleRate = 16000 // 16kHz is standard for Vokaturi/ML
    private val channelConfig = AudioFormat.CHANNEL_IN_MONO
    private val audioFormat = AudioFormat.ENCODING_PCM_16BIT
    private val bufferSize = AudioRecord.getMinBufferSize(sampleRate, channelConfig, audioFormat) * 2

    // Threshold for silence detection.
    private val silenceThreshold = 0.03

    @SuppressLint("MissingPermission")
    fun start() {
        if (isRecording) return
        try {
            audioRecord = AudioRecord(
                MediaRecorder.AudioSource.MIC,
                sampleRate,
                channelConfig,
                audioFormat,
                bufferSize
            )
            audioRecord?.startRecording()
            isRecording = true

            scope.launch {
                // Analyze ~0.5s chunks (8000 samples)
                val bufferLength = sampleRate / 2
                val processingBuffer = ShortArray(bufferLength)
                var samplesCollected = 0

                while (isRecording) {
                    // Read data into the buffer, appending to what we already have
                    // Some devices return small chunks (e.g. 100 samples), so we must accumulate
                    // until we have a full frame (8000 samples) to prevent rapid-fire UI updates.
                    val readResult = audioRecord?.read(
                        processingBuffer,
                        samplesCollected,
                        bufferLength - samplesCollected
                    ) ?: -1

                    if (readResult > 0) {
                        samplesCollected += readResult

                        // Only process when we have filled the buffer (0.5s of audio)
                        if (samplesCollected == bufferLength) {
                            processAudioFrame(processingBuffer)
                            samplesCollected = 0 // Reset for next frame
                        }
                    } else if (readResult < 0) {
                        // Handle error (optional log) or small delay to prevent tight loop on error
                        delay(10)
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            isRecording = false
        }
    }

    private fun processAudioFrame(buffer: ShortArray) {
        // Convert 16-bit PCM to Float [-1.0, 1.0] for Vokaturi
        val floatBuffer = FloatArray(buffer.size)
        var amplitudeSum = 0.0

        for (i in buffer.indices) {
            val floatVal = buffer[i] / 32768.0f
            floatBuffer[i] = floatVal
            amplitudeSum += floatVal * floatVal
        }

        // Calculate Root Mean Square (RMS) amplitude
        val rms = sqrt(amplitudeSum / buffer.size)

        if (rms > silenceThreshold) {
            // If loud enough, analyze the emotion
            val result = analyzer.analyze(sampleRate.toFloat(), floatBuffer)
            onResult(result)
        } else {
            // If silent, report Neutral (but only once every 0.5s now, safe from crashing)
            onResult(EmotionResult("Neutral", 0.0f))
        }
    }

    fun stop() {
        isRecording = false
        try {
            audioRecord?.stop()
            audioRecord?.release()
        } catch (e: Exception) { e.printStackTrace() }
        audioRecord = null
    }
}