package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ArticleEntity
import com.example.data.local.DealEntity
import com.example.data.local.GameEntity
import com.example.data.model.DealKind
import com.example.data.remote.RssParser
import com.example.ui.components.AsyncThumbnail
import com.example.ui.components.CarlosCard
import com.example.ui.components.CrackStatusPill
import com.example.ui.components.InfoNoticeBanner
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.CrownGoldBright
import com.example.ui.theme.CrownGoldSubtle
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
fun ArticleDetailScreen(
    article: ArticleEntity?,
    relatedArticles: List<ArticleEntity> = emptyList(),
    onBack: () -> Unit,
    onToggleBookmark: (ArticleEntity) -> Unit,
    onOpenRelated: (ArticleEntity) -> Unit = {}
) {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenTopBar(
            title = article?.sourceName ?: stringResource(R.string.news_title),
            onBack = onBack,
            actions = {
                if (article != null) {
                    IconButton(onClick = { onToggleBookmark(article) }) {
                        Icon(
                            imageVector = if (article.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = stringResource(R.string.action_bookmark),
                            tint = if (article.isBookmarked) ElectricBlueBright else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = {
                        FormatUtils.shareText(context, article.title, "${article.title}\n${article.sourceName}\n${article.url}")
                    }) {
                        Icon(Icons.Outlined.Share, contentDescription = stringResource(R.string.action_share))
                    }
                }
            }
        )

        if (article == null) {
            Text(
                text = stringResource(R.string.label_unavailable),
                modifier = Modifier.padding(24.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            return
        }

        val fallback = when (article.section) {
            "hardware" -> R.drawable.vc_hw_gpu_neon
            "crack_watch" -> R.drawable.vc_crack_watch_cyber
            else -> R.drawable.vc_gaming_news_skyline
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                AsyncThumbnail(
                    imageUrl = article.imageUrl,
                    contentDescription = article.title,
                    fallbackDrawable = fallback,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                )
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (article.section == "crack_watch") {
                        CrackStatusPill(RssParser.inferCrackStatusFromHeadline(article.title, article.summary))
                    }
                    StatusPill(
                        article.sourceName,
                        if (article.section == "hardware") CrownGoldBright else ElectricBlueBright,
                        if (article.section == "hardware") CrownGoldSubtle else ElectricBlueSubtle
                    )
                    if (article.publishedLabel.isNotBlank()) {
                        Text(article.publishedLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            item {
                Text(article.title, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
            }
            item {
                CarlosCard {
                    Text(stringResource(R.string.article_summary_label), style = MaterialTheme.typography.labelLarge, color = ElectricBlueBright)
                    Spacer(Modifier.height(6.dp))
                    Text(article.summary, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                }
            }
            item {
                InfoNoticeBanner(
                    text = stringResource(R.string.article_attribution_note),
                    icon = Icons.Outlined.Info
                )
            }
            item {
                PrimaryActionButton(
                    text = stringResource(R.string.action_open_original),
                    icon = Icons.AutoMirrored.Outlined.OpenInNew,
                    onClick = { FormatUtils.openExternalUrl(context, article.url) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (relatedArticles.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(4.dp))
                    SectionHeader(
                        title = stringResource(R.string.article_related),
                        modifier = Modifier.padding(horizontal = 0.dp)
                    )
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(relatedArticles.take(6), key = { it.id }) { rel ->
                            CarlosCard(
                                modifier = Modifier.width(216.dp),
                                onClick = { onOpenRelated(rel) },
                                contentPadding = PaddingValues(10.dp)
                            ) {
                                AsyncThumbnail(
                                    imageUrl = rel.imageUrl,
                                    contentDescription = rel.title,
                                    fallbackDrawable = fallback,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(16f / 9f),
                                    cornerRadius = 8.dp
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(rel.sourceName, style = MaterialTheme.typography.labelSmall, color = ElectricBlueBright, maxLines = 1)
                                Text(
                                    text = rel.title,
                                    style = MaterialTheme.typography.titleSmall,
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

@Composable
fun DealDetailScreen(
    deal: DealEntity?,
    onBack: () -> Unit,
    onToggleBookmark: (DealEntity) -> Unit
) {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenTopBar(
            title = stringResource(R.string.deals_title),
            onBack = onBack,
            actions = {
                if (deal != null) {
                    IconButton(onClick = { onToggleBookmark(deal) }) {
                        Icon(
                            imageVector = if (deal.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = stringResource(R.string.action_bookmark),
                            tint = if (deal.isBookmarked) ElectricBlueBright else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = {
                        FormatUtils.shareText(context, deal.title, "${deal.title}\n${deal.platform}\n${deal.storeUrl}")
                    }) {
                        Icon(Icons.Outlined.Share, contentDescription = stringResource(R.string.action_share))
                    }
                }
            }
        )
        if (deal == null) return

        val kind = DealKind.fromValue(deal.kind)
        val (badgeRes, fg, bg) = when (kind) {
            DealKind.GIVEAWAY -> Triple(R.string.deal_badge_giveaway, StatusSuccess, StatusSuccessContainer)
            DealKind.FREE_TO_PLAY -> Triple(R.string.deal_badge_f2p, StatusInfo, ElectricBlueSubtle)
            DealKind.DISCOUNT -> Triple(R.string.deal_badge_discount, StatusWarning, StatusWarningContainer)
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                AsyncThumbnail(
                    imageUrl = deal.imageUrl,
                    contentDescription = deal.title,
                    fallbackDrawable = R.drawable.vc_deals_neon_gear,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                )
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusPill(stringResource(badgeRes), fg, bg)
                    StatusPill(deal.platform, ElectricBlueBright, ElectricBlueSubtle)
                }
                Spacer(Modifier.height(8.dp))
                Text(deal.title, style = MaterialTheme.typography.headlineMedium)
            }
            item {
                CarlosCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text(stringResource(R.string.deal_original_price), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = deal.originalPrice ?: stringResource(R.string.label_unavailable),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    textDecoration = if (!deal.originalPrice.isNullOrBlank()) TextDecoration.LineThrough else TextDecoration.None
                                )
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(stringResource(R.string.deal_sale_price), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = if (deal.salePrice == "FREE") stringResource(R.string.label_free)
                                else (deal.salePrice ?: stringResource(R.string.label_unavailable)),
                                style = MaterialTheme.typography.headlineMedium,
                                color = StatusSuccess,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = if (!deal.endDateLabel.isNullOrBlank()) "${stringResource(R.string.deal_end_date)}: ${deal.endDateLabel}"
                        else stringResource(R.string.deal_no_expiry),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (!deal.endDateLabel.isNullOrBlank()) CrownGoldBright else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${stringResource(R.string.label_source)}: ${deal.sourceName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricBlueBright
                    )
                }
            }
            if (deal.description.isNotBlank()) {
                item {
                    Text(deal.description, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            item {
                PrimaryActionButton(
                    text = stringResource(R.string.action_open_store),
                    icon = Icons.AutoMirrored.Outlined.OpenInNew,
                    onClick = { FormatUtils.openExternalUrl(context, deal.storeUrl) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun GameDetailScreen(
    game: GameEntity?,
    onBack: () -> Unit,
    onToggleFavorite: (GameEntity) -> Unit,
    onFetchFullDetails: (String, (GameEntity?) -> Unit) -> Unit
) {
    val context = LocalContext.current
    var detailed by androidx.compose.runtime.remember(game?.id) { androidx.compose.runtime.mutableStateOf(game) }

    androidx.compose.runtime.LaunchedEffect(game?.id) {
        if (game != null) {
            onFetchFullDetails(game.id) { loaded ->
                if (loaded != null) detailed = loaded
            }
        }
    }

    val g = detailed ?: game
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenTopBar(
            title = g?.title ?: stringResource(R.string.library_title),
            onBack = onBack,
            actions = {
                if (g != null) {
                    IconButton(onClick = { onToggleFavorite(g) }) {
                        Icon(
                            imageVector = if (g.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = stringResource(R.string.action_favorite),
                            tint = if (g.isFavorite) StatusDanger else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        )
        if (g == null) return

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                AsyncThumbnail(
                    imageUrl = g.thumbnailUrl,
                    contentDescription = g.title,
                    fallbackDrawable = R.drawable.vc_game_library_arcade,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                )
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusPill(g.genre, ElectricBlueBright, ElectricBlueSubtle)
                    StatusPill(g.platform, StatusSuccess, StatusSuccessContainer)
                }
                Spacer(Modifier.height(8.dp))
                Text(g.title, style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(6.dp))
                Text(g.shortDescription, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            item {
                CarlosCard {
                    DetailSpecRow(stringResource(R.string.library_developer), g.developer)
                    DetailSpecRow(stringResource(R.string.library_publisher), g.publisher)
                    DetailSpecRow(stringResource(R.string.library_release_date), g.releaseDate)
                    DetailSpecRow(stringResource(R.string.label_source), g.sourceName)
                }
            }
            item {
                CarlosCard {
                    Text(stringResource(R.string.library_min_reqs), style = MaterialTheme.typography.titleMedium, color = ElectricBlueBright)
                    Spacer(Modifier.height(8.dp))
                    DetailSpecRow("OS", g.minOs)
                    DetailSpecRow("CPU", g.minProcessor)
                    DetailSpecRow("RAM", g.minMemory)
                    DetailSpecRow("GPU", g.minGraphics)
                    DetailSpecRow("Storage", g.minStorage)
                }
            }
            item {
                InfoNoticeBanner(
                    text = "${stringResource(R.string.library_rec_reqs)}: ${stringResource(R.string.library_rec_unavailable)}",
                    icon = Icons.Outlined.Info
                )
            }
            item {
                CarlosCard {
                    Text(stringResource(R.string.library_opt_guide), style = MaterialTheme.typography.titleMedium, color = ElectricBlueBright)
                    Spacer(Modifier.height(6.dp))
                    Text(stringResource(R.string.library_opt_tips), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (g.gameUrl.startsWith("http")) {
                item {
                    PrimaryActionButton(
                        text = stringResource(R.string.action_open_store),
                        icon = Icons.AutoMirrored.Outlined.OpenInNew,
                        onClick = { FormatUtils.openExternalUrl(context, g.gameUrl) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailSpecRow(label: String, value: String?) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            text = value?.takeIf { it.isNotBlank() } ?: stringResource(R.string.label_unavailable),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Medium
        )
    }
}
