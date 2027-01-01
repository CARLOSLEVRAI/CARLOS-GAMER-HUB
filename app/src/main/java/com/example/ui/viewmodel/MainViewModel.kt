package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.ArticleEntity
import com.example.data.local.DealEntity
import com.example.data.local.GameEntity
import com.example.data.local.NewsSourceEntity
import com.example.data.local.PreferencesRepository
import com.example.data.local.RecentlyViewedEntity
import com.example.data.local.SearchHistoryEntity
import com.example.data.model.UserPreferences
import com.example.data.repository.ContentRepository
import com.example.data.repository.NetworkMonitor
import com.example.data.repository.RefreshOutcome
import com.example.data.repository.SourceFetchReport
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class GlobalSearchResults(
    val query: String = "",
    val gamingArticles: List<ArticleEntity> = emptyList(),
    val hardwareArticles: List<ArticleEntity> = emptyList(),
    val crackWatchArticles: List<ArticleEntity> = emptyList(),
    val games: List<GameEntity> = emptyList(),
    val deals: List<DealEntity> = emptyList()
) {
    val totalCount: Int
        get() = gamingArticles.size + hardwareArticles.size + crackWatchArticles.size + games.size + deals.size

    val isEmpty: Boolean
        get() = totalCount == 0
}

class MainViewModel(
    private val contentRepo: ContentRepository,
    private val prefsRepo: PreferencesRepository,
    networkMonitor: NetworkMonitor
) : ViewModel() {

    val preferences: StateFlow<UserPreferences> = prefsRepo.preferences
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserPreferences())

    val isOnline: StateFlow<Boolean> = networkMonitor.isOnline

    val allArticles: StateFlow<List<ArticleEntity>> = contentRepo.allArticles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val gamingNews: StateFlow<List<ArticleEntity>> = contentRepo.gamingNews
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val hardwareNews: StateFlow<List<ArticleEntity>> = contentRepo.hardwareNews
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val crackWatchNews: StateFlow<List<ArticleEntity>> = contentRepo.crackWatchNews
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarkedArticles: StateFlow<List<ArticleEntity>> = contentRepo.bookmarkedArticles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val deals: StateFlow<List<DealEntity>> = contentRepo.allDeals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarkedDeals: StateFlow<List<DealEntity>> = contentRepo.bookmarkedDeals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val games: StateFlow<List<GameEntity>> = contentRepo.allGames
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteGames: StateFlow<List<GameEntity>> = contentRepo.favoriteGames
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentlyViewed: StateFlow<List<RecentlyViewedEntity>> = contentRepo.recentlyViewed
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val newsSources: StateFlow<List<NewsSourceEntity>> = contentRepo.newsSources
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val searchHistory: StateFlow<List<SearchHistoryEntity>> = contentRepo.searchHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _testingSourceId = MutableStateFlow<String?>(null)
    val testingSourceId: StateFlow<String?> = _testingSourceId.asStateFlow()

    private val _sourceTestReport = MutableStateFlow<SourceFetchReport?>(null)
    val sourceTestReport: StateFlow<SourceFetchReport?> = _sourceTestReport.asStateFlow()

    private val _lastSyncMessage = MutableStateFlow<RefreshOutcome?>(null)
    val lastSyncMessage: StateFlow<RefreshOutcome?> = _lastSyncMessage.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val globalSearchResults: StateFlow<GlobalSearchResults> = combine(
        _searchQuery,
        allArticles,
        games,
        deals
    ) { q, articles, gameList, dealList ->
        val trimmed = q.trim()
        if (trimmed.isBlank()) {
            GlobalSearchResults(query = "")
        } else {
            val lower = trimmed.lowercase()
            GlobalSearchResults(
                query = trimmed,
                gamingArticles = articles.filter {
                    it.section == "gaming" &&
                        (it.title.lowercase().contains(lower) || it.summary.lowercase().contains(lower) || it.sourceName.lowercase().contains(lower))
                },
                hardwareArticles = articles.filter {
                    it.section == "hardware" &&
                        (it.title.lowercase().contains(lower) || it.summary.lowercase().contains(lower) || it.sourceName.lowercase().contains(lower))
                },
                crackWatchArticles = articles.filter {
                    it.section == "crack_watch" &&
                        (it.title.lowercase().contains(lower) || it.summary.lowercase().contains(lower) || it.sourceName.lowercase().contains(lower))
                },
                games = gameList.filter {
                    it.title.lowercase().contains(lower) || it.genre.lowercase().contains(lower) ||
                        it.developer.lowercase().contains(lower) || it.publisher.lowercase().contains(lower)
                },
                deals = dealList.filter {
                    it.title.lowercase().contains(lower) || it.platform.lowercase().contains(lower) ||
                        it.sourceName.lowercase().contains(lower)
                }
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GlobalSearchResults())

    private var initialFetchTriggered = false

    fun triggerInitialRefreshIfOnline() {
        if (initialFetchTriggered) return
        initialFetchTriggered = true
        viewModelScope.launch {
            contentRepo.ensureSourcesSeeded()
            if (isOnline.value) {
                refreshAll()
            }
        }
    }

    fun refreshAll() {
        if (_isRefreshing.value) return
        viewModelScope.launch {
            _isRefreshing.value = true
            _lastSyncMessage.value = contentRepo.refreshAll()
            _isRefreshing.value = false
        }
    }

    fun refreshGamingNews() {
        if (_isRefreshing.value) return
        viewModelScope.launch {
            _isRefreshing.value = true
            _lastSyncMessage.value = contentRepo.refreshGamingNews()
            _isRefreshing.value = false
        }
    }

    fun refreshHardwareNews() {
        if (_isRefreshing.value) return
        viewModelScope.launch {
            _isRefreshing.value = true
            _lastSyncMessage.value = contentRepo.refreshHardwareNews()
            _isRefreshing.value = false
        }
    }

    fun refreshCrackWatch() {
        if (_isRefreshing.value) return
        viewModelScope.launch {
            _isRefreshing.value = true
            _lastSyncMessage.value = contentRepo.refreshCrackWatch()
            _isRefreshing.value = false
        }
    }

    fun refreshDeals() {
        if (_isRefreshing.value) return
        viewModelScope.launch {
            _isRefreshing.value = true
            _lastSyncMessage.value = contentRepo.refreshDeals()
            _isRefreshing.value = false
        }
    }

    fun refreshGames() {
        if (_isRefreshing.value) return
        viewModelScope.launch {
            _isRefreshing.value = true
            _lastSyncMessage.value = contentRepo.refreshGames()
            _isRefreshing.value = false
        }
    }

    fun retryFailedSources() {
        if (_isRefreshing.value) return
        viewModelScope.launch {
            _isRefreshing.value = true
            _lastSyncMessage.value = contentRepo.retryFailedSources()
            _isRefreshing.value = false
        }
    }

    fun testSource(sourceId: String) {
        if (_testingSourceId.value != null) return
        viewModelScope.launch {
            _testingSourceId.value = sourceId
            _sourceTestReport.value = contentRepo.testSource(sourceId)
            _testingSourceId.value = null
        }
    }

    fun setSourceEnabled(sourceId: String, enabled: Boolean) {
        viewModelScope.launch {
            contentRepo.setSourceEnabled(sourceId, enabled)
        }
    }

    fun dismissSourceTestReport() {
        _sourceTestReport.value = null
    }

    fun dismissSyncMessage() {
        _lastSyncMessage.value = null
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun commitSearchQuery(query: String) {
        viewModelScope.launch { contentRepo.saveSearchQuery(query) }
    }

    fun deleteSearchHistoryItem(query: String) {
        viewModelScope.launch { contentRepo.deleteSearchQuery(query) }
    }

    fun clearSearchHistory() {
        viewModelScope.launch { contentRepo.clearSearchHistory() }
    }

    fun toggleArticleBookmark(article: ArticleEntity) {
        viewModelScope.launch {
            contentRepo.toggleArticleBookmark(article.id, article.isBookmarked)
        }
    }

    fun toggleDealBookmark(deal: DealEntity) {
        viewModelScope.launch {
            contentRepo.toggleDealBookmark(deal.id, deal.isBookmarked)
        }
    }

    fun toggleGameFavorite(game: GameEntity) {
        viewModelScope.launch {
            contentRepo.toggleGameFavorite(game.id, game.isFavorite)
        }
    }

    fun recordViewedArticle(article: ArticleEntity) {
        viewModelScope.launch { contentRepo.recordViewedArticle(article) }
    }

    fun recordViewedDeal(deal: DealEntity) {
        viewModelScope.launch { contentRepo.recordViewedDeal(deal) }
    }

    fun recordViewedGame(game: GameEntity) {
        viewModelScope.launch { contentRepo.recordViewedGame(game) }
    }

    fun loadGameDetails(gameId: String, onLoaded: (GameEntity?) -> Unit) {
        viewModelScope.launch {
            onLoaded(contentRepo.fetchGameDetailIfNeeded(gameId))
        }
    }

    fun setLanguage(code: String) {
        viewModelScope.launch { prefsRepo.setLanguage(code) }
    }

    fun setOledBlack(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setOledBlack(enabled) }
    }

    fun setNotifyGaming(enabled: Boolean) = viewModelScope.launch { prefsRepo.setNotifyGaming(enabled) }
    fun setNotifyHardware(enabled: Boolean) = viewModelScope.launch { prefsRepo.setNotifyHardware(enabled) }
    fun setNotifyFreeGames(enabled: Boolean) = viewModelScope.launch { prefsRepo.setNotifyFreeGames(enabled) }
    fun setNotifyDeals(enabled: Boolean) = viewModelScope.launch { prefsRepo.setNotifyDeals(enabled) }
    fun setNotifyCrackWatch(enabled: Boolean) = viewModelScope.launch { prefsRepo.setNotifyCrackWatch(enabled) }

    fun clearCache() {
        viewModelScope.launch { contentRepo.clearCache() }
    }

    // Profile management
    fun setDisplayName(name: String) {
        viewModelScope.launch { prefsRepo.setDisplayName(name) }
    }

    fun setBio(bio: String) {
        viewModelScope.launch { prefsRepo.setBio(bio) }
    }

    fun setProfilePicUri(uri: String) {
        viewModelScope.launch { prefsRepo.setProfilePicUri(uri) }
    }

    class Factory(
        private val contentRepo: ContentRepository,
        private val prefsRepo: PreferencesRepository,
        private val networkMonitor: NetworkMonitor
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(contentRepo, prefsRepo, networkMonitor) as T
        }
    }
}
