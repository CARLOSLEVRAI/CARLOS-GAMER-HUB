package com.example.data.repository

import com.example.data.model.BottleneckKind
import com.example.data.model.CompatibilityIssue
import com.example.data.model.CompatibilityReport
import com.example.data.model.FpsEstimate
import com.example.data.model.GraphicsPreset
import com.example.data.model.HardwarePart
import com.example.data.model.HardwareType
import com.example.data.model.IssueSeverity
import com.example.data.model.Resolution
import com.example.data.model.UpscalingMode
import com.example.data.model.VramStatus
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Catalog built strictly from published manufacturer specifications (socket, cores/threads,
 * TDP, VRAM, RAM type, form factor, wattage). Any relative `perfTier` index is used SOLELY
 * for transparent analytical estimates in FPS Lab — never presented as measured benchmarks.
 */
object HardwareCatalog {

    val cpus = listOf(
        HardwarePart("cpu_r5_5600", HardwareType.CPU, "AMD", "Ryzen 5 5600", 2022, socket = "AM4", ramType = "DDR4", cores = 6, threads = 12, tdpWatts = 65, perfTier = 68f),
        HardwarePart("cpu_r7_5700x3d", HardwareType.CPU, "AMD", "Ryzen 7 5700X3D", 2024, socket = "AM4", ramType = "DDR4", cores = 8, threads = 16, tdpWatts = 105, perfTier = 86f),
        HardwarePart("cpu_r5_7600", HardwareType.CPU, "AMD", "Ryzen 5 7600", 2023, socket = "AM5", ramType = "DDR5", cores = 6, threads = 12, tdpWatts = 65, perfTier = 85f),
        HardwarePart("cpu_r7_7800x3d", HardwareType.CPU, "AMD", "Ryzen 7 7800X3D", 2023, socket = "AM5", ramType = "DDR5", cores = 8, threads = 16, tdpWatts = 120, perfTier = 112f),
        HardwarePart("cpu_r7_9800x3d", HardwareType.CPU, "AMD", "Ryzen 7 9800X3D", 2024, socket = "AM5", ramType = "DDR5", cores = 8, threads = 16, tdpWatts = 120, perfTier = 126f),
        HardwarePart("cpu_r9_9950x", HardwareType.CPU, "AMD", "Ryzen 9 9950X", 2024, socket = "AM5", ramType = "DDR5", cores = 16, threads = 32, tdpWatts = 170, perfTier = 110f),
        HardwarePart("cpu_i5_12400f", HardwareType.CPU, "Intel", "Core i5-12400F", 2022, socket = "LGA1700", ramType = "DDR4/DDR5", cores = 6, threads = 12, tdpWatts = 65, perfTier = 70f),
        HardwarePart("cpu_i5_13600k", HardwareType.CPU, "Intel", "Core i5-13600K", 2022, socket = "LGA1700", ramType = "DDR4/DDR5", cores = 14, threads = 20, tdpWatts = 125, perfTier = 94f),
        HardwarePart("cpu_i7_14700k", HardwareType.CPU, "Intel", "Core i7-14700K", 2023, socket = "LGA1700", ramType = "DDR4/DDR5", cores = 20, threads = 28, tdpWatts = 125, perfTier = 104f),
        HardwarePart("cpu_u7_265k", HardwareType.CPU, "Intel", "Core Ultra 7 265K", 2024, socket = "LGA1851", ramType = "DDR5", cores = 20, threads = 20, tdpWatts = 125, perfTier = 102f),
        HardwarePart("cpu_u9_285k", HardwareType.CPU, "Intel", "Core Ultra 9 285K", 2024, socket = "LGA1851", ramType = "DDR5", cores = 24, threads = 24, tdpWatts = 125, perfTier = 108f)
    )

