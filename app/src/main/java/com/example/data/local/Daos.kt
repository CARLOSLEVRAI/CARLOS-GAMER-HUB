package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ArticleDao {
    @Query("SELECT * FROM articles ORDER BY publishedAt DESC")
    fun observeAll(): Flow<List<ArticleEntity>>

    @Query("SELECT * FROM articles WHERE section = :section ORDER BY publishedAt DESC")
    fun observeBySection(section: String): Flow<List<ArticleEntity>>

    @Query("SELECT * FROM articles WHERE isBookmarked = 1 ORDER BY publishedAt DESC")
    fun observeBookmarked(): Flow<List<ArticleEntity>>

    @Query("SELECT * FROM articles WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ArticleEntity?

    @Query("SELECT id FROM articles WHERE isBookmarked = 1")
    suspend fun getBookmarkedIds(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<ArticleEntity>)

    @Query("UPDATE articles SET isBookmarked = :bookmarked WHERE id = :id")
    suspend fun setBookmarked(id: String, bookmarked: Boolean)

    @Query("DELETE FROM articles WHERE isBookmarked = 0 AND section = :section")
    suspend fun clearNonBookmarkedBySection(section: String)

    @Query("DELETE FROM articles WHERE isBookmarked = 0")
    suspend fun clearNonBookmarked()
}

@Dao
interface DealDao {
    @Query("SELECT * FROM deals ORDER BY cachedAt DESC, title ASC")
    fun observeAll(): Flow<List<DealEntity>>

    @Query("SELECT * FROM deals WHERE isBookmarked = 1 ORDER BY title ASC")
    fun observeBookmarked(): Flow<List<DealEntity>>

    @Query("SELECT * FROM deals WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): DealEntity?

    @Query("SELECT id FROM deals WHERE isBookmarked = 1")
    suspend fun getBookmarkedIds(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<DealEntity>)

    @Query("UPDATE deals SET isBookmarked = :bookmarked WHERE id = :id")
    suspend fun setBookmarked(id: String, bookmarked: Boolean)

    @Query("DELETE FROM deals WHERE isBookmarked = 0")
    suspend fun clearNonBookmarked()
}

@Dao
interface GameDao {
    @Query("SELECT * FROM games ORDER BY title ASC")
    fun observeAll(): Flow<List<GameEntity>>

    @Query("SELECT * FROM games WHERE isFavorite = 1 ORDER BY title ASC")
    fun observeFavorites(): Flow<List<GameEntity>>

    @Query("SELECT * FROM games WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): GameEntity?

    @Query("SELECT id FROM games WHERE isFavorite = 1")
    suspend fun getFavoriteIds(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<GameEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: GameEntity)

    @Query("UPDATE games SET isFavorite = :favorite WHERE id = :id")
    suspend fun setFavorite(id: String, favorite: Boolean)

    @Query("DELETE FROM games WHERE isFavorite = 0")
    suspend fun clearNonFavorites()
}

@Dao
interface PcBuildDao {
    @Query("SELECT * FROM pc_builds ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<PcBuildEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(build: PcBuildEntity): Long

    @Query("DELETE FROM pc_builds WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface BenchmarkDao {
    @Query("SELECT * FROM benchmarks ORDER BY recordedAt DESC")
    fun observeAll(): Flow<List<BenchmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: BenchmarkEntity): Long

    @Query("DELETE FROM benchmarks WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface SetupDao {
    @Query("SELECT * FROM user_setups ORDER BY isActive DESC, updatedAt DESC")
    fun observeSetups(): Flow<List<UserSetupEntity>>

    @Query("SELECT * FROM upgrade_history ORDER BY dateMillis DESC")
    fun observeAllUpgrades(): Flow<List<UpgradeHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSetup(setup: UserSetupEntity): Long

    @Update
    suspend fun updateSetup(setup: UserSetupEntity)

    @Query("UPDATE user_setups SET isActive = 0")
    suspend fun clearActiveFlags()

    @Query("UPDATE user_setups SET isActive = 1 WHERE id = :id")
    suspend fun setActive(id: Long)

    @Query("DELETE FROM user_setups WHERE id = :id")
    suspend fun deleteSetup(id: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUpgrade(entry: UpgradeHistoryEntity): Long

    @Query("DELETE FROM upgrade_history WHERE id = :id")
    suspend fun deleteUpgrade(id: Long)
}

@Dao
interface RecentlyViewedDao {
    @Query("SELECT * FROM recently_viewed ORDER BY viewedAt DESC LIMIT 20")
    fun observeRecent(): Flow<List<RecentlyViewedEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: RecentlyViewedEntity)

    @Query("DELETE FROM recently_viewed")
    suspend fun clearAll()
}
