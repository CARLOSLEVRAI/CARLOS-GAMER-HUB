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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.DealEntity
import com.example.data.model.DealKind
import com.example.ui.components.AsyncThumbnail
import com.example.ui.components.CarlosCard
import com.example.ui.components.EditorialBannerHeader
import com.example.ui.components.EmptyStateView
import com.example.ui.components.FilterChipPill
import com.example.ui.components.ShimmerPulseCard
import com.example.ui.components.StatusPill
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.CrownGoldBright
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.ElectricBlueSubtle
import com.example.ui.theme.StatusInfo
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessContainer
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningContainer
import com.example.util.FormatUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DealsScreen(
    deals: List<DealEntity>,
    isRefreshing: Boolean,
    lastSyncMillis: Long,
    languageCode: String,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onDealClick: (DealEntity) -> Unit
) {
    var selectedTab by remember { mutableStateOf("all") }

    val tabs = listOf(
        "all" to R.string.deals_tab_all,
        "epic_giveaway" to R.string.deals_tab_epic,
        "steam_deal" to R.string.deals_tab_steam,
        DealKind.GIVEAWAY.value to R.string.deals_tab_giveaways,
        DealKind.DISCOUNT.value to R.string.deals_tab_discounts,
        DealKind.FREE_TO_PLAY.value to R.string.deals_tab_f2p
    )

    val filtered = remember(deals, selectedTab) {
        when (selectedTab) {
            "all" -> deals
            "epic_giveaway" -> deals.filter { it.kind == DealKind.GIVEAWAY.value && it.platform.contains("epic", ignoreCase = true) }
            "steam_deal" -> deals.filter { it.kind == DealKind.DISCOUNT.value && it.platform.contains("steam", ignoreCase = true) }
            else -> deals.filter { it.kind == selectedTab }
        }
    }

    val counts = remember(deals) {
        mapOf(
            "all" to deals.size,
            "epic_giveaway" to deals.count { it.kind == DealKind.GIVEAWAY.value && it.platform.contains("epic", ignoreCase = true) },
            "steam_deal" to deals.count { it.kind == DealKind.DISCOUNT.value && it.platform.contains("steam", ignoreCase = true) },
            DealKind.GIVEAWAY.value to deals.count { it.kind == DealKind.GIVEAWAY.value },
            DealKind.DISCOUNT.value to deals.count { it.kind == DealKind.DISCOUNT.value },
            DealKind.FREE_TO_PLAY.value to deals.count { it.kind == DealKind.FREE_TO_PLAY.value }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenTopBar(
            title = stringResource(R.string.deals_title),
            subtitle = if (lastSyncMillis > 0L) {
                stringResource(R.string.label_last_updated, FormatUtils.formatTimestamp(lastSyncMillis, languageCode))
            } else {
                stringResource(R.string.deals_subtitle)
            },
            onBack = onBack,
            actions = {
                IconButton(onClick = onRefresh, modifier = Modifier.testTag("deals_refresh_button")) {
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
                        title = stringResource(R.string.deals_title),
                        subtitle = stringResource(R.string.deals_banner_sub),
                        imageRes = R.drawable.vc_deals_neon_gear,
                        accent = StatusSuccess,
                        badgeLabel = stringResource(R.string.deals_verified_badge)
                    )
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(tabs) { (key, res) ->
                            val c = counts[key] ?: 0
                            val label = if (deals.isNotEmpty() && c > 0) "${stringResource(res)} ($c)" else stringResource(res)
                            FilterChipPill(
                                label = label,
                                selected = selectedTab == key,
                                onClick = { selectedTab = key }
                            )
                        }
                    }
                }

                when {
                    isRefreshing && deals.isEmpty() -> {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                repeat(4) { ShimmerPulseCard(height = 112.dp) }
                            }
                        }
                    }
                    deals.isEmpty() -> {
                        item {
                            EmptyStateView(
                                title = stringResource(R.string.deal_empty_title),
                                description = stringResource(R.string.deal_empty_desc),
                                icon = Icons.Outlined.LocalOffer,
                                actionLabel = stringResource(R.string.action_refresh),
                                onAction = onRefresh
                            )
                        }
                    }
                    filtered.isEmpty() -> {
                        item {
                            EmptyStateView(
                                title = stringResource(R.string.filter_empty_title),
                                description = stringResource(R.string.filter_empty_desc, deals.size),
                                icon = Icons.Outlined.LocalOffer,
                                actionLabel = stringResource(R.string.action_show_all),
                                onAction = { selectedTab = "all" }
                            )
                        }
                    }
                    else -> {
                        items(filtered, key = { it.id }) { deal ->
                            val kind = DealKind.fromValue(deal.kind)
                            val (badgeRes, fg, bg) = when (kind) {
                                DealKind.GIVEAWAY -> Triple(R.string.deal_badge_giveaway, StatusSuccess, StatusSuccessContainer)
                                DealKind.FREE_TO_PLAY -> Triple(R.string.deal_badge_f2p, StatusInfo, ElectricBlueSubtle)
                                DealKind.DISCOUNT -> Triple(R.string.deal_badge_discount, StatusWarning, StatusWarningContainer)
                            }
                            CarlosCard(
                                onClick = { onDealClick(deal) },
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                AsyncThumbnail(
                                    imageUrl = deal.imageUrl,
                                    contentDescription = deal.title,
                                    fallbackDrawable = R.drawable.vc_deals_neon_gear,
                                    cornerRadius = 0.dp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(16f / 7.5f)
                                )
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        StatusPill(stringResource(badgeRes), fg, bg)
                                        StatusPill(deal.platform, ElectricBlueBright, ElectricBlueSubtle)
                                        deal.savingsPercent?.takeIf { it in 1..99 }?.let { pct ->
                                            StatusPill("-$pct%", StatusSuccess, StatusSuccessContainer)
                                        }
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = deal.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            if (!deal.originalPrice.isNullOrBlank()) {
                                                Text(
                                                    text = deal.originalPrice,
                                                    style = MaterialTheme.typography.bodySmall.copy(textDecoration = TextDecoration.LineThrough),
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Text(
                                                text = if (deal.salePrice == "FREE") stringResource(R.string.label_free)
                                                else (deal.salePrice ?: stringResource(R.string.label_unavailable)),
                                                style = MaterialTheme.typography.titleMedium,
                                                color = StatusSuccess,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        if (!deal.endDateLabel.isNullOrBlank()) {
                                            Text(
                                                text = deal.endDateLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = CrownGoldBright,
                                                maxLines = 1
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
    }
}
