package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.Computer
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.UserSetupEntity
import com.example.data.model.BottleneckKind
import com.example.data.model.FpsEstimate
import com.example.data.model.GraphicsPreset
import com.example.data.model.HardwarePart
import com.example.data.model.Resolution
import com.example.data.model.UpscalingMode
import com.example.data.model.VramStatus
import com.example.data.repository.HardwareCatalog
import com.example.ui.components.CarlosCard
import com.example.ui.components.FilterChipPill
import com.example.ui.components.InfoNoticeBanner
import com.example.ui.components.SecondaryActionButton
import com.example.ui.components.StatusPill
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.ElectricBlueSubtle
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningContainer
import com.example.ui.viewmodel.FpsConfigState
import kotlin.math.max

@Composable
fun FpsLabScreen(
    configA: FpsConfigState,
    configB: FpsConfigState,
    compareMode: Boolean,
    activeSetup: UserSetupEntity?,
    onToggleCompare: (Boolean) -> Unit,
    onUpdateConfigA: ((FpsConfigState) -> FpsConfigState) -> Unit,
    onUpdateConfigB: ((FpsConfigState) -> FpsConfigState) -> Unit,
    onLoadSetup: (UserSetupEntity) -> Unit
) {
    var editingSlot by remember { mutableStateOf("A") }
    var showCpuPicker by remember { mutableStateOf(false) }
    var showGpuPicker by remember { mutableStateOf(false) }

    val activeConfig = if (compareMode && editingSlot == "B") configB else configA
    val updateActive: ((FpsConfigState) -> FpsConfigState) -> Unit =
        if (compareMode && editingSlot == "B") onUpdateConfigB else onUpdateConfigA

    val estA = configA.estimate
    val estB = configB.estimate

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = stringResource(R.string.fps_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = stringResource(R.string.fps_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Honest Estimate Disclaimer
        item {
            InfoNoticeBanner(
                text = stringResource(R.string.fps_disclaimer),
                accent = StatusWarning,
                background = StatusWarningContainer,
                icon = Icons.Outlined.Info
            )
        }

        // Result Card(s)
        item {
            if (!compareMode) {
                FpsResultCard(title = stringResource(R.string.fps_est_avg), estimate = estA, config = configA)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FpsCompactResultCard(
                            label = stringResource(R.string.fps_config_a),
                            estimate = estA,
                            accent = ElectricBlue,
                            modifier = Modifier.weight(1f)
                        )
                        FpsCompactResultCard(
                            label = stringResource(R.string.fps_config_b),
                            estimate = estB,
                            accent = CyanAccent,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    // Visual Comparison Bars
                    val maxFps = max(1, max(estA.estimatedAvgFps ?: 0, estB.estimatedAvgFps ?: 0))
                    CarlosCard {
                        ComparisonBar(
                            label = stringResource(R.string.fps_config_a),
                            fps = estA.estimatedAvgFps ?: 0,
                            maxFps = maxFps,
                            color = ElectricBlue
                        )
                        Spacer(Modifier.height(10.dp))
                        ComparisonBar(
                            label = stringResource(R.string.fps_config_b),
                            fps = estB.estimatedAvgFps ?: 0,
                            maxFps = maxFps,
                            color = CyanAccent
                        )
                    }
                }
            }
        }

        // Compare Mode Toggle + Load My Setup
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Outlined.CompareArrows, contentDescription = null, tint = ElectricBlue)
                    Text(stringResource(R.string.fps_compare_mode), style = MaterialTheme.typography.titleSmall)
                }
                Switch(
                    checked = compareMode,
                    onCheckedChange = onToggleCompare,
                    colors = SwitchDefaults.colors(checkedTrackColor = ElectricBlue),
                    modifier = Modifier.testTag("fps_compare_switch")
                )
            }
            if (activeSetup != null) {
                Spacer(Modifier.height(6.dp))
                SecondaryActionButton(
                    text = "${stringResource(R.string.fps_load_setup)}: ${activeSetup.profileName}",
                    icon = Icons.Outlined.Computer,
                    onClick = { onLoadSetup(activeSetup) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Slot switcher when comparing
        if (compareMode) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChipPill(
                        label = stringResource(R.string.fps_config_a),
                        selected = editingSlot == "A",
                        onClick = { editingSlot = "A" }
                    )
                    FilterChipPill(
                        label = stringResource(R.string.fps_config_b),
                        selected = editingSlot == "B",
                        onClick = { editingSlot = "B" }
                    )
                }
            }
        }

        // CPU & GPU Pickers
        item {
            PickerSelectorCard(
                label = stringResource(R.string.fps_select_cpu),
                value = activeConfig.cpu?.let { "${it.brand} ${it.name}" } ?: stringResource(R.string.label_unavailable),
                sub = activeConfig.cpu?.let { "${it.cores}C/${it.threads}T • ${it.socket} • ${it.tdpWatts}W" } ?: "",
                onClick = { showCpuPicker = true },
                testTag = "fps_cpu_picker"
            )
            Spacer(Modifier.height(10.dp))
            PickerSelectorCard(
                label = stringResource(R.string.fps_select_gpu),
                value = activeConfig.gpu?.let { "${it.brand} ${it.name}" } ?: stringResource(R.string.label_unavailable),
                sub = activeConfig.gpu?.let { "${it.vramGb} GB VRAM • ${it.tdpWatts}W TDP" } ?: "",
                onClick = { showGpuPicker = true },
                testTag = "fps_gpu_picker"
            )
        }

        // RAM Capacity
        item {
            SelectorSection(label = stringResource(R.string.fps_select_ram)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(HardwareCatalog.ramCapacityOptions) { cap ->
                        FilterChipPill(
                            label = "$cap GB",
                            selected = activeConfig.ramGb == cap,
                            onClick = { updateActive { it.copy(ramGb = cap) } }
                        )
                    }
                }
            }
        }

        // Resolution
        item {
            SelectorSection(label = stringResource(R.string.fps_select_res)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(Resolution.entries) { res ->
                        FilterChipPill(
                            label = res.label,
                            selected = activeConfig.resolution == res,
                            onClick = { updateActive { it.copy(resolution = res) } }
                        )
                    }
                }
            }
        }

        // Quality Preset
        item {
            SelectorSection(label = stringResource(R.string.fps_select_preset)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(GraphicsPreset.entries) { preset ->
                        val labelRes = when (preset) {
                            GraphicsPreset.LOW -> R.string.preset_low
                            GraphicsPreset.MEDIUM -> R.string.preset_medium
                            GraphicsPreset.HIGH -> R.string.preset_high
                            GraphicsPreset.ULTRA -> R.string.preset_ultra
                        }
                        FilterChipPill(
                            label = stringResource(labelRes),
                            selected = activeConfig.preset == preset,
                            onClick = { updateActive { it.copy(preset = preset) } }
                        )
                    }
                }
            }
        }

        // Upscaling
        item {
            SelectorSection(label = stringResource(R.string.fps_select_upscaling)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(UpscalingMode.entries) { mode ->
                        FilterChipPill(
                            label = mode.label,
                            selected = activeConfig.upscaling == mode,
                            onClick = { updateActive { it.copy(upscaling = mode) } }
                        )
                    }
                }
            }
        }
    }

    if (showCpuPicker) {
        HardwarePickerDialog(
            title = stringResource(R.string.fps_select_cpu),
            parts = HardwareCatalog.cpus,
            selectedId = activeConfig.cpuId,
            onDismiss = { showCpuPicker = false },
            onSelect = { part ->
                updateActive { it.copy(cpuId = part.id) }
                showCpuPicker = false
            }
        )
    }

    if (showGpuPicker) {
        HardwarePickerDialog(
            title = stringResource(R.string.fps_select_gpu),
            parts = HardwareCatalog.gpus,
            selectedId = activeConfig.gpuId,
            onDismiss = { showGpuPicker = false },
            onSelect = { part ->
                updateActive { it.copy(gpuId = part.id) }
                showGpuPicker = false
            }
        )
    }
}

