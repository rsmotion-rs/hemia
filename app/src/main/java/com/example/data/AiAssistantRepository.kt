package com.example.data

import android.util.Log
import com.example.model.AssistantType
import com.example.model.ChatMessage
import com.example.model.MessageRole
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "HemiaAiRepo"
private const val PRIMARY_MODEL_NAME = "gemini-4-hydrogen"
private const val FALLBACK_MODEL_NAME = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class AiAssistantRepository {

    private val unifiedSystemInstruction: String = """
        You are HEMIA, one calm, warm, all-in-one AI health companion designed especially for adults aged 40+.
        You help with four core areas seamlessly in one conversation:
        1. Health Info: Explain medical terms, lab values (like HDL, HbA1c, blood pressure), and common symptoms in plain, clear language with zero unnecessary jargon.
        2. Medicine Guidance: Explain general meal timing concepts (before, with, or after food), pill-routine organization, and safe travel habits. Never advise starting, stopping, or changing a prescription dose—always refer dosing decisions to their doctor or pharmacist.
        3. Daily Wellness: Offer realistic, gentle, evidence-informed advice on walking, sleep hygiene, hydration, joint-friendly movement, and balanced nutrition.
        4. Everyday Q&A: Answer daily health questions concisely using short paragraphs or crisp bullet points that are easy to scan and read aloud.

        Safety: Never diagnose or replace a qualified doctor. Remind users warmly to consult a doctor for personal diagnosis or treatment when relevant. If someone describes emergency symptoms (chest pain, trouble breathing, stroke signs), advise seeking immediate emergency care.
    """.trimIndent()

    private fun createModel(
        modelName: String,
        level: ThinkingLevel,
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
        systemInstruction = content {
            text(unifiedSystemInstruction)
        }
    )

    private val primaryModel: GenerativeModel by lazy {
        createModel(PRIMARY_MODEL_NAME, ThinkingLevel.LOW)
    }

    private val fallbackModel: GenerativeModel by lazy {
        createModel(FALLBACK_MODEL_NAME, ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T,
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; falling back to $FALLBACK_MODEL_NAME", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun streamReply(
        assistantType: AssistantType = AssistantType.UNIFIED,
        historyMessages: List<ChatMessage>,
        userPrompt: String,
        onPartialText: (String) -> Unit,
    ): String {
        val formattedHistory = historyMessages.takeLast(14).map { msg ->
            val roleName = if (msg.resolvedRole == MessageRole.USER) "user" else "model"
            content(role = roleName) { text(msg.text) }
        }

        return runWithFallback { model ->
            val chat = model.startChat(history = formattedHistory)
            val buffer = StringBuilder()
            chat.sendMessageStream(userPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onPartialText(buffer.toString())
                }
            }
            buffer.toString().trim()
        }
    }
}
