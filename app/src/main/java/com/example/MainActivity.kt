package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.components.OfflineBanner
import com.example.ui.navigation.Routes
import com.example.ui.screens.ArticleDetailScreen
import com.example.ui.screens.BenchmarkHubScreen
import com.example.ui.screens.CrackWatchScreen
import com.example.ui.screens.DealDetailScreen
import com.example.ui.screens.DealsScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.FpsLabScreen
import com.example.ui.screens.GameDetailScreen
import com.example.ui.screens.GameLibraryScreen
import com.example.ui.screens.GlobalSearchScreen
import com.example.ui.screens.HardwareNewsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MySetupScreen
import com.example.ui.screens.NewsScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.PcBuilderScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.CarlosGamerHubTheme
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.ElectricBlueSubtle
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.ToolsViewModel
import java.net.URLDecoder
import java.net.URLEncoder

private data class BottomNavTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val bottomTabs = listOf(
    BottomNavTab(Routes.HOME, R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    BottomNavTab(Routes.NEWS, R.string.nav_news, Icons.Filled.Newspaper, Icons.Outlined.Newspaper, "nav_news"),
    BottomNavTab(Routes.FPS_LAB, R.string.nav_fps_lab, Icons.Filled.Speed, Icons.Outlined.Speed, "nav_fps_lab"),
    BottomNavTab(Routes.PC_BUILDER, R.string.nav_pc_builder, Icons.Filled.Build, Icons.Outlined.Build, "nav_pc_builder"),
    BottomNavTab(Routes.PROFILE, R.string.nav_profile, Icons.Filled.Person, Icons.Outlined.Person, "nav_profile")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb())
        )

        val appContainer = (application as CarlosGamerHubApp).container

        setContent {
            val mainVm: MainViewModel = viewModel(
                factory = MainViewModel.Factory(
                    appContainer.contentRepository,
                    appContainer.prefsRepo,
                    appContainer.networkMonitor
                )
            )
            val toolsVm: ToolsViewModel = viewModel(
                factory = ToolsViewModel.Factory(appContainer.toolsRepository)
            )

            val prefs by mainVm.preferences.collectAsStateWithLifecycle()

            CarlosGamerHubTheme(
                languageCode = prefs.languageCode,
                oledBlack = prefs.oledBlack
            ) {
                CarlosGamerHubRoot(mainVm = mainVm, toolsVm = toolsVm)
            }
        }
    }
}

