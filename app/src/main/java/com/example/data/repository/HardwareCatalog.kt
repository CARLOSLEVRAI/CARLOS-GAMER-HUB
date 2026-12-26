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
 * Comprehensive catalog built strictly from published manufacturer specifications (socket, cores/threads,
 * TDP, VRAM, RAM type, form factor, wattage). Any relative `perfTier` index is used SOLELY
 * for transparent analytical estimates in FPS Lab — never presented as measured benchmarks.
 */
object HardwareCatalog {

    val cpus = listOf(
        // AMD Ryzen 2000 / 3000 / 5000 (AM4)
        HardwarePart("cpu_r5_2600", HardwareType.CPU, "AMD", "Ryzen 5 2600", 2018, socket = "AM4", ramType = "DDR4", cores = 6, threads = 12, tdpWatts = 65, perfTier = 44f),
        HardwarePart("cpu_r7_2700x", HardwareType.CPU, "AMD", "Ryzen 7 2700X", 2018, socket = "AM4", ramType = "DDR4", cores = 8, threads = 16, tdpWatts = 105, perfTier = 49f),
        HardwarePart("cpu_r3_3100", HardwareType.CPU, "AMD", "Ryzen 3 3100", 2020, socket = "AM4", ramType = "DDR4", cores = 4, threads = 8, tdpWatts = 65, perfTier = 42f),
        HardwarePart("cpu_r5_3600", HardwareType.CPU, "AMD", "Ryzen 5 3600", 2019, socket = "AM4", ramType = "DDR4", cores = 6, threads = 12, tdpWatts = 65, perfTier = 56f),
        HardwarePart("cpu_r5_3600x", HardwareType.CPU, "AMD", "Ryzen 5 3600X", 2019, socket = "AM4", ramType = "DDR4", cores = 6, threads = 12, tdpWatts = 95, perfTier = 58f),
        HardwarePart("cpu_r7_3700x", HardwareType.CPU, "AMD", "Ryzen 7 3700X", 2019, socket = "AM4", ramType = "DDR4", cores = 8, threads = 16, tdpWatts = 65, perfTier = 60f),
        HardwarePart("cpu_r9_3900x", HardwareType.CPU, "AMD", "Ryzen 9 3900X", 2019, socket = "AM4", ramType = "DDR4", cores = 12, threads = 24, tdpWatts = 105, perfTier = 63f),
        HardwarePart("cpu_r5_4500", HardwareType.CPU, "AMD", "Ryzen 5 4500", 2022, socket = "AM4", ramType = "DDR4", cores = 6, threads = 12, tdpWatts = 65, perfTier = 48f),
        HardwarePart("cpu_r5_5500", HardwareType.CPU, "AMD", "Ryzen 5 5500", 2022, socket = "AM4", ramType = "DDR4", cores = 6, threads = 12, tdpWatts = 65, perfTier = 58f),
        HardwarePart("cpu_r5_5600g", HardwareType.CPU, "AMD", "Ryzen 5 5600G", 2021, socket = "AM4", ramType = "DDR4", cores = 6, threads = 12, tdpWatts = 65, perfTier = 59f),
        HardwarePart("cpu_r5_5600", HardwareType.CPU, "AMD", "Ryzen 5 5600", 2022, socket = "AM4", ramType = "DDR4", cores = 6, threads = 12, tdpWatts = 65, perfTier = 68f),
        HardwarePart("cpu_r5_5600x", HardwareType.CPU, "AMD", "Ryzen 5 5600X", 2020, socket = "AM4", ramType = "DDR4", cores = 6, threads = 12, tdpWatts = 65, perfTier = 70f),
        HardwarePart("cpu_r7_5700x", HardwareType.CPU, "AMD", "Ryzen 7 5700X", 2022, socket = "AM4", ramType = "DDR4", cores = 8, threads = 16, tdpWatts = 65, perfTier = 73f),
        HardwarePart("cpu_r7_5700x3d", HardwareType.CPU, "AMD", "Ryzen 7 5700X3D", 2024, socket = "AM4", ramType = "DDR4", cores = 8, threads = 16, tdpWatts = 105, perfTier = 86f),
        HardwarePart("cpu_r7_5800x", HardwareType.CPU, "AMD", "Ryzen 7 5800X", 2020, socket = "AM4", ramType = "DDR4", cores = 8, threads = 16, tdpWatts = 105, perfTier = 75f),
        HardwarePart("cpu_r7_5800x3d", HardwareType.CPU, "AMD", "Ryzen 7 5800X3D", 2022, socket = "AM4", ramType = "DDR4", cores = 8, threads = 16, tdpWatts = 105, perfTier = 91f),
        HardwarePart("cpu_r9_5900x", HardwareType.CPU, "AMD", "Ryzen 9 5900X", 2020, socket = "AM4", ramType = "DDR4", cores = 12, threads = 24, tdpWatts = 105, perfTier = 77f),
        HardwarePart("cpu_r9_5950x", HardwareType.CPU, "AMD", "Ryzen 9 5950X", 2020, socket = "AM4", ramType = "DDR4", cores = 16, threads = 32, tdpWatts = 105, perfTier = 79f),

        // AMD Ryzen 7000 / 8000 / 9000 (AM5)
        HardwarePart("cpu_r5_7500f", HardwareType.CPU, "AMD", "Ryzen 5 7500F", 2023, socket = "AM5", ramType = "DDR5", cores = 6, threads = 12, tdpWatts = 65, perfTier = 84f),
        HardwarePart("cpu_r5_7600", HardwareType.CPU, "AMD", "Ryzen 5 7600", 2023, socket = "AM5", ramType = "DDR5", cores = 6, threads = 12, tdpWatts = 65, perfTier = 85f),
        HardwarePart("cpu_r5_7600x", HardwareType.CPU, "AMD", "Ryzen 5 7600X", 2022, socket = "AM5", ramType = "DDR5", cores = 6, threads = 12, tdpWatts = 105, perfTier = 88f),
        HardwarePart("cpu_r7_7700", HardwareType.CPU, "AMD", "Ryzen 7 7700", 2023, socket = "AM5", ramType = "DDR5", cores = 8, threads = 16, tdpWatts = 65, perfTier = 90f),
        HardwarePart("cpu_r7_7700x", HardwareType.CPU, "AMD", "Ryzen 7 7700X", 2022, socket = "AM5", ramType = "DDR5", cores = 8, threads = 16, tdpWatts = 105, perfTier = 93f),
        HardwarePart("cpu_r7_7800x3d", HardwareType.CPU, "AMD", "Ryzen 7 7800X3D", 2023, socket = "AM5", ramType = "DDR5", cores = 8, threads = 16, tdpWatts = 120, perfTier = 112f),
        HardwarePart("cpu_r9_7900x", HardwareType.CPU, "AMD", "Ryzen 9 7900X", 2022, socket = "AM5", ramType = "DDR5", cores = 12, threads = 24, tdpWatts = 170, perfTier = 95f),
        HardwarePart("cpu_r9_7900x3d", HardwareType.CPU, "AMD", "Ryzen 9 7900X3D", 2023, socket = "AM5", ramType = "DDR5", cores = 12, threads = 24, tdpWatts = 120, perfTier = 104f),
        HardwarePart("cpu_r9_7950x", HardwareType.CPU, "AMD", "Ryzen 9 7950X", 2022, socket = "AM5", ramType = "DDR5", cores = 16, threads = 32, tdpWatts = 170, perfTier = 98f),
        HardwarePart("cpu_r9_7950x3d", HardwareType.CPU, "AMD", "Ryzen 9 7950X3D", 2023, socket = "AM5", ramType = "DDR5", cores = 16, threads = 32, tdpWatts = 120, perfTier = 111f),
        HardwarePart("cpu_r5_8400f", HardwareType.CPU, "AMD", "Ryzen 5 8400F", 2024, socket = "AM5", ramType = "DDR5", cores = 6, threads = 12, tdpWatts = 65, perfTier = 72f),
        HardwarePart("cpu_r5_8600g", HardwareType.CPU, "AMD", "Ryzen 5 8600G", 2024, socket = "AM5", ramType = "DDR5", cores = 6, threads = 12, tdpWatts = 65, perfTier = 75f),
        HardwarePart("cpu_r7_8700g", HardwareType.CPU, "AMD", "Ryzen 7 8700G", 2024, socket = "AM5", ramType = "DDR5", cores = 8, threads = 16, tdpWatts = 65, perfTier = 79f),
        HardwarePart("cpu_r5_9600x", HardwareType.CPU, "AMD", "Ryzen 5 9600X", 2024, socket = "AM5", ramType = "DDR5", cores = 6, threads = 12, tdpWatts = 65, perfTier = 95f),
        HardwarePart("cpu_r7_9700x", HardwareType.CPU, "AMD", "Ryzen 7 9700X", 2024, socket = "AM5", ramType = "DDR5", cores = 8, threads = 16, tdpWatts = 65, perfTier = 100f),
        HardwarePart("cpu_r7_9800x3d", HardwareType.CPU, "AMD", "Ryzen 7 9800X3D", 2024, socket = "AM5", ramType = "DDR5", cores = 8, threads = 16, tdpWatts = 120, perfTier = 126f),
        HardwarePart("cpu_r9_9900x", HardwareType.CPU, "AMD", "Ryzen 9 9900X", 2024, socket = "AM5", ramType = "DDR5", cores = 12, threads = 24, tdpWatts = 120, perfTier = 104f),
        HardwarePart("cpu_r9_9900x3d", HardwareType.CPU, "AMD", "Ryzen 9 9900X3D", 2025, socket = "AM5", ramType = "DDR5", cores = 12, threads = 24, tdpWatts = 120, perfTier = 121f),
        HardwarePart("cpu_r9_9950x", HardwareType.CPU, "AMD", "Ryzen 9 9950X", 2024, socket = "AM5", ramType = "DDR5", cores = 16, threads = 32, tdpWatts = 170, perfTier = 110f),
        HardwarePart("cpu_r9_9950x3d", HardwareType.CPU, "AMD", "Ryzen 9 9950X3D", 2025, socket = "AM5", ramType = "DDR5", cores = 16, threads = 32, tdpWatts = 170, perfTier = 128f),

        // Intel 10th / 11th Gen (LGA1200)
        HardwarePart("cpu_i3_10100f", HardwareType.CPU, "Intel", "Core i3-10100F", 2020, socket = "LGA1200", ramType = "DDR4", cores = 4, threads = 8, tdpWatts = 65, perfTier = 45f),
        HardwarePart("cpu_i5_10400f", HardwareType.CPU, "Intel", "Core i5-10400F", 2020, socket = "LGA1200", ramType = "DDR4", cores = 6, threads = 12, tdpWatts = 65, perfTier = 54f),
        HardwarePart("cpu_i5_11400f", HardwareType.CPU, "Intel", "Core i5-11400F", 2021, socket = "LGA1200", ramType = "DDR4", cores = 6, threads = 12, tdpWatts = 65, perfTier = 60f),
        HardwarePart("cpu_i7_11700k", HardwareType.CPU, "Intel", "Core i7-11700K", 2021, socket = "LGA1200", ramType = "DDR4", cores = 8, threads = 16, tdpWatts = 125, perfTier = 68f),
        HardwarePart("cpu_i9_11900k", HardwareType.CPU, "Intel", "Core i9-11900K", 2021, socket = "LGA1200", ramType = "DDR4", cores = 8, threads = 16, tdpWatts = 125, perfTier = 72f),

        // Intel 12th / 13th / 14th Gen (LGA1700)
        HardwarePart("cpu_i3_12100f", HardwareType.CPU, "Intel", "Core i3-12100F", 2022, socket = "LGA1700", ramType = "DDR4/DDR5", cores = 4, threads = 8, tdpWatts = 58, perfTier = 58f),
        HardwarePart("cpu_i3_13100f", HardwareType.CPU, "Intel", "Core i3-13100F", 2023, socket = "LGA1700", ramType = "DDR4/DDR5", cores = 4, threads = 8, tdpWatts = 58, perfTier = 61f),
        HardwarePart("cpu_i3_14100f", HardwareType.CPU, "Intel", "Core i3-14100F", 2024, socket = "LGA1700", ramType = "DDR4/DDR5", cores = 4, threads = 8, tdpWatts = 58, perfTier = 63f),
        HardwarePart("cpu_i5_12400f", HardwareType.CPU, "Intel", "Core i5-12400F", 2022, socket = "LGA1700", ramType = "DDR4/DDR5", cores = 6, threads = 12, tdpWatts = 65, perfTier = 70f),
        HardwarePart("cpu_i5_12600k", HardwareType.CPU, "Intel", "Core i5-12600K", 2021, socket = "LGA1700", ramType = "DDR4/DDR5", cores = 10, threads = 16, tdpWatts = 125, perfTier = 83f),
        HardwarePart("cpu_i5_13400f", HardwareType.CPU, "Intel", "Core i5-13400F", 2023, socket = "LGA1700", ramType = "DDR4/DDR5", cores = 10, threads = 16, tdpWatts = 65, perfTier = 78f),
        HardwarePart("cpu_i5_13500", HardwareType.CPU, "Intel", "Core i5-13500", 2023, socket = "LGA1700", ramType = "DDR4/DDR5", cores = 14, threads = 20, tdpWatts = 65, perfTier = 84f),
        HardwarePart("cpu_i5_13600k", HardwareType.CPU, "Intel", "Core i5-13600K", 2022, socket = "LGA1700", ramType = "DDR4/DDR5", cores = 14, threads = 20, tdpWatts = 125, perfTier = 94f),
        HardwarePart("cpu_i5_14400f", HardwareType.CPU, "Intel", "Core i5-14400F", 2024, socket = "LGA1700", ramType = "DDR4/DDR5", cores = 10, threads = 16, tdpWatts = 65, perfTier = 80f),
        HardwarePart("cpu_i5_14600k", HardwareType.CPU, "Intel", "Core i5-14600K", 2023, socket = "LGA1700", ramType = "DDR4/DDR5", cores = 14, threads = 20, tdpWatts = 125, perfTier = 97f),
        HardwarePart("cpu_i7_12700k", HardwareType.CPU, "Intel", "Core i7-12700K", 2021, socket = "LGA1700", ramType = "DDR4/DDR5", cores = 12, threads = 20, tdpWatts = 125, perfTier = 89f),
        HardwarePart("cpu_i7_13700k", HardwareType.CPU, "Intel", "Core i7-13700K", 2022, socket = "LGA1700", ramType = "DDR4/DDR5", cores = 16, threads = 24, tdpWatts = 125, perfTier = 101f),
        HardwarePart("cpu_i7_14700f", HardwareType.CPU, "Intel", "Core i7-14700F", 2024, socket = "LGA1700", ramType = "DDR4/DDR5", cores = 20, threads = 28, tdpWatts = 65, perfTier = 98f),
        HardwarePart("cpu_i7_14700k", HardwareType.CPU, "Intel", "Core i7-14700K", 2023, socket = "LGA1700", ramType = "DDR4/DDR5", cores = 20, threads = 28, tdpWatts = 125, perfTier = 104f),
        HardwarePart("cpu_i9_12900k", HardwareType.CPU, "Intel", "Core i9-12900K", 2021, socket = "LGA1700", ramType = "DDR4/DDR5", cores = 16, threads = 24, tdpWatts = 125, perfTier = 92f),
        HardwarePart("cpu_i9_13900k", HardwareType.CPU, "Intel", "Core i9-13900K", 2022, socket = "LGA1700", ramType = "DDR4/DDR5", cores = 24, threads = 32, tdpWatts = 125, perfTier = 105f),
        HardwarePart("cpu_i9_14900k", HardwareType.CPU, "Intel", "Core i9-14900K", 2023, socket = "LGA1700", ramType = "DDR4/DDR5", cores = 24, threads = 32, tdpWatts = 125, perfTier = 109f),
        HardwarePart("cpu_i9_14900ks", HardwareType.CPU, "Intel", "Core i9-14900KS", 2024, socket = "LGA1700", ramType = "DDR4/DDR5", cores = 24, threads = 32, tdpWatts = 150, perfTier = 112f),

        // Intel Core Ultra Series 2 (LGA1851)
        HardwarePart("cpu_u5_245k", HardwareType.CPU, "Intel", "Core Ultra 5 245K", 2024, socket = "LGA1851", ramType = "DDR5", cores = 14, threads = 14, tdpWatts = 125, perfTier = 96f),
        HardwarePart("cpu_u7_265k", HardwareType.CPU, "Intel", "Core Ultra 7 265K", 2024, socket = "LGA1851", ramType = "DDR5", cores = 20, threads = 20, tdpWatts = 125, perfTier = 102f),
        HardwarePart("cpu_u9_285k", HardwareType.CPU, "Intel", "Core Ultra 9 285K", 2024, socket = "LGA1851", ramType = "DDR5", cores = 24, threads = 24, tdpWatts = 125, perfTier = 108f)
    )

