package com.example.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ToolDao {
    // === BOOKMARKS ===
    @Query("SELECT * FROM saved_tools ORDER BY savedAt DESC")
    fun getAllSavedTools(): Flow<List<SavedToolEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedTool(tool: SavedToolEntity)

    @Query("DELETE FROM saved_tools WHERE toolId = :toolId")
    suspend fun deleteSavedToolById(toolId: String)

    @Query("SELECT EXISTS(SELECT 1 FROM saved_tools WHERE toolId = :toolId)")
    suspend fun isToolSaved(toolId: String): Boolean

    // === CHAT HISTORY ===
    @Query("SELECT * FROM chat_history ORDER BY timestamp ASC")
    fun getAllChatEntries(): Flow<List<ChatHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatEntry(entry: ChatHistoryEntity)

    @Query("DELETE FROM chat_history")
    suspend fun clearChatHistory()

    // === CUSTOM TOOLS ===
    @Query("SELECT * FROM custom_tools ORDER BY id DESC")
    fun getAllCustomTools(): Flow<List<CustomToolEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomTool(tool: CustomToolEntity)

    @Query("DELETE FROM custom_tools WHERE id = :id")
    suspend fun deleteCustomToolById(id: String)
}
