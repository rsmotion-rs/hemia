package com.example.model

import androidx.annotation.Keep
import androidx.compose.runtime.Immutable
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.util.Locale

const val HEMIA_DISCLAIMER_TEXT =
    "HEMIA supports users and does not replace doctors or professional medical advice. Always consult a qualified doctor for diagnosis or treatment."

@Immutable
enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Warm Light"),
    DARK("Deep Dark");

    companion object {
        fun fromRaw(raw: String?): ThemeMode =
            entries.firstOrNull { it.name == raw } ?: SYSTEM
    }
}

@Immutable
enum class FontScaleOption(val label: String, val multiplier: Float) {
    NORMAL("Normal", 1.0f),
    LARGE("Large", 1.18f);

    companion object {
        fun fromRaw(raw: String?): FontScaleOption =
            entries.firstOrNull { it.name == raw } ?: NORMAL
    }
}

@Immutable
enum class MealInstruction(val label: String, val shortLabel: String) {
    BEFORE_FOOD("Before food", "Before meal"),
    AFTER_FOOD("After food", "After meal"),
    WITH_FOOD("With food", "With meal"),
    ANY_TIME("Any time", "Any time");

    companion object {
        fun fromRaw(raw: String?): MealInstruction =
            entries.firstOrNull { it.name == raw } ?: AFTER_FOOD
    }
}

@Immutable
enum class AssistantType(
    val title: String,
    val shortTitle: String,
    val subtitle: String,
    val placeholderHint: String,
    val starterQuestions: List<String>,
) {
    HEALTH_INFO(
        title = "Health Info",
        shortTitle = "Health Info",
        subtitle = "Lab terms, symptoms & clear explanations",
        placeholderHint = "Ask about a lab term or symptom…",
        starterQuestions = listOf(
            "What does HDL cholesterol mean?",
            "Explain blood pressure numbers simply",
            "What is HbA1c used for?",
            "Common causes of morning joint stiffness",
        ),
    ),
    MEDICINE_REMINDER(
        title = "Medicine Helper",
        shortTitle = "Meds AI",
        subtitle = "Timing, food guidance & routine tips",
        placeholderHint = "Ask about dose timing or food…",
        starterQuestions = listOf(
            "Tips to never miss evening medicines",
            "What does 'take with food' really mean?",
            "How to organize a weekly pill routine",
            "Safe habits when traveling with medicines",
        ),
    ),
    WELLNESS_GUIDE(
        title = "Wellness Guide",
        shortTitle = "Wellness",
        subtitle = "Walking, sleep, hydration & 40+ nutrition",
        placeholderHint = "Ask for gentle daily wellness tips…",
        starterQuestions = listOf(
            "Easy 20-minute daily walking routine",
            "Simple ways to sleep deeper after 40",
            "Hydration goals for busy days",
            "Heart-friendly breakfast ideas",
        ),
    ),
    EVERYDAY_QA(
        title = "HEMIA Assistant",
        shortTitle = "HEMIA AI",
        subtitle = "Health info · Medicines · Wellness · Everyday Q&A",
        placeholderHint = "Ask about health, medicines, or wellness…",
        starterQuestions = listOf(
            "Explain blood pressure numbers simply",
            "What does 'take with food' mean?",
            "Easy 20-minute daily walking routine",
            "Simple ways to sleep deeper after 40",
            "What is HbA1c used for?",
        ),
    );

    companion object {
        /** Single unified assistant key compatible with existing Firestore rules. */
        val UNIFIED: AssistantType = EVERYDAY_QA

        fun fromRaw(raw: String?): AssistantType =
            entries.firstOrNull { it.name == raw } ?: EVERYDAY_QA
    }
}

@Immutable
enum class MessageRole {
    USER,
    MODEL;

    companion object {
        fun fromRaw(raw: String?): MessageRole =
            entries.firstOrNull { it.name == raw } ?: MODEL
    }
}

