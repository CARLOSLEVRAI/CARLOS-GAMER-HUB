package com.example.data.repository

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
import kotlinx.coroutines.tasks.await

/**
 * Repository for the community forum backed by Firebase Firestore.
 * All operations gracefully handle the case where Firebase is not configured
 * (no google-services.json) by returning empty/error states.
 */
class ForumRepository {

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
        get() = try { auth?.currentUser?.uid } catch (_: Exception) { null }

    val isSignedIn: Boolean
        get() = try { auth?.currentUser != null } catch (_: Exception) { false }

    val currentUserName: String?
        get() = try { auth?.currentUser?.displayName } catch (_: Exception) { null }

    /**
     * Sign in anonymously if not already signed in.
     * This allows users to post without creating an account.
     */
    suspend fun signInAnonymously(): Result<Unit> = runCatching {
        val firebaseAuth = auth ?: throw IllegalStateException("Firebase not configured")
        if (firebaseAuth.currentUser == null) {
            firebaseAuth.signInAnonymously().await()
        }
    }

    /**
     * Real-time feed of forum posts, newest first.
     */
    fun observePosts(): Flow<List<ForumPost>> = callbackFlow {
        if (db == null) { trySend(emptyList()); close(); return@callbackFlow }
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

    /**
     * Posts filtered by category.
     */
    fun observePostsByCategory(category: String): Flow<List<ForumPost>> = callbackFlow {
        if (db == null) { trySend(emptyList()); close(); return@callbackFlow }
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

    /**
     * Real-time comments for a specific post.
     */
    fun observeComments(postId: String): Flow<List<ForumComment>> = callbackFlow {
        if (db == null) { trySend(emptyList()); close(); return@callbackFlow }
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
     * Add a comment to a post.
     */
    suspend fun addComment(
        postId: String,
        content: String,
        authorName: String,
        authorPicUri: String
    ): Result<String> = runCatching {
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
        // Increment comment count on post
        fdb.collection("forum_posts").document(postId).update(
            "commentCount", FieldValue.increment(1)
        ).await()
        commentRef.id
    }

    /**
     * Delete a post (only by author).
     */
    suspend fun deletePost(postId: String): Result<Unit> = runCatching {
        val fdb = db ?: throw IllegalStateException("Firebase not configured")
        val uid = auth?.currentUser?.uid ?: throw IllegalStateException("Not signed in")
        // Verify ownership
        val doc = fdb.collection("forum_posts").document(postId).get().await()
        val authorId = doc.getString("authorId")
        if (authorId != uid) throw SecurityException("Not authorized to delete this post")
        // Delete all comments first
        val comments = fdb.collection("forum_posts").document(postId)
            .collection("comments").get().await()
        for (comment in comments.documents) {
            comment.reference.delete().await()
        }
        fdb.collection("forum_posts").document(postId).delete().await()
    }

    /**
     * Delete a comment (only by author).
     */
    suspend fun deleteComment(postId: String, commentId: String): Result<Unit> = runCatching {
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
}
