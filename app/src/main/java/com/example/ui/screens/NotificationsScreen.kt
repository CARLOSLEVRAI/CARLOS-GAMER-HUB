package com.example.ui.screens

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.outlined.Notifications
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.UserPreferences
import com.example.ui.components.CarlosCard
import com.example.ui.components.InfoNoticeBanner
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.SecondaryActionButton
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningContainer
import com.example.util.NotificationHelper

@Composable
fun NotificationsScreen(
    prefs: UserPreferences,
    onBack: () -> Unit,
    onToggleGaming: (Boolean) -> Unit,
    onToggleHardware: (Boolean) -> Unit,
    onToggleFreeGames: (Boolean) -> Unit,
    onToggleDeals: (Boolean) -> Unit,
    onToggleCrackWatch: (Boolean) -> Unit
) {
    val context = LocalContext.current
    var hasPermission by remember { mutableStateOf(NotificationHelper.hasPermission(context)) }
    val testTitle = stringResource(R.string.brand_wordmark)
    val testBody = stringResource(R.string.notif_test_body)
    val testSentLabel = stringResource(R.string.notif_test_sent)

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasPermission = granted
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenTopBar(
            title = stringResource(R.string.notif_title),
            subtitle = stringResource(R.string.notif_subtitle),
            onBack = onBack
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!hasPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                item {
                    InfoNoticeBanner(
                        text = stringResource(R.string.notif_permission_needed),
                        accent = StatusWarning,
                        background = StatusWarningContainer,
                        icon = Icons.Outlined.Notifications
                    )
                    Spacer(Modifier.height(8.dp))
                    PrimaryActionButton(
                        text = stringResource(R.string.notif_grant_button),
                        onClick = { launcher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            item {
                ToggleRowCard(stringResource(R.string.notif_gaming_title), stringResource(R.string.notif_gaming_desc), prefs.notifyGamingNews, onToggleGaming)
            }
            item {
                ToggleRowCard(stringResource(R.string.notif_hardware_title), stringResource(R.string.notif_hardware_desc), prefs.notifyHardwareNews, onToggleHardware)
            }
            item {
                ToggleRowCard(stringResource(R.string.notif_free_title), stringResource(R.string.notif_free_desc), prefs.notifyFreeGames, onToggleFreeGames)
            }
            item {
                ToggleRowCard(stringResource(R.string.notif_deals_title), stringResource(R.string.notif_deals_desc), prefs.notifyDeals, onToggleDeals)
            }
            item {
                ToggleRowCard(stringResource(R.string.notif_crack_title), stringResource(R.string.notif_crack_desc), prefs.notifyCrackWatch, onToggleCrackWatch)
            }

            item {
                SecondaryActionButton(
                    text = stringResource(R.string.notif_send_test),
                    icon = Icons.Outlined.Notifications,
                    onClick = {
                        if (!hasPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            val sent = NotificationHelper.sendNotification(
                                context,
                                NotificationHelper.CHANNEL_GAMING,
                                1001,
                                testTitle,
                                testBody
                            )
                            if (sent) {
                                Toast.makeText(context, testSentLabel, Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun ToggleRowCard(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    CarlosCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(checkedTrackColor = ElectricBlue)
            )
        }
    }
}
