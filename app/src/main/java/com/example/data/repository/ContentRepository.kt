package com.example.data.repository

import com.example.data.local.ArticleDao
import com.example.data.local.ArticleEntity
import com.example.data.local.DealDao
import com.example.data.local.DealEntity
import com.example.data.local.GameDao
import com.example.data.local.GameEntity
import com.example.data.local.NewsSourceDao
import com.example.data.local.NewsSourceEntity
import com.example.data.local.PreferencesRepository
import com.example.data.local.RecentlyViewedDao
import com.example.data.local.RecentlyViewedEntity
import com.example.data.local.SearchHistoryDao
import com.example.data.local.SearchHistoryEntity
import com.example.data.model.DealKind
import com.example.data.model.FeedSection
import com.example.data.remote.CheapSharkApi
import com.example.data.remote.FeedSources
import com.example.data.remote.FreeToGameApi
import com.example.data.remote.GamerPowerApi
import com.example.data.remote.RssFeedSource
import com.example.data.remote.RssParser
import com.example.data.remote.toFeedSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.Locale

data class RefreshOutcome(
    val succeededCount: Int,
    val failedSources: List<String>
)

data class SourceFetchReport(
    val sourceId: String,
    val sourceName: String,
    val ok: Boolean,
    val articleCount: Int,
    val format: String,
    val latencyMs: Long,
    val error: String?
)

