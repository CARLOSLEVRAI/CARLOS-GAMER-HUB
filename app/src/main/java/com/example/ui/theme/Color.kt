package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Official CARLOS 4 QUALITY — GTA VI Vice City Brand Palette
val MidnightBlack = Color(0xFF08050D)
val DeepBlack = Color(0xFF100817)
val DarkPurple = Color(0xFF1B0D2B)
val NeonMagenta = Color(0xFFFF00C8)
val ElectricPurple = Color(0xFF8500FF)
val DeepViolet = Color(0xFF4B168F)
val SunsetPink = Color(0xFFFF4F9A)
val SunsetOrange = Color(0xFFFF914D)
val SoftWhite = Color(0xFFF8F3FF)
val MutedLavender = Color(0xFFBBA8D5)

// Supporting Luxury Surface & Glass Tokens (Derived Strictly from Vice City Palette)
val VoidBlack = Color(0xFF050208)
val DarkPurpleElevated = Color(0xFF26123D)
val DarkPurpleDivider = Color(0xFF2E124E)
val GlassPurple = Color(0xCC1B0D2B)
val GlassMidnight = Color(0xD908050D)
val NeonMagentaGlow = Color(0x40FF00C8)
val NeonMagentaSubtle = Color(0x24FF00C8)
val ElectricPurpleSubtle = Color(0x268500FF)
val SunsetPinkSubtle = Color(0x24FF4F9A)
val SunsetOrangeSubtle = Color(0x26FF914D)
val LavenderTertiary = Color(0xFF8A72A8)
val TextOnNeon = Color(0xFF0D0214)

// Semantic Status Colors (Harmonized with Dark Purple & Magenta Canvas)
val StatusSuccess = Color(0xFF2EE69B)      // DRM-free / Compatible / Good FPS
val StatusSuccessContainer = Color(0x242EE69B)
val StatusWarning = SunsetOrange           // Unconfirmed / Tight / Limited offer
val StatusWarningContainer = SunsetOrangeSubtle
val StatusDanger = Color(0xFFFF386C)       // Cracked / Incompatible / Severe bottleneck
val StatusDangerContainer = Color(0x26FF386C)
val StatusInfo = ElectricPurple            // Not cracked / Info
val StatusInfoContainer = ElectricPurpleSubtle
val StatusNeutral = MutedLavender          // Unknown
val StatusNeutralContainer = Color(0x22BBA8D5)

// Backwards-Compatible Semantic Role Aliases (ZERO Blue — Mapped Strictly to Vice City Palette)
val ObsidianBlack = MidnightBlack
val CharcoalSurface = DeepBlack
val CharcoalElevated = DarkPurple
val CharcoalCardHigh = DarkPurpleElevated
val CharcoalStroke = DeepViolet
val CharcoalDivider = DarkPurpleDivider

val ElectricBlue = NeonMagenta
val ElectricBlueBright = SunsetPink
val ElectricBlueDeep = ElectricPurple
val ElectricBlueGlow = NeonMagentaGlow
val ElectricBlueSubtle = NeonMagentaSubtle
val CyanAccent = ElectricPurple

val CrownGold = SunsetOrange
val CrownGoldBright = SunsetPink
val CrownGoldSubtle = SunsetOrangeSubtle

val TextPrimary = SoftWhite
val TextSecondary = MutedLavender
val TextTertiary = LavenderTertiary
val TextOnElectric = TextOnNeon

// Alternate Deep Violet Surface Option (non-OLED toggle in Settings)
val SlateBackground = DeepBlack
val SlateSurface = DarkPurple
val SlateElevated = DarkPurpleElevated