    val gpus = listOf(
        // NVIDIA GTX 10 & 16 Series
        HardwarePart("gpu_gtx_1050ti", HardwareType.GPU, "NVIDIA", "GeForce GTX 1050 Ti", 2016, vramGb = 4, tdpWatts = 75, perfTier = 14f),
        HardwarePart("gpu_gtx_1060_6", HardwareType.GPU, "NVIDIA", "GeForce GTX 1060 6GB", 2016, vramGb = 6, tdpWatts = 120, perfTier = 21f),
        HardwarePart("gpu_gtx_1070", HardwareType.GPU, "NVIDIA", "GeForce GTX 1070", 2016, vramGb = 8, tdpWatts = 150, perfTier = 29f),
        HardwarePart("gpu_gtx_1080", HardwareType.GPU, "NVIDIA", "GeForce GTX 1080", 2016, vramGb = 8, tdpWatts = 180, perfTier = 35f),
        HardwarePart("gpu_gtx_1080ti", HardwareType.GPU, "NVIDIA", "GeForce GTX 1080 Ti", 2017, vramGb = 11, tdpWatts = 250, perfTier = 45f),
        HardwarePart("gpu_gtx_1650", HardwareType.GPU, "NVIDIA", "GeForce GTX 1650", 2019, vramGb = 4, tdpWatts = 75, perfTier = 18f),
        HardwarePart("gpu_gtx_1650s", HardwareType.GPU, "NVIDIA", "GeForce GTX 1650 Super", 2019, vramGb = 4, tdpWatts = 100, perfTier = 25f),
        HardwarePart("gpu_gtx_1660", HardwareType.GPU, "NVIDIA", "GeForce GTX 1660", 2019, vramGb = 6, tdpWatts = 120, perfTier = 29f),
        HardwarePart("gpu_gtx_1660s", HardwareType.GPU, "NVIDIA", "GeForce GTX 1660 Super", 2019, vramGb = 6, tdpWatts = 125, perfTier = 34f),
        HardwarePart("gpu_gtx_1660ti", HardwareType.GPU, "NVIDIA", "GeForce GTX 1660 Ti", 2019, vramGb = 6, tdpWatts = 120, perfTier = 35f),

        // NVIDIA RTX 20 Series
        HardwarePart("gpu_rtx_2060", HardwareType.GPU, "NVIDIA", "GeForce RTX 2060 6GB", 2019, vramGb = 6, tdpWatts = 160, perfTier = 38f),
        HardwarePart("gpu_rtx_2060s", HardwareType.GPU, "NVIDIA", "GeForce RTX 2060 Super", 2019, vramGb = 8, tdpWatts = 175, perfTier = 44f),
        HardwarePart("gpu_rtx_2070", HardwareType.GPU, "NVIDIA", "GeForce RTX 2070", 2018, vramGb = 8, tdpWatts = 175, perfTier = 45f),
        HardwarePart("gpu_rtx_2070s", HardwareType.GPU, "NVIDIA", "GeForce RTX 2070 Super", 2019, vramGb = 8, tdpWatts = 215, perfTier = 50f),
        HardwarePart("gpu_rtx_2080", HardwareType.GPU, "NVIDIA", "GeForce RTX 2080", 2018, vramGb = 8, tdpWatts = 215, perfTier = 52f),
        HardwarePart("gpu_rtx_2080s", HardwareType.GPU, "NVIDIA", "GeForce RTX 2080 Super", 2019, vramGb = 8, tdpWatts = 250, perfTier = 56f),
        HardwarePart("gpu_rtx_2080ti", HardwareType.GPU, "NVIDIA", "GeForce RTX 2080 Ti", 2018, vramGb = 11, tdpWatts = 250, perfTier = 66f),

        // NVIDIA RTX 30 Series
        HardwarePart("gpu_rtx_3050_6", HardwareType.GPU, "NVIDIA", "GeForce RTX 3050 6GB", 2024, vramGb = 6, tdpWatts = 70, perfTier = 24f),
        HardwarePart("gpu_rtx_3050_8", HardwareType.GPU, "NVIDIA", "GeForce RTX 3050 8GB", 2022, vramGb = 8, tdpWatts = 130, perfTier = 31f),
        HardwarePart("gpu_rtx_3060_8", HardwareType.GPU, "NVIDIA", "GeForce RTX 3060 8GB", 2022, vramGb = 8, tdpWatts = 170, perfTier = 40f),
        HardwarePart("gpu_rtx_3060", HardwareType.GPU, "NVIDIA", "GeForce RTX 3060 12GB", 2021, vramGb = 12, tdpWatts = 170, perfTier = 46f),
        HardwarePart("gpu_rtx_3060ti", HardwareType.GPU, "NVIDIA", "GeForce RTX 3060 Ti", 2020, vramGb = 8, tdpWatts = 200, perfTier = 58f),
        HardwarePart("gpu_rtx_3070", HardwareType.GPU, "NVIDIA", "GeForce RTX 3070", 2020, vramGb = 8, tdpWatts = 220, perfTier = 65f),
        HardwarePart("gpu_rtx_3070ti", HardwareType.GPU, "NVIDIA", "GeForce RTX 3070 Ti", 2021, vramGb = 8, tdpWatts = 290, perfTier = 70f),
        HardwarePart("gpu_rtx_3080_10", HardwareType.GPU, "NVIDIA", "GeForce RTX 3080 10GB", 2020, vramGb = 10, tdpWatts = 320, perfTier = 83f),
        HardwarePart("gpu_rtx_3080_12", HardwareType.GPU, "NVIDIA", "GeForce RTX 3080 12GB", 2022, vramGb = 12, tdpWatts = 350, perfTier = 88f),
        HardwarePart("gpu_rtx_3080ti", HardwareType.GPU, "NVIDIA", "GeForce RTX 3080 Ti", 2021, vramGb = 12, tdpWatts = 350, perfTier = 92f),
        HardwarePart("gpu_rtx_3090", HardwareType.GPU, "NVIDIA", "GeForce RTX 3090", 2020, vramGb = 24, tdpWatts = 350, perfTier = 95f),
        HardwarePart("gpu_rtx_3090ti", HardwareType.GPU, "NVIDIA", "GeForce RTX 3090 Ti", 2022, vramGb = 24, tdpWatts = 450, perfTier = 102f),

        // NVIDIA RTX 40 Series
        HardwarePart("gpu_rtx_4060", HardwareType.GPU, "NVIDIA", "GeForce RTX 4060", 2023, vramGb = 8, tdpWatts = 115, perfTier = 54f),
        HardwarePart("gpu_rtx_4060ti_8", HardwareType.GPU, "NVIDIA", "GeForce RTX 4060 Ti 8GB", 2023, vramGb = 8, tdpWatts = 160, perfTier = 66f),
        HardwarePart("gpu_rtx_4060ti_16", HardwareType.GPU, "NVIDIA", "GeForce RTX 4060 Ti 16GB", 2023, vramGb = 16, tdpWatts = 165, perfTier = 67f),
        HardwarePart("gpu_rtx_4070", HardwareType.GPU, "NVIDIA", "GeForce RTX 4070", 2023, vramGb = 12, tdpWatts = 200, perfTier = 82f),
        HardwarePart("gpu_rtx_4070s", HardwareType.GPU, "NVIDIA", "GeForce RTX 4070 Super", 2024, vramGb = 12, tdpWatts = 220, perfTier = 92f),
        HardwarePart("gpu_rtx_4070ti", HardwareType.GPU, "NVIDIA", "GeForce RTX 4070 Ti", 2023, vramGb = 12, tdpWatts = 285, perfTier = 100f),
        HardwarePart("gpu_rtx_4070tis", HardwareType.GPU, "NVIDIA", "GeForce RTX 4070 Ti Super", 2024, vramGb = 16, tdpWatts = 285, perfTier = 108f),
        HardwarePart("gpu_rtx_4080", HardwareType.GPU, "NVIDIA", "GeForce RTX 4080", 2022, vramGb = 16, tdpWatts = 320, perfTier = 122f),
        HardwarePart("gpu_rtx_4080s", HardwareType.GPU, "NVIDIA", "GeForce RTX 4080 Super", 2024, vramGb = 16, tdpWatts = 320, perfTier = 126f),
        HardwarePart("gpu_rtx_4090", HardwareType.GPU, "NVIDIA", "GeForce RTX 4090", 2022, vramGb = 24, tdpWatts = 450, perfTier = 162f),

        // NVIDIA RTX 50 Series
        HardwarePart("gpu_rtx_5060", HardwareType.GPU, "NVIDIA", "GeForce RTX 5060", 2025, vramGb = 8, tdpWatts = 145, perfTier = 68f),
        HardwarePart("gpu_rtx_5060ti_8", HardwareType.GPU, "NVIDIA", "GeForce RTX 5060 Ti 8GB", 2025, vramGb = 8, tdpWatts = 180, perfTier = 79f),
        HardwarePart("gpu_rtx_5060ti_16", HardwareType.GPU, "NVIDIA", "GeForce RTX 5060 Ti 16GB", 2025, vramGb = 16, tdpWatts = 180, perfTier = 81f),
        HardwarePart("gpu_rtx_5070", HardwareType.GPU, "NVIDIA", "GeForce RTX 5070", 2025, vramGb = 12, tdpWatts = 250, perfTier = 104f),
        HardwarePart("gpu_rtx_5070ti", HardwareType.GPU, "NVIDIA", "GeForce RTX 5070 Ti", 2025, vramGb = 16, tdpWatts = 300, perfTier = 126f),
        HardwarePart("gpu_rtx_5080", HardwareType.GPU, "NVIDIA", "GeForce RTX 5080", 2025, vramGb = 16, tdpWatts = 360, perfTier = 148f),
        HardwarePart("gpu_rtx_5090", HardwareType.GPU, "NVIDIA", "GeForce RTX 5090", 2025, vramGb = 32, tdpWatts = 575, perfTier = 205f),

        // AMD Radeon RX 500 / 5000 / 6000 / 7000 / 9000 Series
        HardwarePart("gpu_rx_570", HardwareType.GPU, "AMD", "Radeon RX 570 8GB", 2017, vramGb = 8, tdpWatts = 150, perfTier = 18f),
        HardwarePart("gpu_rx_580", HardwareType.GPU, "AMD", "Radeon RX 580 8GB", 2017, vramGb = 8, tdpWatts = 185, perfTier = 21f),
        HardwarePart("gpu_rx_5500xt", HardwareType.GPU, "AMD", "Radeon RX 5500 XT 8GB", 2019, vramGb = 8, tdpWatts = 130, perfTier = 24f),
        HardwarePart("gpu_rx_5600xt", HardwareType.GPU, "AMD", "Radeon RX 5600 XT", 2020, vramGb = 6, tdpWatts = 150, perfTier = 36f),
        HardwarePart("gpu_rx_5700", HardwareType.GPU, "AMD", "Radeon RX 5700", 2019, vramGb = 8, tdpWatts = 180, perfTier = 42f),
        HardwarePart("gpu_rx_5700xt", HardwareType.GPU, "AMD", "Radeon RX 5700 XT", 2019, vramGb = 8, tdpWatts = 225, perfTier = 47f),
        HardwarePart("gpu_rx_6500xt", HardwareType.GPU, "AMD", "Radeon RX 6500 XT", 2022, vramGb = 4, tdpWatts = 107, perfTier = 20f),
        HardwarePart("gpu_rx_6600", HardwareType.GPU, "AMD", "Radeon RX 6600", 2021, vramGb = 8, tdpWatts = 132, perfTier = 44f),
        HardwarePart("gpu_rx_6600xt", HardwareType.GPU, "AMD", "Radeon RX 6600 XT", 2021, vramGb = 8, tdpWatts = 160, perfTier = 51f),
        HardwarePart("gpu_rx_6650xt", HardwareType.GPU, "AMD", "Radeon RX 6650 XT", 2022, vramGb = 8, tdpWatts = 180, perfTier = 53f),
        HardwarePart("gpu_rx_6700xt", HardwareType.GPU, "AMD", "Radeon RX 6700 XT", 2021, vramGb = 12, tdpWatts = 230, perfTier = 65f),
        HardwarePart("gpu_rx_6750xt", HardwareType.GPU, "AMD", "Radeon RX 6750 XT", 2022, vramGb = 12, tdpWatts = 250, perfTier = 68f),
        HardwarePart("gpu_rx_6800", HardwareType.GPU, "AMD", "Radeon RX 6800", 2020, vramGb = 16, tdpWatts = 250, perfTier = 76f),
        HardwarePart("gpu_rx_6800xt", HardwareType.GPU, "AMD", "Radeon RX 6800 XT", 2020, vramGb = 16, tdpWatts = 300, perfTier = 86f),
        HardwarePart("gpu_rx_6900xt", HardwareType.GPU, "AMD", "Radeon RX 6900 XT", 2020, vramGb = 16, tdpWatts = 300, perfTier = 91f),
        HardwarePart("gpu_rx_6950xt", HardwareType.GPU, "AMD", "Radeon RX 6950 XT", 2022, vramGb = 16, tdpWatts = 335, perfTier = 96f),
        HardwarePart("gpu_rx_7600", HardwareType.GPU, "AMD", "Radeon RX 7600", 2023, vramGb = 8, tdpWatts = 165, perfTier = 54f),
        HardwarePart("gpu_rx_7600xt", HardwareType.GPU, "AMD", "Radeon RX 7600 XT 16GB", 2024, vramGb = 16, tdpWatts = 190, perfTier = 58f),
        HardwarePart("gpu_rx_7700xt", HardwareType.GPU, "AMD", "Radeon RX 7700 XT", 2023, vramGb = 12, tdpWatts = 245, perfTier = 74f),
        HardwarePart("gpu_rx_7800xt", HardwareType.GPU, "AMD", "Radeon RX 7800 XT", 2023, vramGb = 16, tdpWatts = 263, perfTier = 86f),
        HardwarePart("gpu_rx_7900gre", HardwareType.GPU, "AMD", "Radeon RX 7900 GRE", 2024, vramGb = 16, tdpWatts = 260, perfTier = 94f),
        HardwarePart("gpu_rx_7900xt", HardwareType.GPU, "AMD", "Radeon RX 7900 XT", 2022, vramGb = 20, tdpWatts = 315, perfTier = 108f),
        HardwarePart("gpu_rx_7900xtx", HardwareType.GPU, "AMD", "Radeon RX 7900 XTX", 2022, vramGb = 24, tdpWatts = 355, perfTier = 128f),
        HardwarePart("gpu_rx_9060xt", HardwareType.GPU, "AMD", "Radeon RX 9060 XT 16GB", 2025, vramGb = 16, tdpWatts = 160, perfTier = 78f),
        HardwarePart("gpu_rx_9070", HardwareType.GPU, "AMD", "Radeon RX 9070", 2025, vramGb = 16, tdpWatts = 220, perfTier = 110f),
        HardwarePart("gpu_rx_9070xt", HardwareType.GPU, "AMD", "Radeon RX 9070 XT", 2025, vramGb = 16, tdpWatts = 304, perfTier = 124f),

        // Intel Arc A & B Series
        HardwarePart("gpu_arc_a380", HardwareType.GPU, "Intel", "Arc A380", 2022, vramGb = 6, tdpWatts = 75, perfTier = 16f),
        HardwarePart("gpu_arc_a580", HardwareType.GPU, "Intel", "Arc A580", 2023, vramGb = 8, tdpWatts = 185, perfTier = 38f),
        HardwarePart("gpu_arc_a750", HardwareType.GPU, "Intel", "Arc A750", 2022, vramGb = 8, tdpWatts = 225, perfTier = 45f),
        HardwarePart("gpu_arc_a770_8", HardwareType.GPU, "Intel", "Arc A770 8GB", 2022, vramGb = 8, tdpWatts = 225, perfTier = 48f),
        HardwarePart("gpu_arc_a770_16", HardwareType.GPU, "Intel", "Arc A770 16GB", 2022, vramGb = 16, tdpWatts = 225, perfTier = 50f),
        HardwarePart("gpu_arc_b570", HardwareType.GPU, "Intel", "Arc B570", 2025, vramGb = 10, tdpWatts = 150, perfTier = 52f),
        HardwarePart("gpu_arc_b580", HardwareType.GPU, "Intel", "Arc B580", 2024, vramGb = 12, tdpWatts = 190, perfTier = 60f)
    )

