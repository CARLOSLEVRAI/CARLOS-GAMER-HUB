package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.BenchmarkEntity
import com.example.data.local.PcBuildEntity
import com.example.data.local.UpgradeHistoryEntity
import com.example.data.local.UserSetupEntity
import com.example.data.model.CompatibilityReport
import com.example.data.model.FpsEstimate
import com.example.data.model.GraphicsPreset
import com.example.data.model.HardwarePart
import com.example.data.model.HardwareType
import com.example.data.model.Resolution
import com.example.data.model.UpscalingMode
import com.example.data.repository.HardwareCatalog
import com.example.data.repository.LocalToolsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FpsConfigState(
    val cpuId: String? = "cpu_r5_7600",
    val gpuId: String? = "gpu_rtx_4070s",
    val ramGb: Int = 32,
    val resolution: Resolution = Resolution.P1440,
    val preset: GraphicsPreset = GraphicsPreset.HIGH,
    val upscaling: UpscalingMode = UpscalingMode.QUALITY
) {
    val cpu: HardwarePart? get() = HardwareCatalog.findById(cpuId)
    val gpu: HardwarePart? get() = HardwareCatalog.findById(gpuId)
    val estimate: FpsEstimate
        get() = HardwareCatalog.estimateFps(cpu, gpu, ramGb, resolution, preset, upscaling)
}

data class PcBuilderState(
    val cpuId: String? = "cpu_r7_7800x3d",
    val gpuId: String? = "gpu_rtx_4070tis",
    val motherboardId: String? = "mb_b650_atx",
    val ramId: String? = "ram_32_d5",
    val storageId: String? = "ssd_2tb_gen4",
    val psuId: String? = "psu_850w",
    val caseId: String? = "case_4000d",
    val coolerId: String? = "cool_pa120"
) {
    fun idFor(type: HardwareType): String? = when (type) {
        HardwareType.CPU -> cpuId
        HardwareType.GPU -> gpuId
        HardwareType.MOTHERBOARD -> motherboardId
        HardwareType.RAM -> ramId
        HardwareType.STORAGE -> storageId
        HardwareType.PSU -> psuId
        HardwareType.CASE -> caseId
        HardwareType.COOLER -> coolerId
    }

    fun partFor(type: HardwareType): HardwarePart? = HardwareCatalog.findById(idFor(type))

    val report: CompatibilityReport
        get() = HardwareCatalog.checkCompatibility(
            cpu = partFor(HardwareType.CPU),
            gpu = partFor(HardwareType.GPU),
            motherboard = partFor(HardwareType.MOTHERBOARD),
            ram = partFor(HardwareType.RAM),
            storage = partFor(HardwareType.STORAGE),
            psu = partFor(HardwareType.PSU),
            pcCase = partFor(HardwareType.CASE),
            cooler = partFor(HardwareType.COOLER)
        )
}