    val gpus = listOf(
        HardwarePart("gpu_gtx_1660s", HardwareType.GPU, "NVIDIA", "GeForce GTX 1660 Super", 2019, vramGb = 6, tdpWatts = 125, perfTier = 34f),
        HardwarePart("gpu_rtx_3060", HardwareType.GPU, "NVIDIA", "GeForce RTX 3060 12GB", 2021, vramGb = 12, tdpWatts = 170, perfTier = 46f),
        HardwarePart("gpu_rtx_4060", HardwareType.GPU, "NVIDIA", "GeForce RTX 4060", 2023, vramGb = 8, tdpWatts = 115, perfTier = 54f),
        HardwarePart("gpu_rtx_4060ti_8", HardwareType.GPU, "NVIDIA", "GeForce RTX 4060 Ti 8GB", 2023, vramGb = 8, tdpWatts = 160, perfTier = 66f),
        HardwarePart("gpu_rtx_4070s", HardwareType.GPU, "NVIDIA", "GeForce RTX 4070 Super", 2024, vramGb = 12, tdpWatts = 220, perfTier = 92f),
        HardwarePart("gpu_rtx_4070tis", HardwareType.GPU, "NVIDIA", "GeForce RTX 4070 Ti Super", 2024, vramGb = 16, tdpWatts = 285, perfTier = 108f),
        HardwarePart("gpu_rtx_4080s", HardwareType.GPU, "NVIDIA", "GeForce RTX 4080 Super", 2024, vramGb = 16, tdpWatts = 320, perfTier = 126f),
        HardwarePart("gpu_rtx_4090", HardwareType.GPU, "NVIDIA", "GeForce RTX 4090", 2022, vramGb = 24, tdpWatts = 450, perfTier = 162f),
        HardwarePart("gpu_rtx_5070", HardwareType.GPU, "NVIDIA", "GeForce RTX 5070", 2025, vramGb = 12, tdpWatts = 250, perfTier = 104f),
        HardwarePart("gpu_rtx_5080", HardwareType.GPU, "NVIDIA", "GeForce RTX 5080", 2025, vramGb = 16, tdpWatts = 360, perfTier = 148f),
        HardwarePart("gpu_rtx_5090", HardwareType.GPU, "NVIDIA", "GeForce RTX 5090", 2025, vramGb = 32, tdpWatts = 575, perfTier = 205f),
        HardwarePart("gpu_rx_6600", HardwareType.GPU, "AMD", "Radeon RX 6600", 2021, vramGb = 8, tdpWatts = 132, perfTier = 44f),
        HardwarePart("gpu_rx_7600", HardwareType.GPU, "AMD", "Radeon RX 7600", 2023, vramGb = 8, tdpWatts = 165, perfTier = 54f),
        HardwarePart("gpu_rx_7800xt", HardwareType.GPU, "AMD", "Radeon RX 7800 XT", 2023, vramGb = 16, tdpWatts = 263, perfTier = 86f),
        HardwarePart("gpu_rx_7900xt", HardwareType.GPU, "AMD", "Radeon RX 7900 XT", 2022, vramGb = 20, tdpWatts = 315, perfTier = 108f),
        HardwarePart("gpu_rx_7900xtx", HardwareType.GPU, "AMD", "Radeon RX 7900 XTX", 2022, vramGb = 24, tdpWatts = 355, perfTier = 128f),
        HardwarePart("gpu_rx_9070xt", HardwareType.GPU, "AMD", "Radeon RX 9070 XT", 2025, vramGb = 16, tdpWatts = 304, perfTier = 124f),
        HardwarePart("gpu_arc_b580", HardwareType.GPU, "Intel", "Arc B580", 2024, vramGb = 12, tdpWatts = 190, perfTier = 60f)
    )

