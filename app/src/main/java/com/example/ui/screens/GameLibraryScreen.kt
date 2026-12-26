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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SportsEsports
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.GameEntity
import com.example.ui.components.AsyncThumbnail
import com.example.ui.components.CarlosCard
import com.example.ui.components.EditorialBannerHeader
import com.example.ui.components.EmptyStateView
import com.example.ui.components.FilterChipPill
import com.example.ui.components.ShimmerPulseCard
import com.example.ui.components.StatusPill
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.ElectricBlueSubtle
import com.example.ui.theme.StatusDanger

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameLibraryScreen(
    games: List<GameEntity>,
    isRefreshing: Boolean,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onGameClick: (GameEntity) -> Unit,
    onToggleFavorite: (GameEntity) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedGenre by remember { mutableStateOf("All") }
    var favoritesOnly by remember { mutableStateOf(false) }

    val genres = remember(games) {
        listOf("All") + games.map { it.genre }.filter { it.isNotBlank() }.distinct().sorted().take(12)
    }

    val filtered = remember(games, query, selectedGenre, favoritesOnly) {
        val q = query.trim().lowercase()
        games.filter { g ->
            val matchFav = !favoritesOnly || g.isFavorite
            val matchGenre = selectedGenre == "All" || g.genre == selectedGenre
            val matchQ = q.isBlank() ||
                g.title.lowercase().contains(q) ||
                g.genre.lowercase().contains(q) ||
                g.developer.lowercase().contains(q) ||
                g.publisher.lowercase().contains(q)
            matchFav && matchGenre && matchQ
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenTopBar(
            title = stringResource(R.string.library_title),
            subtitle = stringResource(R.string.library_subtitle),
            onBack = onBack,
            actions = {
                IconButton(onClick = onRefresh, modifier = Modifier.testTag("library_refresh_button")) {
                    if (isRefreshing) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = ElectricBlue)
                    } else {
                        Icon(Icons.Outlined.Refresh, contentDescription = stringResource(R.string.action_refresh), tint = ElectricBlue)
                    }
                }
            }
        )

        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize()
        ) {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    EditorialBannerHeader(
                        title = stringResource(R.string.library_title),
                        subtitle = stringResource(R.string.library_subtitle),
                        imageRes = R.drawable.vc_game_library_arcade,
                        accent = CyanAccent,
                        badgeLabel = if (games.isNotEmpty()) "${games.size} PC Titles" else "FreeToGame API"
                    )
                }

                item {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = ElectricBlue) },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { query = "" }) {
                                    Icon(Icons.Outlined.Clear, contentDescription = stringResource(R.string.action_clear))
                                }
                            }
                        },
                        placeholder = { Text(stringResource(R.string.library_search_hint), style = MaterialTheme.typography.bodyMedium) },
                        shape = MaterialTheme.shapes.small,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricBlue,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChipPill(
                                label = stringResource(R.string.library_favorites_only),
                                selected = favoritesOnly,
                                onClick = { favoritesOnly = !favoritesOnly }
                            )
                        }
                        items(genres) { genre ->
                            FilterChipPill(
                                label = if (genre == "All") stringResource(R.string.cat_all) else genre,
                                selected = selectedGenre == genre,
                                onClick = { selectedGenre = genre }
                            )
                        }
                    }
                }

                if (isRefreshing && games.isEmpty()) {
                    items(4) { ShimmerPulseCard(height = 92.dp) }
                } else if (games.isEmpty()) {
                    item {
                        EmptyStateView(
                            title = stringResource(R.string.library_empty_title),
                            description = stringResource(R.string.library_empty_desc),
                            icon = Icons.Outlined.SportsEsports,
                            actionLabel = stringResource(R.string.action_refresh),
                            onAction = onRefresh
                        )
                    }
                } else if (filtered.isEmpty()) {
                    item {
                        EmptyStateView(
                            title = stringResource(R.string.filter_empty_title),
                            description = stringResource(R.string.filter_empty_desc, games.size),
                            icon = Icons.Outlined.SportsEsports,
                            actionLabel = stringResource(R.string.action_show_all),
                            onAction = {
                                query = ""
                                selectedGenre = "All"
                                favoritesOnly = false
                            }
                        )
                    }
                } else {
                    items(filtered, key = { it.id }) { game ->
                        CarlosCard(onClick = { onGameClick(game) }, contentPadding = PaddingValues(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                AsyncThumbnail(
                                    imageUrl = game.thumbnailUrl,
                                    contentDescription = game.title,
                                    fallbackDrawable = R.drawable.vc_game_library_arcade,
                                    modifier = Modifier.size(84.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    StatusPill(game.genre, ElectricBlueBright, ElectricBlueSubtle)
                                    Spacer(Modifier.height(4.dp))
                                    Text(game.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        text = "${game.developer.ifBlank { game.publisher }} • ${game.releaseDate}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = game.shortDescription,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(onClick = { onToggleFavorite(game) }) {
                                    Icon(
                                        imageVector = if (game.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                        contentDescription = stringResource(R.string.action_favorite),
                                        tint = if (game.isFavorite) StatusDanger else MaterialTheme.colorScheme.onSurfaceVariant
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
