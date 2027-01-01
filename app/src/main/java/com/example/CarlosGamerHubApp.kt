package com.example

import android.app.Application
import com.example.data.local.CarlosDatabase
import com.example.data.local.PreferencesRepository
import com.example.data.remote.CheapSharkApi
import com.example.data.remote.FreeToGameApi
import com.example.data.remote.GamerPowerApi
import com.example.data.repository.ContentRepository
import com.example.data.repository.ForumRepository
import com.example.data.repository.LocalToolsRepository
import com.example.data.repository.NetworkMonitor
import com.example.util.NotificationHelper
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.Cache
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.io.File
import java.util.concurrent.TimeUnit

class AppContainer(app: Application) {
    val database: CarlosDatabase = CarlosDatabase.getInstance(app)
    val prefsRepo: PreferencesRepository = PreferencesRepository(app)
    val networkMonitor: NetworkMonitor = NetworkMonitor(app)

    private val httpCache = Cache(File(app.cacheDir, "http_cache"), 25L * 1024L * 1024L)

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .cache(httpCache)
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(12, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .retryOnConnectionFailure(true)
        .build()

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private fun retrofit(baseUrl: String): Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    private val gamerPowerApi: GamerPowerApi = retrofit("https://www.gamerpower.com/api/").create(GamerPowerApi::class.java)
    private val cheapSharkApi: CheapSharkApi = retrofit("https://www.cheapshark.com/api/1.0/").create(CheapSharkApi::class.java)
    private val freeToGameApi: FreeToGameApi = retrofit("https://www.freetogame.com/api/").create(FreeToGameApi::class.java)

    val contentRepository: ContentRepository = ContentRepository(
        okHttpClient = okHttpClient,
        gamerPowerApi = gamerPowerApi,
        cheapSharkApi = cheapSharkApi,
        freeToGameApi = freeToGameApi,
        articleDao = database.articleDao(),
        dealDao = database.dealDao(),
        gameDao = database.gameDao(),
        recentlyViewedDao = database.recentlyViewedDao(),
        newsSourceDao = database.newsSourceDao(),
        searchHistoryDao = database.searchHistoryDao(),
        prefsRepo = prefsRepo
    )

    val toolsRepository: LocalToolsRepository = LocalToolsRepository(
        pcBuildDao = database.pcBuildDao(),
        benchmarkDao = database.benchmarkDao(),
        setupDao = database.setupDao()
    )

    val forumRepository: ForumRepository = ForumRepository(
        localForumDao = database.localForumDao()
    )
}

class CarlosGamerHubApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        NotificationHelper.ensureChannels(this)
    }
}