@Composable
private fun FpsResultCard(title: String, estimate: FpsEstimate, config: FpsConfigState) {
    CarlosCard(
        borderColor = ElectricBlue.copy(alpha = 0.55f),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(2.dp))
                Text(
                    text = estimate.estimatedAvgFps?.let { "~$it FPS" } ?: stringResource(R.string.label_unavailable),
                    style = MaterialTheme.typography.displayLarge,
                    color = ElectricBlueBright,
                    fontWeight = FontWeight.Bold
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                StatusPill(
                    text = "${config.resolution.label} • ${config.upscaling.label}",
                    textColor = ElectricBlueBright,
                    backgroundColor = ElectricBlueSubtle
                )
                Spacer(Modifier.height(6.dp))
                if (estimate.rangeLowFps != null && estimate.rangeHighFps != null) {
                    Text(
                        text = "${stringResource(R.string.fps_est_range)}: ${estimate.rangeLowFps}–${estimate.rangeHighFps}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        val bnText = when (estimate.bottleneck) {
            BottleneckKind.BALANCED -> stringResource(R.string.fps_bottleneck_balanced)
            BottleneckKind.CPU_LIMITED -> stringResource(R.string.fps_bottleneck_cpu, estimate.bottleneckPercent)
            BottleneckKind.GPU_LIMITED -> stringResource(R.string.fps_bottleneck_gpu, estimate.bottleneckPercent)
            BottleneckKind.RAM_LIMITED -> stringResource(R.string.fps_bottleneck_ram)
            BottleneckKind.INSUFFICIENT_DATA -> stringResource(R.string.fps_bottleneck_missing)
        }
        val bnColor = when (estimate.bottleneck) {
            BottleneckKind.BALANCED -> StatusSuccess
            BottleneckKind.GPU_LIMITED -> ElectricBlueBright
            BottleneckKind.CPU_LIMITED, BottleneckKind.RAM_LIMITED -> StatusWarning
            BottleneckKind.INSUFFICIENT_DATA -> MaterialTheme.colorScheme.onSurfaceVariant
        }
        Text(
            text = "${stringResource(R.string.fps_bottleneck_label)}: $bnText",
            style = MaterialTheme.typography.labelMedium,
            color = bnColor,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(4.dp))
        val vramText = when (estimate.vramStatus) {
            VramStatus.COMFORTABLE -> stringResource(R.string.fps_vram_ok, estimate.availableVramGb ?: 0, estimate.requiredVramGb)
            VramStatus.TIGHT -> stringResource(R.string.fps_vram_tight, estimate.availableVramGb ?: 0, estimate.requiredVramGb)
            VramStatus.EXCEEDED -> stringResource(R.string.fps_vram_exceeded, estimate.availableVramGb ?: 0, estimate.requiredVramGb)
            VramStatus.UNKNOWN -> stringResource(R.string.fps_vram_unknown)
        }
        val vramColor = when (estimate.vramStatus) {
            VramStatus.COMFORTABLE -> StatusSuccess
            VramStatus.TIGHT -> StatusWarning
            VramStatus.EXCEEDED -> StatusDanger
            VramStatus.UNKNOWN -> MaterialTheme.colorScheme.onSurfaceVariant
        }
        Text(
            text = "${stringResource(R.string.fps_vram_label)}: $vramText",
            style = MaterialTheme.typography.bodySmall,
            color = vramColor
        )
    }
}

@Composable
private fun FpsCompactResultCard(
    label: String,
    estimate: FpsEstimate,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    CarlosCard(
        modifier = modifier,
        borderColor = accent.copy(alpha = 0.5f)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = accent)
        Text(
            text = estimate.estimatedAvgFps?.let { "~$it" } ?: "—",
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "FPS (Est.)",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ComparisonBar(label: String, fps: Int, maxFps: Int, color: androidx.compose.ui.graphics.Color) {
    val fraction = (fps.toFloat() / maxFps.toFloat()).coerceIn(0.05f, 1f)
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium)
            Text("~$fps FPS", style = MaterialTheme.typography.labelMedium, color = color, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .height(10.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Brush.horizontalGradient(listOf(color.copy(alpha = 0.65f), color)))
            )
        }
    }
}

