package com.example.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

/**
 * DAO for local forum posts stored in Room database.
 * Provides offline-first forum functionality without Firebase.
 */
@Dao
interface LocalForumDao {

    @Query("SELECT * FROM local_forum_posts ORDER BY createdAt DESC")
    fun observeAllPosts(): Flow<List<LocalForumEntity>>

    @Query("SELECT * FROM local_forum_posts WHERE id = :id")
    suspend fun getPostById(id: String): LocalForumEntity?

    @Query("SELECT * FROM local_forum_posts WHERE category = :category ORDER BY createdAt DESC")
    fun observePostsByCategory(category: String): Flow<List<LocalForumEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: LocalForumEntity)

    @Update
    suspend fun updatePost(post: LocalForumEntity)

    @Delete
    suspend fun deletePost(post: LocalForumEntity)

    @Query("DELETE FROM local_forum_posts WHERE id = :postId")
    suspend fun deletePostById(postId: String)

    @Query("UPDATE local_forum_posts SET likes = likes + 1 WHERE id = :postId")
    suspend fun incrementLikes(postId: String)

    @Query("UPDATE local_forum_posts SET likes = likes - 1 WHERE id = :postId")
    suspend fun decrementLikes(postId: String)

    @Query("UPDATE local_forum_posts SET likedByMe = :liked WHERE id = :postId")
    suspend fun setLiked(postId: String, liked: Boolean)
}
