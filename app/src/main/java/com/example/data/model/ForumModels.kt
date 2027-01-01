package com.example.data.model

import com.google.firebase.firestore.DocumentId

/**
 * Represents a community forum post stored in Firebase Firestore.
 */
data class ForumPost(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorPicUri: String = "",
    val title: String = "",
    val content: String = "",
    val imageUrl: String = "",
    val category: String = "general",   // general | flex | help | discussion | setup | benchmark
    val likes: Int = 0,
    val likedByMe: Boolean = false,
    val commentCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val isMine: Boolean = false
)

/**
 * Represents a comment on a forum post.
 */
data class ForumComment(
    @DocumentId val id: String = "",
    val postId: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorPicUri: String = "",
    val content: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val isMine: Boolean = false
)

/**
 * Forum post categories available for creating posts.
 */
object ForumCategory {
    const val GENERAL = "general"
    const val FLEX = "flex"
    const val HELP = "help"
    const val DISCUSSION = "discussion"
    const val SETUP = "setup"
    const val BENCHMARK = "benchmark"

    val allCategories = listOf(GENERAL, FLEX, HELP, DISCUSSION, SETUP, BENCHMARK)

    fun displayName(category: String): String = when (category) {
        GENERAL -> "General"
        FLEX -> "Flex / Wins"
        HELP -> "Help & Support"
        DISCUSSION -> "Discussion"
        SETUP -> "My Setup"
        BENCHMARK -> "Benchmarks"
        else -> category
    }

    fun emoji(category: String): String = when (category) {
        GENERAL -> "💬"
        FLEX -> "🏆"
        HELP -> "🛠️"
        DISCUSSION -> "🗣️"
        SETUP -> "🖥️"
        BENCHMARK -> "📊"
        else -> "💬"
    }
}
