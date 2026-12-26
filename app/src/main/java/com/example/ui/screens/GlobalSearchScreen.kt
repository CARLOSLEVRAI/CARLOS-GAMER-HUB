package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ArticleEntity
import com.example.data.local.DealEntity
import com.example.data.local.GameEntity
import com.example.data.remote.RssParser
import com.example.ui.components.CarlosCard
import com.example.ui.components.CrackStatusPill
import com.example.ui.components.EmptyStateView
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.SubScreenTopBar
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
    onQueryChange: (String) -> Unit,
    onBack: () -> Unit,
    onArticleClick: (ArticleEntity) -> Unit,
    onGameClick: (GameEntity) -> Unit,
    onDealClick: (DealEntity) -> Unit
) {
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
            EmptyStateView(
                title = stringResource(R.string.search_title),
                description = stringResource(R.string.search_empty_prompt),
                icon = Icons.Outlined.Search
            )
        } else if (results.isEmpty) {
            EmptyStateView(
                title = stringResource(R.string.empty_generic_title),
                description = stringResource(R.string.search_no_results, query),
                icon = Icons.Outlined.Search
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (results.gamingArticles.isNotEmpty()) {
                    item { SectionHeader(stringResource(R.string.news_title), modifier = Modifier.padding(horizontal = 0.dp)) }
                    items(results.gamingArticles, key = { "g_${it.id}" }) { a ->
                        CarlosCard(onClick = { onArticleClick(a) }) {
                            StatusPill(a.sourceName, ElectricBlueBright, ElectricBlueSubtle)
                            Text(a.title, style = MaterialTheme.typography.titleSmall)
                        }
                    }
                }
                if (results.hardwareArticles.isNotEmpty()) {
                    item { SectionHeader(stringResource(R.string.hardware_title), modifier = Modifier.padding(horizontal = 0.dp)) }
                    items(results.hardwareArticles, key = { "h_${it.id}" }) { a ->
                        CarlosCard(onClick = { onArticleClick(a) }) {
                            StatusPill(a.sourceName, ElectricBlueBright, ElectricBlueSubtle)
                            Text(a.title, style = MaterialTheme.typography.titleSmall)
                        }
                    }
                }
                if (results.crackWatchArticles.isNotEmpty()) {
                    item { SectionHeader(stringResource(R.string.crack_title), modifier = Modifier.padding(horizontal = 0.dp)) }
                    items(results.crackWatchArticles, key = { "c_${it.id}" }) { a ->
                        CarlosCard(onClick = { onArticleClick(a) }) {
                            CrackStatusPill(RssParser.inferCrackStatusFromHeadline(a.title, a.summary))
                            Text(a.title, style = MaterialTheme.typography.titleSmall)
                        }
                    }
                }
                if (results.games.isNotEmpty()) {
                    item { SectionHeader(stringResource(R.string.library_title), modifier = Modifier.padding(horizontal = 0.dp)) }
                    items(results.games, key = { "gm_${it.id}" }) { g ->
                        CarlosCard(onClick = { onGameClick(g) }) {
                            StatusPill(g.genre, ElectricBlueBright, ElectricBlueSubtle)
                            Text(g.title, style = MaterialTheme.typography.titleSmall)
                        }
                    }
                }
                if (results.deals.isNotEmpty()) {
                    item { SectionHeader(stringResource(R.string.deals_title), modifier = Modifier.padding(horizontal = 0.dp)) }
                    items(results.deals, key = { "d_${it.id}" }) { d ->
                        CarlosCard(onClick = { onDealClick(d) }) {
                            StatusPill(d.platform, StatusSuccess, StatusSuccessContainer)
                            Text(d.title, style = MaterialTheme.typography.titleSmall)
                        }
                    }
                }
            }
        }
    }
}
