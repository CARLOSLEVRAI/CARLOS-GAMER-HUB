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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Computer
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.UpgradeHistoryEntity
import com.example.data.local.UserSetupEntity
import com.example.data.repository.HardwareCatalog
import com.example.ui.components.CarlosCard
import com.example.ui.components.EmptyStateView
import com.example.ui.components.SecondaryActionButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessContainer
import com.example.ui.theme.TextOnElectric
import com.example.util.FormatUtils

@Composable
fun MySetupScreen(
    setups: List<UserSetupEntity>,
    upgradeHistory: List<UpgradeHistoryEntity>,
    languageCode: String,
    onBack: () -> Unit,
    onSaveSetup: (UserSetupEntity, Boolean) -> Unit,
    onSetActive: (Long) -> Unit,
    onDeleteSetup: (Long) -> Unit,
    onSendToFpsLab: (UserSetupEntity) -> Unit,
    onAddUpgrade: (Long, String, String, String) -> Unit,
    onDeleteUpgrade: (Long) -> Unit
) {
    var showAddProfile by remember { mutableStateOf(false) }
    var upgradeTargetSetupId by remember { mutableStateOf<Long?>(null) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddProfile = true },
                containerColor = ElectricBlue,
                contentColor = TextOnElectric,
                modifier = Modifier.testTag("setup_add_fab")
            ) {
                Icon(Icons.Outlined.Add, contentDescription = stringResource(R.string.setup_add_profile))
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            SubScreenTopBar(
                title = stringResource(R.string.setup_title),
                subtitle = stringResource(R.string.setup_subtitle),
                onBack = onBack
            )

            if (setups.isEmpty()) {
                EmptyStateView(
                    title = stringResource(R.string.setup_empty_title),
                    description = stringResource(R.string.setup_empty_desc),
                    icon = Icons.Outlined.Computer,
                    actionLabel = stringResource(R.string.setup_add_profile),
                    onAction = { showAddProfile = true }
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 92.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(setups, key = { it.id }) { setup ->
                        CarlosCard(
                            borderColor = if (setup.isActive) ElectricBlue.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outline
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(setup.profileName, style = MaterialTheme.typography.titleLarge)
                                    if (setup.isActive) {
                                        StatusPill(stringResource(R.string.setup_active_badge), StatusSuccess, StatusSuccessContainer)
                                    }
                                }
                                IconButton(onClick = { onDeleteSetup(setup.id) }) {
                                    Icon(Icons.Outlined.Delete, contentDescription = stringResource(R.string.action_delete), tint = StatusDanger)
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            SetupSpecLine("CPU", setup.cpuLabel)
                            SetupSpecLine("GPU", setup.gpuLabel)
                            SetupSpecLine("RAM", "${setup.ramGb} GB ${setup.ramLabel}".trim())
                            SetupSpecLine(stringResource(R.string.setup_motherboard), setup.motherboardLabel)
                            SetupSpecLine(stringResource(R.string.setup_storage), setup.storageLabel)
                            SetupSpecLine(stringResource(R.string.setup_monitor), "${setup.monitorLabel} (${setup.resolution})")
                            SetupSpecLine(stringResource(R.string.setup_os), setup.operatingSystem)
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (!setup.isActive) {
                                    SecondaryActionButton(
                                        text = stringResource(R.string.setup_set_active),
                                        onClick = { onSetActive(setup.id) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                SecondaryActionButton(
                                    text = stringResource(R.string.action_send_to_fps_lab),
                                    icon = Icons.Outlined.Speed,
                                    onClick = { onSendToFpsLab(setup) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            TextButton(onClick = { upgradeTargetSetupId = setup.id }) {
                                Text(stringResource(R.string.setup_add_upgrade), color = ElectricBlueBright)
                            }
                        }
                    }

                    if (upgradeHistory.isNotEmpty()) {
                        item {
                            Spacer(Modifier.height(6.dp))
                            SectionHeader(title = stringResource(R.string.setup_upgrade_history), modifier = Modifier.padding(horizontal = 0.dp))
                        }
                        items(upgradeHistory, key = { it.id }) { entry ->
                            CarlosCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(entry.componentType, style = MaterialTheme.typography.labelLarge, color = ElectricBlueBright)
                                        Text("${entry.previousPart} → ${entry.newPart}", style = MaterialTheme.typography.bodySmall)
                                        Text(
                                            FormatUtils.formatDateOnly(entry.dateMillis, languageCode),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = { onDeleteUpgrade(entry.id) }) {
                                        Icon(Icons.Outlined.Delete, contentDescription = stringResource(R.string.action_delete), tint = StatusDanger)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddProfile) {
        AddSetupDialog(
            onDismiss = { showAddProfile = false },
            onSave = { entity ->
                onSaveSetup(entity, setups.isEmpty())
                showAddProfile = false
            }
        )
    }

    upgradeTargetSetupId?.let { setupId ->
        AddUpgradeDialog(
            onDismiss = { upgradeTargetSetupId = null },
            onSave = { type, prev, new ->
                onAddUpgrade(setupId, type, prev, new)
                upgradeTargetSetupId = null
            }
        )
    }
}

@Composable
private fun SetupSpecLine(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            value.ifBlank { stringResource(R.string.label_unavailable) },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun AddSetupDialog(onDismiss: () -> Unit, onSave: (UserSetupEntity) -> Unit) {
    var name by remember { mutableStateOf("Main Gaming PC") }
    var cpu by remember { mutableStateOf(HardwareCatalog.cpus.first().name) }
    var gpu by remember { mutableStateOf(HardwareCatalog.gpus.first().name) }
    var ramGb by remember { mutableStateOf("32") }
    var mb by remember { mutableStateOf("") }
    var storage by remember { mutableStateOf("") }
    var monitor by remember { mutableStateOf("") }
    var res by remember { mutableStateOf("1440p") }
    var os by remember { mutableStateOf("Windows 11") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text(stringResource(R.string.setup_add_profile)) },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item { OutlinedTextField(name, { name = it }, label = { Text(stringResource(R.string.setup_profile_name)) }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(cpu, { cpu = it }, label = { Text("CPU") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(gpu, { gpu = it }, label = { Text("GPU") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                item {
                    OutlinedTextField(
                        ramGb, { ramGb = it }, label = { Text("RAM (GB)") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item { OutlinedTextField(mb, { mb = it }, label = { Text(stringResource(R.string.setup_motherboard)) }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(storage, { storage = it }, label = { Text(stringResource(R.string.setup_storage)) }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(monitor, { monitor = it }, label = { Text(stringResource(R.string.setup_monitor)) }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(res, { res = it }, label = { Text(stringResource(R.string.fps_select_res)) }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(os, { os = it }, label = { Text(stringResource(R.string.setup_os)) }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val matchedCpu = HardwareCatalog.cpus.find { cpu.contains(it.name, ignoreCase = true) }
                val matchedGpu = HardwareCatalog.gpus.find { gpu.contains(it.name, ignoreCase = true) }
                onSave(
                    UserSetupEntity(
                        profileName = name.trim().ifBlank { "My PC" },
                        cpuId = matchedCpu?.id,
                        cpuLabel = cpu.trim(),
                        gpuId = matchedGpu?.id,
                        gpuLabel = gpu.trim(),
                        ramGb = ramGb.toIntOrNull() ?: 16,
                        ramLabel = "",
                        motherboardLabel = mb.trim(),
                        storageLabel = storage.trim(),
                        monitorLabel = monitor.trim(),
                        resolution = res.trim().ifBlank { "1080p" },
                        operatingSystem = os.trim()
                    )
                )
            }) { Text(stringResource(R.string.action_save), color = ElectricBlue) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        }
    )
}

@Composable
private fun AddUpgradeDialog(onDismiss: () -> Unit, onSave: (String, String, String) -> Unit) {
    var component by remember { mutableStateOf("GPU") }
    var prev by remember { mutableStateOf("") }
    var next by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text(stringResource(R.string.setup_add_upgrade)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(component, { component = it }, label = { Text("Component") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(prev, { prev = it }, label = { Text(stringResource(R.string.setup_prev_part)) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(next, { next = it }, label = { Text(stringResource(R.string.setup_new_part)) }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            TextButton(onClick = { if (next.isNotBlank()) onSave(component, prev, next) }) {
                Text(stringResource(R.string.action_save), color = ElectricBlue)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } }
    )
}