class ToolsViewModel(
    private val toolsRepo: LocalToolsRepository
) : ViewModel() {

    val savedBuilds: StateFlow<List<PcBuildEntity>> = toolsRepo.builds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val benchmarks: StateFlow<List<BenchmarkEntity>> = toolsRepo.benchmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val setups: StateFlow<List<UserSetupEntity>> = toolsRepo.setups
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val upgradeHistory: StateFlow<List<UpgradeHistoryEntity>> = toolsRepo.upgradeHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _configA = MutableStateFlow(FpsConfigState())
    val configA: StateFlow<FpsConfigState> = _configA.asStateFlow()

    private val _configB = MutableStateFlow(
        FpsConfigState(cpuId = "cpu_r7_7800x3d", gpuId = "gpu_rtx_5080", ramGb = 32, resolution = Resolution.P4K)
    )
    val configB: StateFlow<FpsConfigState> = _configB.asStateFlow()

    private val _compareMode = MutableStateFlow(false)
    val compareMode: StateFlow<Boolean> = _compareMode.asStateFlow()

    private val _builderState = MutableStateFlow(PcBuilderState())
    val builderState: StateFlow<PcBuilderState> = _builderState.asStateFlow()

    fun setCompareMode(enabled: Boolean) {
        _compareMode.value = enabled
    }

    fun updateConfigA(transform: (FpsConfigState) -> FpsConfigState) {
        _configA.update(transform)
    }

    fun updateConfigB(transform: (FpsConfigState) -> FpsConfigState) {
        _configB.update(transform)
    }

    fun loadSetupIntoFpsLab(setup: UserSetupEntity) {
        val res = when {
            setup.resolution.contains("720") -> Resolution.P720
            setup.resolution.contains("1080") -> Resolution.P1080
            setup.resolution.contains("4K", ignoreCase = true) || setup.resolution.contains("2160") -> Resolution.P4K
            else -> Resolution.P1440
        }
        _configA.update {
            it.copy(
                cpuId = setup.cpuId ?: it.cpuId,
                gpuId = setup.gpuId ?: it.gpuId,
                ramGb = setup.ramGb.coerceIn(8, 64),
                resolution = res
            )
        }
    }

    fun selectBuilderPart(type: HardwareType, partId: String?) {
        _builderState.update { state ->
            when (type) {
                HardwareType.CPU -> state.copy(cpuId = partId)
                HardwareType.GPU -> state.copy(gpuId = partId)
                HardwareType.MOTHERBOARD -> state.copy(motherboardId = partId)
                HardwareType.RAM -> state.copy(ramId = partId)
                HardwareType.STORAGE -> state.copy(storageId = partId)
                HardwareType.PSU -> state.copy(psuId = partId)
                HardwareType.CASE -> state.copy(caseId = partId)
                HardwareType.COOLER -> state.copy(coolerId = partId)
            }
        }
    }

    fun saveCurrentBuild(name: String, notes: String = "") {
        val s = _builderState.value
        val r = s.report
        viewModelScope.launch {
            toolsRepo.saveBuild(
                PcBuildEntity(
                    name = name.trim().ifBlank { "Custom Rig" },
                    cpuId = s.cpuId,
                    gpuId = s.gpuId,
                    motherboardId = s.motherboardId,
                    ramId = s.ramId,
                    storageId = s.storageId,
                    psuId = s.psuId,
                    caseId = s.caseId,
                    coolerId = s.coolerId,
                    estimatedWatts = r.estimatedDrawWatts,
                    recommendedPsuWatts = r.recommendedPsuWatts,
                    isCompatible = r.isCompatible,
                    notes = notes.trim()
                )
            )
        }
    }

    fun loadBuildIntoBuilder(build: PcBuildEntity) {
        _builderState.value = PcBuilderState(
            cpuId = build.cpuId,
            gpuId = build.gpuId,
            motherboardId = build.motherboardId,
            ramId = build.ramId,
            storageId = build.storageId,
            psuId = build.psuId,
            caseId = build.caseId,
            coolerId = build.coolerId
        )
    }

    fun deleteBuild(id: Long) {
        viewModelScope.launch { toolsRepo.deleteBuild(id) }
    }

    fun addBenchmark(
        gameName: String,
        avgFps: Float,
        minFps: Float,
        maxFps: Float,
        resolution: String,
        graphicsPreset: String,
        cpuName: String,
        gpuName: String,
        notes: String
    ) {
        viewModelScope.launch {
            toolsRepo.saveBenchmark(
                BenchmarkEntity(
                    gameName = gameName.trim(),
                    avgFps = avgFps,
                    minFps = minFps,
                    maxFps = maxFps,
                    resolution = resolution.trim(),
                    graphicsPreset = graphicsPreset.trim(),
                    cpuName = cpuName.trim(),
                    gpuName = gpuName.trim(),
                    notes = notes.trim()
                )
            )
        }
    }

    fun deleteBenchmark(id: Long) {
        viewModelScope.launch { toolsRepo.deleteBenchmark(id) }
    }

    fun saveSetup(setup: UserSetupEntity, makeActive: Boolean = false) {
        viewModelScope.launch { toolsRepo.saveSetup(setup, makeActive) }
    }

    fun setActiveSetup(id: Long) {
        viewModelScope.launch { toolsRepo.setActiveSetup(id) }
    }

    fun deleteSetup(id: Long) {
        viewModelScope.launch { toolsRepo.deleteSetup(id) }
    }

    fun addUpgrade(setupId: Long, componentType: String, previousPart: String, newPart: String) {
        viewModelScope.launch {
            toolsRepo.addUpgradeLog(
                UpgradeHistoryEntity(
                    setupId = setupId,
                    componentType = componentType.trim(),
                    previousPart = previousPart.trim(),
                    newPart = newPart.trim()
                )
            )
        }
    }

    fun deleteUpgrade(id: Long) {
        viewModelScope.launch { toolsRepo.deleteUpgradeLog(id) }
    }

    class Factory(private val toolsRepo: LocalToolsRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ToolsViewModel(toolsRepo) as T
        }
    }
}
