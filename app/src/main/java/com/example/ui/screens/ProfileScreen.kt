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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.Computer
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.RssFeed
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.CarlosBrandLogo
import com.example.ui.components.CarlosCard
import com.example.ui.components.MetallicAccentDivider
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.CrownGoldBright
import com.example.ui.theme.CrownGoldSubtle
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.ElectricBlueSubtle

@Composable
fun ProfileScreen(
    savedCount: Int,
    buildsCount: Int,
    benchmarksCount: Int,
    activeSourceCount: Int,
    languageCode: String,
    onOpenMySetup: () -> Unit,
    onOpenBenchmarks: () -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenCrackWatch: () -> Unit,
    onOpenHardware: () -> Unit,
    onOpenDeals: () -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenSourceManager: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenSettings: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(top = 14.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Brand Header Card
        item {
            CarlosCard(
                modifier = Modifier.padding(horizontal = 16.dp),
                borderColor = ElectricBlue.copy(alpha = 0.5f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CarlosBrandLogo(size = 66.dp, ringWidth = 2.dp)
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.profile_title), style = MaterialTheme.typography.headlineMedium)
                        Text(
                            stringResource(R.string.profile_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatusPill(
                                text = if (languageCode == "ar") "العربية (RTL)" else "English (LTR)",
                                textColor = ElectricBlueBright,
                                backgroundColor = ElectricBlueSubtle
                            )
                            StatusPill(
                                text = stringResource(R.string.home_live_engine, activeSourceCount),
                                textColor = CrownGoldBright,
                                backgroundColor = CrownGoldSubtle
                            )
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                MetallicAccentDivider()
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StatusPill(stringResource(R.string.profile_saved_count, savedCount), ElectricBlueBright, ElectricBlueSubtle)
                    StatusPill(stringResource(R.string.profile_builds_count, buildsCount), ElectricBlueBright, ElectricBlueSubtle)
                    StatusPill(stringResource(R.string.profile_benchmarks_count, benchmarksCount), ElectricBlueBright, ElectricBlueSubtle)
                }
            }
        }

        item { SectionHeader(stringResource(R.string.profile_section_personal)) }
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                HubMenuRow(stringResource(R.string.setup_title), stringResource(R.string.setup_subtitle), Icons.Outlined.Computer, onOpenMySetup, "profile_my_setup")
                HubMenuRow(stringResource(R.string.bench_title), stringResource(R.string.bench_subtitle), Icons.Outlined.TrendingUp, onOpenBenchmarks, "profile_benchmarks")
                HubMenuRow(stringResource(R.string.favorites_title), stringResource(R.string.home_saved_favorites), Icons.Outlined.Bookmark, onOpenFavorites, "profile_favorites")
            }
        }

        item { SectionHeader(stringResource(R.string.profile_section_modules)) }
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                HubMenuRow(stringResource(R.string.crack_title), stringResource(R.string.crack_subtitle), Icons.Outlined.Shield, onOpenCrackWatch, "profile_crack_watch")
                HubMenuRow(stringResource(R.string.hardware_title), stringResource(R.string.hardware_subtitle), Icons.Outlined.Memory, onOpenHardware, "profile_hardware")
                HubMenuRow(stringResource(R.string.deals_title), stringResource(R.string.deals_subtitle), Icons.Outlined.LocalOffer, onOpenDeals, "profile_deals")
                HubMenuRow(stringResource(R.string.library_title), stringResource(R.string.library_subtitle), Icons.Outlined.SportsEsports, onOpenLibrary, "profile_library")
            }
        }

        item { SectionHeader(stringResource(R.string.profile_section_system)) }
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                HubMenuRow(stringResource(R.string.sources_title), stringResource(R.string.sources_subtitle), Icons.Outlined.RssFeed, onOpenSourceManager, "profile_sources")
                HubMenuRow(stringResource(R.string.notif_title), stringResource(R.string.notif_subtitle), Icons.Outlined.Notifications, onOpenNotifications, "profile_notifications")
                HubMenuRow(stringResource(R.string.settings_title), stringResource(R.string.settings_language), Icons.Outlined.Settings, onOpenSettings, "profile_settings")
            }
        }
    }
}

@Composable
private fun HubMenuRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    testTag: String
) {
    CarlosCard(
        modifier = Modifier.testTag(testTag),
        onClick = onClick,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Icon(icon, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
            Icon(
                Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
