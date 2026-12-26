package com.example.ui.screens

import android.widget.Toast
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.RssFeed
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.UserPreferences
import com.example.ui.components.CarlosBrandLogo
import com.example.ui.components.CarlosCard
import com.example.ui.components.FilterChipPill
import com.example.ui.components.SecondaryActionButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.CrownGoldBright
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright

@Composable
fun SettingsScreen(
    prefs: UserPreferences,
    onBack: () -> Unit,
    onSelectLanguage: (String) -> Unit,
    onToggleOledBlack: (Boolean) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenSourceManager: () -> Unit,
    onClearCache: () -> Unit
) {
    val context = LocalContext.current
    val clearedText = stringResource(R.string.settings_cache_cleared)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenTopBar(title = stringResource(R.string.settings_title), onBack = onBack)

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Language selector
            item {
                CarlosCard {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.Language, contentDescription = null, tint = ElectricBlue)
                        Text(stringResource(R.string.settings_language), style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilterChipPill(
                            label = stringResource(R.string.settings_lang_en),
                            selected = prefs.languageCode == "en",
                            onClick = { onSelectLanguage("en") },
                            modifier = Modifier.testTag("settings_lang_en")
                        )
                        FilterChipPill(
                            label = stringResource(R.string.settings_lang_ar),
                            selected = prefs.languageCode == "ar",
                            onClick = { onSelectLanguage("ar") },
                            modifier = Modifier.testTag("settings_lang_ar")
                        )
                    }
                }
            }

            // Theme
            item {
                CarlosCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(stringResource(R.string.settings_oled_black), style = MaterialTheme.typography.titleMedium)
                            Text(
                                stringResource(R.string.settings_oled_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = prefs.oledBlack,
                            onCheckedChange = onToggleOledBlack,
                            colors = SwitchDefaults.colors(checkedTrackColor = ElectricBlue)
                        )
                    }
                }
            }

            // Quick shortcuts
            item {
                SecondaryActionButton(
                    text = stringResource(R.string.sources_title),
                    icon = Icons.Outlined.RssFeed,
                    onClick = onOpenSourceManager,
                    modifier = Modifier.fillMaxWidth().testTag("settings_sources_button")
                )
            }
            item {
                SecondaryActionButton(
                    text = stringResource(R.string.notif_title),
                    icon = Icons.Outlined.Notifications,
                    onClick = onOpenNotifications,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Data Management
            item { SectionHeader(stringResource(R.string.settings_data), modifier = Modifier.padding(horizontal = 0.dp)) }
            item {
                CarlosCard {
                    Text(stringResource(R.string.settings_clear_cache), style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        stringResource(R.string.settings_clear_cache_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    SecondaryActionButton(
                        text = stringResource(R.string.settings_clear_cache),
                        icon = Icons.Outlined.DeleteSweep,
                        onClick = {
                            onClearCache()
                            Toast.makeText(context, clearedText, Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_clear_cache_button")
                    )
                }
            }

            // Offline info
            item {
                CarlosCard {
                    Text(stringResource(R.string.settings_offline_info), style = MaterialTheme.typography.titleMedium, color = ElectricBlueBright)
                    Spacer(Modifier.height(4.dp))
                    Text(stringResource(R.string.settings_offline_desc), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            // About
            item {
                CarlosCard(borderColor = ElectricBlue.copy(alpha = 0.45f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        CarlosBrandLogo(size = 48.dp, ringWidth = 1.5.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(stringResource(R.string.settings_about), style = MaterialTheme.typography.titleMedium)
                            Text(
                                stringResource(R.string.brand_tagline),
                                style = MaterialTheme.typography.labelSmall,
                                color = CrownGoldBright
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(stringResource(R.string.settings_about_desc), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "${stringResource(R.string.settings_version)}: ${stringResource(R.string.app_version_value)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = ElectricBlueBright
                    )
                }
            }

            // Privacy Policy
            item {
                CarlosCard {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.Shield, contentDescription = null, tint = ElectricBlue)
                        Text(stringResource(R.string.settings_privacy), style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(stringResource(R.string.settings_privacy_desc), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            // Open Source Acknowledgements
            item {
                CarlosCard {
                    Text(stringResource(R.string.settings_oss), style = MaterialTheme.typography.titleMedium, color = ElectricBlueBright)
                    Spacer(Modifier.height(6.dp))
                    Text(stringResource(R.string.settings_oss_desc), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
