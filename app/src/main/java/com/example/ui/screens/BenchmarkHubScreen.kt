package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.TrendingUp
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.BenchmarkEntity
import com.example.ui.components.CarlosCard
import com.example.ui.components.EmptyStateView
import com.example.ui.components.InfoNoticeBanner
import com.example.ui.components.SectionHeader
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.TextOnElectric
import com.example.util.FormatUtils
import kotlin.math.max

@Composable
fun BenchmarkHubScreen(
    benchmarks: List<BenchmarkEntity>,
    languageCode: String,
    onBack: () -> Unit,
    onAddBenchmark: (
        gameName: String, avgFps: Float, minFps: Float, maxFps: Float,
        resolution: String, preset: String, cpu: String, gpu: String, notes: String
    ) -> Unit,
    onDeleteBenchmark: (Long) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = ElectricBlue,
                contentColor = TextOnElectric,
                modifier = Modifier.testTag("bench_add_fab")
            ) {
                Icon(Icons.Outlined.Add, contentDescription = stringResource(R.string.bench_add_record))
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            SubScreenTopBar(
                title = stringResource(R.string.bench_title),
                subtitle = stringResource(R.string.bench_subtitle),
                onBack = onBack
            )

            InfoNoticeBanner(
                text = stringResource(R.string.bench_disclaimer),
                icon = Icons.Outlined.Info,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )

            if (benchmarks.isEmpty()) {
                EmptyStateView(
                    title = stringResource(R.string.bench_empty_title),
                    description = stringResource(R.string.bench_empty_desc),
                    icon = Icons.Outlined.TrendingUp,
                    actionLabel = stringResource(R.string.bench_add_record),
                    onAction = { showAddDialog = true }
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 92.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        SectionHeader(title = stringResource(R.string.bench_chart_title), modifier = Modifier.padding(horizontal = 0.dp))
                        Spacer(Modifier.height(8.dp))
                        BenchmarkCanvasChart(records = benchmarks.take(8).reversed())
                    }

                    items(benchmarks, key = { it.id }) { rec ->
                        CarlosCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(rec.gameName, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "${rec.resolution} • ${rec.graphicsPreset} • ${FormatUtils.formatDateOnly(rec.recordedAt, languageCode)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                        Text(
                                            "AVG ${rec.avgFps.toInt()}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = ElectricBlueBright,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            "MIN ${rec.minFps.toInt()}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = StatusWarning
                                        )
                                        Text(
                                            "MAX ${rec.maxFps.toInt()}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = CyanAccent
                                        )
                                    }
                                    if (rec.cpuName.isNotBlank() || rec.gpuName.isNotBlank()) {
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = "${rec.cpuName} / ${rec.gpuName}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (rec.notes.isNotBlank()) {
                                        Text(
                                            text = rec.notes,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                IconButton(onClick = { onDeleteBenchmark(rec.id) }) {
                                    Icon(Icons.Outlined.Delete, contentDescription = stringResource(R.string.action_delete), tint = StatusDanger)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddBenchmarkDialog(
            onDismiss = { showAddDialog = false },
            onSave = { game, avg, min, max, res, preset, cpu, gpu, notes ->
                onAddBenchmark(game, avg, min, max, res, preset, cpu, gpu, notes)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun BenchmarkCanvasChart(records: List<BenchmarkEntity>) {
    val maxVal = max(60f, records.maxOfOrNull { max(it.maxFps, it.avgFps) } ?: 60f)
    CarlosCard {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
        ) {
            val barSlot = size.width / records.size.coerceAtLeast(1)
            val barW = (barSlot * 0.56f).coerceAtMost(48f)
            val baseline = size.height - 10f
            val usableH = size.height - 24f

            records.forEachIndexed { idx, rec ->
                val x = idx * barSlot + (barSlot - barW) / 2f
                val avgH = (rec.avgFps / maxVal) * usableH
                val maxH = (rec.maxFps / maxVal) * usableH
                val minH = (rec.minFps / maxVal) * usableH

                // Max translucent column
                drawRoundRect(
                    color = CyanAccent.copy(alpha = 0.25f),
                    topLeft = Offset(x, baseline - maxH),
                    size = Size(barW, maxH),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                // Avg solid electric blue bar
                drawRoundRect(
                    color = ElectricBlue,
                    topLeft = Offset(x, baseline - avgH),
                    size = Size(barW, avgH),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                // Min marker tick
                drawLine(
                    color = StatusWarning,
                    start = Offset(x - 2f, baseline - minH),
                    end = Offset(x + barW + 2f, baseline - minH),
                    strokeWidth = 4f
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            records.forEach { rec ->
                Text(
                    text = rec.gameName.take(7),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun AddBenchmarkDialog(
    onDismiss: () -> Unit,
    onSave: (String, Float, Float, Float, String, String, String, String, String) -> Unit
) {
    var game by remember { mutableStateOf("") }
    var avg by remember { mutableStateOf("") }
    var min by remember { mutableStateOf("") }
    var max by remember { mutableStateOf("") }
    var res by remember { mutableStateOf("1440p") }
    var preset by remember { mutableStateOf("High") }
    var cpu by remember { mutableStateOf("") }
    var gpu by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text(stringResource(R.string.bench_add_record)) },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    OutlinedTextField(game, { game = it }, label = { Text(stringResource(R.string.bench_field_game)) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            avg, { avg = it }, label = { Text("AVG") }, singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            min, { min = it }, label = { Text("MIN") }, singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            max, { max = it }, label = { Text("MAX") }, singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(res, { res = it }, label = { Text(stringResource(R.string.fps_select_res)) }, singleLine = true, modifier = Modifier.weight(1f))
                        Spacer(Modifier.width(4.dp))
                        OutlinedTextField(preset, { preset = it }, label = { Text(stringResource(R.string.fps_select_preset)) }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                }
                item {
                    OutlinedTextField(cpu, { cpu = it }, label = { Text(stringResource(R.string.bench_field_cpu)) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
                item {
                    OutlinedTextField(gpu, { gpu = it }, label = { Text(stringResource(R.string.bench_field_gpu)) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
                item {
                    OutlinedTextField(notes, { notes = it }, label = { Text(stringResource(R.string.bench_field_notes)) }, modifier = Modifier.fillMaxWidth())
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val avgVal = avg.toFloatOrNull() ?: return@TextButton
                    if (game.isBlank()) return@TextButton
                    onSave(
                        game,
                        avgVal,
                        min.toFloatOrNull() ?: avgVal,
                        max.toFloatOrNull() ?: avgVal,
                        res, preset, cpu, gpu, notes
                    )
                }
            ) {
                Text(stringResource(R.string.action_save), color = ElectricBlue)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        }
    )
}
