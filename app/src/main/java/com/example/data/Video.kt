package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "videos")
data class Video(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val imageUrl: String,
    val videoUrl: String,
    val description: String,
    val category: String,
    val timestamp: Long = System.currentTimeMillis()
)