    val motherboards = listOf(
        HardwarePart("mb_b450_atx", HardwareType.MOTHERBOARD, "MSI", "B450 Tomahawk Max", 2019, socket = "AM4", ramType = "DDR4", formFactor = "ATX", chipset = "B450"),
        HardwarePart("mb_b550_atx", HardwareType.MOTHERBOARD, "MSI", "B550-A PRO", 2020, socket = "AM4", ramType = "DDR4", formFactor = "ATX", chipset = "B550"),
        HardwarePart("mb_b550m_matx", HardwareType.MOTHERBOARD, "ASRock", "B550M Pro4", 2020, socket = "AM4", ramType = "DDR4", formFactor = "mATX", chipset = "B550"),
        HardwarePart("mb_x570_atx", HardwareType.MOTHERBOARD, "ASUS", "TUF Gaming X570-Plus", 2019, socket = "AM4", ramType = "DDR4", formFactor = "ATX", chipset = "X570"),
        HardwarePart("mb_a620m_matx", HardwareType.MOTHERBOARD, "ASRock", "A620M-HDV/M.2+", 2023, socket = "AM5", ramType = "DDR5", formFactor = "mATX", chipset = "A620"),
        HardwarePart("mb_b650_atx", HardwareType.MOTHERBOARD, "ASUS", "TUF Gaming B650-PLUS", 2022, socket = "AM5", ramType = "DDR5", formFactor = "ATX", chipset = "B650"),
        HardwarePart("mb_b650m_matx", HardwareType.MOTHERBOARD, "Gigabyte", "B650M AORUS Elite", 2022, socket = "AM5", ramType = "DDR5", formFactor = "mATX", chipset = "B650"),
        HardwarePart("mb_b650i_itx", HardwareType.MOTHERBOARD, "ASRock", "B650I Lightning WiFi", 2023, socket = "AM5", ramType = "DDR5", formFactor = "ITX", chipset = "B650"),
        HardwarePart("mb_x670e_atx", HardwareType.MOTHERBOARD, "ASUS", "ROG Strix X670E-F", 2022, socket = "AM5", ramType = "DDR5", formFactor = "ATX", chipset = "X670E"),
        HardwarePart("mb_b850_atx", HardwareType.MOTHERBOARD, "Gigabyte", "B850 AORUS Elite WiFi7", 2025, socket = "AM5", ramType = "DDR5", formFactor = "ATX", chipset = "B850"),
        HardwarePart("mb_x870_atx", HardwareType.MOTHERBOARD, "MSI", "MAG X870 Tomahawk WiFi", 2024, socket = "AM5", ramType = "DDR5", formFactor = "ATX", chipset = "X870"),
        HardwarePart("mb_b460_atx", HardwareType.MOTHERBOARD, "ASUS", "TUF Gaming B460-Plus", 2020, socket = "LGA1200", ramType = "DDR4", formFactor = "ATX", chipset = "B460"),
        HardwarePart("mb_z590_atx", HardwareType.MOTHERBOARD, "MSI", "Z590-A PRO", 2021, socket = "LGA1200", ramType = "DDR4", formFactor = "ATX", chipset = "Z590"),
        HardwarePart("mb_b660_d4", HardwareType.MOTHERBOARD, "MSI", "PRO B660M-A DDR4", 2022, socket = "LGA1700", ramType = "DDR4", formFactor = "mATX", chipset = "B660"),
        HardwarePart("mb_b760_d4", HardwareType.MOTHERBOARD, "MSI", "PRO B760M-P DDR4", 2023, socket = "LGA1700", ramType = "DDR4", formFactor = "mATX", chipset = "B760"),
        HardwarePart("mb_z690_d5", HardwareType.MOTHERBOARD, "ASUS", "Prime Z690-A", 2021, socket = "LGA1700", ramType = "DDR5", formFactor = "ATX", chipset = "Z690"),
        HardwarePart("mb_z790_d5", HardwareType.MOTHERBOARD, "Gigabyte", "Z790 AORUS Elite AX", 2022, socket = "LGA1700", ramType = "DDR5", formFactor = "ATX", chipset = "Z790"),
        HardwarePart("mb_b860_atx", HardwareType.MOTHERBOARD, "MSI", "MAG B860 Tomahawk WiFi", 2025, socket = "LGA1851", ramType = "DDR5", formFactor = "ATX", chipset = "B860"),
        HardwarePart("mb_z890_atx", HardwareType.MOTHERBOARD, "ASUS", "ROG Strix Z890-E", 2024, socket = "LGA1851", ramType = "DDR5", formFactor = "ATX", chipset = "Z890")
    )

