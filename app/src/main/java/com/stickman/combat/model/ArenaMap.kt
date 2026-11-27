package com.stickman.combat.model

enum class ArenaMapId(val idStr: String) {
    CLASSIC("classic"),
    FROZEN_TUNDRA("frozen_tundra"),
    MIYAGI_DOJO("miyagi_dojo")
}

data class ArenaMapConfig(
    val id: ArenaMapId,
    val name: String,
    val shortName: String,
    val subtitle: String,
    val description: String,
    val accentColorHex: Long,
    val floorColorHex: Long,
    val skyTopHex: Long,
    val skyBottomHex: Long
)

object ArenaMaps {
    val maps = listOf(
        ArenaMapConfig(
            id = ArenaMapId.CLASSIC,
            name = "Classic Arena",
            shortName = "CLASSIC",
            subtitle = "Midnight Cyber Grid",
            description = "Original dark tactical dojo with crisp grid lines and high-contrast arena lighting.",
            accentColorHex = 0xFFF59E0B,
            floorColorHex = 0xFF1E293B,
            skyTopHex = 0xFF050508,
            skyBottomHex = 0xFF0F172A
        ),
        ArenaMapConfig(
            id = ArenaMapId.FROZEN_TUNDRA,
            name = "Frozen Tundra",
            shortName = "TUNDRA",
            subtitle = "Sub-Zero Glacier Basin",
            description = "Aurora-lit arctic valley framed by snow-capped peaks and slick permafrost.",
            accentColorHex = 0xFF38BDF8,
            floorColorHex = 0xFF0284C7,
            skyTopHex = 0xFF082F49,
            skyBottomHex = 0xFF0C4A6E
        ),
        ArenaMapConfig(
            id = ArenaMapId.MIYAGI_DOJO,
            name = "Miyagi Dojo",
            shortName = "DOJO",
            subtitle = "Timber House & Workshop",
            description = "Traditional wooden dojo house with craftsman workspace and paper lanterns.",
            accentColorHex = 0xFF10B981,
            floorColorHex = 0xFF78350F,
            skyTopHex = 0xFF1C1917,
            skyBottomHex = 0xFF292524
        )
    )

    fun getById(id: ArenaMapId): ArenaMapConfig {
        return maps.find { it.id == id } ?: maps.first()
    }
}