    val motherboards = listOf(
        HardwarePart("mb_b550_atx", HardwareType.MOTHERBOARD, "MSI", "B550-A PRO", 2020, socket = "AM4", ramType = "DDR4", formFactor = "ATX", chipset = "B550"),
        HardwarePart("mb_b550m_matx", HardwareType.MOTHERBOARD, "ASRock", "B550M Pro4", 2020, socket = "AM4", ramType = "DDR4", formFactor = "mATX", chipset = "B550"),
        HardwarePart("mb_b650_atx", HardwareType.MOTHERBOARD, "ASUS", "TUF Gaming B650-PLUS", 2022, socket = "AM5", ramType = "DDR5", formFactor = "ATX", chipset = "B650"),
        HardwarePart("mb_b650m_matx", HardwareType.MOTHERBOARD, "Gigabyte", "B650M AORUS Elite", 2022, socket = "AM5", ramType = "DDR5", formFactor = "mATX", chipset = "B650"),
        HardwarePart("mb_b650i_itx", HardwareType.MOTHERBOARD, "ASRock", "B650I Lightning WiFi", 2023, socket = "AM5", ramType = "DDR5", formFactor = "ITX", chipset = "B650"),
        HardwarePart("mb_x870_atx", HardwareType.MOTHERBOARD, "MSI", "MAG X870 Tomahawk WiFi", 2024, socket = "AM5", ramType = "DDR5", formFactor = "ATX", chipset = "X870"),
        HardwarePart("mb_b760_d4", HardwareType.MOTHERBOARD, "MSI", "PRO B760M-P DDR4", 2023, socket = "LGA1700", ramType = "DDR4", formFactor = "mATX", chipset = "B760"),
        HardwarePart("mb_z790_d5", HardwareType.MOTHERBOARD, "Gigabyte", "Z790 AORUS Elite AX", 2022, socket = "LGA1700", ramType = "DDR5", formFactor = "ATX", chipset = "Z790"),
        HardwarePart("mb_z890_atx", HardwareType.MOTHERBOARD, "ASUS", "ROG Strix Z890-E", 2024, socket = "LGA1851", ramType = "DDR5", formFactor = "ATX", chipset = "Z890")
    )

    val ramKits = listOf(
        HardwarePart("ram_16_d4", HardwareType.RAM, "Corsair", "Vengeance LPX 16GB (2x8)", 2020, ramType = "DDR4", capacityGb = 16, speedLabel = "3200 MT/s"),
        HardwarePart("ram_32_d4", HardwareType.RAM, "G.Skill", "Ripjaws V 32GB (2x16)", 2021, ramType = "DDR4", capacityGb = 32, speedLabel = "3600 MT/s"),
        HardwarePart("ram_16_d5", HardwareType.RAM, "Kingston", "Fury Beast 16GB (2x8)", 2023, ramType = "DDR5", capacityGb = 16, speedLabel = "5600 MT/s"),
        HardwarePart("ram_32_d5", HardwareType.RAM, "G.Skill", "Trident Z5 32GB (2x16)", 2023, ramType = "DDR5", capacityGb = 32, speedLabel = "6000 MT/s"),
        HardwarePart("ram_64_d5", HardwareType.RAM, "Corsair", "Dominator Titanium 64GB (2x32)", 2024, ramType = "DDR5", capacityGb = 64, speedLabel = "6400 MT/s")
    )

    val storageDrives = listOf(
        HardwarePart("ssd_1tb_gen4", HardwareType.STORAGE, "Samsung", "990 EVO Plus 1TB NVMe", 2024, capacityGb = 1000, speedLabel = "PCIe 4.0/5.0 x2"),
        HardwarePart("ssd_2tb_gen4", HardwareType.STORAGE, "WD Black", "SN850X 2TB NVMe", 2022, capacityGb = 2000, speedLabel = "PCIe 4.0 x4"),
        HardwarePart("ssd_4tb_gen4", HardwareType.STORAGE, "Crucial", "T500 4TB NVMe", 2024, capacityGb = 4000, speedLabel = "PCIe 4.0 x4"),
        HardwarePart("ssd_2tb_gen5", HardwareType.STORAGE, "Crucial", "T705 2TB NVMe", 2024, capacityGb = 2000, speedLabel = "PCIe 5.0 x4")
    )