    val ramKits = listOf(
        HardwarePart("ram_8_d4", HardwareType.RAM, "Crucial", "Basics 8GB (1x8)", 2020, ramType = "DDR4", capacityGb = 8, speedLabel = "2666 MT/s"),
        HardwarePart("ram_16_d4", HardwareType.RAM, "Corsair", "Vengeance LPX 16GB (2x8)", 2020, ramType = "DDR4", capacityGb = 16, speedLabel = "3200 MT/s"),
        HardwarePart("ram_32_d4", HardwareType.RAM, "G.Skill", "Ripjaws V 32GB (2x16)", 2021, ramType = "DDR4", capacityGb = 32, speedLabel = "3600 MT/s"),
        HardwarePart("ram_64_d4", HardwareType.RAM, "Corsair", "Vengeance LPX 64GB (2x32)", 2022, ramType = "DDR4", capacityGb = 64, speedLabel = "3600 MT/s"),
        HardwarePart("ram_16_d5", HardwareType.RAM, "Kingston", "Fury Beast 16GB (2x8)", 2023, ramType = "DDR5", capacityGb = 16, speedLabel = "5600 MT/s"),
        HardwarePart("ram_32_d5", HardwareType.RAM, "G.Skill", "Trident Z5 32GB (2x16)", 2023, ramType = "DDR5", capacityGb = 32, speedLabel = "6000 MT/s"),
        HardwarePart("ram_48_d5", HardwareType.RAM, "Corsair", "Vengeance 48GB (2x24)", 2024, ramType = "DDR5", capacityGb = 48, speedLabel = "6400 MT/s"),
        HardwarePart("ram_64_d5", HardwareType.RAM, "Corsair", "Dominator Titanium 64GB (2x32)", 2024, ramType = "DDR5", capacityGb = 64, speedLabel = "6400 MT/s"),
        HardwarePart("ram_96_d5", HardwareType.RAM, "G.Skill", "Trident Z5 RGB 96GB (2x48)", 2024, ramType = "DDR5", capacityGb = 96, speedLabel = "6400 MT/s")
    )

