package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Query

// 1. GamerPower API (Free, public, no API key required) - Epic/Steam/PC Giveaways
@JsonClass(generateAdapter = true)
data class GamerPowerGiveawayDto(
    @Json(name = "id") val id: Long,
    @Json(name = "title") val title: String,
    @Json(name = "worth") val worth: String? = null,
    @Json(name = "thumbnail") val thumbnail: String? = null,
    @Json(name = "description") val description: String? = null,
    @Json(name = "open_giveaway_url") val openGiveawayUrl: String? = null,
    @Json(name = "gamerpower_url") val gamerPowerUrl: String? = null,
    @Json(name = "type") val type: String? = null,
    @Json(name = "platforms") val platforms: String? = null,
    @Json(name = "end_date") val endDate: String? = null,
    @Json(name = "status") val status: String? = null
)

interface GamerPowerApi {
    @GET("giveaways")
    suspend fun getGiveaways(
        @Query("platform") platform: String? = null,
        @Query("type") type: String = "game"
    ): List<GamerPowerGiveawayDto>
}

// 2. CheapShark API (Free, public, no API key required) - Verified Steam/PC Discounts
@JsonClass(generateAdapter = true)
data class CheapSharkDealDto(
    @Json(name = "internalName") val internalName: String? = null,
    @Json(name = "title") val title: String,
    @Json(name = "dealID") val dealId: String,
    @Json(name = "storeID") val storeId: String? = null,
    @Json(name = "salePrice") val salePrice: String? = null,
    @Json(name = "normalPrice") val normalPrice: String? = null,
    @Json(name = "isOnSale") val isOnSale: String? = null,
    @Json(name = "savings") val savings: String? = null,
    @Json(name = "steamAppID") val steamAppId: String? = null,
    @Json(name = "thumb") val thumb: String? = null
)

interface CheapSharkApi {
    @GET("deals")
    suspend fun getDeals(
        @Query("pageSize") pageSize: Int = 24,
        @Query("onSale") onSale: Int = 1,
        @Query("sortBy") sortBy: String = "Deal Rating"
    ): List<CheapSharkDealDto>
}

// 3. FreeToGame API (Free, public, no API key required) - Permanent Free-to-Play Library & System Requirements
@JsonClass(generateAdapter = true)
data class FreeToGameSummaryDto(
    @Json(name = "id") val id: Long,
    @Json(name = "title") val title: String,
    @Json(name = "thumbnail") val thumbnail: String? = null,
    @Json(name = "short_description") val shortDescription: String? = null,
    @Json(name = "game_url") val gameUrl: String? = null,
    @Json(name = "genre") val genre: String? = null,
    @Json(name = "platform") val platform: String? = null,
    @Json(name = "publisher") val publisher: String? = null,
    @Json(name = "developer") val developer: String? = null,
    @Json(name = "release_date") val releaseDate: String? = null
)

@JsonClass(generateAdapter = true)
data class MinimumRequirementsDto(
    @Json(name = "os") val os: String? = null,
    @Json(name = "processor") val processor: String? = null,
    @Json(name = "memory") val memory: String? = null,
    @Json(name = "graphics") val graphics: String? = null,
    @Json(name = "storage") val storage: String? = null
)

@JsonClass(generateAdapter = true)
data class FreeToGameDetailDto(
    @Json(name = "id") val id: Long,
    @Json(name = "title") val title: String,
    @Json(name = "thumbnail") val thumbnail: String? = null,
    @Json(name = "short_description") val shortDescription: String? = null,
    @Json(name = "description") val description: String? = null,
    @Json(name = "game_url") val gameUrl: String? = null,
    @Json(name = "genre") val genre: String? = null,
    @Json(name = "platform") val platform: String? = null,
    @Json(name = "publisher") val publisher: String? = null,
    @Json(name = "developer") val developer: String? = null,
    @Json(name = "release_date") val releaseDate: String? = null,
    @Json(name = "minimum_system_requirements") val minimumSystemRequirements: MinimumRequirementsDto? = null
)

interface FreeToGameApi {
    @GET("games")
    suspend fun getGames(
        @Query("platform") platform: String = "pc",
        @Query("sort-by") sortBy: String = "popularity"
    ): List<FreeToGameSummaryDto>

    @GET("game")
    suspend fun getGameDetail(@Query("id") id: Long): FreeToGameDetailDto
}
