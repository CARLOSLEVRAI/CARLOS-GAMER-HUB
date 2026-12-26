package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.FilterListOff
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ArticleEntity
import com.example.data.remote.RssParser
import com.example.ui.components.CrackStatusPill
import com.example.ui.components.EditorialBannerHeader
import com.example.ui.components.EmptyStateView
import com.example.ui.components.FilterChipPill
import com.example.ui.components.InfoNoticeBanner
import com.example.ui.components.SecondaryActionButton
import com.example.ui.components.ShimmerPulseCard
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.CrownGold
import com.example.ui.theme.CrownGoldBright
import com.example.ui.theme.CrownGoldSubtle
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.StatusDanger
import com.example.util.FormatUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CrackWatchScreen(
    articles: List<ArticleEntity>,
    isRefreshing: Boolean,
    lastSyncMillis: Long,
    languageCode: String,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onOpenSourceManager: () -> Unit,
    onArticleClick: (ArticleEntity) -> Unit,
    onToggleBookmark: (ArticleEntity) -> Unit
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("all") }
    var visibleCount by remember(query, selectedFilter) { mutableIntStateOf(24) }

    val filters = listOf(
        "all" to R.string.cat_all,
        "denuvo" to R.string.cat_denuvo,
        "drm" to R.string.cat_drm,
        "scene" to R.string.cat_scene,
        "anti_piracy" to R.string.cat_anti_piracy,
        "preservation" to R.string.cat_preservation,
        "cracked" to R.string.crack_status_cracked,
        "not_cracked" to R.string.crack_status_not_cracked,
        "unconfirmed" to R.string.crack_status_unconfirmed,
        "drm_free" to R.string.crack_status_drm_free,
        "unknown" to R.string.crack_status_unknown
    )

    val countsByFilter = remember(articles) {
        val map = mutableMapOf<String, Int>()
        map["all"] = articles.size
        articles.forEach { a ->
            val inferred = RssParser.inferCrackStatusFromHeadline(a.title, a.summary).value
            map[inferred] = (map[inferred] ?: 0) + 1
            map[a.category] = (map[a.category] ?: 0) + 1
        }
        map
    }

    val filtered = remember(articles, query, selectedFilter) {
        val q = query.trim().lowercase()
        articles.filter { a ->
            val inferred = RssParser.inferCrackStatusFromHeadline(a.title, a.summary).value
            val matchFilter = selectedFilter == "all" || inferred == selectedFilter || a.category == selectedFilter
            val matchQ = q.isBlank() ||
                a.title.lowercase().contains(q) ||
                a.summary.lowercase().contains(q) ||
                a.sourceName.lowercase().contains(q)
            matchFilter && matchQ
        }
    }
    val paged = remember(filtered, visibleCount) { filtered.take(visibleCount) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenTopBar(
            title = stringResource(R.string.crack_title),
            subtitle = if (lastSyncMillis > 0L) {
                stringResource(R.string.label_last_updated, FormatUtils.formatTimestamp(lastSyncMillis, languageCode))
            } else {
                stringResource(R.string.crack_subtitle)
            },
            onBack = onBack,
            actions = {
                IconButton(onClick = onOpenSourceManager, modifier = Modifier.testTag("crack_sources_button")) {
                    Icon(Icons.Outlined.Dns, contentDescription = stringResource(R.string.sources_title), tint = CrownGoldBright)
                }
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier.testTag("crack_refresh_button")
                ) {
                    if (isRefreshing) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = ElectricBlueBright)
                    } else {
                        Icon(Icons.Outlined.Refresh, contentDescription = stringResource(R.string.action_refresh), tint = ElectricBlueBright)
                    }
                }
            }
        )

        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier.weight(1f)
        ) {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    EditorialBannerHeader(
                        title = stringResource(R.string.crack_title),
                        subtitle = stringResource(R.string.crack_banner_sub),
                        imageRes = R.drawable.vc_crack_watch_cyber,
                        accent = StatusDanger,
                        badgeLabel = stringResource(R.string.crack_news_only_badge)
                    )
                }

                item {
                    InfoNoticeBanner(
                        text = stringResource(R.string.crack_policy_banner),
                        accent = CrownGold,
                        background = CrownGoldSubtle,
                        icon = Icons.Outlined.Shield
                    )
                }

                item {
                    Text(
                        text = stringResource(R.string.crack_status_note),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                item {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = ElectricBlueBright) },
                        placeholder = { Text(stringResource(R.string.crack_search_hint), style = MaterialTheme.typography.bodyMedium) },
                        shape = MaterialTheme.shapes.small,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricBlueBright,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("crack_search_input")
                    )
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(filters) { (key, res) ->
                            val count = countsByFilter[key] ?: 0
                            val chipLabel = if (articles.isNotEmpty() && count > 0) {
                                "${stringResource(res)} ($count)"
                            } else {
                                stringResource(res)
                            }
                            FilterChipPill(
                                label = chipLabel,
                                selected = selectedFilter == key,
                                onClick = { selectedFilter = key }
                            )
                        }
                    }
                }

                when {
                    isRefreshing && articles.isEmpty() -> {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                repeat(3) { ShimmerPulseCard(height = 108.dp) }
                            }
                        }
                    }
                    articles.isEmpty() -> {
                        item {
                            EmptyStateView(
                                title = stringResource(R.string.crack_empty_title),
                                description = stringResource(R.string.crack_empty_desc),
                                icon = Icons.Outlined.Shield,
                                actionLabel = stringResource(R.string.action_refresh),
                                onAction = onRefresh
                            )
                        }
                    }
                    filtered.isEmpty() -> {
                        item {
                            EmptyStateView(
                                title = stringResource(R.string.filter_empty_title),
                                description = stringResource(R.string.filter_empty_desc, articles.size),
                                icon = Icons.Outlined.FilterListOff,
                                actionLabel = stringResource(R.string.action_show_all),
                                onAction = {
                                    selectedFilter = "all"
                                    query = ""
                                }
                            )
                        }
                    }
                    else -> {
                        items(paged, key = { it.id }) { report ->
                            val status = RssParser.inferCrackStatusFromHeadline(report.title, report.summary)
                            ArticleRowCard(
                                article = report,
                                onClick = { onArticleClick(report) },
                                onBookmark = { onToggleBookmark(report) },
                                onShare = {
                                    FormatUtils.shareText(context, report.title, "${report.title}\n${report.sourceName}\n${report.url}")
                                },
                                extraBadge = { CrackStatusPill(status) }
                            )
                        }
                        if (filtered.size > paged.size) {
                            item(key = "cw_load_more") {
                                Spacer(Modifier.height(4.dp))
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
