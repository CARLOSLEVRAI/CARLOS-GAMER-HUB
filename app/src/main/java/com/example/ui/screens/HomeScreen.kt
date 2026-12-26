package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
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
import com.example.ui.components.AsyncThumbnail
import com.example.ui.components.CarlosCard
import com.example.ui.components.CrackStatusPill
import com.example.ui.components.SectionHeader
import com.example.ui.components.ShimmerPulseCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.ElectricBlueSubtle
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusInfo
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessContainer
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningContainer
import com.example.util.FormatUtils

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
    isRefreshing: Boolean,
    lastSyncMillis: Long,
    languageCode: String,
    onRefresh: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenNotifications: () -> Unit,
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
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Brand Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 8.dp, top = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF010001)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_cg_foreground),
                        contentDescription = stringResource(R.string.brand_wordmark),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.brand_wordmark),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = stringResource(R.string.home_greeting),
                        style = MaterialTheme.typography.bodySmall,
                        color = com.example.ui.theme.CrownGoldBright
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
                            color = ElectricBlue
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

        // Global Search Bar Trigger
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
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = stringResource(R.string.action_search),
                        tint = ElectricBlue,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = stringResource(R.string.home_search_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .aspectRatio(16f / 8.5f)
                    .clip(MaterialTheme.shapes.large)
                    .clickable(onClick = onOpenNews)
            ) {
                AsyncImage(
                    model = R.drawable.img_hero_gaming,
                    contentDescription = stringResource(R.string.brand_wordmark),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0.88f),
                                    Color.Black.copy(alpha = 0.42f),
                                    Color.Transparent
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StatusPill(
                        text = if (lastSyncMillis > 0L) {
                            stringResource(R.string.label_last_updated, FormatUtils.formatTimestamp(lastSyncMillis, languageCode))
                        } else {
                            stringResource(R.string.brand_tagline)
                        },
                        textColor = ElectricBlueBright,
                        backgroundColor = Color.Black.copy(alpha = 0.65f)
                    )
                    Text(
                        text = stringResource(R.string.brand_tagline),
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White,
                        maxLines = 2
                    )
                    Text(
                        text = stringResource(R.string.news_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.8f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth(0.75f)
                    )
                }
            }
        }

        // Quick Module Shortcuts Row
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(title = stringResource(R.string.home_hub_shortcuts))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        ModuleShortcutTile(
                            title = stringResource(R.string.crack_title),
                            icon = Icons.Outlined.Shield,
                            accent = StatusDanger,
                            onClick = onOpenCrackWatch,
                            testTag = "shortcut_crack_watch"
                        )
                    }
                    item {
                        ModuleShortcutTile(
                            title = stringResource(R.string.hardware_title),
                            icon = Icons.Outlined.Memory,
                            accent = ElectricBlue,
                            onClick = onOpenHardware,
                            testTag = "shortcut_hardware"
                        )
                    }
                    item {
                        ModuleShortcutTile(
                            title = stringResource(R.string.deals_title),
                            icon = Icons.Outlined.LocalOffer,
                            accent = StatusSuccess,
                            onClick = onOpenDeals,
                            testTag = "shortcut_deals"
                        )
                    }
                    item {
                        ModuleShortcutTile(
                            title = stringResource(R.string.library_title),
                            icon = Icons.Outlined.SportsEsports,
                            accent = StatusInfo,
                            onClick = onOpenLibrary,
                            testTag = "shortcut_library"
                        )
                    }
                    item {
                        ModuleShortcutTile(
                            title = stringResource(R.string.bench_title),
                            icon = Icons.Outlined.TrendingUp,
                            accent = StatusWarning,
                            onClick = onOpenBenchmarks,
                            testTag = "shortcut_benchmarks"
                        )
                    }
                }
            }
        }

        // Quick Performance Tools (FPS Lab + PC Builder)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(title = stringResource(R.string.home_quick_tools))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickToolCard(
                        title = stringResource(R.string.nav_fps_lab),
                        subtitle = stringResource(R.string.home_quick_fps_sub),
                        icon = Icons.Outlined.Speed,
                        onClick = onOpenFpsLab,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_quick_fps_lab")
                    )
                    QuickToolCard(
                        title = stringResource(R.string.nav_pc_builder),
                        subtitle = stringResource(R.string.home_quick_builder_sub),
                        icon = Icons.Outlined.Build,
                        onClick = onOpenPcBuilder,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_quick_pc_builder")
                    )
                }
            }
        }

        // Featured Gaming News
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = stringResource(R.string.home_featured_news),
                    actionLabel = stringResource(R.string.action_see_all),
                    onActionClick = onOpenNews
                )
                if (isRefreshing && gamingNews.isEmpty()) {
                    ShimmerPulseCard(modifier = Modifier.padding(horizontal = 16.dp), height = 180.dp)
                } else if (gamingNews.isEmpty()) {
                    CarlosCard(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        onClick = onRefresh
                    ) {
                        Text(
                            text = stringResource(R.string.news_empty_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.news_empty_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(gamingNews.take(8), key = { it.id }) { article ->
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
                        Text(
                            text = stringResource(R.string.deal_empty_title),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.deal_empty_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(deals.take(10), key = { it.id }) { deal ->
                            HorizontalDealCard(deal = deal, onClick = { onDealClick(deal) })
                        }
                    }
                }
            }
        }

        // Latest Hardware News
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = stringResource(R.string.home_hardware_news),
                    actionLabel = stringResource(R.string.action_see_all),
                    onActionClick = onOpenHardware
                )
                if (hardwareNews.isEmpty()) {
                    CarlosCard(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        onClick = onRefresh
                    ) {
                        Text(
                            text = stringResource(R.string.hardware_empty_title),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.hardware_empty_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(hardwareNews.take(8), key = { it.id }) { article ->
                            HorizontalArticleCard(
                                article = article,
                                onClick = { onArticleClick(article) }
                            )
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
                        Text(
                            text = stringResource(R.string.crack_empty_title),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.crack_empty_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        crackWatchNews.take(3).forEach { report ->
                            val status = RssParser.inferCrackStatusFromHeadline(report.title, report.summary)
                            CarlosCard(onClick = { onArticleClick(report) }) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CrackStatusPill(status)
                                    Text(
                                        text = report.sourceName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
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

        // Trending Free-to-Play Games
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
                                modifier = Modifier.width(196.dp),
                                onClick = { onRecentClick(item) },
                                contentPadding = PaddingValues(10.dp)
                            ) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = item.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ElectricBlueBright,
                                    maxLines = 1
                                )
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
                        onClick = onOpenFavorites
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
                                color = ElectricBlueBright
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ModuleShortcutTile(
    title: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    testTag: String
) {
    CarlosCard(
        modifier = Modifier
            .width(114.dp)
            .testTag(testTag),
        onClick = onClick,
        borderColor = accent.copy(alpha = 0.35f),
        contentPadding = PaddingValues(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(accent.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun QuickToolCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    CarlosCard(
        modifier = modifier,
        onClick = onClick,
        borderColor = ElectricBlue.copy(alpha = 0.45f),
        containerColor = ElectricBlueSubtle
    ) {
        Icon(icon, contentDescription = null, tint = ElectricBlueBright, modifier = Modifier.size(24.dp))
        Spacer(Modifier.height(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun HorizontalArticleCard(
    article: ArticleEntity,
    onClick: () -> Unit
) {
    CarlosCard(
        modifier = Modifier.width(248.dp),
        onClick = onClick,
        contentPadding = PaddingValues(0.dp)
    ) {
        AsyncThumbnail(
            imageUrl = article.imageUrl,
            contentDescription = article.title,
            fallbackDrawable = if (article.section == "hardware") R.drawable.img_hardware_banner else R.drawable.img_hero_gaming,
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
                    textColor = ElectricBlueBright,
                    backgroundColor = ElectricBlueSubtle
                )
                if (article.publishedLabel.isNotBlank()) {
                    Text(
                        text = article.publishedLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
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
        DealKind.FREE_TO_PLAY -> Triple(R.string.deal_badge_f2p, StatusInfo, ElectricBlueSubtle)
        DealKind.DISCOUNT -> Triple(R.string.deal_badge_discount, StatusWarning, StatusWarningContainer)
    }

    CarlosCard(
        modifier = Modifier.width(216.dp),
        onClick = onClick,
        contentPadding = PaddingValues(0.dp)
    ) {
        AsyncThumbnail(
            imageUrl = deal.imageUrl,
            contentDescription = deal.title,
            cornerRadius = 0.dp,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
        )
        Column(modifier = Modifier.padding(12.dp)) {
            StatusPill(text = stringResource(badgeRes), textColor = fg, backgroundColor = bg)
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
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = deal.platform,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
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
        modifier = Modifier.width(196.dp),
        onClick = onClick,
        contentPadding = PaddingValues(0.dp)
    ) {
        AsyncThumbnail(
            imageUrl = game.thumbnailUrl,
            contentDescription = game.title,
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
