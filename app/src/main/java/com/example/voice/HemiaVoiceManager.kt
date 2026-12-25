package com.example.voice

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import androidx.compose.runtime.Immutable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

private const val TAG = "HemiaVoiceManager"

@Immutable
data class VoiceUiState(
    val isListening: Boolean = false,
    val partialTranscript: String = "",
    val audioLevel: Float = 0f,
    val isSpeaking: Boolean = false,
    val speakingMessageId: String? = null,
    val voiceError: String? = null,
    val ttsReady: Boolean = false,
    val recognitionAvailable: Boolean = true,
)

/**
 * Coordinates Android SpeechRecognizer voice input, TextToSpeech read-aloud output,
 * and gentle low-volume audio cues tailored for adults 40+.
 */
class HemiaVoiceManager(private val appContext: Context) {

    private val mainHandler = Handler(Looper.getMainLooper())
    private var speechRecognizer: SpeechRecognizer? = null
    private var textToSpeech: TextToSpeech? = null
    private var toneGenerator: ToneGenerator? = null
    private var onFinalTranscript: ((String) -> Unit)? = null

    private var ttsInitializing = false
    private var toneInitAttempted = false
    private var pendingUtterance: Pair<String, String>? = null

    private val _state = MutableStateFlow(VoiceUiState())
    val state: StateFlow<VoiceUiState> = _state.asStateFlow()