    val storageDrives = listOf(
        HardwarePart("ssd_500_sata", HardwareType.STORAGE, "Crucial", "MX500 500GB SATA", 2018, capacityGb = 500, speedLabel = "SATA III 560 MB/s"),
        HardwarePart("ssd_1tb_gen3", HardwareType.STORAGE, "Samsung", "970 EVO Plus 1TB NVMe", 2019, capacityGb = 1000, speedLabel = "PCIe 3.0 x4"),
        HardwarePart("ssd_1tb_gen4", HardwareType.STORAGE, "Samsung", "990 EVO Plus 1TB NVMe", 2024, capacityGb = 1000, speedLabel = "PCIe 4.0/5.0 x2"),
        HardwarePart("ssd_2tb_gen4", HardwareType.STORAGE, "WD Black", "SN850X 2TB NVMe", 2022, capacityGb = 2000, speedLabel = "PCIe 4.0 x4"),
        HardwarePart("ssd_4tb_gen4", HardwareType.STORAGE, "Crucial", "T500 4TB NVMe", 2024, capacityGb = 4000, speedLabel = "PCIe 4.0 x4"),
        HardwarePart("ssd_2tb_gen5", HardwareType.STORAGE, "Crucial", "T705 2TB NVMe", 2024, capacityGb = 2000, speedLabel = "PCIe 5.0 x4")
    )

