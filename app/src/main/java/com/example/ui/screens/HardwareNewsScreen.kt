package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.ArticleEntity
import com.example.ui.components.EmptyStateView
import com.example.ui.components.FilterChipPill
import com.example.ui.components.ShimmerPulseCard
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.ElectricBlue
import com.example.util.FormatUtils

@Composable
fun HardwareNewsScreen(
    articles: List<ArticleEntity>,
    isRefreshing: Boolean,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onArticleClick: (ArticleEntity) -> Unit,
    onToggleBookmark: (ArticleEntity) -> Unit
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("all") }

    val categories = listOf(
        "all" to R.string.cat_all,
        "nvidia" to R.string.cat_nvidia,
        "amd" to R.string.cat_amd,
        "intel" to R.string.cat_intel,
        "gpu" to R.string.cat_gpu,
        "cpu" to R.string.cat_cpu,
        "motherboard" to R.string.cat_motherboard,
        "storage" to R.string.cat_storage,
        "monitors" to R.string.cat_monitors,
        "laptops" to R.string.cat_laptops,
        "drivers" to R.string.cat_drivers
    )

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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenTopBar(
            title = stringResource(R.string.hardware_title),
            subtitle = stringResource(R.string.hardware_subtitle),
            onBack = onBack,
            actions = {
                IconButton(onClick = onRefresh, modifier = Modifier.testTag("hardware_refresh_button")) {
                    if (isRefreshing) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = ElectricBlue)
                    } else {
                        Icon(Icons.Outlined.Refresh, contentDescription = stringResource(R.string.action_refresh), tint = ElectricBlue)
                    }
                }
            }
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .aspectRatio(16f / 5.4f)
                .clip(MaterialTheme.shapes.medium)
        ) {
            AsyncImage(
                model = R.drawable.img_hardware_banner,
                contentDescription = stringResource(R.string.hardware_title),
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(Brush.horizontalGradient(listOf(Color.Black.copy(alpha = 0.8f), Color.Transparent)))
            )
            Text(
                text = stringResource(R.string.hardware_subtitle),
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(14.dp)
            )
        }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            singleLine = true,
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = ElectricBlue) },
            placeholder = { Text(stringResource(R.string.news_search_hint), style = MaterialTheme.typography.bodyMedium) },
            shape = MaterialTheme.shapes.small,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ElectricBlue,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { (key, res) ->
                FilterChipPill(
                    label = stringResource(res),
                    selected = selectedCategory == key,
                    onClick = { selectedCategory = key }
                )
            }
        }

        Spacer(Modifier.height(4.dp))

        if (isRefreshing && articles.isEmpty()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                repeat(3) { ShimmerPulseCard(height = 104.dp) }
            }
        } else if (articles.isEmpty()) {
            EmptyStateView(
                title = stringResource(R.string.hardware_empty_title),
                description = stringResource(R.string.hardware_empty_desc),
                icon = Icons.Outlined.Memory,
                actionLabel = stringResource(R.string.action_refresh),
                onAction = onRefresh
            )
        } else if (filtered.isEmpty()) {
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
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered, key = { it.id }) { article ->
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
        }
    }
}
