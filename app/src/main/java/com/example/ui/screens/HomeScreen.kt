package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.ArticleEntity
import com.example.data.local.DealEntity
import com.example.data.local.GameEntity
import com.example.data.local.RecentlyViewedEntity
import com.example.data.model.DealKind
import com.example.data.remote.RssParser
import com.example.ui.components.ArtworkCategoryCard
import com.example.ui.components.AsyncThumbnail
import com.example.ui.components.CarlosBrandLogo
import com.example.ui.components.CarlosCard
import com.example.ui.components.CrackStatusPill
import com.example.ui.components.MetallicAccentDivider
import com.example.ui.components.PrecisionCircuitBackdrop
import com.example.ui.components.SectionHeader
import com.example.ui.components.ShimmerPulseCard
import com.example.ui.components.StatusPill
import androidx.compose.material3.minimumInteractiveComponentSize
import com.example.ui.theme.DarkPurple
import com.example.ui.theme.DeepViolet
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.ElectricPurpleSubtle
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.NeonMagentaSubtle
import com.example.ui.theme.SoftWhite
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusInfo
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessContainer
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningContainer
import com.example.ui.theme.SunsetOrange
import com.example.ui.theme.SunsetOrangeSubtle
import com.example.ui.theme.SunsetPink
import com.example.ui.theme.TextOnNeon
import com.example.util.FormatUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    gamingNews: List<ArticleEntity>,
    hardwareNews: List<ArticleEntity>,
    crackWatchNews: List<ArticleEntity>,
    deals: List<DealEntity>,
    games: List<GameEntity>,
    recentlyViewed: List<RecentlyViewedEntity>,
    bookmarkedArticles: List<ArticleEntity>,
    favoriteGames: List<GameEntity>,
    activeSourceCount: Int,
    isRefreshing: Boolean,
    lastSyncMillis: Long,
    languageCode: String,
    displayName: String = "Commander",
    onRefresh: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenSourceManager: () -> Unit,
    onOpenNews: () -> Unit,
    onOpenHardware: () -> Unit,
    onOpenCrackWatch: () -> Unit,
    onOpenDeals: () -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenFpsLab: () -> Unit,
    onOpenPcBuilder: () -> Unit,
    onOpenBenchmarks: () -> Unit,
    onOpenFavorites: () -> Unit,
    onArticleClick: (ArticleEntity) -> Unit,
    onDealClick: (DealEntity) -> Unit,
    onGameClick: (GameEntity) -> Unit,
    onRecentClick: (RecentlyViewedEntity) -> Unit
) {
    val heroPreview = if (LocalInspectionMode.current) painterResource(R.drawable.vc_hero_vice_pc) else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        PrecisionCircuitBackdrop(
            accent = NeonMagenta,
            modifier = Modifier.fillMaxSize()
        )

        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize()
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Brand Editorial Header
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 6.dp, top = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CarlosBrandLogo(size = 50.dp, ringWidth = 2.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.brand_wordmark),
                                style = MaterialTheme.typography.titleLarge,
                                color = SoftWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Welcome back, $displayName",
                                style = MaterialTheme.typography.labelSmall,
                                color = SunsetPink,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                        IconButton(
                            onClick = onRefresh,
                            modifier = Modifier.testTag("home_refresh_button")
                        ) {
                            if (isRefreshing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = NeonMagenta
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Outlined.Refresh,
                                    contentDescription = stringResource(R.string.action_refresh),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(
                            onClick = onOpenNotifications,
                            modifier = Modifier.testTag("home_notifications_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Notifications,
                                contentDescription = stringResource(R.string.notif_title),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Global Search Trigger Bar
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .heightIn(min = 50.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onOpenSearch)
                            .testTag("home_search_bar"),
                        shape = RoundedCornerShape(14.dp),
                        color = DarkPurple.copy(alpha = 0.86f),
                        border = BorderStroke(
                            1.dp,
                            Brush.horizontalGradient(
                                listOf(NeonMagenta.copy(alpha = 0.58f), DeepViolet.copy(alpha = 0.85f), ElectricPurple.copy(alpha = 0.55f))
                            )
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = stringResource(R.string.action_search),
                                tint = SunsetPink,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = stringResource(R.string.home_search_hint),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = NeonMagentaSubtle
                            ) {
                                Text(
                                    text = stringResource(R.string.action_search),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SunsetPink,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }

                // Cinematic Hero Banner (Custom Water-Cooled Gaming PC Rig)
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .aspectRatio(16f / 9.4f)
                            .clip(RoundedCornerShape(20.dp))
                            .clickable(onClick = onOpenNews),
                        shape = RoundedCornerShape(22.dp),
                        color = MidnightBlack,
                        border = BorderStroke(
                            1.25.dp,
                            Brush.linearGradient(
                                listOf(
                                    NeonMagenta.copy(alpha = 0.85f),
                                    SunsetPink.copy(alpha = 0.72f),
                                    SunsetOrange.copy(alpha = 0.6f),
                                    ElectricPurple.copy(alpha = 0.55f)
                                )
                            )
                        )
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            AsyncImage(
                                model = R.drawable.vc_hero_vice_pc,
                                contentDescription = stringResource(R.string.brand_wordmark),
                                placeholder = heroPreview,
                                error = heroPreview,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                MidnightBlack.copy(alpha = 0.2f),
                                                DarkPurple.copy(alpha = 0.44f),
                                                MidnightBlack.copy(alpha = 0.94f)
                                            )
                                        )
                                    )
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                MidnightBlack.copy(alpha = 0.8f),
                                                Color.Transparent
                                            )
                                        )
                                    )
                            )

                            Row(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusPill(
                                    text = if (lastSyncMillis > 0L) {
                                        stringResource(R.string.label_last_updated, FormatUtils.formatTimestamp(lastSyncMillis, languageCode))
                                    } else {
                                        stringResource(R.string.home_live_engine, activeSourceCount)
                                    },
                                    textColor = SunsetPink,
                                    backgroundColor = MidnightBlack.copy(alpha = 0.76f)
                                )
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = MidnightBlack.copy(alpha = 0.76f),
                                    border = BorderStroke(0.85.dp, SunsetOrange.copy(alpha = 0.65f)),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clickable(onClick = onOpenSourceManager)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Outlined.Dns, contentDescription = null, tint = SunsetOrange, modifier = Modifier.size(12.dp))
                                        Text(
                                            text = "$activeSourceCount",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SunsetOrange,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.brand_tagline),
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = SoftWhite,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = stringResource(R.string.home_hero_subtitle),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SoftWhite.copy(alpha = 0.88f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(2.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Brush.horizontalGradient(listOf(SunsetPink, SunsetOrange)))
                                            .clickable(onClick = onOpenNews)
                                    ) {
                                        Text(
                                            text = stringResource(R.string.home_cta_explore_news),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = TextOnNeon,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MidnightBlack.copy(alpha = 0.78f),
                                        border = BorderStroke(1.dp, NeonMagenta.copy(alpha = 0.72f)),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clickable(onClick = onOpenFpsLab)
                                    ) {
                                        Text(
                                            text = stringResource(R.string.nav_fps_lab),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = SoftWhite,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 8 Photographic Editorial Category Cards (2x4 Grid)
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(title = stringResource(R.string.home_hub_shortcuts))
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                ArtworkCategoryCard(
                                    title = stringResource(R.string.crack_title),
                                    description = stringResource(R.string.home_cat_crack_desc),
                                    imageRes = R.drawable.vc_crack_watch_cyber,
                                    icon = Icons.Outlined.Shield,
                                    accent = StatusDanger,
                                    badgeText = if (crackWatchNews.isNotEmpty()) "${crackWatchNews.size}" else null,
                                    onClick = onOpenCrackWatch,
                                    modifier = Modifier.weight(1f),
                                    testTag = "shortcut_crack_watch"
                                )
                                ArtworkCategoryCard(
                                    title = stringResource(R.string.hardware_title),
                                    description = stringResource(R.string.home_cat_hw_desc),
                                    imageRes = R.drawable.vc_hw_gpu_neon,
                                    icon = Icons.Outlined.Memory,
                                    accent = NeonMagenta,
                                    badgeText = if (hardwareNews.isNotEmpty()) "${hardwareNews.size}" else null,
                                    onClick = onOpenHardware,
                                    modifier = Modifier.weight(1f),
                                    testTag = "shortcut_hardware"
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                ArtworkCategoryCard(
                                    title = stringResource(R.string.deals_title),
                                    description = stringResource(R.string.home_cat_deals_desc),
                                    imageRes = R.drawable.vc_deals_neon_gear,
                                    icon = Icons.Outlined.LocalOffer,
                                    accent = SunsetOrange,
                                    badgeText = if (deals.isNotEmpty()) "${deals.size}" else null,
                                    onClick = onOpenDeals,
                                    modifier = Modifier.weight(1f),
                                    testTag = "shortcut_deals"
                                )
                                ArtworkCategoryCard(
                                    title = stringResource(R.string.news_title),
                                    description = stringResource(R.string.home_cat_news_desc),
                                    imageRes = R.drawable.vc_gaming_news_skyline,
                                    icon = Icons.Outlined.Newspaper,
                                    accent = SunsetPink,
                                    badgeText = if (gamingNews.isNotEmpty()) "${gamingNews.size}" else null,
                                    onClick = onOpenNews,
                                    modifier = Modifier.weight(1f),
                                    testTag = "shortcut_gaming_news"
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                ArtworkCategoryCard(
                                    title = stringResource(R.string.nav_fps_lab),
                                    description = stringResource(R.string.home_quick_fps_sub),
                                    imageRes = R.drawable.vc_fps_cpu_silicon,
                                    icon = Icons.Outlined.Speed,
                                    accent = ElectricPurple,
                                    onClick = onOpenFpsLab,
                                    modifier = Modifier.weight(1f),
                                    testTag = "home_quick_fps_lab"
                                )
                                ArtworkCategoryCard(
                                    title = stringResource(R.string.nav_pc_builder),
                                    description = stringResource(R.string.home_quick_builder_sub),
                                    imageRes = R.drawable.vc_pc_builder_rig,
                                    icon = Icons.Outlined.Build,
                                    accent = NeonMagenta,
                                    onClick = onOpenPcBuilder,
                                    modifier = Modifier.weight(1f),
                                    testTag = "home_quick_pc_builder"
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                ArtworkCategoryCard(
                                    title = stringResource(R.string.library_title),
                                    description = stringResource(R.string.home_cat_library_desc),
                                    imageRes = R.drawable.vc_game_library_arcade,
                                    icon = Icons.Outlined.SportsEsports,
                                    accent = ElectricPurple,
                                    badgeText = if (games.isNotEmpty()) "${games.size}" else null,
                                    onClick = onOpenLibrary,
                                    modifier = Modifier.weight(1f),
                                    testTag = "shortcut_library"
                                )
                                ArtworkCategoryCard(
                                    title = stringResource(R.string.bench_title),
                                    description = stringResource(R.string.home_cat_bench_desc),
                                    imageRes = R.drawable.vc_benchmark_telemetry,
                                    icon = Icons.Outlined.TrendingUp,
                                    accent = SunsetOrange,
                                    onClick = onOpenBenchmarks,
                                    modifier = Modifier.weight(1f),
                                    testTag = "shortcut_benchmarks"
                                )
                            }
                        }
                    }
                }

                item { MetallicAccentDivider(modifier = Modifier.padding(horizontal = 16.dp)) }

                // Trending Gaming News
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(
                            title = stringResource(R.string.home_featured_news),
                            actionLabel = stringResource(R.string.action_see_all),
                            onActionClick = onOpenNews
                        )
                        if (isRefreshing && gamingNews.isEmpty()) {
                            ShimmerPulseCard(modifier = Modifier.padding(horizontal = 16.dp), height = 190.dp)
                        } else if (gamingNews.isEmpty()) {
                            CarlosCard(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                onClick = onRefresh
                            ) {
                                Text(stringResource(R.string.news_empty_title), style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(4.dp))
                                Text(stringResource(R.string.news_empty_desc), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        } else {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(gamingNews.take(10), key = { it.id }) { article ->
                                    HorizontalArticleCard(
                                        article = article,
                                        onClick = { onArticleClick(article) }
                                    )
                                }
                            }
                        }
                    }
                }

                // Latest PC Hardware Announcements
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(
                            title = stringResource(R.string.home_hardware_news),
                            actionLabel = stringResource(R.string.action_see_all),
                            onActionClick = onOpenHardware
                        )
                        if (isRefreshing && hardwareNews.isEmpty()) {
                            ShimmerPulseCard(modifier = Modifier.padding(horizontal = 16.dp), height = 190.dp)
                        } else if (hardwareNews.isEmpty()) {
                            CarlosCard(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                onClick = onRefresh
                            ) {
                                Text(stringResource(R.string.hardware_empty_title), style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(4.dp))
                                Text(stringResource(R.string.hardware_empty_desc), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        } else {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(hardwareNews.take(10), key = { it.id }) { article ->
                                    HorizontalArticleCard(
                                        article = article,
                                        onClick = { onArticleClick(article) }
                                    )
                                }
                            }
                        }
                    }
                }

                // Free Games & Deals
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(
                            title = stringResource(R.string.home_deals),
                            actionLabel = stringResource(R.string.action_see_all),
                            onActionClick = onOpenDeals
                        )
                        if (deals.isEmpty()) {
                            CarlosCard(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                onClick = onRefresh
                            ) {
                                Text(stringResource(R.string.deal_empty_title), style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(4.dp))
                                Text(stringResource(R.string.deal_empty_desc), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        } else {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(deals.take(12), key = { it.id }) { deal ->
                                    HorizontalDealCard(deal = deal, onClick = { onDealClick(deal) })
                                }
                            }
                        }
                    }
                }

                // Crack Watch Reports
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(
                            title = stringResource(R.string.home_crack_watch),
                            actionLabel = stringResource(R.string.action_see_all),
                            onActionClick = onOpenCrackWatch
                        )
                        if (crackWatchNews.isEmpty()) {
                            CarlosCard(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                onClick = onOpenCrackWatch
                            ) {
                                Text(stringResource(R.string.crack_empty_title), style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(4.dp))
                                Text(stringResource(R.string.crack_empty_desc), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        } else {
                            Column(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                crackWatchNews.take(3).forEach { report ->
                                    val status = RssParser.inferCrackStatusFromHeadline(report.title, report.summary)
                                    CarlosCard(
                                        onClick = { onArticleClick(report) },
                                        borderColor = StatusDanger.copy(alpha = 0.28f),
                                        contentPadding = PaddingValues(12.dp)
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            AsyncThumbnail(
                                                imageUrl = report.imageUrl,
                                                contentDescription = report.title,
                                                fallbackDrawable = R.drawable.vc_crack_watch_cyber,
                                                modifier = Modifier.size(68.dp),
                                                cornerRadius = 10.dp
                                            )
                                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    CrackStatusPill(status)
                                                    Text(
                                                        text = report.sourceName,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                Text(
                                                    text = report.title,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Featured Free-to-Play Games
                if (games.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            SectionHeader(
                                title = stringResource(R.string.home_trending_games),
                                actionLabel = stringResource(R.string.action_see_all),
                                onActionClick = onOpenLibrary
                            )
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(games.take(10), key = { it.id }) { game ->
                                    HorizontalGameCard(game = game, onClick = { onGameClick(game) })
                                }
                            }
                        }
                    }
                }

                // Recently Viewed
                if (recentlyViewed.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            SectionHeader(
                                title = stringResource(R.string.home_recently_viewed),
                                actionLabel = stringResource(R.string.action_see_all),
                                onActionClick = onOpenFavorites
                            )
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(recentlyViewed.take(8), key = { it.itemKey }) { item ->
                                    CarlosCard(
                                        modifier = Modifier.width(210.dp),
                                        onClick = { onRecentClick(item) },
                                        contentPadding = PaddingValues(10.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            AsyncThumbnail(
                                                imageUrl = item.imageUrl,
                                                contentDescription = item.title,
                                                fallbackDrawable = R.drawable.vc_gaming_news_skyline,
                                                modifier = Modifier.size(44.dp),
                                                cornerRadius = 8.dp
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = item.title,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = item.subtitle,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = SunsetPink,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Saved Favorites summary
                if (bookmarkedArticles.isNotEmpty() || favoriteGames.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            SectionHeader(
                                title = stringResource(R.string.home_saved_favorites),
                                actionLabel = stringResource(R.string.action_see_all),
                                onActionClick = onOpenFavorites,
                                icon = Icons.Outlined.Bookmark
                            )
                            CarlosCard(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                onClick = onOpenFavorites,
                                borderColor = SunsetOrange.copy(alpha = 0.42f),
                                containerColor = SunsetOrangeSubtle
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${stringResource(R.string.favorites_articles)}: ${bookmarkedArticles.size}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${stringResource(R.string.favorites_games)}: ${favoriteGames.size}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = SunsetOrange
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HorizontalArticleCard(
    article: ArticleEntity,
    onClick: () -> Unit
) {
    val fallback = when (article.section) {
        "hardware" -> R.drawable.vc_hw_gpu_neon
        "crack_watch" -> R.drawable.vc_crack_watch_cyber
        else -> R.drawable.vc_gaming_news_skyline
    }
    CarlosCard(
        modifier = Modifier.width(260.dp),
        onClick = onClick,
        contentPadding = PaddingValues(0.dp)
    ) {
        AsyncThumbnail(
            imageUrl = article.imageUrl,
            contentDescription = article.title,
            fallbackDrawable = fallback,
            cornerRadius = 0.dp,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
        )
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                StatusPill(
                    text = article.sourceName,
                    textColor = if (article.section == "hardware") SunsetOrange else SunsetPink,
                    backgroundColor = if (article.section == "hardware") SunsetOrangeSubtle else NeonMagentaSubtle
                )
                if (article.publishedLabel.isNotBlank()) {
                    Text(
                        text = article.publishedLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = article.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun HorizontalDealCard(
    deal: DealEntity,
    onClick: () -> Unit
) {
    val kind = DealKind.fromValue(deal.kind)
    val (badgeRes, fg, bg) = when (kind) {
        DealKind.GIVEAWAY -> Triple(R.string.deal_badge_giveaway, StatusSuccess, StatusSuccessContainer)
        DealKind.FREE_TO_PLAY -> Triple(R.string.deal_badge_f2p, StatusInfo, ElectricPurpleSubtle)
        DealKind.DISCOUNT -> Triple(R.string.deal_badge_discount, StatusWarning, StatusWarningContainer)
    }

    CarlosCard(
        modifier = Modifier.width(224.dp),
        onClick = onClick,
        contentPadding = PaddingValues(0.dp)
    ) {
        AsyncThumbnail(
            imageUrl = deal.imageUrl,
            contentDescription = deal.title,
            fallbackDrawable = R.drawable.vc_deals_neon_gear,
            cornerRadius = 0.dp,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
        )
        Column(modifier = Modifier.padding(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                StatusPill(text = stringResource(badgeRes), textColor = fg, backgroundColor = bg)
                deal.savingsPercent?.takeIf { it in 1..99 }?.let { pct ->
                    StatusPill("-$pct%", StatusSuccess, StatusSuccessContainer)
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = deal.title,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = deal.platform,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (deal.salePrice == "FREE") stringResource(R.string.label_free) else (deal.salePrice ?: stringResource(R.string.label_unavailable)),
                    style = MaterialTheme.typography.labelMedium,
                    color = StatusSuccess,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun HorizontalGameCard(
    game: GameEntity,
    onClick: () -> Unit
) {
    CarlosCard(
        modifier = Modifier.width(204.dp),
        onClick = onClick,
        contentPadding = PaddingValues(0.dp)
    ) {
        AsyncThumbnail(
            imageUrl = game.thumbnailUrl,
            contentDescription = game.title,
            fallbackDrawable = R.drawable.vc_game_library_arcade,
            cornerRadius = 0.dp,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
        )
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = game.title,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "${game.genre} • ${game.platform}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