@Composable
private fun SelectorSection(label: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        content()
    }
}

@Composable
fun PickerSelectorCard(
    label: String,
    value: String,
    sub: String,
    onClick: () -> Unit,
    testTag: String
) {
    CarlosCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.labelSmall, color = ElectricBlueBright)
                Text(value, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (sub.isNotBlank()) {
                    Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Icon(Icons.Outlined.KeyboardArrowDown, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun HardwarePickerDialog(
    title: String,
    parts: List<HardwarePart>,
    selectedId: String?,
    onDismiss: () -> Unit,
    onSelect: (HardwarePart) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var selectedBrand by remember { mutableStateOf("All") }

    val brands = remember(parts) {
        listOf("All") + parts.map { it.brand }.distinct().sorted()
    }

    val filtered = remember(parts, search, selectedBrand) {
        val q = search.trim().lowercase()
        parts.filter { part ->
            val matchBrand = selectedBrand == "All" || part.brand == selectedBrand
            val matchQ = q.isBlank() ||
                "${part.brand} ${part.name} ${part.socket.orEmpty()} ${part.chipset.orEmpty()} ${part.vramGb?.let { "${it}gb" }.orEmpty()}"
                    .lowercase().contains(q)
            matchBrand && matchQ
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Column {
                Text(title, style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "${filtered.size} / ${parts.size}",
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricBlueBright
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                androidx.compose.material3.OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    singleLine = true,
                    placeholder = { Text(stringResource(R.string.picker_search_hint), style = MaterialTheme.typography.bodySmall) },
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hardware_picker_search")
                )
                if (brands.size > 2) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(brands) { brand ->
                            FilterChipPill(
                                label = if (brand == "All") stringResource(R.string.cat_all) else brand,
                                selected = selectedBrand == brand,
                                onClick = { selectedBrand = brand }
                            )
                        }
                    }
                }
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.heightIn(max = 360.dp)
                ) {
                    items(filtered, key = { it.id }) { part ->
                        val selected = part.id == selectedId
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .clip(MaterialTheme.shapes.small)
                                .clickable { onSelect(part) },
                            shape = MaterialTheme.shapes.small,
                            color = if (selected) ElectricBlueSubtle else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, if (selected) ElectricBlue else MaterialTheme.colorScheme.outline)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "${part.brand} ${part.name}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (selected) ElectricBlueBright else MaterialTheme.colorScheme.onSurface
                                )
                                val meta = buildList {
                                    part.socket?.let { add(it) }
                                    part.ramType?.let { add(it) }
                                    part.formFactor?.let { add(it) }
                                    part.vramGb?.let { add("${it}GB VRAM") }
                                    part.capacityGb?.let { add("${it}GB") }
                                    part.cores?.let { add("${it}C/${part.threads ?: it}T") }
                                    part.tdpWatts?.let { add("${it}W TDP") }
                                    part.wattage?.let { add("${it}W ${part.efficiencyRating.orEmpty()}".trim()) }
                                    part.speedLabel?.let { add(it) }
                                    add("${part.year}")
                                }.joinToString(" • ")
                                if (meta.isNotBlank()) {
                                    Text(meta, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_close), color = ElectricBlue)
            }
        }
    )
}