@Immutable
enum class TimeSlot(val label: String) {
    MORNING("Morning"),
    AFTERNOON("Afternoon"),
    EVENING("Evening"),
    BEDTIME("Bedtime"),
}

@Keep
@IgnoreExtraProperties
@Immutable
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val onboardingCompleted: Boolean = false,
    val themeMode: String = ThemeMode.SYSTEM.name,
    val fontScale: String = FontScaleOption.NORMAL.name,
    val reducedMotion: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val resolvedThemeMode: ThemeMode get() = ThemeMode.fromRaw(themeMode)
    val resolvedFontScale: FontScaleOption get() = FontScaleOption.fromRaw(fontScale)
}

@Keep
@IgnoreExtraProperties
@Immutable
data class MedicineItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val dosage: String = "",
    val hour: Int = 8,
    val minute: Int = 0,
    val mealInstruction: String = MealInstruction.AFTER_FOOD.name,
    val reminderEnabled: Boolean = true,
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val resolvedMeal: MealInstruction get() = MealInstruction.fromRaw(mealInstruction)

    val timeSlot: TimeSlot
        get() = when (hour) {
            in 4..11 -> TimeSlot.MORNING
            in 12..16 -> TimeSlot.AFTERNOON
            in 17..20 -> TimeSlot.EVENING
            else -> TimeSlot.BEDTIME
        }

    val formattedTime: String
        get() {
            val isPm = hour >= 12
            val displayHour = when {
                hour == 0 -> 12
                hour > 12 -> hour - 12
                else -> hour
            }
            val suffix = if (isPm) "PM" else "AM"
            return String.format(Locale.US, "%d:%02d %s", displayHour, minute, suffix)
        }

    val minutesOfDay: Int get() = hour * 60 + minute
}

@Keep
@IgnoreExtraProperties
@Immutable
data class DoseLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val medicineId: String = "",
    val dateKey: String = "",
    @ServerTimestamp val takenAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
@Immutable
data class ChatMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val assistantType: String = AssistantType.EVERYDAY_QA.name,
    val role: String = MessageRole.MODEL.name,
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
) {
    val resolvedAssistant: AssistantType get() = AssistantType.fromRaw(assistantType)
    val resolvedRole: MessageRole get() = MessageRole.fromRaw(role)
}

@Immutable
sealed interface BottomTab {
    data object Home : BottomTab
    data object Schedule : BottomTab
    data object Assistants : BottomTab
    data object Settings : BottomTab
}

@Immutable
sealed interface HemiaScreen {
    data class Tab(val tab: BottomTab) : HemiaScreen
    data class AssistantChat(val type: AssistantType) : HemiaScreen
}

@Immutable
sealed interface ChatStreamState {
    data object Idle : ChatStreamState
    data object Thinking : ChatStreamState
    data class Streaming(val text: String) : ChatStreamState
    data class Error(val message: String) : ChatStreamState
}

@Immutable
sealed interface SyncState {
    data object Loading : SyncState
    data object Ready : SyncState
    data class Error(val message: String) : SyncState
}

@Immutable
data class HemiaUiState(
    val currentScreen: HemiaScreen = HemiaScreen.Tab(BottomTab.Home),
    val profile: UserProfile? = null,
    val profileLoaded: Boolean = false,
    val autoSpeakReplies: Boolean = true,
    val medicines: List<MedicineItem> = emptyList(),
    val takenMedicineIdsToday: Set<String> = emptySet(),
    val allChatMessages: List<ChatMessage> = emptyList(),
    val chatStreamStates: Map<AssistantType, ChatStreamState> = emptyMap(),
    val offlinePendingCount: Int = 0,
    val syncState: SyncState = SyncState.Loading,
    val statusMessage: String? = null,
    val errorMessage: String? = null,
    val editingMedicine: MedicineItem? = null,
    val isMedicineSheetVisible: Boolean = false,
)
