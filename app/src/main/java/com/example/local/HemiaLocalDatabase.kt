package com.example.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "local_profiles")
data class LocalProfileEntity(
    @PrimaryKey val userId: String,
    val encryptedDisplayName: String,
    val onboardingCompleted: Boolean,
    val themeMode: String,
    val fontScale: String,
    val reducedMotion: Boolean,
    val autoSpeakReplies: Boolean = true,
    val updatedAtMs: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "local_medicines",
    indices = [Index(value = ["userId", "hour", "minute"])],
)
data class LocalMedicineEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val encryptedName: String,
    val encryptedDosage: String,
    val hour: Int,
    val minute: Int,
    val mealInstruction: String,
    val reminderEnabled: Boolean,
    val encryptedNotes: String,
    val createdAtMs: Long,
    val updatedAtMs: Long,
    val pendingSync: Boolean = false,
)

@Entity(
    tableName = "local_dose_logs",
    indices = [Index(value = ["userId", "dateKey"])],
)
data class LocalDoseLogEntity(
    @PrimaryKey val logId: String,
    val userId: String,
    val medicineId: String,
    val dateKey: String,
    val takenAtMs: Long,
    val pendingSync: Boolean = false,
)

@Entity(
    tableName = "local_chat_messages",
    indices = [Index(value = ["userId", "assistantType", "createdAtMs"])],
)
data class LocalChatMessageEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val assistantType: String,
    val role: String,
    val encryptedText: String,
    val createdAtMs: Long,
    val pendingSync: Boolean = false,
)

@Dao
interface ProfileDao {
    @Query("SELECT * FROM local_profiles WHERE userId = :userId LIMIT 1")
    fun observeProfile(userId: String): Flow<LocalProfileEntity?>

    @Query("SELECT * FROM local_profiles WHERE userId = :userId LIMIT 1")
    suspend fun getProfile(userId: String): LocalProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(profile: LocalProfileEntity)

    @Query("UPDATE local_profiles SET autoSpeakReplies = :enabled, updatedAtMs = :nowMs WHERE userId = :userId")
    suspend fun updateAutoSpeak(userId: String, enabled: Boolean, nowMs: Long)

    @Query("DELETE FROM local_profiles WHERE userId = :userId")
    suspend fun deleteForUser(userId: String)
}

@Dao
interface MedicineDao {
    @Query("SELECT * FROM local_medicines WHERE userId = :userId ORDER BY hour ASC, minute ASC")
    fun observeMedicines(userId: String): Flow<List<LocalMedicineEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: LocalMedicineEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<LocalMedicineEntity>)

    @Query("DELETE FROM local_medicines WHERE userId = :userId AND id = :id")
    suspend fun deleteById(userId: String, id: String)

    @Query("DELETE FROM local_medicines WHERE userId = :userId AND pendingSync = 0")
    suspend fun clearSyncedForUser(userId: String)

    @Query("DELETE FROM local_medicines WHERE userId = :userId AND pendingSync = 0 AND id NOT IN (:keepIds)")
    suspend fun pruneSyncedNotIn(userId: String, keepIds: List<String>)

    @Query("SELECT COUNT(*) FROM local_medicines WHERE userId = :userId AND pendingSync = 1")
    fun observePendingCount(userId: String): Flow<Int>

    @Query("DELETE FROM local_medicines WHERE userId = :userId")
    suspend fun deleteAllForUser(userId: String)
}

@Dao
interface DoseLogDao {
    @Query("SELECT * FROM local_dose_logs WHERE userId = :userId AND dateKey = :dateKey")
    fun observeLogsForDate(userId: String, dateKey: String): Flow<List<LocalDoseLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(log: LocalDoseLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(logs: List<LocalDoseLogEntity>)

    @Query("DELETE FROM local_dose_logs WHERE userId = :userId AND logId = :logId")
    suspend fun deleteById(userId: String, logId: String)

    @Query("DELETE FROM local_dose_logs WHERE userId = :userId AND dateKey = :dateKey AND pendingSync = 0")
    suspend fun clearSyncedForDate(userId: String, dateKey: String)

    @Query("DELETE FROM local_dose_logs WHERE userId = :userId AND dateKey = :dateKey AND pendingSync = 0 AND logId NOT IN (:keepIds)")
    suspend fun pruneSyncedForDate(userId: String, dateKey: String, keepIds: List<String>)

    @Query("DELETE FROM local_dose_logs WHERE userId = :userId")
    suspend fun deleteAllForUser(userId: String)
}

@Dao
interface ChatMessageDao {
    @Query("SELECT * FROM local_chat_messages WHERE userId = :userId ORDER BY createdAtMs ASC")
    fun observeAllMessages(userId: String): Flow<List<LocalChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(message: LocalChatMessageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(messages: List<LocalChatMessageEntity>)

    @Query("DELETE FROM local_chat_messages WHERE userId = :userId AND id = :id")
    suspend fun deleteById(userId: String, id: String)

    @Query("DELETE FROM local_chat_messages WHERE userId = :userId AND assistantType = :assistantType")
    suspend fun deleteForAssistant(userId: String, assistantType: String)

    @Query("DELETE FROM local_chat_messages WHERE userId = :userId AND pendingSync = 0")
    suspend fun clearSyncedForUser(userId: String)

    @Query("DELETE FROM local_chat_messages WHERE userId = :userId AND pendingSync = 0 AND id NOT IN (:keepIds)")
    suspend fun pruneSyncedNotIn(userId: String, keepIds: List<String>)

    @Query("DELETE FROM local_chat_messages WHERE userId = :userId")
    suspend fun deleteAllForUser(userId: String)
}

@Database(
    entities = [
        LocalProfileEntity::class,
        LocalMedicineEntity::class,
        LocalDoseLogEntity::class,
        LocalChatMessageEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class HemiaLocalDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun medicineDao(): MedicineDao
    abstract fun doseLogDao(): DoseLogDao
    abstract fun chatMessageDao(): ChatMessageDao

    companion object {
        private const val DB_NAME = "hemia_encrypted_cache.db"

        @Volatile
        private var instance: HemiaLocalDatabase? = null

        fun getInstance(context: Context): HemiaLocalDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    HemiaLocalDatabase::class.java,
                    DB_NAME,
                ).build().also { instance = it }
            }
    }
}
