package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_tools")
data class SavedToolEntity(
    @PrimaryKey val toolId: String,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_history")
data class ChatHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val model: String,
    val userPrompt: String,
    val aiResponse: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "custom_tools")
data class CustomToolEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val category: String,
    val websiteUrl: String,
    val pricingModel: String,
    val rating: Float = 5.0f,
    val iconType: String = "brain",
    val tagsCsv: String = "Custom"
)
