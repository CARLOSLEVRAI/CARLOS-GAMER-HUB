package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ArticleEntity
import com.example.data.local.GameEntity
import com.example.data.local.PcBuildEntity
import com.example.data.local.RecentlyViewedEntity
import com.example.ui.components.CarlosCard
import com.example.ui.components.EmptyStateView
import com.example.ui.components.SectionHeader
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.ElectricBlueBright

@Composable
fun FavoritesScreen(
    bookmarkedArticles: List<ArticleEntity>,
    favoriteGames: List<GameEntity>,
    savedBuilds: List<PcBuildEntity>,
    recentlyViewed: List<RecentlyViewedEntity>,
    onBack: () -> Unit,
    onArticleClick: (ArticleEntity) -> Unit,
    onGameClick: (GameEntity) -> Unit,
    onBuildClick: (PcBuildEntity) -> Unit,
    onRecentClick: (RecentlyViewedEntity) -> Unit
) {
    val allEmpty = bookmarkedArticles.isEmpty() && favoriteGames.isEmpty() && savedBuilds.isEmpty() && recentlyViewed.isEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenTopBar(title = stringResource(R.string.favorites_title), onBack = onBack)

        if (allEmpty) {
            EmptyStateView(
                title = stringResource(R.string.favorites_title),
                description = stringResource(R.string.favorites_empty),
                icon = Icons.Outlined.BookmarkBorder
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (bookmarkedArticles.isNotEmpty()) {
                    item { SectionHeader(stringResource(R.string.favorites_articles), modifier = Modifier.padding(horizontal = 0.dp)) }
                    items(bookmarkedArticles, key = { "ba_${it.id}" }) { a ->
                        CarlosCard(onClick = { onArticleClick(a) }) {
                            Text(a.title, style = MaterialTheme.typography.titleSmall)
                            Text(a.sourceName, style = MaterialTheme.typography.labelSmall, color = ElectricBlueBright)
                        }
                    }
                }
                if (favoriteGames.isNotEmpty()) {
                    item { SectionHeader(stringResource(R.string.favorites_games), modifier = Modifier.padding(horizontal = 0.dp)) }
                    items(favoriteGames, key = { "fg_${it.id}" }) { g ->
                        CarlosCard(onClick = { onGameClick(g) }) {
                            Text(g.title, style = MaterialTheme.typography.titleSmall)
                            Text("${g.genre} • ${g.platform}", style = MaterialTheme.typography.labelSmall, color = ElectricBlueBright)
                        }
                    }
                }
                if (savedBuilds.isNotEmpty()) {
                    item { SectionHeader(stringResource(R.string.favorites_builds), modifier = Modifier.padding(horizontal = 0.dp)) }
                    items(savedBuilds, key = { "sb_${it.id}" }) { b ->
                        CarlosCard(onClick = { onBuildClick(b) }) {
                            Text(b.name, style = MaterialTheme.typography.titleSmall)
                            Text("${b.estimatedWatts}W draw • Rec PSU ${b.recommendedPsuWatts}W", style = MaterialTheme.typography.labelSmall, color = ElectricBlueBright)
                        }
                    }
                }
                if (recentlyViewed.isNotEmpty()) {
                    item { SectionHeader(stringResource(R.string.favorites_recent), modifier = Modifier.padding(horizontal = 0.dp)) }
                    items(recentlyViewed, key = { it.itemKey }) { r ->
                        CarlosCard(onClick = { onRecentClick(r) }) {
                            Text(r.title, style = MaterialTheme.typography.titleSmall)
                            Text(r.subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}