    val psus = listOf(
        HardwarePart("psu_450w", HardwareType.PSU, "EVGA", "450 BR 450W", 2019, wattage = 450, efficiencyRating = "80+ Bronze"),
        HardwarePart("psu_550w", HardwareType.PSU, "Corsair", "CX550 550W", 2023, wattage = 550, efficiencyRating = "80+ Bronze"),
        HardwarePart("psu_650w", HardwareType.PSU, "Seasonic", "Focus GX-650 650W", 2022, wattage = 650, efficiencyRating = "80+ Gold"),
        HardwarePart("psu_750w", HardwareType.PSU, "Corsair", "RM750e 750W ATX 3.0", 2023, wattage = 750, efficiencyRating = "80+ Gold"),
        HardwarePart("psu_850w", HardwareType.PSU, "Seasonic", "Vertex GX-850 850W ATX 3.0", 2023, wattage = 850, efficiencyRating = "80+ Gold"),
        HardwarePart("psu_1000w", HardwareType.PSU, "be quiet!", "Dark Power 13 1000W", 2023, wattage = 1000, efficiencyRating = "80+ Titanium"),
        HardwarePart("psu_1200w", HardwareType.PSU, "Corsair", "HX1200i 1200W ATX 3.1", 2024, wattage = 1200, efficiencyRating = "80+ Platinum"),
        HardwarePart("psu_1600w", HardwareType.PSU, "Seasonic", "Prime TX-1600 ATX 3.1", 2024, wattage = 1600, efficiencyRating = "80+ Titanium")
    )

