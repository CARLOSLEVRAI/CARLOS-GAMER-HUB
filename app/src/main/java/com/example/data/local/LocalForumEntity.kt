package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Local forum post entity stored in Room database.
 * Works offline without Firebase setup.
 */
@Entity(tableName = "local_forum_posts")
data class LocalForumEntity(
    @PrimaryKey val id: String,
    val title: String,
    val content: String,
    val imageUrl: String,
    val category: String,
    val authorName: String,
    val authorPicUri: String,
    val likes: Int = 0,
    val likedByMe: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val isLocal: Boolean = true
)