    val psus = listOf(
        HardwarePart("psu_550w", HardwareType.PSU, "Corsair", "CX550 550W", 2023, wattage = 550, efficiencyRating = "80+ Bronze"),
        HardwarePart("psu_650w", HardwareType.PSU, "Seasonic", "Focus GX-650 650W", 2022, wattage = 650, efficiencyRating = "80+ Gold"),
        HardwarePart("psu_750w", HardwareType.PSU, "Corsair", "RM750e 750W ATX 3.0", 2023, wattage = 750, efficiencyRating = "80+ Gold"),
        HardwarePart("psu_850w", HardwareType.PSU, "Seasonic", "Vertex GX-850 850W ATX 3.0", 2023, wattage = 850, efficiencyRating = "80+ Gold"),
        HardwarePart("psu_1000w", HardwareType.PSU, "be quiet!", "Dark Power 13 1000W", 2023, wattage = 1000, efficiencyRating = "80+ Titanium"),
        HardwarePart("psu_1200w", HardwareType.PSU, "Corsair", "HX1200i 1200W ATX 3.1", 2024, wattage = 1200, efficiencyRating = "80+ Platinum")
    )

    val cases = listOf(
        HardwarePart("case_nr200", HardwareType.CASE, "Cooler Master", "NR200P Max (Mini-ITX)", 2022, supportedFormFactors = listOf("ITX")),
        HardwarePart("case_ap201", HardwareType.CASE, "ASUS", "Prime AP201 (Micro-ATX)", 2022, supportedFormFactors = listOf("mATX", "ITX")),
        HardwarePart("case_4000d", HardwareType.CASE, "Corsair", "4000D Airflow (Mid-Tower)", 2020, supportedFormFactors = listOf("ATX", "mATX", "ITX")),
        HardwarePart("case_h6_flow", HardwareType.CASE, "NZXT", "H6 Flow (Dual-Chamber)", 2023, supportedFormFactors = listOf("ATX", "mATX", "ITX")),
        HardwarePart("case_lancool3", HardwareType.CASE, "Lian Li", "Lancool III (Full Airflow)", 2022, supportedFormFactors = listOf("ATX", "mATX", "ITX"))
    )

    val coolers = listOf(
        HardwarePart("cool_ak400", HardwareType.COOLER, "DeepCool", "AK400 Zero Dark Air", 2022, tdpWatts = 150, supportedSockets = listOf("AM4", "AM5", "LGA1700", "LGA1851")),
        HardwarePart("cool_pa120", HardwareType.COOLER, "Thermalright", "Peerless Assassin 120 SE", 2022, tdpWatts = 220, supportedSockets = listOf("AM4", "AM5", "LGA1700", "LGA1851")),
        HardwarePart("cool_lf3_240", HardwareType.COOLER, "ARCTIC", "Liquid Freezer III 240 AIO", 2024, tdpWatts = 260, supportedSockets = listOf("AM4", "AM5", "LGA1700", "LGA1851")),
        HardwarePart("cool_lf3_360", HardwareType.COOLER, "ARCTIC", "Liquid Freezer III 360 AIO", 2024, tdpWatts = 320, supportedSockets = listOf("AM4", "AM5", "LGA1700", "LGA1851")),
        HardwarePart("cool_am4_old", HardwareType.COOLER, "AMD", "Wraith Stealth (Legacy AM4)", 2019, tdpWatts = 65, supportedSockets = listOf("AM4"))
    )

    val allParts: List<HardwarePart> = cpus + gpus + motherboards + ramKits + storageDrives + psus + cases + coolers

    fun findById(id: String?): HardwarePart? = if (id == null) null else allParts.find { it.id == id }

    fun partsOfType(type: HardwareType): List<HardwarePart> = allParts.filter { it.type == type }

    val ramCapacityOptions = listOf(8, 16, 32, 64)