    private fun ensureToneGenerator() {
        if (toneInitAttempted) return
        toneInitAttempted = true
        try {
            toneGenerator = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 42)
        } catch (e: Exception) {
            Log.w(TAG, "ToneGenerator unavailable on this device", e)
        }
    }

    private fun playCue(tone: Int, durationMs: Int = 95) {
        try {
            ensureToneGenerator()
            toneGenerator?.startTone(tone, durationMs)
        } catch (_: Exception) {
            // Audio cue is optional polish; never disrupt voice flow.
        }
    }

    private fun ensureTextToSpeech() {
        if (textToSpeech != null || ttsInitializing) return
        ttsInitializing = true
        try {
            textToSpeech = TextToSpeech(appContext) { status ->
                ttsInitializing = false
                if (status == TextToSpeech.SUCCESS) {
                    val tts = textToSpeech ?: return@TextToSpeech
                    val langResult = tts.setLanguage(Locale.getDefault())
                    if (langResult == TextToSpeech.LANG_MISSING_DATA ||
                        langResult == TextToSpeech.LANG_NOT_SUPPORTED
                    ) {
                        tts.setLanguage(Locale.US)
                    }
                    // Slightly calmer pace and natural pitch for comfortable listening
                    tts.setSpeechRate(0.94f)
                    tts.setPitch(1.0f)
                    tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            mainHandler.post {
                                _state.value = _state.value.copy(
                                    isSpeaking = true,
                                    speakingMessageId = utteranceId,
                                )
                            }
                        }

                        override fun onDone(utteranceId: String?) {
                            mainHandler.post {
                                playCue(ToneGenerator.TONE_PROP_ACK, 70)
                                _state.value = _state.value.copy(
                                    isSpeaking = false,
                                    speakingMessageId = null,
                                )
                            }
                        }

                        @Deprecated("Deprecated in API 21")
                        override fun onError(utteranceId: String?) {
                            mainHandler.post {
                                _state.value = _state.value.copy(
                                    isSpeaking = false,
                                    speakingMessageId = null,
                                )
                            }
                        }

                        override fun onError(utteranceId: String?, errorCode: Int) {
                            mainHandler.post {
                                _state.value = _state.value.copy(
                                    isSpeaking = false,
                                    speakingMessageId = null,
                                )
                            }
                        }
                    })
                    mainHandler.post {
                        _state.value = _state.value.copy(ttsReady = true)
                        pendingUtterance?.let { (id, text) ->
                            pendingUtterance = null
                            speak(id, text)
                        }
                    }
                } else {
                    pendingUtterance = null
                    Log.w(TAG, "TextToSpeech init failed with status=$status")
                }
            }
        } catch (e: Exception) {
            ttsInitializing = false
            pendingUtterance = null
            Log.w(TAG, "Could not initialize TextToSpeech", e)
        }
    }

    fun startListening(onResult: (String) -> Unit) {
        mainHandler.post {
            stopSpeaking()
            if (!SpeechRecognizer.isRecognitionAvailable(appContext)) {
                _state.value = _state.value.copy(
                    recognitionAvailable = false,
                    voiceError = "Voice input is not available on this device. Please type your question.",
                )
                return@post
            }

            onFinalTranscript = onResult
            try {
                speechRecognizer?.destroy()
                val recognizer = SpeechRecognizer.createSpeechRecognizer(appContext)
                speechRecognizer = recognizer

                recognizer.setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) {
                        playCue(ToneGenerator.TONE_PROP_BEEP, 85)
                        _state.value = _state.value.copy(
                            isListening = true,
                            partialTranscript = "",
                            audioLevel = 0.1f,
                            voiceError = null,
                        )
                    }

                    override fun onBeginningOfSpeech() = Unit

                    override fun onRmsChanged(rmsdB: Float) {
                        val normalized = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
                        _state.value = _state.value.copy(audioLevel = normalized)
                    }

                    override fun onBufferReceived(buffer: ByteArray?) = Unit

                    override fun onEndOfSpeech() {
                        _state.value = _state.value.copy(audioLevel = 0.05f)
                    }

                    override fun onError(error: Int) {
                        val friendly = when (error) {
                            SpeechRecognizer.ERROR_NO_MATCH,
                            SpeechRecognizer.ERROR_SPEECH_TIMEOUT ->
                                "I didn't catch that. Tap the microphone to try again."
                            SpeechRecognizer.ERROR_AUDIO ->
                                "Microphone error. Please check your device audio."
                            SpeechRecognizer.ERROR_NETWORK,
                            SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                                "Voice recognition needs an internet connection."
                            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                                "Microphone permission is needed to speak your question."
                            SpeechRecognizer.ERROR_RECOGNIZER_BUSY ->
                                "Voice listener is busy. Please try again in a moment."
                            else -> "Couldn't finish listening. Please try again."
                        }
                        playCue(ToneGenerator.TONE_PROP_NACK, 85)
                        _state.value = _state.value.copy(
                            isListening = false,
                            audioLevel = 0f,
                            partialTranscript = "",
                            voiceError = friendly,
                        )
                    }

                    override fun onResults(results: Bundle?) {
                        val spoken = results
                            ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            ?.firstOrNull()
                            ?.trim()
                            ?.take(2000)
                            .orEmpty()

                        _state.value = _state.value.copy(
                            isListening = false,
                            audioLevel = 0f,
                            partialTranscript = "",
                            voiceError = null,
                        )

                        if (spoken.isNotEmpty()) {
                            playCue(ToneGenerator.TONE_PROP_BEEP2, 105)
                            onFinalTranscript?.invoke(spoken)
                        } else {
                            _state.value = _state.value.copy(
                                voiceError = "No speech detected. Please try again."
                            )
                        }
                    }

                    override fun onPartialResults(partialResults: Bundle?) {
                        val text = partialResults
                            ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            ?.firstOrNull()
                            ?.trim()
                            ?.take(2000)
                            .orEmpty()
                        if (text.isNotEmpty()) {
                            _state.value = _state.value.copy(partialTranscript = text)
                        }
                    }

                    override fun onEvent(eventType: Int, params: Bundle?) = Unit
                })

                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(
                        RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                        RecognizerIntent.LANGUAGE_MODEL_FREE_FORM,
                    )
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                    putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
                }
                recognizer.startListening(intent)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to start SpeechRecognizer", e)
                _state.value = _state.value.copy(
                    isListening = false,
                    audioLevel = 0f,
                    voiceError = "Could not open microphone. Please try again.",
                )
            }
        }
    }

    fun stopAndSubmitListening() {
        mainHandler.post {
            try {
                if (speechRecognizer != null) {
                    speechRecognizer?.stopListening()
                } else {
                    cancelListening()
                }
            } catch (_: Exception) {
                cancelListening()
            }
        }
    }

    fun cancelListening() {
        mainHandler.post {
            try {
                speechRecognizer?.cancel()
            } catch (_: Exception) {
                // ignore
            }
            _state.value = _state.value.copy(
                isListening = false,
                audioLevel = 0f,
                partialTranscript = "",
            )
        }
    }

    fun speak(messageId: String, rawText: String) {
        mainHandler.post {
            val clean = cleanMarkdownForSpeech(rawText)
            if (clean.isBlank()) return@post
            val utteranceId = messageId.ifBlank { UUID.randomUUID().toString() }
            if (textToSpeech == null || !_state.value.ttsReady) {
                pendingUtterance = utteranceId to clean
                ensureTextToSpeech()
                return@post
            }
            playCue(ToneGenerator.TONE_PROP_ACK, 65)
            textToSpeech?.speak(clean, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
            _state.value = _state.value.copy(
                isSpeaking = true,
                speakingMessageId = utteranceId,
                voiceError = null,
            )
        }
    }

    fun toggleSpeak(messageId: String, rawText: String) {
        val current = _state.value
        if (current.isSpeaking && current.speakingMessageId == messageId) {
            stopSpeaking()
        } else {
            speak(messageId, rawText)
        }
    }

    fun stopSpeaking() {
        mainHandler.post {
            try {
                textToSpeech?.stop()
            } catch (_: Exception) {
                // ignore
            }
            _state.value = _state.value.copy(
                isSpeaking = false,
                speakingMessageId = null,
            )
        }
    }

    fun clearError() {
        _state.value = _state.value.copy(voiceError = null)
    }

    private fun cleanMarkdownForSpeech(raw: String): String =
        raw
            .replace(Regex("```[\\s\\S]*?```"), " ")
            .replace(Regex("`([^`]*)`"), "$1")
            .replace(Regex("\\*\\*([^*]+)\\*\\*"), "$1")
            .replace(Regex("\\*([^*]+)\\*"), "$1")
            .replace(Regex("(?m)^\\s*#{1,6}\\s*"), "")
            .replace(Regex("(?m)^\\s*[-*•]\\s+"), "")
            .replace(Regex("\\s+"), " ")
            .trim()
            .take(3800)

    fun release() {
        mainHandler.post {
            try {
                speechRecognizer?.destroy()
            } catch (_: Exception) {
            }
            speechRecognizer = null

            try {
                textToSpeech?.stop()
                textToSpeech?.shutdown()
            } catch (_: Exception) {
            }
            textToSpeech = null

            try {
                toneGenerator?.release()
            } catch (_: Exception) {
            }
            toneGenerator = null
        }
    }
}
