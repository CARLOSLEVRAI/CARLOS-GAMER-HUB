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
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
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
import com.example.ui.components.EditorialBannerHeader
import com.example.ui.components.EmptyStateView
import com.example.ui.components.FilterChipPill
import com.example.ui.components.SecondaryActionButton
import com.example.ui.components.ShimmerPulseCard
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.CrownGoldBright
import com.example.ui.theme.ElectricBlueBright
import com.example.util.FormatUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HardwareNewsScreen(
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
    var selectedCategory by remember { mutableStateOf("all") }
    var visibleCount by remember(query, selectedCategory) { mutableIntStateOf(24) }

    val categories = listOf(
        "all" to R.string.cat_all,
        "nvidia" to R.string.cat_nvidia,
        "amd" to R.string.cat_amd,
        "intel" to R.string.cat_intel,
        "gpu" to R.string.cat_gpu,
        "cpu" to R.string.cat_cpu,
        "motherboard" to R.string.cat_motherboard,
        "ram" to R.string.cat_ram,
        "storage" to R.string.cat_storage,
        "laptops" to R.string.cat_laptops,
        "monitors" to R.string.cat_monitors,
        "drivers" to R.string.cat_drivers,
        "peripherals" to R.string.cat_peripherals
    )

    val counts = remember(articles) {
        val m = mutableMapOf<String, Int>()
        m["all"] = articles.size
        articles.forEach { m[it.category] = (m[it.category] ?: 0) + 1 }
        m
    }

    val filtered = remember(articles, query, selectedCategory) {
        val q = query.trim().lowercase()
        articles.filter { a ->
            val matchCat = selectedCategory == "all" || a.category == selectedCategory
            val matchQ = q.isBlank() ||
                a.title.lowercase().contains(q) ||
                a.summary.lowercase().contains(q) ||
                a.sourceName.lowercase().contains(q)
            matchCat && matchQ
        }
    }
    val paged = remember(filtered, visibleCount) { filtered.take(visibleCount) }

    val bannerDrawable = when (selectedCategory) {
        "cpu", "intel", "amd" -> R.drawable.vc_fps_cpu_silicon
        "peripherals" -> R.drawable.vc_deals_neon_gear
        else -> R.drawable.vc_hw_gpu_neon
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenTopBar(
            title = stringResource(R.string.hardware_title),
            subtitle = if (lastSyncMillis > 0L) {
                stringResource(R.string.label_last_updated, FormatUtils.formatTimestamp(lastSyncMillis, languageCode))
            } else {
                stringResource(R.string.hardware_subtitle)
            },
            onBack = onBack,
            actions = {
                IconButton(onClick = onOpenSourceManager, modifier = Modifier.testTag("hardware_sources_button")) {
                    Icon(Icons.Outlined.Dns, contentDescription = stringResource(R.string.sources_title), tint = CrownGoldBright)
                }
                IconButton(onClick = onRefresh, modifier = Modifier.testTag("hardware_refresh_button")) {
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    EditorialBannerHeader(
                        title = stringResource(R.string.hardware_title),
                        subtitle = stringResource(R.string.hardware_banner_sub),
                        imageRes = bannerDrawable,
                        accent = ElectricBlueBright,
                        badgeLabel = stringResource(R.string.hardware_badge_official)
                    )
                }

                item {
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
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(categories) { (key, res) ->
                            val c = counts[key] ?: 0
                            val label = if (articles.isNotEmpty() && c > 0) "${stringResource(res)} ($c)" else stringResource(res)
                            FilterChipPill(
                                label = label,
                                selected = selectedCategory == key,
                                onClick = { selectedCategory = key }
                            )
                        }
                    }
                }

                when {
                    isRefreshing && articles.isEmpty() -> {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                repeat(3) { ShimmerPulseCard(height = 112.dp) }
                            }
                        }
                    }
                    articles.isEmpty() -> {
                        item {
                            EmptyStateView(
                                title = stringResource(R.string.hardware_empty_title),
                                description = stringResource(R.string.hardware_empty_desc),
                                icon = Icons.Outlined.Memory,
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
                                icon = Icons.Outlined.Memory,
                                actionLabel = stringResource(R.string.action_show_all),
                                onAction = {
                                    selectedCategory = "all"
                                    query = ""
                                }
                            )
                        }
                    }
                    else -> {
                        if (selectedCategory == "all" && query.isBlank() && paged.isNotEmpty()) {
                            val lead = paged.first()
                            item(key = "hw_lead_${lead.id}") {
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
                            item(key = "hw_load_more") {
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