    val cases = listOf(
        HardwarePart("case_nr200", HardwareType.CASE, "Cooler Master", "NR200P Max (Mini-ITX)", 2022, supportedFormFactors = listOf("ITX")),
        HardwarePart("case_ap201", HardwareType.CASE, "ASUS", "Prime AP201 (Micro-ATX)", 2022, supportedFormFactors = listOf("mATX", "ITX")),
        HardwarePart("case_4000d", HardwareType.CASE, "Corsair", "4000D Airflow (Mid-Tower)", 2020, supportedFormFactors = listOf("ATX", "mATX", "ITX")),
        HardwarePart("case_h6_flow", HardwareType.CASE, "NZXT", "H6 Flow (Dual-Chamber)", 2023, supportedFormFactors = listOf("ATX", "mATX", "ITX")),
        HardwarePart("case_lancool3", HardwareType.CASE, "Lian Li", "Lancool III (Full Airflow)", 2022, supportedFormFactors = listOf("ATX", "mATX", "ITX")),
        HardwarePart("case_o11_evo", HardwareType.CASE, "Lian Li", "O11 Dynamic EVO RGB", 2024, supportedFormFactors = listOf("ATX", "mATX", "ITX")),
        HardwarePart("case_north_xl", HardwareType.CASE, "Fractal", "North XL Airflow", 2024, supportedFormFactors = listOf("ATX", "mATX", "ITX"))
    )

