package com.example.data.model

enum class FeedSection(val value: String) {
    GAMING("gaming"),
    HARDWARE("hardware"),
    CRACK_WATCH("crack_watch")
}

enum class CrackStatus(val value: String) {
    CRACKED("cracked"),
    NOT_CRACKED("not_cracked"),
    UNCONFIRMED("unconfirmed"),
    DRM_FREE("drm_free"),
    UNKNOWN("unknown");

    companion object {
        fun fromValue(v: String): CrackStatus = entries.find { it.value == v } ?: UNKNOWN
    }
}

enum class DealKind(val value: String) {
    GIVEAWAY("giveaway"),
    DISCOUNT("discount"),
    FREE_TO_PLAY("free_to_play");

    companion object {
        fun fromValue(v: String): DealKind = entries.find { it.value == v } ?: DISCOUNT
    }
}

enum class HardwareType {
    CPU, GPU, MOTHERBOARD, RAM, STORAGE, PSU, CASE, COOLER
}

enum class Resolution(val label: String, val pixelScale: Float, val vramBaseGb: Int) {
    P720("720p", 0.55f, 4),
    P1080("1080p", 1.0f, 6),
    P1440("1440p", 1.62f, 8),
    P4K("4K", 2.85f, 12)
}

enum class GraphicsPreset(val labelKey: String, val gpuLoad: Float, val vramDeltaGb: Int) {
    LOW("preset_low", 0.58f, -1),
    MEDIUM("preset_medium", 0.78f, 0),
    HIGH("preset_high", 1.0f, 1),
    ULTRA("preset_ultra", 1.28f, 3)
}

enum class UpscalingMode(val label: String, val boostFactor: Float) {
    NONE("Native", 1.0f),
    QUALITY("DLSS/FSR Quality", 1.28f),
    BALANCED("DLSS/FSR Balanced", 1.46f),
    PERFORMANCE("DLSS/FSR Perf", 1.68f)
}

data class HardwarePart(
    val id: String,
    val type: HardwareType,
    val brand: String,
    val name: String,
    val year: Int,
    val socket: String? = null,
    val ramType: String? = null,
    val formFactor: String? = null,
    val supportedFormFactors: List<String> = emptyList(),
    val supportedSockets: List<String> = emptyList(),
    val capacityGb: Int? = null,
    val vramGb: Int? = null,
    val cores: Int? = null,
    val threads: Int? = null,
    val tdpWatts: Int? = null,
    val wattage: Int? = null,
    val efficiencyRating: String? = null,
    val chipset: String? = null,
    val speedLabel: String? = null,
    val perfTier: Float? = null, // Relative architectural index for transparent estimation only
    val specNote: String? = null
)

data class FpsEstimate(
    val estimatedAvgFps: Int?,
    val rangeLowFps: Int?,
    val rangeHighFps: Int?,
    val bottleneck: BottleneckKind,
    val bottleneckPercent: Int,
    val vramStatus: VramStatus,
    val requiredVramGb: Int,
    val availableVramGb: Int?,
    val hasCompleteSpecs: Boolean
)

enum class BottleneckKind {
    BALANCED, CPU_LIMITED, GPU_LIMITED, RAM_LIMITED, INSUFFICIENT_DATA
}

enum class VramStatus {
    COMFORTABLE, TIGHT, EXCEEDED, UNKNOWN
}

enum class IssueSeverity {
    ERROR, WARNING, OK
}

data class CompatibilityIssue(
    val code: String,
    val severity: IssueSeverity
)

data class CompatibilityReport(
    val issues: List<CompatibilityIssue>,
    val estimatedDrawWatts: Int,
    val recommendedPsuWatts: Int,
    val isCompatible: Boolean,
    val upgradeHintKey: String?
)

data class UserPreferences(
    val languageCode: String = "en",
    val oledBlack: Boolean = true,
    val notifyGamingNews: Boolean = true,
    val notifyHardwareNews: Boolean = true,
    val notifyFreeGames: Boolean = true,
    val notifyDeals: Boolean = true,
    val notifyCrackWatch: Boolean = false,
    val lastNewsSync: Long = 0L,
    val lastHardwareSync: Long = 0L,
    val lastCrackSync: Long = 0L,
    val lastDealsSync: Long = 0L,
    val lastGamesSync: Long = 0L,
    // Profile fields
    val displayName: String = "Commander",
    val bio: String = "",
    val profilePicUri: String = ""
)
