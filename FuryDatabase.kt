package com.fury.assistant.data.local

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "chat_messages")
data class ChatEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val role: String, // "user" or "assistant"
    val content: String,
    val modeUsed: String,
    val citations: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "memories")
data class MemoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String,
    val content: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "neet_logs")
data class NeetLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subject: String, // Physics, Chemistry, Biology
    val topic: String,
    val note: String,
    val isWeakTopic: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Dao
interface ChatDao {
    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC")
    fun observeAll(): Flow<List<ChatEntity>>

    @Query("SELECT * FROM chat_messages ORDER BY timestamp DESC LIMIT 10")
    suspend fun getRecent(): List<ChatEntity>

    @Insert
    suspend fun insert(msg: ChatEntity)

    @Query("DELETE FROM chat_messages")
    suspend fun clearAll()
}

@Dao
interface MemoryDao {
    @Query("SELECT * FROM memories ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<MemoryEntity>>

    @Query("SELECT * FROM memories ORDER BY updatedAt DESC LIMIT 15")
    suspend fun getTopMemories(): List<MemoryEntity>

    @Insert
    suspend fun insert(memory: MemoryEntity)

    @Update
    suspend fun update(memory: MemoryEntity)

    @Delete
    suspend fun delete(memory: MemoryEntity)
}

@Dao
interface NeetDao {
    @Query("SELECT * FROM neet_logs ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<NeetLogEntity>>

    @Insert
    suspend fun insert(log: NeetLogEntity)

    @Delete
    suspend fun delete(log: NeetLogEntity)
}

@Database(
    entities = [ChatEntity::class, MemoryEntity::class, NeetLogEntity::class],
    version = 1,
    exportSchema = false
)
abstract class FuryDatabase : RoomDatabase() {
    abstract fun chatDao(): ChatDao
    abstract fun memoryDao(): MemoryDao
    abstract fun neetDao(): NeetDao

    companion object {
        @Volatile
        private var INSTANCE: FuryDatabase? = null

        fun getInstance(context: Context): FuryDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FuryDatabase::class.java,
                    "fury_2_0.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