    val coolers = listOf(
        HardwarePart("cool_ak400", HardwareType.COOLER, "DeepCool", "AK400 Zero Dark Air", 2022, tdpWatts = 150, supportedSockets = listOf("AM4", "AM5", "LGA1200", "LGA1700", "LGA1851")),
        HardwarePart("cool_pa120", HardwareType.COOLER, "Thermalright", "Peerless Assassin 120 SE", 2022, tdpWatts = 220, supportedSockets = listOf("AM4", "AM5", "LGA1200", "LGA1700", "LGA1851")),
        HardwarePart("cool_nhd15g2", HardwareType.COOLER, "Noctua", "NH-D15 G2 Dual Tower", 2024, tdpWatts = 250, supportedSockets = listOf("AM4", "AM5", "LGA1700", "LGA1851")),
        HardwarePart("cool_lf3_240", HardwareType.COOLER, "ARCTIC", "Liquid Freezer III 240 AIO", 2024, tdpWatts = 260, supportedSockets = listOf("AM4", "AM5", "LGA1700", "LGA1851")),
        HardwarePart("cool_lf3_360", HardwareType.COOLER, "ARCTIC", "Liquid Freezer III 360 AIO", 2024, tdpWatts = 320, supportedSockets = listOf("AM4", "AM5", "LGA1700", "LGA1851")),
        HardwarePart("cool_am4_old", HardwareType.COOLER, "AMD", "Wraith Stealth (Legacy AM4)", 2019, tdpWatts = 65, supportedSockets = listOf("AM4"))
    )

    val allParts: List<HardwarePart> = cpus + gpus + motherboards + ramKits + storageDrives + psus + cases + coolers

    fun findById(id: String?): HardwarePart? = if (id == null) null else allParts.find { it.id == id }

    fun partsOfType(type: HardwareType): List<HardwarePart> = allParts.filter { it.type == type }

    val ramCapacityOptions = listOf(8, 16, 24, 32, 48, 64, 96)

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
        val avgFps = rawBase.roundToInt().coerceIn(15, 480)
        val lowFps = (avgFps * 0.82f).roundToInt().coerceAtLeast(10)
        val highFps = (avgFps * 1.18f).roundToInt().coerceAtMost(540)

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

        if (cpu != null && motherboard != null) {
            if (cpu.socket != null && motherboard.socket != null && cpu.socket != motherboard.socket) {
                issues.add(CompatibilityIssue("issue_cpu_mb_socket", IssueSeverity.ERROR))
                hasError = true
            } else {
                issues.add(CompatibilityIssue("issue_cpu_mb_ok", IssueSeverity.OK))
            }
        }

        if (ram != null && motherboard != null) {
            if (ram.ramType != null && motherboard.ramType != null && ram.ramType != motherboard.ramType) {
                issues.add(CompatibilityIssue("issue_ram_mb_type", IssueSeverity.ERROR))
                hasError = true
            } else {
                issues.add(CompatibilityIssue("issue_ram_mb_ok", IssueSeverity.OK))
            }
        }

        if (ram != null && cpu != null && cpu.ramType != null && ram.ramType != null) {
            if (!cpu.ramType.contains(ram.ramType)) {
                issues.add(CompatibilityIssue("issue_ram_cpu_type", IssueSeverity.ERROR))
                hasError = true
            }
        }

        if (pcCase != null && motherboard != null) {
            val ff = motherboard.formFactor
            if (ff != null && pcCase.supportedFormFactors.isNotEmpty() && ff !in pcCase.supportedFormFactors) {
                issues.add(CompatibilityIssue("issue_case_mb_ff", IssueSeverity.ERROR))
                hasError = true
            } else {
                issues.add(CompatibilityIssue("issue_case_mb_ok", IssueSeverity.OK))
            }
        }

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
