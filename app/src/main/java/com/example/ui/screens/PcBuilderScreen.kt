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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.TipsAndUpdates
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.PcBuildEntity
import com.example.data.model.HardwareType
import com.example.data.model.IssueSeverity
import com.example.data.repository.HardwareCatalog
import com.example.ui.components.CarlosCard
import com.example.ui.components.InfoNoticeBanner
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.ElectricBlueSubtle
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusDangerContainer
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessContainer
import com.example.ui.theme.StatusWarning
import com.example.ui.viewmodel.PcBuilderState

@Composable
fun PcBuilderScreen(
    state: PcBuilderState,
    savedBuilds: List<PcBuildEntity>,
    onSelectPart: (HardwareType, String?) -> Unit,
    onSaveBuild: (String) -> Unit,
    onLoadBuild: (PcBuildEntity) -> Unit,
    onDeleteBuild: (Long) -> Unit
) {
    val report = state.report
    var activePickerType by remember { mutableStateOf<HardwareType?>(null) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var buildName by remember { mutableStateOf("") }

    val slotRows = listOf(
        HardwareType.CPU to R.string.builder_part_cpu,
        HardwareType.GPU to R.string.builder_part_gpu,
        HardwareType.MOTHERBOARD to R.string.builder_part_mb,
        HardwareType.RAM to R.string.builder_part_ram,
        HardwareType.STORAGE to R.string.builder_part_storage,
        HardwareType.PSU to R.string.builder_part_psu,
        HardwareType.CASE to R.string.builder_part_case,
        HardwareType.COOLER to R.string.builder_part_cooler
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    text = stringResource(R.string.builder_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = stringResource(R.string.builder_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Compatibility & Wattage Summary Card
        item {
            CarlosCard(
                modifier = Modifier.padding(horizontal = 16.dp),
                borderColor = if (report.isCompatible) StatusSuccess.copy(alpha = 0.5f) else StatusDanger.copy(alpha = 0.6f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(
                        text = stringResource(if (report.isCompatible) R.string.builder_status_ok else R.string.builder_status_error),
                        textColor = if (report.isCompatible) StatusSuccess else StatusDanger,
                        backgroundColor = if (report.isCompatible) StatusSuccessContainer else StatusDangerContainer,
                        leadingIcon = if (report.isCompatible) Icons.Outlined.CheckCircle else Icons.Outlined.ErrorOutline
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Outlined.Bolt, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(16.dp))
                        Text(
                            text = "${report.estimatedDrawWatts}W / ${stringResource(R.string.builder_rec_psu)}: ${report.recommendedPsuWatts}W",
                            style = MaterialTheme.typography.labelMedium,
                            color = ElectricBlueBright,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                report.issues.forEach { issue ->
                    val (msgRes, color, icon) = when (issue.severity) {
                        IssueSeverity.ERROR -> Triple(issueStringRes(issue.code), StatusDanger, Icons.Outlined.ErrorOutline)
                        IssueSeverity.WARNING -> Triple(issueStringRes(issue.code), StatusWarning, Icons.Outlined.WarningAmber)
                        IssueSeverity.OK -> Triple(issueStringRes(issue.code), StatusSuccess, Icons.Outlined.CheckCircle)
                    }
                    Row(
                        modifier = Modifier.padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
                        Text(stringResource(msgRes), style = MaterialTheme.typography.bodySmall, color = color)
                    }
                }

                report.upgradeHintKey?.let { key ->
                    Spacer(Modifier.height(8.dp))
                    InfoNoticeBanner(
                        text = "${stringResource(R.string.builder_upgrade_title)}: ${stringResource(upgradeStringRes(key))}",
                        accent = ElectricBlue,
                        background = ElectricBlueSubtle,
                        icon = Icons.Outlined.TipsAndUpdates
                    )
                }
            }
        }

        // Spec source note
        item {
            InfoNoticeBanner(
                text = stringResource(R.string.builder_spec_note),
                accent = ElectricBlue,
                background = ElectricBlueSubtle,
                icon = Icons.Outlined.Info,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // Component Slots
        items(slotRows) { (type, labelRes) ->
            val part = state.partFor(type)
            val sub = if (part == null) {
                stringResource(R.string.builder_tap_select)
            } else {
                buildList {
                    part.socket?.let { add(it) }
                    part.chipset?.let { add(it) }
                    part.ramType?.let { add(it) }
                    part.formFactor?.let { add(it) }
                    part.vramGb?.let { add("${it}GB VRAM") }
                    part.capacityGb?.let { add("${it}GB") }
                    part.speedLabel?.let { add(it) }
                    part.tdpWatts?.let { add("${it}W TDP") }
                    part.wattage?.let { add("${it}W ${part.efficiencyRating.orEmpty()}".trim()) }
                    if (part.supportedFormFactors.isNotEmpty()) add(part.supportedFormFactors.joinToString("/"))
                }.joinToString(" • ").ifBlank { stringResource(R.string.label_unavailable) }
            }
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                PickerSelectorCard(
                    label = stringResource(labelRes),
                    value = part?.let { "${it.brand} ${it.name}" } ?: stringResource(R.string.builder_tap_select),
                    sub = sub,
                    onClick = { activePickerType = type },
                    testTag = "builder_slot_${type.name.lowercase()}"
                )
            }
        }

        // Save Button
        item {
            PrimaryActionButton(
                text = stringResource(R.string.builder_save_build),
                icon = Icons.Outlined.Save,
                onClick = { showSaveDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("builder_save_button")
            )
        }

        // Saved Builds List
        item {
            Spacer(Modifier.height(6.dp))
            SectionHeader(title = stringResource(R.string.builder_saved_builds))
        }

        if (savedBuilds.isEmpty()) {
            item {
                CarlosCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(
                        text = stringResource(R.string.builder_no_saved),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(savedBuilds, key = { it.id }) { build ->
                val cpu = HardwareCatalog.findById(build.cpuId)
                val gpu = HardwareCatalog.findById(build.gpuId)
                CarlosCard(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    onClick = { onLoadBuild(build) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(build.name, style = MaterialTheme.typography.titleMedium)
                                StatusPill(
                                    text = stringResource(if (build.isCompatible) R.string.builder_status_ok else R.string.builder_status_error),
                                    textColor = if (build.isCompatible) StatusSuccess else StatusDanger,
                                    backgroundColor = if (build.isCompatible) StatusSuccessContainer else StatusDangerContainer
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${cpu?.name ?: "—"}  •  ${gpu?.name ?: "—"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${build.estimatedWatts}W draw • Rec PSU ${build.recommendedPsuWatts}W",
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricBlueBright
                            )
                        }
                        Spacer(Modifier.width(4.dp))
                        IconButton(onClick = { onDeleteBuild(build.id) }) {
                            Icon(Icons.Outlined.Delete, contentDescription = stringResource(R.string.action_delete), tint = StatusDanger)
                        }
                    }
                }
            }
        }
    }

    activePickerType?.let { type ->
        val titleRes = slotRows.firstOrNull { it.first == type }?.second ?: R.string.builder_title
        HardwarePickerDialog(
            title = stringResource(titleRes),
            parts = HardwareCatalog.partsOfType(type),
            selectedId = state.idFor(type),
            onDismiss = { activePickerType = null },
            onSelect = { part ->
                onSelectPart(type, part.id)
                activePickerType = null
            }
        )
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text(stringResource(R.string.builder_save_build)) },
            text = {
                OutlinedTextField(
                    value = buildName,
                    onValueChange = { buildName = it },
                    singleLine = true,
                    placeholder = { Text(stringResource(R.string.builder_build_name_hint)) },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSaveBuild(buildName)
                        buildName = ""
                        showSaveDialog = false
                    }
                ) {
                    Text(stringResource(R.string.action_save), color = ElectricBlue)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

private fun issueStringRes(code: String): Int = when (code) {
    "issue_cpu_mb_socket" -> R.string.issue_cpu_mb_socket
    "issue_cpu_mb_ok" -> R.string.issue_cpu_mb_ok
    "issue_ram_mb_type" -> R.string.issue_ram_mb_type
    "issue_ram_mb_ok" -> R.string.issue_ram_mb_ok
    "issue_ram_cpu_type" -> R.string.issue_ram_cpu_type
    "issue_case_mb_ff" -> R.string.issue_case_mb_ff
    "issue_case_mb_ok" -> R.string.issue_case_mb_ok
    "issue_cooler_socket" -> R.string.issue_cooler_socket
    "issue_cooler_tdp" -> R.string.issue_cooler_tdp
    "issue_psu_insufficient" -> R.string.issue_psu_insufficient
    "issue_psu_tight" -> R.string.issue_psu_tight
    else -> R.string.issue_psu_ok
}

private fun upgradeStringRes(key: String): Int = when (key) {
    "upgrade_cpu_hint" -> R.string.upgrade_cpu_hint
    "upgrade_gpu_hint" -> R.string.upgrade_gpu_hint
    "upgrade_ram_hint" -> R.string.upgrade_ram_hint
    else -> R.string.upgrade_psu_hint
}
