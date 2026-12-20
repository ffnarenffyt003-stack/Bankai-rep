package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Core Hunter AI Brand Palette
val HunterObsidian = Color(0xFF080B12)
val HunterGraphite = Color(0xFF111827)
val HunterGraphiteElevated = Color(0xFF182234)
val HunterGlassSurface = Color(0xCC111827)
val HunterSilver = Color(0xFFC7D1DF)
val HunterCyan = Color(0xFF00D9FF)
val HunterNeonBlue = Color(0xFF267BFF)
val HunterViolet = Color(0xFF8255FF)
val HunterWhite = Color(0xFFF5F8FF)
val HunterMuted = Color(0xFF8A97AA)
val HunterBorder = Color(0xFF243248)
val HunterSuccess = Color(0xFF22E3A6)
val HunterWarning = Color(0xFFFFB547)
val HunterError = Color(0xFFFF5E73)
val HunterGold = Color(0xFFE9C46A)

// Theme Descriptor supporting 8 original selectable visual themes
enum class HunterThemeId(
    val id: String,
    val displayName: String,
    val description: String,
    val unlockLevel: Int,
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val primary: Color,
    val secondary: Color,
    val tertiary: Color,
    val border: Color,
    val onBackground: Color = HunterWhite,
    val onSurface: Color = HunterWhite,
    val muted: Color = HunterMuted,
    val hasAnimeBackdrop: Boolean = false
) {
    HUNTER_SYSTEM(
        id = "hunter_system",
        displayName = "Hunter System",
        description = "Obsidian black & electric cyan core",
        unlockLevel = 1,
        background = Color(0xFF080B12),
        surface = Color(0xFF111827),
        surfaceElevated = Color(0xFF182234),
        primary = Color(0xFF00D9FF),
        secondary = Color(0xFF267BFF),
        tertiary = Color(0xFF8255FF),
        border = Color(0xFF1E3A4E)
    ),
    SHADOW_MODE(
        id = "shadow_mode",
        displayName = "Shadow Mode",
        description = "Deep obsidian & twilight violet",
        unlockLevel = 1,
        background = Color(0xFF07060F),
        surface = Color(0xFF131126),
        surfaceElevated = Color(0xFF1C1936),
        primary = Color(0xFF9C72FF),
        secondary = Color(0xFF5D7CFF),
        tertiary = Color(0xFF00D9FF),
        border = Color(0xFF312858)
    ),
    CYBER_CORE(
        id = "cyber_core",
        displayName = "Cyber Core",
        description = "Electric blue tactical telemetry",
        unlockLevel = 1,
        background = Color(0xFF060C18),
        surface = Color(0xFF0E1B30),
        surfaceElevated = Color(0xFF162844),
        primary = Color(0xFF267BFF),
        secondary = Color(0xFF00D9FF),
        tertiary = Color(0xFF4BE7B8),
        border = Color(0xFF1E3D6B)
    ),
    MINIMAL_MODE(
        id = "minimal_mode",
        displayName = "Minimal Mode",
        description = "Clean matte graphite & crisp silver",
        unlockLevel = 1,
        background = Color(0xFF0E1116),
        surface = Color(0xFF161B22),
        surfaceElevated = Color(0xFF1F2630),
        primary = Color(0xFFC7D1DF),
        secondary = Color(0xFF7CA7D9),
        tertiary = Color(0xFF8255FF),
        border = Color(0xFF2D3542)
    ),
    ROYAL_MODE(
        id = "royal_mode",
        displayName = "Royal Mode",
        description = "Metallic gold & brushed obsidian",
        unlockLevel = 2,
        background = Color(0xFF0C0A08),
        surface = Color(0xFF171410),
        surfaceElevated = Color(0xFF231E17),
        primary = Color(0xFFE9C46A),
        secondary = Color(0xFFC7A455),
        tertiary = Color(0xFF60B2FF),
        border = Color(0xFF433720)
    ),
    PHANTOM_MODE(
        id = "phantom_mode",
        displayName = "Phantom Mode",
        description = "Chrome silver & deep slate",
        unlockLevel = 2,
        background = Color(0xFF0A0D12),
        surface = Color(0xFF141A23),
        surfaceElevated = Color(0xFF1E2733),
        primary = Color(0xFFDCE6F5),
        secondary = Color(0xFF6FD3F5),
        tertiary = Color(0xFF9AA5BA),
        border = Color(0xFF334052)
    ),
    NEON_FUTURE(
        id = "neon_future",
        displayName = "Neon Future",
        description = "Harmonic blue & electric purple",
        unlockLevel = 3,
        background = Color(0xFF080914),
        surface = Color(0xFF12142B),
        surfaceElevated = Color(0xFF1B1E3D),
        primary = Color(0xFF4EA8FF),
        secondary = Color(0xFF8C5CFF),
        tertiary = Color(0xFF00E5C8),
        border = Color(0xFF2F3466)
    ),
    ANIME_HORIZON(
        id = "anime_horizon",
        displayName = "Anime Horizon",
        description = "Original twilight skyline backdrop",
        unlockLevel = 1,
        background = Color(0xFF070B16),
        surface = Color(0xD910182A),
        surfaceElevated = Color(0xE618243E),
        primary = Color(0xFF00D9FF),
        secondary = Color(0xFF9B7BFF),
        tertiary = Color(0xFF4D94FF),
        border = Color(0xFF294066),
        hasAnimeBackdrop = true
    );

    companion object {
        fun fromId(id: String?): HunterThemeId =
            entries.firstOrNull { it.id == id } ?: HUNTER_SYSTEM
    }
}