    /**
     * Analytical performance model for planning/comparison only.
     * Clearly labeled as an estimate — never claimed as measured real-world benchmarks.
     */
    fun estimateFps(
        cpu: HardwarePart?,
        gpu: HardwarePart?,
        ramGb: Int,
        resolution: Resolution,
        preset: GraphicsPreset,
        upscaling: UpscalingMode
    ): FpsEstimate {
        val cpuTier = cpu?.perfTier
        val gpuTier = gpu?.perfTier
        val vramGb = gpu?.vramGb
        val requiredVram = max(3, resolution.vramBaseGb + preset.vramDeltaGb)

        if (cpuTier == null || gpuTier == null) {
            return FpsEstimate(
                estimatedAvgFps = null,
                rangeLowFps = null,
                rangeHighFps = null,
                bottleneck = BottleneckKind.INSUFFICIENT_DATA,
                bottleneckPercent = 0,
                vramStatus = VramStatus.UNKNOWN,
                requiredVramGb = requiredVram,
                availableVramGb = vramGb,
                hasCompleteSpecs = false
            )
        }

        val gpuThroughput = (gpuTier * 1.48f * upscaling.boostFactor) / (resolution.pixelScale * preset.gpuLoad)
        val cpuThroughput = cpuTier * 1.62f * when (preset) {
            GraphicsPreset.LOW -> 1.08f
            GraphicsPreset.MEDIUM -> 1.02f
            GraphicsPreset.HIGH -> 0.98f
            GraphicsPreset.ULTRA -> 0.93f
        }

        val ramFactor = when {
            ramGb < 12 -> 0.80f
            ramGb < 16 -> 0.90f
            else -> 1.0f
        }

        val vramStatus = when {
            vramGb == null -> VramStatus.UNKNOWN
            vramGb < requiredVram -> VramStatus.EXCEEDED
            vramGb == requiredVram -> VramStatus.TIGHT
            else -> VramStatus.COMFORTABLE
        }

        val vramPenalty = when (vramStatus) {
            VramStatus.EXCEEDED -> 0.78f
            VramStatus.TIGHT -> 0.95f
            else -> 1.0f
        }

        val rawBase = minOf(gpuThroughput, cpuThroughput) * ramFactor * vramPenalty
        val avgFps = rawBase.roundToInt().coerceIn(15, 420)
        val lowFps = (avgFps * 0.82f).roundToInt().coerceAtLeast(10)
        val highFps = (avgFps * 1.18f).roundToInt().coerceAtMost(480)

        val ratio = abs(cpuThroughput - gpuThroughput) / max(cpuThroughput, gpuThroughput)
        val pct = (ratio * 100f).roundToInt().coerceIn(0, 85)

        val bottleneck = when {
            ramGb < 12 -> BottleneckKind.RAM_LIMITED
            ratio < 0.14f -> BottleneckKind.BALANCED
            cpuThroughput < gpuThroughput -> BottleneckKind.CPU_LIMITED
            else -> BottleneckKind.GPU_LIMITED
        }

        return FpsEstimate(
            estimatedAvgFps = avgFps,
            rangeLowFps = lowFps,
            rangeHighFps = highFps,
            bottleneck = bottleneck,
            bottleneckPercent = pct,
            vramStatus = vramStatus,
            requiredVramGb = requiredVram,
            availableVramGb = vramGb,
            hasCompleteSpecs = true
        )
    }

