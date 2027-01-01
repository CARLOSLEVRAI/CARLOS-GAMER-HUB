package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ArticleEntity::class,
        DealEntity::class,
        GameEntity::class,
        PcBuildEntity::class,
        BenchmarkEntity::class,
        UserSetupEntity::class,
        UpgradeHistoryEntity::class,
        RecentlyViewedEntity::class,
        NewsSourceEntity::class,
        SearchHistoryEntity::class,
        LocalForumEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class CarlosDatabase : RoomDatabase() {
    abstract fun articleDao(): ArticleDao
    abstract fun dealDao(): DealDao
    abstract fun gameDao(): GameDao
    abstract fun pcBuildDao(): PcBuildDao
    abstract fun benchmarkDao(): BenchmarkDao
    abstract fun setupDao(): SetupDao
    abstract fun recentlyViewedDao(): RecentlyViewedDao
    abstract fun newsSourceDao(): NewsSourceDao
    abstract fun searchHistoryDao(): SearchHistoryDao
    abstract fun localForumDao(): LocalForumDao

    companion object {
        @Volatile
        private var INSTANCE: CarlosDatabase? = null

        fun getInstance(context: Context): CarlosDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CarlosDatabase::class.java,
                    "carlos_gamer_hub.db"
                ).fallbackToDestructiveMigration(dropAllTables = true).build().also { INSTANCE = it }
            }
    }
}
