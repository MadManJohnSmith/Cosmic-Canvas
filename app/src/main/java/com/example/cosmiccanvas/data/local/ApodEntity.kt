package com.example.cosmiccanvas.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "apod_table")
data class ApodEntity(
    @PrimaryKey
    val date: String,
    val title: String,
    val explanation: String,
    val mediaType: String,
    val url: String,
    val hdUrl: String?,
    val isFavorite: Boolean = false,
    val isCached: Boolean = false, // To mark if the image file is locally available
    val localPath: String? = null // Path to cached image
)
