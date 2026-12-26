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
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import com.example.ui.components.EmptyStateView
import com.example.ui.components.FilterChipPill
import com.example.ui.components.ShimmerPulseCard
import com.example.ui.components.StatusPill
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueSubtle
import com.example.ui.theme.StatusInfo
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessContainer
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningContainer

@Composable
fun DealsScreen(
    deals: List<DealEntity>,
    isRefreshing: Boolean,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onDealClick: (DealEntity) -> Unit
) {
    var selectedTab by remember { mutableStateOf("all") }

    val tabs = listOf(
        "all" to R.string.deals_tab_all,
        DealKind.GIVEAWAY.value to R.string.deals_tab_giveaways,
        DealKind.DISCOUNT.value to R.string.deals_tab_discounts,
        DealKind.FREE_TO_PLAY.value to R.string.deals_tab_f2p
    )

    val filtered = remember(deals, selectedTab) {
        if (selectedTab == "all") deals else deals.filter { it.kind == selectedTab }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenTopBar(
            title = stringResource(R.string.deals_title),
            subtitle = stringResource(R.string.deals_subtitle),
            onBack = onBack,
            actions = {
                IconButton(onClick = onRefresh, modifier = Modifier.testTag("deals_refresh_button")) {
                    if (isRefreshing) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = ElectricBlue)
                    } else {
                        Icon(Icons.Outlined.Refresh, contentDescription = stringResource(R.string.action_refresh), tint = ElectricBlue)
                    }
                }
            }
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(tabs) { (key, res) ->
                FilterChipPill(
                    label = stringResource(res),
                    selected = selectedTab == key,
                    onClick = { selectedTab = key }
                )
            }
        }

        if (isRefreshing && deals.isEmpty()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                repeat(4) { ShimmerPulseCard(height = 96.dp) }
            }
        } else if (filtered.isEmpty()) {
            EmptyStateView(
                title = stringResource(R.string.deal_empty_title),
                description = stringResource(R.string.deal_empty_desc),
                icon = Icons.Outlined.LocalOffer,
                actionLabel = stringResource(R.string.action_refresh),
                onAction = onRefresh
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered, key = { it.id }) { deal ->
                    val kind = DealKind.fromValue(deal.kind)
                    val (badgeRes, fg, bg) = when (kind) {
                        DealKind.GIVEAWAY -> Triple(R.string.deal_badge_giveaway, StatusSuccess, StatusSuccessContainer)
                        DealKind.FREE_TO_PLAY -> Triple(R.string.deal_badge_f2p, StatusInfo, ElectricBlueSubtle)
                        DealKind.DISCOUNT -> Triple(R.string.deal_badge_discount, StatusWarning, StatusWarningContainer)
                    }
                    CarlosCard(onClick = { onDealClick(deal) }, contentPadding = PaddingValues(12.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncThumbnail(
                                imageUrl = deal.imageUrl,
                                contentDescription = deal.title,
                                modifier = Modifier.size(88.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    StatusPill(stringResource(badgeRes), fg, bg)
                                    deal.savingsPercent?.takeIf { it in 1..99 }?.let { pct ->
                                        StatusPill("-$pct%", StatusSuccess, StatusSuccessContainer)
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = deal.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = deal.platform,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                                Spacer(Modifier.height(4.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (!deal.originalPrice.isNullOrBlank()) {
                                        Text(
                                            text = deal.originalPrice,
                                            style = MaterialTheme.typography.labelSmall.copy(textDecoration = TextDecoration.LineThrough),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = if (deal.salePrice == "FREE") stringResource(R.string.label_free)
                                        else (deal.salePrice ?: stringResource(R.string.label_unavailable)),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = StatusSuccess,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                if (!deal.endDateLabel.isNullOrBlank()) {
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = "${stringResource(R.string.deal_end_date)}: ${deal.endDateLabel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = StatusWarning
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
