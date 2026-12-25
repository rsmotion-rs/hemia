package com.example.data

import android.content.Context
import com.example.R
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.example.model.AssistantType
import com.example.model.ChatMessage
import com.example.model.DoseLog
import com.example.model.FontScaleOption
import com.example.model.MealInstruction
import com.example.model.MedicineItem
import com.example.model.MessageRole
import com.example.model.ThemeMode
import com.example.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HealthRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to access your health data.")

    private fun isOwnedSnapshotError(error: Throwable, uid: String): Boolean {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return false
        return auth.currentUser?.uid == uid
    }

    fun todayDateKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    // --- User Profile & Preferences ---

    fun observeUserProfile(): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) {
                        null
                    } else {
                        snapshot.toObject(
                            UserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (isOwnedSnapshotError(error, uid)) {
                        handleFirestoreError(firestoreError ?: error, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveInitialProfile(
        displayName: String,
        themeMode: ThemeMode = ThemeMode.SYSTEM,
        fontScale: FontScaleOption = FontScaleOption.NORMAL,
        reducedMotion: Boolean = false,
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val cleanName = displayName.trim().take(60).ifBlank { "Friend" }
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "displayName" to cleanName,
                        "onboardingCompleted" to true,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to cleanName,
                        "onboardingCompleted" to true,
                        "themeMode" to themeMode.name,
                        "fontScale" to fontScale.name,
                        "reducedMotion" to reducedMotion,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateProfilePreferences(
        displayName: String? = null,
        themeMode: ThemeMode? = null,
        fontScale: FontScaleOption? = null,
        reducedMotion: Boolean? = null,
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val updates = buildMap<String, Any> {
                displayName?.trim()?.take(60)?.takeIf { it.isNotEmpty() }?.let {
                    put("displayName", it)
                }
                themeMode?.let { put("themeMode", it.name) }
                fontScale?.let { put("fontScale", it.name) }
                reducedMotion?.let { put("reducedMotion", it) }
                put("updatedAt", FieldValue.serverTimestamp())
            }
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    // --- Medicines ---

    fun observeMedicines(): Flow<List<MedicineItem>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/medicines"
        emitAll(
            db.collection("users").document(uid).collection("medicines")
                .orderBy("hour", Query.Direction.ASCENDING)
                .orderBy("minute", Query.Direction.ASCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        MedicineItem::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (isOwnedSnapshotError(error, uid)) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun addMedicine(
        name: String,
        dosage: String,
        hour: Int,
        minute: Int,
        mealInstruction: MealInstruction,
        reminderEnabled: Boolean,
        notes: String,
    ): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/medicines"
        return try {
            val uid = requireUserId()
            val cleanName = name.trim().take(80)
            val cleanDosage = dosage.trim().take(40)
            require(cleanName.isNotEmpty()) { "Please enter a medicine name." }
            require(cleanDosage.isNotEmpty()) { "Please enter a dosage." }
            val safeHour = hour.coerceIn(0, 23)
            val safeMinute = minute.coerceIn(0, 59)
            val cleanNotes = notes.trim().take(300)

            val docRef = db.collection("users").document(uid).collection("medicines").document()
            docPath = docRef.path
            val payload = buildMap<String, Any> {
                put("userId", uid)
                put("name", cleanName)
                put("dosage", cleanDosage)
                put("hour", safeHour)
                put("minute", safeMinute)
                put("mealInstruction", mealInstruction.name)
                put("reminderEnabled", reminderEnabled)
                if (cleanNotes.isNotEmpty()) put("notes", cleanNotes)
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateMedicine(
        medicineId: String,
        name: String,
        dosage: String,
        hour: Int,
        minute: Int,
        mealInstruction: MealInstruction,
        reminderEnabled: Boolean,
        notes: String,
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/medicines/$medicineId"
        return try {
            val uid = requireUserId()
            require(medicineId.isNotBlank()) { "Invalid medicine ID." }
            val cleanName = name.trim().take(80)
            val cleanDosage = dosage.trim().take(40)
            require(cleanName.isNotEmpty()) { "Please enter a medicine name." }
            require(cleanDosage.isNotEmpty()) { "Please enter a dosage." }

            val docRef = db.collection("users").document(uid)
                .collection("medicines").document(medicineId)
            docPath = docRef.path
            val updates = mapOf<String, Any>(
                "name" to cleanName,
                "dosage" to cleanDosage,
                "hour" to hour.coerceIn(0, 23),
                "minute" to minute.coerceIn(0, 59),
                "mealInstruction" to mealInstruction.name,
                "reminderEnabled" to reminderEnabled,
                "notes" to notes.trim().take(300),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteMedicine(medicineId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/medicines/$medicineId"
        return try {
            val uid = requireUserId()
            require(medicineId.isNotBlank()) { "Invalid medicine ID." }
            val docRef = db.collection("users").document(uid)
                .collection("medicines").document(medicineId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // --- Dose Logs ---

    fun observeDoseLogsForDate(dateKey: String): Flow<List<DoseLog>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/doseLogs"
        emitAll(
            db.collection("users").document(uid).collection("doseLogs")
                .whereEqualTo("dateKey", dateKey)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        DoseLog::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (isOwnedSnapshotError(error, uid)) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun setDoseTaken(medicineId: String, dateKey: String, taken: Boolean): Result<Unit> {
        val logId = "${dateKey}_${medicineId}"
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/doseLogs/$logId"
        return try {
            val uid = requireUserId()
            require(medicineId.isNotBlank()) { "Invalid medicine ID." }
            val docRef = db.collection("users").document(uid)
                .collection("doseLogs").document(logId)
            docPath = docRef.path
            if (taken) {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "medicineId" to medicineId,
                        "dateKey" to dateKey,
                        "takenAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                docRef.delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (taken) OperationType.CREATE else OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // --- Chat History ---

    fun observeAllChatMessages(): Flow<List<ChatMessage>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/chatMessages"
        emitAll(
            db.collection("users").document(uid).collection("chatMessages")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ChatMessage::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (isOwnedSnapshotError(error, uid)) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun addChatMessage(
        assistantType: AssistantType,
        role: MessageRole,
        text: String,
    ): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/chatMessages"
        return try {
            val uid = requireUserId()
            val cleanText = text.trim().take(6000)
            require(cleanText.isNotEmpty()) { "Message cannot be empty." }
            val docRef = db.collection("users").document(uid)
                .collection("chatMessages").document()
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "assistantType" to assistantType.name,
                    "role" to role.name,
                    "text" to cleanText,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun clearAssistantChat(assistantType: AssistantType): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/chatMessages"
        return try {
            val uid = requireUserId()
            path = "users/$uid/chatMessages"
            val snapshot = db.collection("users").document(uid)
                .collection("chatMessages")
                .whereEqualTo("assistantType", assistantType.name)
                .get()
                .await()
            if (snapshot.documents.isNotEmpty()) {
                val batch = db.batch()
                snapshot.documents.forEach { batch.delete(it.reference) }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun clearAllChatMessages(): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/chatMessages"
        return try {
            val uid = requireUserId()
            path = "users/$uid/chatMessages"
            val snapshot = db.collection("users").document(uid)
                .collection("chatMessages")
                .get()
                .await()
            if (snapshot.documents.isNotEmpty()) {
                val batch = db.batch()
                snapshot.documents.forEach { batch.delete(it.reference) }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
