package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ArticleEntity
import com.example.data.local.DealEntity
import com.example.data.local.GameEntity
import com.example.data.local.SearchHistoryEntity
import com.example.data.remote.RssParser
import com.example.ui.components.AsyncThumbnail
import com.example.ui.components.CarlosCard
import com.example.ui.components.CrackStatusPill
import com.example.ui.components.EmptyStateView
import com.example.ui.components.FilterChipPill
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.CrownGoldBright
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.ElectricBlueSubtle
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessContainer
import com.example.ui.viewmodel.GlobalSearchResults

@Composable
fun GlobalSearchScreen(
    query: String,
    results: GlobalSearchResults,
    searchHistory: List<SearchHistoryEntity>,
    onQueryChange: (String) -> Unit,
    onCommitSearch: (String) -> Unit,
    onDeleteHistory: (String) -> Unit,
    onClearHistory: () -> Unit,
    onBack: () -> Unit,
    onArticleClick: (ArticleEntity) -> Unit,
    onGameClick: (GameEntity) -> Unit,
    onDealClick: (DealEntity) -> Unit
) {
    val focusManager = LocalFocusManager.current
    var selectedFilter by remember { mutableStateOf("all") }
    var sortByLatest by remember { mutableStateOf(false) }

    val lowerQuery = remember(query) { query.trim().lowercase() }

    fun rankArticles(list: List<ArticleEntity>): List<ArticleEntity> =
        if (sortByLatest) {
            list.sortedByDescending { it.publishedAt }
        } else {
            list.sortedByDescending { a ->
                val titleHit = if (a.title.lowercase().contains(lowerQuery)) 10 else 0
                val exactPrefix = if (a.title.lowercase().startsWith(lowerQuery)) 5 else 0
                titleHit + exactPrefix
            }
        }

    val gamingList = remember(results.gamingArticles, selectedFilter, sortByLatest, lowerQuery) {
        if (selectedFilter == "all" || selectedFilter == "gaming") rankArticles(results.gamingArticles) else emptyList()
    }
    val hardwareList = remember(results.hardwareArticles, selectedFilter, sortByLatest, lowerQuery) {
        if (selectedFilter == "all" || selectedFilter == "hardware") rankArticles(results.hardwareArticles) else emptyList()
    }
    val crackList = remember(results.crackWatchArticles, selectedFilter, sortByLatest, lowerQuery) {
        if (selectedFilter == "all" || selectedFilter == "crack_watch") rankArticles(results.crackWatchArticles) else emptyList()
    }
    val gamesList = remember(results.games, selectedFilter) {
        if (selectedFilter == "all" || selectedFilter == "games") results.games else emptyList()
    }
    val dealsList = remember(results.deals, selectedFilter) {
        if (selectedFilter == "all" || selectedFilter == "deals") results.deals else emptyList()
    }

    val visibleTotal = gamingList.size + hardwareList.size + crackList.size + gamesList.size + dealsList.size

    val filters = listOf(
        Triple("all", R.string.cat_all, results.totalCount),
        Triple("gaming", R.string.news_title, results.gamingArticles.size),
        Triple("hardware", R.string.hardware_title, results.hardwareArticles.size),
        Triple("crack_watch", R.string.crack_title, results.crackWatchArticles.size),
        Triple("games", R.string.library_title, results.games.size),
        Triple("deals", R.string.deals_title, results.deals.size)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenTopBar(title = stringResource(R.string.search_title), onBack = onBack)

        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            singleLine = true,
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = ElectricBlue) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Outlined.Clear, contentDescription = stringResource(R.string.action_clear))
                    }
                }
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(
                onSearch = {
                    if (query.isNotBlank()) onCommitSearch(query.trim())
                    focusManager.clearFocus()
                }
            ),
            placeholder = { Text(stringResource(R.string.search_hint), style = MaterialTheme.typography.bodyMedium) },
            shape = MaterialTheme.shapes.small,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ElectricBlue,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .testTag("global_search_input")
        )

        if (query.isBlank()) {
            if (searchHistory.isEmpty()) {
                EmptyStateView(
                    title = stringResource(R.string.search_title),
                    description = stringResource(R.string.search_empty_prompt),
                    icon = Icons.Outlined.Search
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.search_history_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = CrownGoldBright
                            )
                            TextButton(
                                onClick = onClearHistory,
                                modifier = Modifier.testTag("search_clear_history")
                            ) {
                                Icon(Icons.Outlined.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp), tint = ElectricBlueBright)
                                Spacer(Modifier.width(4.dp))
                                Text(stringResource(R.string.search_clear_history), color = ElectricBlueBright)
                            }
                        }
                    }
                    items(searchHistory, key = { it.query }) { item ->
                        CarlosCard(
                            onClick = {
                                onQueryChange(item.query)
                                onCommitSearch(item.query)
                            },
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Outlined.History, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = item.query,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                IconButton(onClick = { onDeleteHistory(item.query) }) {
                                    Icon(
                                        Icons.Outlined.Close,
                                        contentDescription = stringResource(R.string.action_delete),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filters) { (key, labelRes, count) ->
                    val label = if (count > 0) "${stringResource(labelRes)} ($count)" else stringResource(labelRes)
                    FilterChipPill(
                        label = label,
                        selected = selectedFilter == key,
                        onClick = { selectedFilter = key }
                    )
                }
            }

            if (results.isEmpty || visibleTotal == 0) {
                EmptyStateView(
                    title = stringResource(R.string.empty_generic_title),
                    description = stringResource(R.string.search_no_results, query),
                    icon = Icons.Outlined.Search,
                    actionLabel = if (selectedFilter != "all") stringResource(R.string.action_show_all) else null,
                    onAction = if (selectedFilter != "all") { { selectedFilter = "all" } } else null
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FilterChipPill(
                                label = stringResource(R.string.search_sort_relevance),
                                selected = !sortByLatest,
                                onClick = { sortByLatest = false }
                            )
                            FilterChipPill(
                                label = stringResource(R.string.search_sort_latest),
                                selected = sortByLatest,
                                onClick = { sortByLatest = true }
                            )
                        }
                    }

                    if (gamingList.isNotEmpty()) {
                        item { SectionHeader(stringResource(R.string.news_title), modifier = Modifier.padding(horizontal = 0.dp)) }
                        items(gamingList, key = { "g_${it.id}" }) { a ->
                            SearchArticleRow(
                                article = a,
                                fallbackRes = R.drawable.vc_gaming_news_skyline,
                                onClick = {
                                    onCommitSearch(query.trim())
                                    onArticleClick(a)
                                }
                            )
                        }
                    }
                    if (hardwareList.isNotEmpty()) {
                        item { SectionHeader(stringResource(R.string.hardware_title), modifier = Modifier.padding(horizontal = 0.dp)) }
                        items(hardwareList, key = { "h_${it.id}" }) { a ->
                            SearchArticleRow(
                                article = a,
                                fallbackRes = R.drawable.vc_hw_gpu_neon,
                                onClick = {
                                    onCommitSearch(query.trim())
                                    onArticleClick(a)
                                }
                            )
                        }
                    }
                    if (crackList.isNotEmpty()) {
                        item { SectionHeader(stringResource(R.string.crack_title), modifier = Modifier.padding(horizontal = 0.dp)) }
                        items(crackList, key = { "c_${it.id}" }) { a ->
                            SearchArticleRow(
                                article = a,
                                fallbackRes = R.drawable.vc_crack_watch_cyber,
                                showCrackPill = true,
                                onClick = {
                                    onCommitSearch(query.trim())
                                    onArticleClick(a)
                                }
                            )
                        }
                    }
                    if (gamesList.isNotEmpty()) {
                        item { SectionHeader(stringResource(R.string.library_title), modifier = Modifier.padding(horizontal = 0.dp)) }
                        items(gamesList, key = { "gm_${it.id}" }) { g ->
                            CarlosCard(
                                onClick = {
                                    onCommitSearch(query.trim())
                                    onGameClick(g)
                                },
                                contentPadding = PaddingValues(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    AsyncThumbnail(
                                        imageUrl = g.thumbnailUrl,
                                        contentDescription = g.title,
                                        fallbackDrawable = R.drawable.vc_game_library_arcade,
                                        modifier = Modifier.size(64.dp),
                                        cornerRadius = 10.dp
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        StatusPill(g.genre, ElectricBlueBright, ElectricBlueSubtle)
                                        Spacer(Modifier.height(4.dp))
                                        Text(g.title, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }
                    if (dealsList.isNotEmpty()) {
                        item { SectionHeader(stringResource(R.string.deals_title), modifier = Modifier.padding(horizontal = 0.dp)) }
                        items(dealsList, key = { "d_${it.id}" }) { d ->
                            CarlosCard(
                                onClick = {
                                    onCommitSearch(query.trim())
                                    onDealClick(d)
                                },
                                contentPadding = PaddingValues(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    AsyncThumbnail(
                                        imageUrl = d.imageUrl,
                                        contentDescription = d.title,
                                        fallbackDrawable = R.drawable.vc_deals_neon_gear,
                                        modifier = Modifier.size(64.dp),
                                        cornerRadius = 10.dp
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        StatusPill(d.platform, StatusSuccess, StatusSuccessContainer)
                                        Spacer(Modifier.height(4.dp))
                                        Text(d.title, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    }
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
private fun SearchArticleRow(
    article: ArticleEntity,
    fallbackRes: Int,
    showCrackPill: Boolean = false,
    onClick: () -> Unit
) {
    CarlosCard(onClick = onClick, contentPadding = PaddingValues(10.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AsyncThumbnail(
                imageUrl = article.imageUrl,
                contentDescription = article.title,
                fallbackDrawable = fallbackRes,
                modifier = Modifier.size(68.dp),
                cornerRadius = 10.dp
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (showCrackPill) {
                        CrackStatusPill(RssParser.inferCrackStatusFromHeadline(article.title, article.summary))
                    }
                    StatusPill(article.sourceName, ElectricBlueBright, ElectricBlueSubtle)
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = article.title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
