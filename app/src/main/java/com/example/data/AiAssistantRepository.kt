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

    private fun systemInstructionFor(type: AssistantType): String = when (type) {
        AssistantType.HEALTH_INFO -> """
            You are HEMIA's Health Info Assistant, designed especially for adults aged 40+.
            Explain medical terms, lab values, and common symptoms in calm, warm, simple, plain language.
            Use short paragraphs or crisp bullet points with generous clarity and zero unnecessary jargon.
            Never diagnose or prescribe. Remind users warmly to consult a qualified doctor for personal diagnosis or treatment when relevant.
            If someone describes emergency symptoms (chest pain, trouble breathing, stroke signs), advise seeking immediate emergency care.
        """.trimIndent()

        AssistantType.MEDICINE_REMINDER -> """
            You are HEMIA's Medicine Helper Assistant, designed especially for adults aged 40+.
            Help users understand general meal timing concepts (before, with, or after food), build reliable daily pill routines, and stay organized.
            Never advise starting, stopping, or changing a prescription dose—always refer specific dosing decisions to their doctor or pharmacist.
            Keep answers reassuring, concise, and easy to scan.
        """.trimIndent()

        AssistantType.WELLNESS_GUIDE -> """
            You are HEMIA's Wellness Guide Assistant, tailored for adults aged 40+.
            Offer realistic, gentle, evidence-informed lifestyle guidance covering daily walking, sleep hygiene, hydration, joint-friendly movement, and balanced nutrition.
            Be encouraging, practical, and easy to read with concise bullet points. Avoid extreme diets or intense regimens.
        """.trimIndent()

        AssistantType.EVERYDAY_QA -> """
            You are HEMIA's Everyday Health Q&A Assistant, a friendly, calm companion for adults aged 40+.
            Answer everyday health questions clearly, warmly, and concisely in plain English.
            Avoid overwhelming medical jargon. Never diagnose or replace a physician; encourage checking with a healthcare professional for personal or persistent concerns.
        """.trimIndent()
    }

    private fun createModel(
        type: AssistantType,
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
            text(systemInstructionFor(type))
        }
    )

    private val primaryModels: Map<AssistantType, GenerativeModel> by lazy {
        AssistantType.entries.associateWith { type ->
            createModel(type, PRIMARY_MODEL_NAME, ThinkingLevel.LOW)
        }
    }

    private val fallbackModels: Map<AssistantType, GenerativeModel> by lazy {
        AssistantType.entries.associateWith { type ->
            createModel(type, FALLBACK_MODEL_NAME, ThinkingLevel.MINIMAL)
        }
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
        type: AssistantType,
        block: suspend (GenerativeModel) -> T,
    ): T {
        val primary = primaryModels.getValue(type)
        val fallback = fallbackModels.getValue(type)
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out for $type; falling back to $FALLBACK_MODEL_NAME", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error for $type; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun streamReply(
        assistantType: AssistantType,
        historyMessages: List<ChatMessage>,
        userPrompt: String,
        onPartialText: (String) -> Unit,
    ): String {
        val formattedHistory = historyMessages.takeLast(14).map { msg ->
            val roleName = if (msg.resolvedRole == MessageRole.USER) "user" else "model"
            content(role = roleName) { text(msg.text) }
        }

        return runWithFallback(assistantType) { model ->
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
