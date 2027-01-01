package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.ForumComment
import com.example.data.model.ForumPost
import com.example.data.repository.ForumRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.launch

class ForumViewModel(
    private val forumRepo: ForumRepository
) : ViewModel() {

    val isFirebaseConfigured: Boolean = forumRepo.isFirebaseConfigured
    val isSignedIn: Boolean = forumRepo.isSignedIn

    init {
        // Auto sign-in anonymously only when Firebase is configured
        if (isFirebaseConfigured && !isSignedIn) {
            viewModelScope.launch {
                forumRepo.signInAnonymously()
            }
        }
    }

    val posts: StateFlow<List<ForumPost>> = forumRepo.observePosts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory: StateFlow<String?> = _selectedCategory.asStateFlow()

    val filteredPosts: StateFlow<List<ForumPost>> = _selectedCategory
        .let { categoryFlow ->
            kotlinx.coroutines.flow.combine(
                categoryFlow,
                posts
            ) { category, allPosts ->
                if (category == null) allPosts
                else allPosts.filter { it.category == category }
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        }

    private val _viewingPostId = MutableStateFlow<String?>(null)

    val comments: StateFlow<List<ForumComment>> = _viewingPostId
        .let { postIdFlow ->
            postIdFlow.flatMapLatest { postId ->
                if (postId != null) forumRepo.observeComments(postId)
                else kotlinx.coroutines.flow.flowOf(emptyList())
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        }

    fun setViewingPost(postId: String?) {
        _viewingPostId.value = postId
    }

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun selectCategory(category: String?) {
        _selectedCategory.value = category
    }

    fun dismissError() {
        _errorMessage.value = null
    }

    fun createPost(
        title: String,
        content: String,
        imageUrl: String,
        category: String,
        authorName: String,
        authorPicUri: String
    ) {
        if (_isLoading.value) return
        viewModelScope.launch {
            _isLoading.value = true
            val result = forumRepo.createPost(title, content, imageUrl, category, authorName, authorPicUri)
            result.onFailure { err ->
                _errorMessage.value = err.message ?: "Failed to create post"
            }
            _isLoading.value = false
        }
    }

    fun toggleLike(post: ForumPost) {
        viewModelScope.launch {
            val result = forumRepo.toggleLike(post.id, post.likedByMe)
            result.onFailure { err ->
                _errorMessage.value = err.message ?: "Failed to toggle like"
            }
        }
    }

    fun deletePost(post: ForumPost) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = forumRepo.deletePost(post.id)
            result.onFailure { err ->
                _errorMessage.value = err.message ?: "Failed to delete post"
            }
            _isLoading.value = false
        }
    }

    fun addComment(postId: String, content: String, authorName: String, authorPicUri: String) {
        if (_isLoading.value) return
        viewModelScope.launch {
            _isLoading.value = true
            val result = forumRepo.addComment(postId, content, authorName, authorPicUri)
            result.onFailure { err ->
                _errorMessage.value = err.message ?: "Failed to add comment"
            }
            _isLoading.value = false
        }
    }

    fun deleteComment(postId: String, commentId: String) {
        viewModelScope.launch {
            val result = forumRepo.deleteComment(postId, commentId)
            result.onFailure { err ->
                _errorMessage.value = err.message ?: "Failed to delete comment"
            }
        }
    }

    class Factory(
        private val forumRepo: ForumRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ForumViewModel(forumRepo) as T
        }
    }
}