class ContentRepository(
    private val okHttpClient: OkHttpClient,
    private val gamerPowerApi: GamerPowerApi,
    private val cheapSharkApi: CheapSharkApi,
    private val freeToGameApi: FreeToGameApi,
    private val articleDao: ArticleDao,
    private val dealDao: DealDao,
    private val gameDao: GameDao,
    private val recentlyViewedDao: RecentlyViewedDao,
    private val newsSourceDao: NewsSourceDao,
    private val searchHistoryDao: SearchHistoryDao,
    private val prefsRepo: PreferencesRepository
) {
    val allArticles: Flow<List<ArticleEntity>> = articleDao.observeAll()
    val gamingNews: Flow<List<ArticleEntity>> = articleDao.observeBySection(FeedSection.GAMING.value)
    val hardwareNews: Flow<List<ArticleEntity>> = articleDao.observeBySection(FeedSection.HARDWARE.value)
    val crackWatchNews: Flow<List<ArticleEntity>> = articleDao.observeBySection(FeedSection.CRACK_WATCH.value)
    val bookmarkedArticles: Flow<List<ArticleEntity>> = articleDao.observeBookmarked()

    val allDeals: Flow<List<DealEntity>> = dealDao.observeAll()
    val bookmarkedDeals: Flow<List<DealEntity>> = dealDao.observeBookmarked()

    val allGames: Flow<List<GameEntity>> = gameDao.observeAll()
    val favoriteGames: Flow<List<GameEntity>> = gameDao.observeFavorites()

    val recentlyViewed: Flow<List<RecentlyViewedEntity>> = recentlyViewedDao.observeRecent()
    val newsSources: Flow<List<NewsSourceEntity>> = newsSourceDao.observeAll()
    val searchHistory: Flow<List<SearchHistoryEntity>> = searchHistoryDao.observeRecent()

    // Bound concurrent RSS fetches to avoid memory spikes on large XML feeds (e.g. PC Gamer 5MB).
    private val fetchSemaphore = Semaphore(5)

    suspend fun ensureSourcesSeeded() = withContext(Dispatchers.IO) {
        newsSourceDao.insertIgnore(FeedSources.allSources.map { it.toEntity() })
    }

    suspend fun refreshAll(): RefreshOutcome = withContext(Dispatchers.IO) {
        ensureSourcesSeeded()
        coroutineScope {
            val gaming = async { refreshSection(FeedSection.GAMING) }
            val hardware = async { refreshSection(FeedSection.HARDWARE) }
            val crack = async { refreshSection(FeedSection.CRACK_WATCH) }
            val deals = async { refreshDeals() }
            val games = async { refreshGames() }
            val all = listOf(gaming.await(), hardware.await(), crack.await(), deals.await(), games.await())
            RefreshOutcome(
                succeededCount = all.sumOf { it.succeededCount },
                failedSources = all.flatMap { it.failedSources }
            )
        }
    }

    suspend fun refreshGamingNews(): RefreshOutcome = refreshSection(FeedSection.GAMING)
    suspend fun refreshHardwareNews(): RefreshOutcome = refreshSection(FeedSection.HARDWARE)
    suspend fun refreshCrackWatch(): RefreshOutcome = refreshSection(FeedSection.CRACK_WATCH)

    suspend fun retryFailedSources(): RefreshOutcome = withContext(Dispatchers.IO) {
        ensureSourcesSeeded()
        val failed = newsSourceDao.getFailedEnabled()
        if (failed.isEmpty()) return@withContext RefreshOutcome(0, emptyList())
        val bookmarkedIds = articleDao.getBookmarkedIds().toSet()
        val failedNames = mutableListOf<String>()
        var okCount = 0
        val collected = coroutineScope {
            failed.map { entity ->
                async {
                    val (articles, report) = fetchAndTrackSource(entity.toFeedSource(), bookmarkedIds)
                    if (report.ok) okCount++ else synchronized(failedNames) { failedNames.add(report.sourceName) }
                    articles
                }
            }.awaitAll().flatten()
        }
        if (collected.isNotEmpty()) {
            articleDao.upsertAll(collected.distinctBy { it.id }.sortedByDescending { it.publishedAt })
        }
        RefreshOutcome(okCount, failedNames)
    }

    suspend fun testSource(sourceId: String): SourceFetchReport = withContext(Dispatchers.IO) {
        ensureSourcesSeeded()
        val entity = newsSourceDao.getById(sourceId)
            ?: return@withContext SourceFetchReport(sourceId, sourceId, false, 0, "unknown", 0L, "Source not found")
        val bookmarkedIds = articleDao.getBookmarkedIds().toSet()
        val (articles, report) = fetchAndTrackSource(entity.toFeedSource(), bookmarkedIds)
        if (articles.isNotEmpty()) {
            articleDao.upsertAll(articles)
            val now = System.currentTimeMillis()
            when (entity.section) {
                FeedSection.GAMING.value -> prefsRepo.updateLastSync(news = now)
                FeedSection.HARDWARE.value -> prefsRepo.updateLastSync(hardware = now)
                FeedSection.CRACK_WATCH.value -> prefsRepo.updateLastSync(crack = now)
            }
        }
        report
    }

    suspend fun setSourceEnabled(sourceId: String, enabled: Boolean) = withContext(Dispatchers.IO) {
        newsSourceDao.setEnabled(sourceId, enabled)
    }

    private suspend fun refreshSection(section: FeedSection): RefreshOutcome =
        withContext(Dispatchers.IO) {
            ensureSourcesSeeded()
            val enabledEntities = newsSourceDao.getEnabledBySection(section.value)
            val sources = enabledEntities.map { it.toFeedSource() }
            if (sources.isEmpty()) return@withContext RefreshOutcome(0, emptyList())

            val bookmarkedIds = articleDao.getBookmarkedIds().toSet()
            val failed = mutableListOf<String>()
            var okCount = 0
            val collected = coroutineScope {
                sources.map { source ->
                    async {
                        val (articles, report) = fetchAndTrackSource(source, bookmarkedIds)
                        if (report.ok) {
                            synchronized(failed) { okCount++ }
                        } else {
                            synchronized(failed) { failed.add(source.name) }
                        }
                        articles
                    }
                }.awaitAll().flatten()
            }

            // Deduplicate by canonical ID & sorted newest first
            val deduped = collected.distinctBy { it.id }.sortedByDescending { it.publishedAt }
            if (deduped.isNotEmpty()) {
                articleDao.upsertAll(deduped)
                val now = System.currentTimeMillis()
                when (section) {
                    FeedSection.GAMING -> prefsRepo.updateLastSync(news = now)
                    FeedSection.HARDWARE -> prefsRepo.updateLastSync(hardware = now)
                    FeedSection.CRACK_WATCH -> prefsRepo.updateLastSync(crack = now)
                }
            }
            RefreshOutcome(succeededCount = okCount, failedSources = failed)
        }

    private suspend fun fetchAndTrackSource(
        source: RssFeedSource,
        bookmarkedIds: Set<String>
    ): Pair<List<ArticleEntity>, SourceFetchReport> = fetchSemaphore.withPermit {
        val startMs = System.currentTimeMillis()
        var lastErr: String? = null
        var attempt = 0

        while (attempt < 2) {
            attempt++
            try {
                val req = Request.Builder()
                    .url(source.url)
                    .header("User-Agent", USER_AGENT)
                    .header("Accept", "application/rss+xml, application/atom+xml, application/xml, text/xml;q=0.9, */*;q=0.5")
                    .build()

                okHttpClient.newCall(req).execute().use { response ->
                    val latency = System.currentTimeMillis() - startMs
                    if (!response.isSuccessful) {
                        lastErr = "HTTP ${response.code} ${response.message.ifBlank { "" }}".trim()
                        if (response.code in 500..599 && attempt < 2) {
                            delay(450)
                            return@use
                        }
                        newsSourceDao.updateFetchResult(
                            id = source.id,
                            status = "error",
                            error = lastErr,
                            format = "unknown",
                            attemptAt = System.currentTimeMillis(),
                            articleCount = 0,
                            latencyMs = latency
                        )
                        return Pair(emptyList(), SourceFetchReport(source.id, source.name, false, 0, "unknown", latency, lastErr))
                    }

                    val body = response.body
                    val contentType = response.header("Content-Type").orEmpty().lowercase(Locale.US)
                    if (body == null) {
                        lastErr = "Empty response body"
                        newsSourceDao.updateFetchResult(source.id, "error", lastErr, "unknown", System.currentTimeMillis(), 0, latency)
                        return Pair(emptyList(), SourceFetchReport(source.id, source.name, false, 0, "unknown", latency, lastErr))
                    }
                    if (contentType.contains("text/html") && !contentType.contains("xml")) {
                        lastErr = "Returned HTML page instead of RSS/Atom XML"
                        newsSourceDao.updateFetchResult(source.id, "error", lastErr, "html", System.currentTimeMillis(), 0, latency)
                        return Pair(emptyList(), SourceFetchReport(source.id, source.name, false, 0, "html", latency, lastErr))
                    }

                    val parsed = RssParser.parseStreamWithMeta(body.byteStream(), source, bookmarkedIds)
                    val endLatency = System.currentTimeMillis() - startMs
                    val status = when {
                        parsed.format == "unknown" && parsed.articles.isEmpty() -> "error"
                        else -> "ok"
                    }
                    val errText = when {
                        status == "error" -> parsed.warning ?: "Unrecognized feed format"
                        parsed.warning != null -> "Partial parse: ${parsed.warning}"
                        else -> null
                    }

                    newsSourceDao.updateFetchResult(
                        id = source.id,
                        status = status,
                        error = errText,
                        format = parsed.format,
                        attemptAt = System.currentTimeMillis(),
                        articleCount = parsed.articles.size,
                        latencyMs = endLatency
                    )
                    return Pair(
                        parsed.articles,
                        SourceFetchReport(source.id, source.name, status == "ok", parsed.articles.size, parsed.format, endLatency, errText)
                    )
                }
            } catch (ex: IOException) {
                lastErr = ex.message?.take(120) ?: ex.javaClass.simpleName
                if (attempt < 2) delay(450)
            } catch (ex: Exception) {
                lastErr = ex.message?.take(120) ?: ex.javaClass.simpleName
                break
            }
        }

        val latency = System.currentTimeMillis() - startMs
        newsSourceDao.updateFetchResult(
            id = source.id,
            status = "error",
            error = lastErr ?: "Network error",
            format = "unknown",
            attemptAt = System.currentTimeMillis(),
            articleCount = 0,
            latencyMs = latency
        )
        Pair(emptyList(), SourceFetchReport(source.id, source.name, false, 0, "unknown", latency, lastErr))
    }

    suspend fun refreshDeals(): RefreshOutcome = withContext(Dispatchers.IO) {
        val bookmarkedIds = dealDao.getBookmarkedIds().toSet()
        val failed = mutableListOf<String>()
        val items = mutableListOf<DealEntity>()

        try {
            val giveaways = gamerPowerApi.getGiveaways(type = "game").take(30)
            giveaways.forEach { dto ->
                val url = dto.openGiveawayUrl ?: dto.gamerPowerUrl ?: return@forEach
                if (!url.startsWith("http")) return@forEach
                val id = "gp_${dto.id}"
                val rawWorth = dto.worth?.takeIf { it.isNotBlank() && it != "N/A" }
                val rawEnd = dto.endDate?.takeIf { it.isNotBlank() && it != "N/A" }
                items.add(
                    DealEntity(
                        id = id,
                        title = dto.title.trim(),
                        description = dto.description?.trim().orEmpty(),
                        platform = dto.platforms?.trim().orEmpty().ifBlank { "PC" },
                        kind = DealKind.GIVEAWAY.value,
                        imageUrl = dto.thumbnail?.replaceFirst("http://", "https://"),
                        originalPrice = rawWorth,
                        salePrice = "FREE",
                        savingsPercent = 100,
                        endDateLabel = rawEnd,
                        storeUrl = url,
                        sourceName = "GamerPower",
                        isBookmarked = id in bookmarkedIds
                    )
                )
            }
        } catch (_: Exception) {
            failed.add("GamerPower")
        }

        try {
            val deals = cheapSharkApi.getDeals(pageSize = 30, onSale = 1)
            deals.forEach { dto ->
                val id = "cs_${dto.dealId.take(24)}"
                val savings = dto.savings?.toFloatOrNull()?.toInt()
                val storeLabel = cheapSharkStoreName(dto.storeId)
                val redirectUrl = "https://www.cheapshark.com/redirect?dealID=${dto.dealId}"
                items.add(
                    DealEntity(
                        id = id,
                        title = dto.title.trim(),
                        description = "",
                        platform = storeLabel,
                        kind = DealKind.DISCOUNT.value,
                        imageUrl = dto.thumb?.replaceFirst("http://", "https://"),
                        originalPrice = dto.normalPrice?.let { "$$it" },
                        salePrice = dto.salePrice?.let { "$$it" },
                        savingsPercent = savings,
                        endDateLabel = null,
                        storeUrl = redirectUrl,
                        sourceName = "CheapShark ($storeLabel)",
                        isBookmarked = id in bookmarkedIds
                    )
                )
            }
        } catch (_: Exception) {
            failed.add("CheapShark")
        }

        if (items.isNotEmpty()) {
            dealDao.upsertAll(items)
            prefsRepo.updateLastSync(deals = System.currentTimeMillis())
        }
        RefreshOutcome(succeededCount = 2 - failed.size, failedSources = failed)
    }

    suspend fun refreshGames(): RefreshOutcome = withContext(Dispatchers.IO) {
        val favIds = gameDao.getFavoriteIds().toSet()
        try {
            val games = freeToGameApi.getGames(platform = "pc", sortBy = "popularity").take(72)
            val entities = games.map { dto ->
                val id = "ftg_${dto.id}"
                GameEntity(
                    id = id,
                    title = dto.title.trim(),
                    shortDescription = dto.shortDescription?.trim().orEmpty(),
                    genre = dto.genre?.trim().orEmpty().ifBlank { "PC" },
                    platform = dto.platform?.trim().orEmpty().ifBlank { "PC (Windows)" },
                    publisher = dto.publisher?.trim().orEmpty(),
                    developer = dto.developer?.trim().orEmpty(),
                    releaseDate = dto.releaseDate?.trim().orEmpty(),
                    thumbnailUrl = dto.thumbnail?.replaceFirst("http://", "https://"),
                    gameUrl = dto.gameUrl?.takeIf { it.startsWith("http") } ?: "",
                    minOs = null,
                    minProcessor = null,
                    minMemory = null,
                    minGraphics = null,
                    minStorage = null,
                    isFavorite = id in favIds,
                    sourceName = "FreeToGame"
                )
            }
            if (entities.isNotEmpty()) {
                gameDao.upsertAll(entities)
                val dealBookmarked = dealDao.getBookmarkedIds().toSet()
                val f2pDeals = entities.take(16).map { g ->
                    val did = "f2p_${g.id}"
                    DealEntity(
                        id = did,
                        title = g.title,
                        description = g.shortDescription,
                        platform = g.platform,
                        kind = DealKind.FREE_TO_PLAY.value,
                        imageUrl = g.thumbnailUrl,
                        originalPrice = null,
                        salePrice = "FREE",
                        savingsPercent = null,
                        endDateLabel = null,
                        storeUrl = g.gameUrl,
                        sourceName = "FreeToGame",
                        isBookmarked = did in dealBookmarked
                    )
                }
                dealDao.upsertAll(f2pDeals)
                prefsRepo.updateLastSync(games = System.currentTimeMillis())
            }
            RefreshOutcome(succeededCount = 1, failedSources = emptyList())
        } catch (_: Exception) {
            RefreshOutcome(succeededCount = 0, failedSources = listOf("FreeToGame"))
        }
    }

    suspend fun fetchGameDetailIfNeeded(gameId: String): GameEntity? = withContext(Dispatchers.IO) {
        val current = gameDao.getById(gameId)
        val numericId = gameId.removePrefix("ftg_").toLongOrNull() ?: return@withContext current
        if (current != null && !current.minOs.isNullOrBlank()) return@withContext current
        try {
            val detail = freeToGameApi.getGameDetail(numericId)
            val req = detail.minimumSystemRequirements
            val updated = (current ?: GameEntity(
                id = gameId,
                title = detail.title,
                shortDescription = detail.shortDescription.orEmpty(),
                genre = detail.genre.orEmpty(),
                platform = detail.platform.orEmpty(),
                publisher = detail.publisher.orEmpty(),
                developer = detail.developer.orEmpty(),
                releaseDate = detail.releaseDate.orEmpty(),
                thumbnailUrl = detail.thumbnail?.replaceFirst("http://", "https://"),
                gameUrl = detail.gameUrl.orEmpty(),
                minOs = null,
                minProcessor = null,
                minMemory = null,
                minGraphics = null,
                minStorage = null
            )).copy(
                shortDescription = detail.description?.replace(Regex("<[^>]+>"), " ")?.trim()?.take(900)
                    ?: detail.shortDescription.orEmpty(),
                minOs = req?.os?.takeIf { it.isNotBlank() },
                minProcessor = req?.processor?.takeIf { it.isNotBlank() },
                minMemory = req?.memory?.takeIf { it.isNotBlank() },
                minGraphics = req?.graphics?.takeIf { it.isNotBlank() },
                minStorage = req?.storage?.takeIf { it.isNotBlank() }
            )
            gameDao.upsert(updated)
            updated
        } catch (_: Exception) {
            current
        }
    }

    suspend fun toggleArticleBookmark(id: String, current: Boolean) = articleDao.setBookmarked(id, !current)
    suspend fun toggleDealBookmark(id: String, current: Boolean) = dealDao.setBookmarked(id, !current)
    suspend fun toggleGameFavorite(id: String, current: Boolean) = gameDao.setFavorite(id, !current)

    suspend fun recordViewedArticle(article: ArticleEntity) {
        recentlyViewedDao.upsert(
            RecentlyViewedEntity(
                itemKey = "article:${article.id}",
                itemType = "article",
                itemId = article.id,
                title = article.title,
                subtitle = article.sourceName,
                imageUrl = article.imageUrl
            )
        )
    }

    suspend fun recordViewedGame(game: GameEntity) {
        recentlyViewedDao.upsert(
            RecentlyViewedEntity(
                itemKey = "game:${game.id}",
                itemType = "game",
                itemId = game.id,
                title = game.title,
                subtitle = game.genre,
                imageUrl = game.thumbnailUrl
            )
        )
    }

    suspend fun recordViewedDeal(deal: DealEntity) {
        recentlyViewedDao.upsert(
            RecentlyViewedEntity(
                itemKey = "deal:${deal.id}",
                itemType = "deal",
                itemId = deal.id,
                title = deal.title,
                subtitle = deal.platform,
                imageUrl = deal.imageUrl
            )
        )
    }

    suspend fun saveSearchQuery(query: String) {
        val trimmed = query.trim()
        if (trimmed.length >= 2) {
            searchHistoryDao.upsert(SearchHistoryEntity(query = trimmed, searchedAt = System.currentTimeMillis()))
        }
    }

    suspend fun deleteSearchQuery(query: String) = searchHistoryDao.delete(query)
    suspend fun clearSearchHistory() = searchHistoryDao.clearAll()

    suspend fun clearCache() = withContext(Dispatchers.IO) {
        articleDao.clearNonBookmarked()
        dealDao.clearNonBookmarked()
        gameDao.clearNonFavorites()
        recentlyViewedDao.clearAll()
        prefsRepo.updateLastSync(news = 0L, hardware = 0L, crack = 0L, deals = 0L, games = 0L)
    }

    private fun cheapSharkStoreName(storeId: String?): String = when (storeId) {
        "1" -> "Steam"
        "7" -> "GOG"
        "11" -> "Humble Store"
        "15" -> "Fanatical"
        "23" -> "GameBillet"
        "25" -> "Epic Games"
        "27" -> "Gamesplanet"
        "29" -> "2Game"
        "3" -> "GreenManGaming"
        else -> "PC Store"
    }

    companion object {
        private const val USER_AGENT = "CarlosGamerHub/1.2 (+Android RSS Reader)"
    }
}
