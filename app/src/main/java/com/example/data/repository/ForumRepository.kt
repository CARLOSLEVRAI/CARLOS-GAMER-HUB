package com.example.data.repository

import com.example.data.local.LocalForumDao
import com.example.data.local.LocalForumEntity
import com.example.data.model.ForumComment
import com.example.data.model.ForumPost
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.toObject
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

/**
 * Repository for the community forum.
 * 
 * Works in two modes:
 * 1. LOCAL MODE (default) - Posts stored in Room database, works immediately, no setup needed
 * 2. FIREBASE MODE (optional) - Posts synced to Firebase Firestore for multiplayer
 * 
 * The forum works out of the box with local storage. Firebase can be enabled later
 * for real-time multiplayer features.
 */
class ForumRepository(
    private val localForumDao: LocalForumDao? = null
) {

    private val db: FirebaseFirestore? = try {
        FirebaseFirestore.getInstance()
    } catch (_: Exception) {
        null
    }

    private val auth: FirebaseAuth? = try {
        FirebaseAuth.getInstance()
    } catch (_: Exception) {
        null
    }

    val isFirebaseConfigured: Boolean
        get() = db != null && auth != null

    val currentUserId: String?
        get() = try { auth?.currentUser?.uid } catch (_: Exception) { "local_user" }

    val isSignedIn: Boolean
        get() = if (isFirebaseConfigured) {
            try { auth?.currentUser != null } catch (_: Exception) { false }
        } else {
            true // Local mode always "signed in"
        }

    val currentUserName: String?
        get() = try { auth?.currentUser?.displayName } catch (_: Exception) { null }

    /**
     * Sign in anonymously if not already signed in.
     * Only needed for Firebase mode.
     */
    suspend fun signInAnonymously(): Result<Unit> = runCatching {
        if (isFirebaseConfigured) {
            val firebaseAuth = auth ?: throw IllegalStateException("Firebase not configured")
            if (firebaseAuth.currentUser == null) {
                firebaseAuth.signInAnonymously().await()
            }
        }
    }

    /**
     * Real-time feed of forum posts.
     * Uses local storage by default, Firebase if configured.
     */
    fun observePosts(): Flow<List<ForumPost>> {
        // Local mode - use Room database
        if (localForumDao != null && !isFirebaseConfigured) {
            return localForumDao.observeAllPosts().map { entities ->
                entities.map { it.toForumPost() }
            }
        }

        // Firebase mode
        if (db != null && auth != null) {
            return callbackFlow {
                val myId = currentUserId.orEmpty()
                val registration: ListenerRegistration = db.collection("forum_posts")
                    .orderBy("createdAt", Query.Direction.DESCENDING)
                    .limit(100)
                    .addSnapshotListener { snapshot, error ->
                        if (error != null || snapshot == null) {
                            trySend(emptyList())
                            return@addSnapshotListener
                        }
                        val posts = snapshot.documents.mapNotNull { doc ->
                            val post = doc.toObject<ForumPost>() ?: return@mapNotNull null
                            post.copy(
                                id = doc.id,
                                likedByMe = doc.get("likedBy_${myId}") == true,
                                isMine = post.authorId == myId
                            )
                        }
                        trySend(posts)
                    }
                awaitClose { registration.remove() }
            }
        }

        // Fallback - empty list
        return kotlinx.coroutines.flow.flowOf(emptyList())
    }

    /**
     * Posts filtered by category.
     */
    fun observePostsByCategory(category: String): Flow<List<ForumPost>> {
        if (localForumDao != null && !isFirebaseConfigured) {
            return localForumDao.observePostsByCategory(category).map { entities ->
                entities.map { it.toForumPost() }
            }
        }

        if (db != null && auth != null) {
            return callbackFlow {
                val myId = currentUserId.orEmpty()
                val registration: ListenerRegistration = db.collection("forum_posts")
                    .whereEqualTo("category", category)
                    .orderBy("createdAt", Query.Direction.DESCENDING)
                    .limit(100)
                    .addSnapshotListener { snapshot, error ->
                        if (error != null || snapshot == null) {
                            trySend(emptyList())
                            return@addSnapshotListener
                        }
                        val posts = snapshot.documents.mapNotNull { doc ->
                            val post = doc.toObject<ForumPost>() ?: return@mapNotNull null
                            post.copy(
                                id = doc.id,
                                likedByMe = doc.get("likedBy_${myId}") == true,
                                isMine = post.authorId == myId
                            )
                        }
                        trySend(posts)
                    }
                awaitClose { registration.remove() }
            }
        }

        return kotlinx.coroutines.flow.flowOf(emptyList())
    }

    /**
     * Comments for a specific post.
     * Note: Local mode doesn't support comments yet (coming soon)
     */
    fun observeComments(postId: String): Flow<List<ForumComment>> {
        if (localForumDao != null && !isFirebaseConfigured) {
            // Local mode - comments not yet implemented
            return kotlinx.coroutines.flow.flowOf(emptyList())
        }

        if (db != null && auth != null) {
            return callbackFlow {
                val myId = currentUserId.orEmpty()
                val registration: ListenerRegistration = db.collection("forum_posts")
                    .document(postId)
                    .collection("comments")
                    .orderBy("createdAt", Query.Direction.ASCENDING)
                    .limit(200)
                    .addSnapshotListener { snapshot, error ->
                        if (error != null || snapshot == null) {
                            trySend(emptyList())
                            return@addSnapshotListener
                        }
                        val comments = snapshot.documents.mapNotNull { doc ->
                            val comment = doc.toObject<ForumComment>() ?: return@mapNotNull null
                            comment.copy(
                                id = doc.id,
                                postId = postId,
                                isMine = comment.authorId == myId
                            )
                        }
                        trySend(comments)
                    }
                awaitClose { registration.remove() }
            }
        }

        return kotlinx.coroutines.flow.flowOf(emptyList())
    }

    /**
     * Create a new forum post.
     */
    suspend fun createPost(
        title: String,
        content: String,
        imageUrl: String,
        category: String,
        authorName: String,
        authorPicUri: String
    ): Result<String> = runCatching {
        // Local mode - store in Room
        if (localForumDao != null && !isFirebaseConfigured) {
            val postId = "local_${UUID.randomUUID()}"
            val entity = LocalForumEntity(
                id = postId,
                title = title.trim(),
                content = content.trim(),
                imageUrl = imageUrl.trim(),
                category = category,
                authorName = authorName,
                authorPicUri = authorPicUri,
                likes = 0,
                likedByMe = false,
                createdAt = System.currentTimeMillis(),
                isLocal = true
            )
            localForumDao.insertPost(entity)
            return@runCatching postId
        }

        // Firebase mode
        val fdb = db ?: throw IllegalStateException("Firebase not configured")
        val uid = auth?.currentUser?.uid ?: throw IllegalStateException("Not signed in")
        val postData = hashMapOf(
            "authorId" to uid,
            "authorName" to authorName,
            "authorPicUri" to authorPicUri,
            "title" to title.trim(),
            "content" to content.trim(),
            "imageUrl" to imageUrl.trim(),
            "category" to category,
            "likes" to 0,
            "commentCount" to 0,
            "createdAt" to System.currentTimeMillis()
        )
        val docRef = fdb.collection("forum_posts").add(postData).await()
        docRef.id
    }

    /**
     * Toggle like on a post.
     */
    suspend fun toggleLike(postId: String, currentlyLiked: Boolean): Result<Boolean> = runCatching {
        // Local mode
        if (localForumDao != null && !isFirebaseConfigured) {
            if (currentlyLiked) {
                localForumDao.decrementLikes(postId)
                localForumDao.setLiked(postId, false)
            } else {
                localForumDao.incrementLikes(postId)
                localForumDao.setLiked(postId, true)
            }
            return@runCatching !currentlyLiked
        }

        // Firebase mode
        val fdb = db ?: throw IllegalStateException("Firebase not configured")
        val uid = auth?.currentUser?.uid ?: throw IllegalStateException("Not signed in")
        val field = "likedBy_$uid"
        if (currentlyLiked) {
            fdb.collection("forum_posts").document(postId).update(
                field, false,
                "likes", FieldValue.increment(-1)
            ).await()
        } else {
            fdb.collection("forum_posts").document(postId).update(
                field, true,
                "likes", FieldValue.increment(1)
            ).await()
        }
        !currentlyLiked
    }

    /**
     * Delete a post (only by author).
     */
    suspend fun deletePost(postId: String): Result<Unit> = runCatching {
        // Local mode
        if (localForumDao != null && !isFirebaseConfigured) {
            localForumDao.deletePostById(postId)
            return@runCatching
        }

        // Firebase mode
        val fdb = db ?: throw IllegalStateException("Firebase not configured")
        val uid = auth?.currentUser?.uid ?: throw IllegalStateException("Not signed in")
        val doc = fdb.collection("forum_posts").document(postId).get().await()
        val authorId = doc.getString("authorId")
        if (authorId != uid) throw SecurityException("Not authorized to delete this post")
        val comments = fdb.collection("forum_posts").document(postId)
            .collection("comments").get().await()
        for (comment in comments.documents) {
            comment.reference.delete().await()
        }
        fdb.collection("forum_posts").document(postId).delete().await()
    }

    /**
     * Add a comment to a post.
     * Note: Only works in Firebase mode. Local mode shows "comments coming soon"
     */
    suspend fun addComment(
        postId: String,
        content: String,
        authorName: String,
        authorPicUri: String
    ): Result<String> = runCatching {
        if (localForumDao != null && !isFirebaseConfigured) {
            throw IllegalStateException("Comments coming soon in local mode. Enable Firebase for full features.")
        }

        val fdb = db ?: throw IllegalStateException("Firebase not configured")
        val uid = auth?.currentUser?.uid ?: throw IllegalStateException("Not signed in")
        val commentData = hashMapOf(
            "authorId" to uid,
            "authorName" to authorName,
            "authorPicUri" to authorPicUri,
            "content" to content.trim(),
            "createdAt" to System.currentTimeMillis()
        )
        val commentRef = fdb.collection("forum_posts")
            .document(postId)
            .collection("comments")
            .add(commentData).await()
        fdb.collection("forum_posts").document(postId).update(
            "commentCount", FieldValue.increment(1)
        ).await()
        commentRef.id
    }

    /**
     * Delete a comment (only by author).
     */
    suspend fun deleteComment(postId: String, commentId: String): Result<Unit> = runCatching {
        if (localForumDao != null && !isFirebaseConfigured) {
            throw IllegalStateException("Comments not available in local mode")
        }

        val fdb = db ?: throw IllegalStateException("Firebase not configured")
        val uid = auth?.currentUser?.uid ?: throw IllegalStateException("Not signed in")
        val commentRef = fdb.collection("forum_posts").document(postId)
            .collection("comments").document(commentId)
        val doc = commentRef.get().await()
        val authorId = doc.getString("authorId")
        if (authorId != uid) throw SecurityException("Not authorized")
        commentRef.delete().await()
        fdb.collection("forum_posts").document(postId).update(
            "commentCount", FieldValue.increment(-1)
        ).await()
    }

    /**
     * Convert local entity to ForumPost model
     */
    private fun LocalForumEntity.toForumPost(): ForumPost {
        return ForumPost(
            id = id,
            authorId = "local_user",
            authorName = authorName,
            authorPicUri = authorPicUri,
            title = title,
            content = content,
            imageUrl = imageUrl,
            category = category,
            likes = likes,
            likedByMe = likedByMe,
            commentCount = 0, // Local mode doesn't track comments yet
            createdAt = createdAt,
            isMine = true
        )
    }
}
