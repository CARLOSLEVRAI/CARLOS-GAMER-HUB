package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "articles")
data class ArticleEntity(
    @PrimaryKey val id: String,
    val title: String,
    val summary: String,
    val url: String,
    val sourceName: String,
    val section: String,        // gaming | hardware | crack_watch
    val category: String,       // pc | playstation | xbox | nintendo | steam | epic | industry | nvidia | amd | intel | gpu | cpu | motherboard | ram | storage | laptops | monitors | drivers | peripherals | denuvo | drm | scene | anti_piracy | preservation
    val imageUrl: String?,
    val publishedAt: Long,
    val publishedLabel: String,
    val isBookmarked: Boolean = false,
    val isTrending: Boolean = false,
    val cachedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "deals")
data class DealEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val platform: String,
    val kind: String,           // giveaway | discount | free_to_play
    val imageUrl: String?,
    val originalPrice: String?, // Null when unverified/unavailable
    val salePrice: String?,     // Null when unverified/unavailable
    val savingsPercent: Int?,   // Null when unverified
    val endDateLabel: String?,  // Null when unavailable
    val storeUrl: String,
    val sourceName: String,
    val isBookmarked: Boolean = false,
    val cachedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "games")
data class GameEntity(
    @PrimaryKey val id: String,
    val title: String,
    val shortDescription: String,
    val genre: String,
    val platform: String,
    val publisher: String,
    val developer: String,
    val releaseDate: String,
    val thumbnailUrl: String?,
    val gameUrl: String,
    val minOs: String?,
    val minProcessor: String?,
    val minMemory: String?,
    val minGraphics: String?,
    val minStorage: String?,
    val isFavorite: Boolean = false,
    val sourceName: String = "FreeToGame",
    val cachedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "pc_builds")
data class PcBuildEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val cpuId: String?,
    val gpuId: String?,
    val motherboardId: String?,
    val ramId: String?,
    val storageId: String?,
    val psuId: String?,
    val caseId: String?,
    val coolerId: String?,
    val estimatedWatts: Int,
    val recommendedPsuWatts: Int,
    val isCompatible: Boolean,
    val notes: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "benchmarks")
data class BenchmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val gameName: String,
    val avgFps: Float,
    val minFps: Float,
    val maxFps: Float,
    val resolution: String,
    val graphicsPreset: String,
    val cpuName: String,
    val gpuName: String,
    val notes: String = "",
    val recordedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_setups")
data class UserSetupEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileName: String,
    val cpuId: String?,
    val cpuLabel: String,
    val gpuId: String?,
    val gpuLabel: String,
    val ramGb: Int,
    val ramLabel: String,
    val motherboardLabel: String,
    val storageLabel: String,
    val monitorLabel: String,
    val resolution: String,
    val operatingSystem: String,
    val isActive: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "upgrade_history")
data class UpgradeHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val setupId: Long,
    val componentType: String,
    val previousPart: String,
    val newPart: String,
    val dateMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "recently_viewed")
data class RecentlyViewedEntity(
    @PrimaryKey val itemKey: String,
    val itemType: String,            // article | game | deal
    val itemId: String,
    val title: String,
    val subtitle: String,
    val imageUrl: String?,
    val viewedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "news_sources")
data class NewsSourceEntity(
    @PrimaryKey val id: String,
    val name: String,
    val url: String,
    val section: String,            // gaming | hardware | crack_watch
    val defaultCategory: String,
    val prefiltered: Boolean = false,
    val isEnabled: Boolean = true,
    val feedFormat: String = "unknown", // rss2 | rss1 | atom | unknown
    val lastStatus: String = "pending", // ok | error | disabled | pending
    val lastError: String? = null,
    val statusNote: String? = null,
    val lastSuccessAt: Long = 0L,
    val lastAttemptAt: Long = 0L,
    val articleCount: Int = 0,
    val latencyMs: Long = 0L
)

@Entity(tableName = "search_history")
data class SearchHistoryEntity(
    @PrimaryKey val query: String,
    val searchedAt: Long = System.currentTimeMillis()
)
