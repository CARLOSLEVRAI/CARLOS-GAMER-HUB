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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.PauseCircleOutline
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.NewsSourceEntity
import com.example.data.repository.SourceFetchReport
import com.example.ui.components.CarlosCard
import com.example.ui.components.FilterChipPill
import com.example.ui.components.InfoNoticeBanner
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.SecondaryActionButton
import com.example.ui.components.StatusPill
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.CrownGold
import com.example.ui.theme.CrownGoldBright
import com.example.ui.theme.CrownGoldSubtle
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.ElectricBlueSubtle
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusDangerContainer
import com.example.ui.theme.StatusNeutral
import com.example.ui.theme.StatusNeutralContainer
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessContainer
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningContainer
import com.example.util.FormatUtils

@Composable
fun SourceManagerScreen(
    sources: List<NewsSourceEntity>,
    isRefreshing: Boolean,
    testingSourceId: String?,
    lastTestReport: SourceFetchReport?,
    languageCode: String,
    onBack: () -> Unit,
    onRefreshAll: () -> Unit,
    onRetryFailed: () -> Unit,
    onTestSource: (String) -> Unit,
    onToggleEnabled: (String, Boolean) -> Unit,
    onDismissTestReport: () -> Unit
) {
    var selectedSection by remember { mutableStateOf("all") }

    val okCount = sources.count { it.lastStatus == "ok" && it.isEnabled }
    val errorCount = sources.count { it.lastStatus == "error" && it.isEnabled }
    val disabledCount = sources.count { !it.isEnabled }

    val filtered = remember(sources, selectedSection) {
        when (selectedSection) {
            "all" -> sources
            "failed" -> sources.filter { it.lastStatus == "error" && it.isEnabled }
            "disabled" -> sources.filter { !it.isEnabled }
            else -> sources.filter { it.section == selectedSection }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenTopBar(
            title = stringResource(R.string.sources_title),
            subtitle = stringResource(R.string.sources_subtitle),
            onBack = onBack,
            actions = {
                IconButton(onClick = onRefreshAll, modifier = Modifier.testTag("sources_refresh_all")) {
                    if (isRefreshing) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = ElectricBlueBright)
                    } else {
                        Icon(Icons.Outlined.Refresh, contentDescription = stringResource(R.string.action_refresh), tint = ElectricBlueBright)
                    }
                }
            }
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Health summary dashboard card
            item {
                CarlosCard(borderColor = ElectricBlue.copy(alpha = 0.45f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatusPill(stringResource(R.string.sources_ok_count, okCount), StatusSuccess, StatusSuccessContainer, leadingIcon = Icons.Outlined.CheckCircle)
                        StatusPill(stringResource(R.string.sources_err_count, errorCount), StatusDanger, StatusDangerContainer, leadingIcon = Icons.Outlined.ErrorOutline)
                        StatusPill(stringResource(R.string.sources_off_count, disabledCount), StatusNeutral, StatusNeutralContainer, leadingIcon = Icons.Outlined.PauseCircleOutline)
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PrimaryActionButton(
                            text = stringResource(R.string.sources_refresh_btn),
                            icon = Icons.Outlined.Refresh,
                            onClick = onRefreshAll,
                            enabled = !isRefreshing,
                            modifier = Modifier.weight(1f)
                        )
                        SecondaryActionButton(
                            text = stringResource(R.string.sources_retry_failed),
                            icon = Icons.Outlined.Replay,
                            onClick = onRetryFailed,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (lastTestReport != null) {
                item {
                    val accent = if (lastTestReport.ok) StatusSuccess else StatusDanger
                    val bg = if (lastTestReport.ok) StatusSuccessContainer else StatusDangerContainer
                    CarlosCard(
                        onClick = onDismissTestReport,
                        borderColor = accent.copy(alpha = 0.55f),
                        containerColor = bg
                    ) {
                        Text(
                            text = if (lastTestReport.ok) {
                                "${lastTestReport.sourceName}: OK (${lastTestReport.format.uppercase()} · ${lastTestReport.articleCount} items · ${lastTestReport.latencyMs}ms)"
                            } else {
                                "${lastTestReport.sourceName}: ${lastTestReport.error ?: "Failed"}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = accent,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            item {
                InfoNoticeBanner(
                    text = stringResource(R.string.sources_honesty_note),
                    accent = CrownGold,
                    background = CrownGoldSubtle
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        "all" to R.string.cat_all,
                        "gaming" to R.string.news_title,
                        "hardware" to R.string.hardware_title,
                        "crack_watch" to R.string.crack_title,
                        "failed" to R.string.sources_filter_failed,
                        "disabled" to R.string.sources_filter_disabled
                    ).forEach { (key, res) ->
                        item(key = key) {
                            FilterChipPill(
                                label = stringResource(res),
                                selected = selectedSection == key,
                                onClick = { selectedSection = key }
                            )
                        }
                    }
                }
            }

            items(filtered, key = { it.id }) { src ->
                val isTesting = testingSourceId == src.id
                val (statusLabel, fg, bg) = when {
                    !src.isEnabled -> Triple(stringResource(R.string.sources_status_disabled), StatusNeutral, StatusNeutralContainer)
                    src.lastStatus == "ok" -> Triple(stringResource(R.string.sources_status_ok), StatusSuccess, StatusSuccessContainer)
                    src.lastStatus == "error" -> Triple(stringResource(R.string.sources_status_error), StatusDanger, StatusDangerContainer)
                    else -> Triple(stringResource(R.string.sources_status_pending), StatusWarning, StatusWarningContainer)
                }

                CarlosCard(
                    borderColor = if (src.lastStatus == "error" && src.isEnabled) StatusDanger.copy(alpha = 0.45f)
                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                StatusPill(statusLabel, fg, bg)
                                if (src.feedFormat != "unknown") {
                                    StatusPill(src.feedFormat.uppercase(), ElectricBlueBright, ElectricBlueSubtle)
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = src.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = src.url,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Switch(
                            checked = src.isEnabled,
                            onCheckedChange = { onToggleEnabled(src.id, it) },
                            colors = SwitchDefaults.colors(checkedTrackColor = ElectricBlue)
                        )
                    }

                    Spacer(Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = stringResource(
                                    R.string.sources_meta_line,
                                    src.articleCount,
                                    if (src.latencyMs > 0L) "${src.latencyMs}ms" else "—"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = CrownGoldBright
                            )
                            Text(
                                text = if (src.lastSuccessAt > 0L) {
                                    stringResource(R.string.label_last_updated, FormatUtils.formatTimestamp(src.lastSuccessAt, languageCode))
                                } else {
                                    stringResource(R.string.sources_never_synced)
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        SecondaryActionButton(
                            text = if (isTesting) "..." else stringResource(R.string.sources_test_btn),
                            icon = Icons.Outlined.Speed,
                            onClick = { onTestSource(src.id) }
                        )
                    }

                    val note = src.lastError ?: src.statusNote
                    if (!note.isNullOrBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = note,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (src.lastError != null && src.isEnabled) StatusDanger else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
