package com.stickman.combat.model

enum class BoosterId(val idStr: String) {
    DAMAGE_AMP("damage_amp"),
    IRON_ARMOR("iron_armor"),
    HASTE_DASH("haste_dash"),
    ULT_SPARK("ult_spark"),
    HEALTH_SURGE("health_surge")
}

data class BoosterConfig(
    val id: BoosterId,
    val name: String,
    val description: String,
    val cost: Int,
    val icon: String,
    val colorHex: Long
)

object BoosterCatalog {
    val boosters = listOf(
        BoosterConfig(
            id = BoosterId.DAMAGE_AMP,
            name = "Damage Surge",
            description = "+25% physical and special strike damage.",
            cost = 1500,
            icon = "⚔️",
            colorHex = 0xFFEF4444
        ),
        BoosterConfig(
            id = BoosterId.IRON_ARMOR,
            name = "Iron Plating",
            description = "-20% incoming damage from all strikes.",
            cost = 1500,
            icon = "🛡️",
            colorHex = 0xFF38BDF8
        ),
        BoosterConfig(
            id = BoosterId.HASTE_DASH,
            name = "Haste Boots",
            description = "+30% movement and dash recovery speed.",
            cost = 1200,
            icon = "⚡",
            colorHex = 0xFFFACC15
        ),
        BoosterConfig(
            id = BoosterId.ULT_SPARK,
            name = "Ultimate Spark",
            description = "Start the battle with +50% ultimate charge.",
            cost = 2000,
            icon = "✨",
            colorHex = 0xFFA855F7
        ),
        BoosterConfig(
            id = BoosterId.HEALTH_SURGE,
            name = "Vitality Boost",
            description = "+35 bonus maximum health.",
            cost = 1800,
            icon = "❤️",
            colorHex = 0xFF22C55E
        )
    )

    fun getById(id: BoosterId): BoosterConfig {
        return boosters.find { it.id == id } ?: boosters.first()
    }
}