@Composable
private fun CarlosGamerHubRoot(
    mainVm: MainViewModel,
    toolsVm: ToolsViewModel
) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val showChrome = currentRoute in Routes.bottomNavRoutes

    val prefs by mainVm.preferences.collectAsStateWithLifecycle()
    val isOnline by mainVm.isOnline.collectAsStateWithLifecycle()
    val isRefreshing by mainVm.isRefreshing.collectAsStateWithLifecycle()
    val syncOutcome by mainVm.lastSyncMessage.collectAsStateWithLifecycle()

    val allArticles by mainVm.allArticles.collectAsStateWithLifecycle()
    val gamingNews by mainVm.gamingNews.collectAsStateWithLifecycle()
    val hardwareNews by mainVm.hardwareNews.collectAsStateWithLifecycle()
    val crackWatchNews by mainVm.crackWatchNews.collectAsStateWithLifecycle()
    val bookmarkedArticles by mainVm.bookmarkedArticles.collectAsStateWithLifecycle()
    val deals by mainVm.deals.collectAsStateWithLifecycle()
    val games by mainVm.games.collectAsStateWithLifecycle()
    val favoriteGames by mainVm.favoriteGames.collectAsStateWithLifecycle()
    val recentlyViewed by mainVm.recentlyViewed.collectAsStateWithLifecycle()
    val searchQuery by mainVm.searchQuery.collectAsStateWithLifecycle()
    val searchResults by mainVm.globalSearchResults.collectAsStateWithLifecycle()

    val fpsA by toolsVm.configA.collectAsStateWithLifecycle()
    val fpsB by toolsVm.configB.collectAsStateWithLifecycle()
    val compareMode by toolsVm.compareMode.collectAsStateWithLifecycle()
    val builderState by toolsVm.builderState.collectAsStateWithLifecycle()
    val savedBuilds by toolsVm.savedBuilds.collectAsStateWithLifecycle()
    val benchmarks by toolsVm.benchmarks.collectAsStateWithLifecycle()
    val setups by toolsVm.setups.collectAsStateWithLifecycle()
    val upgrades by toolsVm.upgradeHistory.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val syncSuccessStr = stringResource(R.string.label_sync_success)
    val syncFailedStr = stringResource(R.string.label_sync_failed)
    val syncPartialFmt = stringResource(R.string.label_sync_partial)

    LaunchedEffect(Unit) {
        mainVm.triggerInitialRefreshIfOnline()
    }

    LaunchedEffect(syncOutcome) {
        val outcome = syncOutcome ?: return@LaunchedEffect
        val msg = when {
            outcome.succeededCount == 0 && outcome.failedSources.isNotEmpty() -> syncFailedStr
            outcome.failedSources.isNotEmpty() -> String.format(
                syncPartialFmt,
                outcome.succeededCount,
                outcome.failedSources.take(2).joinToString(", ")
            )
            else -> syncSuccessStr
        }
        snackbarHostState.showSnackbar(msg)
        mainVm.dismissSyncMessage()
    }

    fun navigateTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun openArticle(id: String) {
        allArticles.find { it.id == id }?.let { mainVm.recordViewedArticle(it) }
        val encoded = URLEncoder.encode(id, "UTF-8")
        navController.navigate(Routes.articleDetail(encoded))
    }

    fun openDeal(id: String) {
        deals.find { it.id == id }?.let { mainVm.recordViewedDeal(it) }
        val encoded = URLEncoder.encode(id, "UTF-8")
        navController.navigate(Routes.dealDetail(encoded))
    }

    fun openGame(id: String) {
        games.find { it.id == id }?.let { mainVm.recordViewedGame(it) }
        val encoded = URLEncoder.encode(id, "UTF-8")
        navController.navigate(Routes.gameDetail(encoded))
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (showChrome && !useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        tonalElevation = 0.dp,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        bottomTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(tab.labelRes),
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ElectricBlueBright,
                                    selectedTextColor = ElectricBlueBright,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary,
                                    indicatorColor = ElectricBlueSubtle
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showChrome && useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        bottomTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = {
                                    Text(stringResource(tab.labelRes), style = MaterialTheme.typography.labelSmall)
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = ElectricBlueBright,
                                    selectedTextColor = ElectricBlueBright,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary,
                                    indicatorColor = ElectricBlueSubtle
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    if (currentRoute != Routes.SPLASH) {
                        OfflineBanner(isOnline = isOnline)
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        NavHost(
                            navController = navController,
                            startDestination = Routes.SPLASH,
                            enterTransition = { fadeIn() },
                            exitTransition = { fadeOut() }
                        ) {
                            composable(Routes.SPLASH) {
                                SplashScreen(
                                    onFinished = {
                                        navController.navigate(Routes.HOME) {
                                            popUpTo(Routes.SPLASH) { inclusive = true }
                                        }
                                    }
                                )
                            }

                            composable(Routes.HOME) {
                                HomeScreen(
                                    gamingNews = gamingNews,
                                    hardwareNews = hardwareNews,
                                    crackWatchNews = crackWatchNews,
                                    deals = deals,
                                    games = games,
                                    recentlyViewed = recentlyViewed,
                                    bookmarkedArticles = bookmarkedArticles,
                                    favoriteGames = favoriteGames,
                                    isRefreshing = isRefreshing,
                                    lastSyncMillis = prefs.lastNewsSync,
                                    languageCode = prefs.languageCode,
                                    onRefresh = mainVm::refreshAll,
                                    onOpenSearch = { navController.navigate(Routes.GLOBAL_SEARCH) },
                                    onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                                    onOpenNews = { navigateTab(Routes.NEWS) },
                                    onOpenHardware = { navController.navigate(Routes.HARDWARE_NEWS) },
                                    onOpenCrackWatch = { navController.navigate(Routes.CRACK_WATCH) },
                                    onOpenDeals = { navController.navigate(Routes.DEALS) },
                                    onOpenLibrary = { navController.navigate(Routes.GAME_LIBRARY) },
                                    onOpenFpsLab = { navigateTab(Routes.FPS_LAB) },
                                    onOpenPcBuilder = { navigateTab(Routes.PC_BUILDER) },
                                    onOpenBenchmarks = { navController.navigate(Routes.BENCHMARK_HUB) },
                                    onOpenFavorites = { navController.navigate(Routes.FAVORITES) },
                                    onArticleClick = { openArticle(it.id) },
                                    onDealClick = { openDeal(it.id) },
                                    onGameClick = { openGame(it.id) },
                                    onRecentClick = { recent ->
                                        when (recent.itemType) {
                                            "article" -> openArticle(recent.itemId)
                                            "deal" -> openDeal(recent.itemId)
                                            "game" -> openGame(recent.itemId)
                                        }
                                    }
                                )
                            }

                            composable(Routes.NEWS) {
                                NewsScreen(
                                    articles = gamingNews,
                                    isRefreshing = isRefreshing,
                                    lastSyncMillis = prefs.lastNewsSync,
                                    languageCode = prefs.languageCode,
                                    onRefresh = mainVm::refreshGamingNews,
                                    onArticleClick = { openArticle(it.id) },
                                    onToggleBookmark = mainVm::toggleArticleBookmark,
                                    onOpenHardware = { navController.navigate(Routes.HARDWARE_NEWS) },
                                    onOpenCrackWatch = { navController.navigate(Routes.CRACK_WATCH) },
                                    onOpenDeals = { navController.navigate(Routes.DEALS) }
                                )
                            }

                            composable(Routes.FPS_LAB) {
                                FpsLabScreen(
                                    configA = fpsA,
                                    configB = fpsB,
                                    compareMode = compareMode,
                                    activeSetup = setups.firstOrNull { it.isActive } ?: setups.firstOrNull(),
                                    onToggleCompare = toolsVm::setCompareMode,
                                    onUpdateConfigA = toolsVm::updateConfigA,
                                    onUpdateConfigB = toolsVm::updateConfigB,
                                    onLoadSetup = toolsVm::loadSetupIntoFpsLab
                                )
                            }

                            composable(Routes.PC_BUILDER) {
                                PcBuilderScreen(
                                    state = builderState,
                                    savedBuilds = savedBuilds,
                                    onSelectPart = toolsVm::selectBuilderPart,
                                    onSaveBuild = toolsVm::saveCurrentBuild,
                                    onLoadBuild = toolsVm::loadBuildIntoBuilder,
                                    onDeleteBuild = toolsVm::deleteBuild
                                )
                            }

                            composable(Routes.PROFILE) {
                                ProfileScreen(
                                    savedCount = bookmarkedArticles.size + favoriteGames.size,
                                    buildsCount = savedBuilds.size,
                                    benchmarksCount = benchmarks.size,
                                    languageCode = prefs.languageCode,
                                    onOpenMySetup = { navController.navigate(Routes.MY_SETUP) },
                                    onOpenBenchmarks = { navController.navigate(Routes.BENCHMARK_HUB) },
                                    onOpenFavorites = { navController.navigate(Routes.FAVORITES) },
                                    onOpenCrackWatch = { navController.navigate(Routes.CRACK_WATCH) },
                                    onOpenHardware = { navController.navigate(Routes.HARDWARE_NEWS) },
                                    onOpenDeals = { navController.navigate(Routes.DEALS) },
                                    onOpenLibrary = { navController.navigate(Routes.GAME_LIBRARY) },
                                    onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                                    onOpenSettings = { navController.navigate(Routes.SETTINGS) }
                                )
                            }

                            composable(Routes.CRACK_WATCH) {
                                CrackWatchScreen(
                                    articles = crackWatchNews,
                                    isRefreshing = isRefreshing,
                                    onBack = { navController.popBackStack() },
                                    onRefresh = mainVm::refreshCrackWatch,
                                    onArticleClick = { openArticle(it.id) },
                                    onToggleBookmark = mainVm::toggleArticleBookmark
                                )
                            }

                            composable(Routes.HARDWARE_NEWS) {
                                HardwareNewsScreen(
                                    articles = hardwareNews,
                                    isRefreshing = isRefreshing,
                                    onBack = { navController.popBackStack() },
                                    onRefresh = mainVm::refreshHardwareNews,
                                    onArticleClick = { openArticle(it.id) },
                                    onToggleBookmark = mainVm::toggleArticleBookmark
                                )
                            }

                            composable(Routes.DEALS) {
                                DealsScreen(
                                    deals = deals,
                                    isRefreshing = isRefreshing,
                                    onBack = { navController.popBackStack() },
                                    onRefresh = mainVm::refreshDeals,
                                    onDealClick = { openDeal(it.id) }
                                )
                            }

                            composable(Routes.GAME_LIBRARY) {
                                GameLibraryScreen(
                                    games = games,
                                    isRefreshing = isRefreshing,
                                    onBack = { navController.popBackStack() },
                                    onRefresh = mainVm::refreshGames,
                                    onGameClick = { openGame(it.id) },
                                    onToggleFavorite = mainVm::toggleGameFavorite
                                )
                            }

                            composable(Routes.BENCHMARK_HUB) {
                                BenchmarkHubScreen(
                                    benchmarks = benchmarks,
                                    languageCode = prefs.languageCode,
                                    onBack = { navController.popBackStack() },
                                    onAddBenchmark = toolsVm::addBenchmark,
                                    onDeleteBenchmark = toolsVm::deleteBenchmark
                                )
                            }

                            composable(Routes.MY_SETUP) {
                                MySetupScreen(
                                    setups = setups,
                                    upgradeHistory = upgrades,
                                    languageCode = prefs.languageCode,
                                    onBack = { navController.popBackStack() },
                                    onSaveSetup = toolsVm::saveSetup,
                                    onSetActive = toolsVm::setActiveSetup,
                                    onDeleteSetup = toolsVm::deleteSetup,
                                    onSendToFpsLab = { setup ->
                                        toolsVm.loadSetupIntoFpsLab(setup)
                                        navigateTab(Routes.FPS_LAB)
                                    },
                                    onAddUpgrade = toolsVm::addUpgrade,
                                    onDeleteUpgrade = toolsVm::deleteUpgrade
                                )
                            }

                            composable(Routes.GLOBAL_SEARCH) {
                                GlobalSearchScreen(
                                    query = searchQuery,
                                    results = searchResults,
                                    onQueryChange = mainVm::updateSearchQuery,
                                    onBack = { navController.popBackStack() },
                                    onArticleClick = { openArticle(it.id) },
                                    onGameClick = { openGame(it.id) },
                                    onDealClick = { openDeal(it.id) }
                                )
                            }

                            composable(Routes.FAVORITES) {
                                FavoritesScreen(
                                    bookmarkedArticles = bookmarkedArticles,
                                    favoriteGames = favoriteGames,
                                    savedBuilds = savedBuilds,
                                    recentlyViewed = recentlyViewed,
                                    onBack = { navController.popBackStack() },
                                    onArticleClick = { openArticle(it.id) },
                                    onGameClick = { openGame(it.id) },
                                    onBuildClick = { build ->
                                        toolsVm.loadBuildIntoBuilder(build)
                                        navigateTab(Routes.PC_BUILDER)
                                    },
                                    onRecentClick = { recent ->
                                        when (recent.itemType) {
                                            "article" -> openArticle(recent.itemId)
                                            "deal" -> openDeal(recent.itemId)
                                            "game" -> openGame(recent.itemId)
                                        }
                                    }
                                )
                            }

                            composable(Routes.NOTIFICATIONS) {
                                NotificationsScreen(
                                    prefs = prefs,
                                    onBack = { navController.popBackStack() },
                                    onToggleGaming = mainVm::setNotifyGaming,
                                    onToggleHardware = mainVm::setNotifyHardware,
                                    onToggleFreeGames = mainVm::setNotifyFreeGames,
                                    onToggleDeals = mainVm::setNotifyDeals,
                                    onToggleCrackWatch = mainVm::setNotifyCrackWatch
                                )
                            }

                            composable(Routes.SETTINGS) {
                                SettingsScreen(
                                    prefs = prefs,
                                    onBack = { navController.popBackStack() },
                                    onSelectLanguage = mainVm::setLanguage,
                                    onToggleOledBlack = mainVm::setOledBlack,
                                    onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                                    onClearCache = mainVm::clearCache
                                )
                            }

                            composable(
                                route = Routes.ARTICLE_DETAIL,
                                arguments = listOf(navArgument("articleId") { type = NavType.StringType })
                            ) { entry ->
                                val raw = entry.arguments?.getString("articleId").orEmpty()
                                val decoded = URLDecoder.decode(raw, "UTF-8")
                                ArticleDetailScreen(
                                    article = allArticles.find { it.id == decoded },
                                    onBack = { navController.popBackStack() },
                                    onToggleBookmark = mainVm::toggleArticleBookmark
                                )
                            }

                            composable(
                                route = Routes.DEAL_DETAIL,
                                arguments = listOf(navArgument("dealId") { type = NavType.StringType })
                            ) { entry ->
                                val raw = entry.arguments?.getString("dealId").orEmpty()
                                val decoded = URLDecoder.decode(raw, "UTF-8")
                                DealDetailScreen(
                                    deal = deals.find { it.id == decoded },
                                    onBack = { navController.popBackStack() },
                                    onToggleBookmark = mainVm::toggleDealBookmark
                                )
                            }

                            composable(
                                route = Routes.GAME_DETAIL,
                                arguments = listOf(navArgument("gameId") { type = NavType.StringType })
                            ) { entry ->
                                val raw = entry.arguments?.getString("gameId").orEmpty()
                                val decoded = URLDecoder.decode(raw, "UTF-8")
                                GameDetailScreen(
                                    game = games.find { it.id == decoded },
                                    onBack = { navController.popBackStack() },
                                    onToggleFavorite = mainVm::toggleGameFavorite,
                                    onFetchFullDetails = mainVm::loadGameDetails
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