    fun checkCompatibility(
        cpu: HardwarePart?,
        gpu: HardwarePart?,
        motherboard: HardwarePart?,
        ram: HardwarePart?,
        storage: HardwarePart?,
        psu: HardwarePart?,
        pcCase: HardwarePart?,
        cooler: HardwarePart?
    ): CompatibilityReport {
        val issues = mutableListOf<CompatibilityIssue>()
        var hasError = false

        // 1. CPU vs Motherboard socket
        if (cpu != null && motherboard != null) {
            if (cpu.socket != null && motherboard.socket != null && cpu.socket != motherboard.socket) {
                issues.add(CompatibilityIssue("issue_cpu_mb_socket", IssueSeverity.ERROR))
                hasError = true
            } else {
                issues.add(CompatibilityIssue("issue_cpu_mb_ok", IssueSeverity.OK))
            }
        }

        // 2. RAM vs Motherboard memory type
        if (ram != null && motherboard != null) {
            if (ram.ramType != null && motherboard.ramType != null && ram.ramType != motherboard.ramType) {
                issues.add(CompatibilityIssue("issue_ram_mb_type", IssueSeverity.ERROR))
                hasError = true
            } else {
                issues.add(CompatibilityIssue("issue_ram_mb_ok", IssueSeverity.OK))
            }
        }

        // 3. RAM vs CPU memory controller
        if (ram != null && cpu != null && cpu.ramType != null && ram.ramType != null) {
            if (!cpu.ramType.contains(ram.ramType)) {
                issues.add(CompatibilityIssue("issue_ram_cpu_type", IssueSeverity.ERROR))
                hasError = true
            }
        }

        // 4. Case vs Motherboard form factor
        if (pcCase != null && motherboard != null) {
            val ff = motherboard.formFactor
            if (ff != null && pcCase.supportedFormFactors.isNotEmpty() && ff !in pcCase.supportedFormFactors) {
                issues.add(CompatibilityIssue("issue_case_mb_ff", IssueSeverity.ERROR))
                hasError = true
            } else {
                issues.add(CompatibilityIssue("issue_case_mb_ok", IssueSeverity.OK))
            }
        }

        // 5. Cooler socket & TDP support
        if (cooler != null && cpu != null) {
            if (cpu.socket != null && cooler.supportedSockets.isNotEmpty() && cpu.socket !in cooler.supportedSockets) {
                issues.add(CompatibilityIssue("issue_cooler_socket", IssueSeverity.ERROR))
                hasError = true
            }
            val cpuTdp = cpu.tdpWatts ?: 0
            val coolerTdp = cooler.tdpWatts ?: 0
            if (cpuTdp > coolerTdp && coolerTdp > 0) {
                issues.add(CompatibilityIssue("issue_cooler_tdp", IssueSeverity.WARNING))
            }
        }

        // 6. Power estimation & PSU wattage check (using manufacturer TDP + base system overhead)
        val systemOverhead = 75 + (if (storage != null) 10 else 0) + (if (ram != null) 10 else 0) + (if (cooler != null) 15 else 0)
        val rawDraw = systemOverhead + (cpu?.tdpWatts ?: 0) + (gpu?.tdpWatts ?: 0)
        val recommended = (((rawDraw * 1.35f) / 50f).roundToInt() * 50).coerceAtLeast(450)

        if (psu != null) {
            val psuWatts = psu.wattage ?: 0
            when {
                psuWatts < rawDraw -> {
                    issues.add(CompatibilityIssue("issue_psu_insufficient", IssueSeverity.ERROR))
                    hasError = true
                }
                psuWatts < recommended -> {
                    issues.add(CompatibilityIssue("issue_psu_tight", IssueSeverity.WARNING))
                }
                else -> {
                    issues.add(CompatibilityIssue("issue_psu_ok", IssueSeverity.OK))
                }
            }
        }

        // Upgrade suggestion (honest heuristic based on selected tiers)
        val upgradeHintKey = when {
            cpu != null && gpu != null && (gpu.perfTier ?: 0f) > (cpu.perfTier ?: 0f) * 1.45f -> "upgrade_cpu_hint"
            cpu != null && gpu != null && (cpu.perfTier ?: 0f) > (gpu.perfTier ?: 0f) * 1.55f -> "upgrade_gpu_hint"
            ram != null && (ram.capacityGb ?: 32) < 16 -> "upgrade_ram_hint"
            psu != null && (psu.wattage ?: 0) < recommended -> "upgrade_psu_hint"
            else -> null
        }

        return CompatibilityReport(
            issues = issues,
            estimatedDrawWatts = rawDraw,
            recommendedPsuWatts = recommended,
            isCompatible = !hasError,
            upgradeHintKey = upgradeHintKey
        )
    }
}
