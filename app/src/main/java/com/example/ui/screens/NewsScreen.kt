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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ArticleEntity
import com.example.ui.components.AsyncThumbnail
import com.example.ui.components.CarlosCard
import com.example.ui.components.EmptyStateView
import com.example.ui.components.FilterChipPill
import com.example.ui.components.SecondaryActionButton
import com.example.ui.components.ShimmerPulseCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.CrownGoldBright
import com.example.ui.theme.CrownGoldSubtle
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.ElectricBlueSubtle
import com.example.util.FormatUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsScreen(
    articles: List<ArticleEntity>,
    isRefreshing: Boolean,
    lastSyncMillis: Long,
    languageCode: String,
    onRefresh: () -> Unit,
    onArticleClick: (ArticleEntity) -> Unit,
    onToggleBookmark: (ArticleEntity) -> Unit,
    onOpenHardware: () -> Unit,
    onOpenCrackWatch: () -> Unit,
    onOpenDeals: () -> Unit,
    onOpenSourceManager: () -> Unit
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("all") }
    var visibleCount by remember(query, selectedCategory) { mutableIntStateOf(24) }

    val categories = listOf(
        "all" to R.string.cat_all,
        "trending" to R.string.cat_trending,
        "pc" to R.string.cat_pc,
        "playstation" to R.string.cat_playstation,
        "xbox" to R.string.cat_xbox,
        "nintendo" to R.string.cat_nintendo,
        "steam" to R.string.cat_steam,
        "epic" to R.string.cat_epic,
        "industry" to R.string.cat_industry
    )

    val filtered = remember(articles, query, selectedCategory) {
        val q = query.trim().lowercase()
        articles.filter { article ->
            val matchCat = when (selectedCategory) {
                "all" -> true
                "trending" -> article.isTrending
                else -> article.category == selectedCategory
            }
            val matchQ = q.isBlank() ||
                article.title.lowercase().contains(q) ||
                article.summary.lowercase().contains(q) ||
                article.sourceName.lowercase().contains(q)
            matchCat && matchQ
        }
    }

    val paged = remember(filtered, visibleCount) { filtered.take(visibleCount) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.news_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = if (lastSyncMillis > 0L) {
                        stringResource(R.string.label_last_updated, FormatUtils.formatTimestamp(lastSyncMillis, languageCode))
                    } else {
                        stringResource(R.string.news_subtitle)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = onOpenSourceManager,
                modifier = Modifier.testTag("news_sources_button")
            ) {
                Icon(Icons.Outlined.Dns, contentDescription = stringResource(R.string.sources_title), tint = CrownGoldBright)
            }
            IconButton(
                onClick = onRefresh,
                modifier = Modifier.testTag("news_refresh_button")
            ) {
                if (isRefreshing) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = ElectricBlueBright)
                } else {
                    Icon(Icons.Outlined.Refresh, contentDescription = stringResource(R.string.action_refresh), tint = ElectricBlueBright)
                }
            }
        }

        // Sibling editorial sections
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                SecondaryActionButton(
                    text = stringResource(R.string.hardware_title),
                    icon = Icons.Outlined.Memory,
                    onClick = onOpenHardware
                )
            }
            item {
                SecondaryActionButton(
                    text = stringResource(R.string.crack_title),
                    icon = Icons.Outlined.Shield,
                    onClick = onOpenCrackWatch
                )
            }
            item {
                SecondaryActionButton(
                    text = stringResource(R.string.deals_title),
                    icon = Icons.Outlined.LocalOffer,
                    onClick = onOpenDeals
                )
            }
        }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            singleLine = true,
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = ElectricBlueBright) },
            placeholder = { Text(stringResource(R.string.news_search_hint), style = MaterialTheme.typography.bodyMedium) },
            shape = MaterialTheme.shapes.small,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ElectricBlueBright,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .testTag("news_search_input")
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { (key, labelRes) ->
                FilterChipPill(
                    label = stringResource(labelRes),
                    selected = selectedCategory == key,
                    onClick = { selectedCategory = key }
                )
            }
        }

        Spacer(Modifier.height(4.dp))

        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier.weight(1f)
        ) {
            when {
                isRefreshing && articles.isEmpty() -> {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        repeat(4) { ShimmerPulseCard(height = 112.dp) }
                    }
                }
                articles.isEmpty() -> {
                    EmptyStateView(
                        title = stringResource(R.string.news_empty_title),
                        description = stringResource(R.string.news_empty_desc),
                        icon = Icons.Outlined.Newspaper,
                        actionLabel = stringResource(R.string.action_refresh),
                        onAction = onRefresh
                    )
                }
                filtered.isEmpty() -> {
                    EmptyStateView(
                        title = stringResource(R.string.filter_empty_title),
                        description = stringResource(R.string.filter_empty_desc, articles.size),
                        icon = Icons.Outlined.Newspaper,
                        actionLabel = stringResource(R.string.action_show_all),
                        onAction = {
                            selectedCategory = "all"
                            query = ""
                        }
                    )
                }
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Lead editorial hero story
                        if (selectedCategory == "all" && query.isBlank() && paged.isNotEmpty()) {
                            val lead = paged.first()
                            item(key = "lead_${lead.id}") {
                                FeaturedArticleCard(
                                    article = lead,
                                    onClick = { onArticleClick(lead) },
                                    onBookmark = { onToggleBookmark(lead) },
                                    onShare = {
                                        FormatUtils.shareText(context, lead.title, "${lead.title}\n${lead.sourceName}\n${lead.url}")
                                    }
                                )
                            }
                            items(paged.drop(1), key = { it.id }) { article ->
                                ArticleRowCard(
                                    article = article,
                                    onClick = { onArticleClick(article) },
                                    onBookmark = { onToggleBookmark(article) },
                                    onShare = {
                                        FormatUtils.shareText(context, article.title, "${article.title}\n${article.sourceName}\n${article.url}")
                                    }
                                )
                            }
                        } else {
                            items(paged, key = { it.id }) { article ->
                                ArticleRowCard(
                                    article = article,
                                    onClick = { onArticleClick(article) },
                                    onBookmark = { onToggleBookmark(article) },
                                    onShare = {
                                        FormatUtils.shareText(context, article.title, "${article.title}\n${article.sourceName}\n${article.url}")
                                    }
                                )
                            }
                        }
                        if (filtered.size > paged.size) {
                            item(key = "load_more") {
                                SecondaryActionButton(
                                    text = stringResource(R.string.action_load_more, filtered.size - paged.size),
                                    onClick = { visibleCount += 24 },
                                    modifier = Modifier.fillMaxWidth()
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
fun FeaturedArticleCard(
    article: ArticleEntity,
    onClick: () -> Unit,
    onBookmark: () -> Unit,
    onShare: () -> Unit,
    extraBadge: (@Composable () -> Unit)? = null
) {
    val fallback = when (article.section) {
        "hardware" -> R.drawable.vc_hw_gpu_neon
        "crack_watch" -> R.drawable.vc_crack_watch_cyber
        else -> R.drawable.vc_gaming_news_skyline
    }
    CarlosCard(
        onClick = onClick,
        borderColor = if (article.section == "hardware") CrownGoldBright.copy(alpha = 0.45f) else ElectricBlue.copy(alpha = 0.45f),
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
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (extraBadge != null) extraBadge()
                StatusPill(
                    text = article.sourceName,
                    textColor = if (article.section == "hardware") CrownGoldBright else ElectricBlueBright,
                    backgroundColor = if (article.section == "hardware") CrownGoldSubtle else ElectricBlueSubtle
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
            Spacer(Modifier.height(8.dp))
            Text(
                text = article.title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = article.summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = onBookmark) {
                    Icon(
                        imageVector = if (article.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = stringResource(R.string.action_bookmark),
                        tint = if (article.isBookmarked) ElectricBlueBright else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onShare) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = stringResource(R.string.action_share),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun ArticleRowCard(
    article: ArticleEntity,
    onClick: () -> Unit,
    onBookmark: () -> Unit,
    onShare: () -> Unit,
    extraBadge: (@Composable () -> Unit)? = null
) {
    val fallback = when (article.section) {
        "hardware" -> R.drawable.vc_hw_gpu_neon
        "crack_watch" -> R.drawable.vc_crack_watch_cyber
        else -> R.drawable.vc_gaming_news_skyline
    }
    CarlosCard(
        onClick = onClick,
        contentPadding = PaddingValues(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            AsyncThumbnail(
                imageUrl = article.imageUrl,
                contentDescription = article.title,
                fallbackDrawable = fallback,
                modifier = Modifier.size(96.dp),
                cornerRadius = 10.dp
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (extraBadge != null) {
                        extraBadge()
                    }
                    StatusPill(
                        text = article.sourceName,
                        textColor = if (article.section == "hardware") CrownGoldBright else ElectricBlueBright,
                        backgroundColor = if (article.section == "hardware") CrownGoldSubtle else ElectricBlueSubtle
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = article.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = article.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = article.publishedLabel.ifBlank { stringResource(R.string.label_unknown) },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBookmark) {
                    Icon(
                        imageVector = if (article.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = stringResource(R.string.action_bookmark),
                        tint = if (article.isBookmarked) ElectricBlueBright else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.width(2.dp))
                IconButton(onClick = onShare) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = stringResource(R.string.action_share),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
