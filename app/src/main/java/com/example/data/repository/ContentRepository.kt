package com.example.data.repository

import com.example.data.local.ArticleDao
import com.example.data.local.ArticleEntity
import com.example.data.local.DealDao
import com.example.data.local.DealEntity
import com.example.data.local.GameDao
import com.example.data.local.GameEntity
import com.example.data.local.PreferencesRepository
import com.example.data.local.RecentlyViewedDao
import com.example.data.local.RecentlyViewedEntity
import com.example.data.model.DealKind
import com.example.data.model.FeedSection
import com.example.data.remote.CheapSharkApi
import com.example.data.remote.FeedSources
import com.example.data.remote.FreeToGameApi
import com.example.data.remote.GamerPowerApi
import com.example.data.remote.RssFeedSource
import com.example.data.remote.RssParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.Locale

data class RefreshOutcome(
    val succeededCount: Int,
    val failedSources: List<String>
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

    suspend fun refreshAll(): RefreshOutcome = withContext(Dispatchers.IO) {
        coroutineScope {
            val gaming = async { refreshSection(FeedSection.GAMING, FeedSources.gamingFeeds) }
            val hardware = async { refreshSection(FeedSection.HARDWARE, FeedSources.hardwareFeeds) }
            val crack = async { refreshSection(FeedSection.CRACK_WATCH, FeedSources.crackWatchSourceFeeds) }
            val deals = async { refreshDeals() }
            val games = async { refreshGames() }
            val all = listOf(gaming.await(), hardware.await(), crack.await(), deals.await(), games.await())
            RefreshOutcome(
                succeededCount = all.sumOf { it.succeededCount },
                failedSources = all.flatMap { it.failedSources }
            )
        }
    }

    suspend fun refreshGamingNews(): RefreshOutcome = refreshSection(FeedSection.GAMING, FeedSources.gamingFeeds)
    suspend fun refreshHardwareNews(): RefreshOutcome = refreshSection(FeedSection.HARDWARE, FeedSources.hardwareFeeds)
    suspend fun refreshCrackWatch(): RefreshOutcome = refreshSection(FeedSection.CRACK_WATCH, FeedSources.crackWatchSourceFeeds)

    private suspend fun refreshSection(section: FeedSection, sources: List<RssFeedSource>): RefreshOutcome =
        withContext(Dispatchers.IO) {
            val bookmarkedIds = articleDao.getBookmarkedIds().toSet()
            val failed = mutableListOf<String>()
            val collected = coroutineScope {
                sources.map { source ->
                    async {
                        try {
                            val req = Request.Builder()
                                .url(source.url)
                                .header("User-Agent", "CarlosGamerHub/1.0 (+Android RSS Reader)")
                                .build()
                            val body = okHttpClient.newCall(req).execute().use { response ->
                                if (!response.isSuccessful) null else response.body?.string()
                            }
                            if (body.isNullOrBlank()) {
                                synchronized(failed) { failed.add(source.name) }
                                emptyList()
                            } else {
                                RssParser.parse(body, source, bookmarkedIds)
                            }
                        } catch (_: Exception) {
                            synchronized(failed) { failed.add(source.name) }
                            emptyList()
                        }
                    }
                }.awaitAll().flatten()
            }

            // Deduplicate by URL/ID and keep newest
            val deduped = collected.distinctBy { it.id }.sortedByDescending { it.publishedAt }
            if (deduped.isNotEmpty()) {
                articleDao.upsertAll(deduped)
                val now = System.currentTimeMillis()
                when (section) {
                    FeedSection.GAMING -> prefsRepo.updateLastSync(news = now)
                    FeedSection.HARDWARE -> prefsRepo.updateLastSync(hardware = now)
                    FeedSection.CRACK_WATCH -> prefsRepo.updateLastSync(news = now)
                }
            }
            RefreshOutcome(
                succeededCount = sources.size - failed.size,
                failedSources = failed
            )
        }

    suspend fun refreshDeals(): RefreshOutcome = withContext(Dispatchers.IO) {
        val bookmarkedIds = dealDao.getBookmarkedIds().toSet()
        val failed = mutableListOf<String>()
        val items = mutableListOf<DealEntity>()

        // 1. GamerPower giveaways (Epic, Steam, GOG, PC)
        try {
            val giveaways = gamerPowerApi.getGiveaways(type = "game").take(25)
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

        // 2. CheapShark verified PC store discounts
        try {
            val deals = cheapSharkApi.getDeals(pageSize = 24, onSale = 1)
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
                        endDateLabel = null, // CheapShark does not report expiration dates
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
            val games = freeToGameApi.getGames(platform = "pc", sortBy = "popularity").take(60)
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
                // Also mirror top 12 permanent Free-to-Play games into Deals under FREE_TO_PLAY
                val dealBookmarked = dealDao.getBookmarkedIds().toSet()
                val f2pDeals = entities.take(12).map { g ->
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

    suspend fun clearCache() = withContext(Dispatchers.IO) {
        articleDao.clearNonBookmarked()
        dealDao.clearNonBookmarked()
        gameDao.clearNonFavorites()
        recentlyViewedDao.clearAll()
        prefsRepo.updateLastSync(news = 0L, hardware = 0L, deals = 0L, games = 0L)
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

    fun matchesCrackCategory(article: ArticleEntity, filter: String): Boolean {
        if (filter == "all") return true
        val status = RssParser.inferCrackStatusFromHeadline(article.title, article.summary).value
        return article.category.lowercase(Locale.US) == filter || status == filter
    }
}
