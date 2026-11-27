package com.stickman.combat.model

enum class RankTier(val label: String, val colorHex: Long) {
    BRONZE("Bronze", 0xFFCD7F32),
    SILVER("Silver", 0xFF94A3B8),
    GOLD("Gold", 0xFFEAB308),
    PLATINUM("Platinum", 0xFF38BDF8),
    DIAMOND("Diamond", 0xFFA855F7),
    MASTER("Master", 0xFFC084FC),
    GRANDMASTER("Grandmaster", 0xFFF43F5E),
    APEX("Apex", 0xFFF97316),
    GOD("God", 0xFFFBBF24),
    KRATOS("Kratos", 0xFFDC2626),
    ABSOLUTE("Absolute", 0xFFE879F9),
    TRUE_GOD("True God", 0xFFFFFFFF)
}

data class RankDefinition(
    val id: Int,
    val name: String,
    val tier: RankTier,
    val requiredXp: Int,
    val icon: String
)

enum class DifficultyMode(
    val label: String,
    val step: Int,
    val description: String,
    val reactionDelayMin: Int,
    val reactionDelayMax: Int,
    val dashChance: Float,
    val attackAggression: Float,
    val hpMultiplier: Float,
    val damageMultiplier: Float,
    val xpReward: Int,
    val coinReward: Int,
    val colorHex: Long
) {
    EASY(
        label = "Easy (Novice)",
        step = 1,
        description = "Forgiving reaction times and relaxed bot. Great for learning basic controls.",
        reactionDelayMin = 22,
        reactionDelayMax = 38,
        dashChance = 0.05f,
        attackAggression = 0.30f,
        hpMultiplier = 1.0f,
        damageMultiplier = 1.0f,
        xpReward = 120,
        coinReward = 1200,
        colorHex = 0xFF22C55E
    ),
    MEDIUM(
        label = "Medium (Contender)",
        step = 2,
        description = "Balanced fighting bot with steady dashes and fundamental strikes.",
        reactionDelayMin = 14,
        reactionDelayMax = 26,
        dashChance = 0.12f,
        attackAggression = 0.50f,
        hpMultiplier = 1.0f,
        damageMultiplier = 1.0f,
        xpReward = 180,
        coinReward = 1800,
        colorHex = 0xFF84CC16
    ),
    HARD(
        label = "Hard (Warrior)",
        step = 3,
        description = "Aggressive opponent with quick gap-closers and dangerous juggles.",
        reactionDelayMin = 9,
        reactionDelayMax = 18,
        dashChance = 0.28f,
        attackAggression = 0.72f,
        hpMultiplier = 1.0f,
        damageMultiplier = 1.0f,
        xpReward = 280,
        coinReward = 2800,
        colorHex = 0xFFEAB308
    ),
    EXPERT(
        label = "Expert (Master)",
        step = 4,
        description = "Punishes whiffs and executes tight frame-trap combos.",
        reactionDelayMin = 6,
        reactionDelayMax = 14,
        dashChance = 0.40f,
        attackAggression = 0.85f,
        hpMultiplier = 1.05f,
        damageMultiplier = 1.05f,
        xpReward = 360,
        coinReward = 3600,
        colorHex = 0xFFA855F7
    ),
    GOD(
        label = "God Mode (Divine)",
        step = 5,
        description = "Near-instant reflexes, relentless wall bounces, and instant ultimate counters.",
        reactionDelayMin = 3,
        reactionDelayMax = 8,
        dashChance = 0.60f,
        attackAggression = 0.95f,
        hpMultiplier = 1.15f,
        damageMultiplier = 1.15f,
        xpReward = 600,
        coinReward = 6000,
        colorHex = 0xFFFBBF24
    )
}

object RankSystem {
    val ranks = listOf(
        RankDefinition(1, "Novice I", RankTier.BRONZE, 0, "N1"),
        RankDefinition(2, "Novice II", RankTier.BRONZE, 600, "N2"),
        RankDefinition(3, "Novice III", RankTier.BRONZE, 1400, "N3"),
        RankDefinition(4, "Contender I", RankTier.SILVER, 2500, "C1"),
        RankDefinition(5, "Contender II", RankTier.SILVER, 4000, "C2"),
        RankDefinition(6, "Contender III", RankTier.SILVER, 5800, "C3"),
        RankDefinition(7, "Brawler I", RankTier.GOLD, 8000, "B1"),
        RankDefinition(8, "Brawler II", RankTier.GOLD, 10500, "B2"),
        RankDefinition(9, "Brawler III", RankTier.GOLD, 13500, "B3"),
        RankDefinition(10, "Warrior I", RankTier.PLATINUM, 17000, "W1"),
        RankDefinition(11, "Warrior II", RankTier.PLATINUM, 21000, "W2"),
        RankDefinition(12, "Warrior III", RankTier.PLATINUM, 25500, "W3"),
        RankDefinition(13, "Vanguard I", RankTier.DIAMOND, 31000, "V1"),
        RankDefinition(14, "Vanguard II", RankTier.DIAMOND, 37000, "V2"),
        RankDefinition(15, "Master I", RankTier.MASTER, 44000, "M1"),
        RankDefinition(16, "Master II", RankTier.MASTER, 52000, "M2"),
        RankDefinition(17, "Grandmaster", RankTier.GRANDMASTER, 61000, "GM"),
        RankDefinition(18, "Apex Legend", RankTier.APEX, 71000, "APX"),
        RankDefinition(19, "God of Combat", RankTier.GOD, 82000, "GOD"),
        RankDefinition(20, "Kratos God", RankTier.KRATOS, 95000, "KRT"),
        RankDefinition(21, "Absolute Rank", RankTier.ABSOLUTE, 115000, "ABS"),
        RankDefinition(22, "God Initiate", RankTier.TRUE_GOD, 140000, "G1"),
        RankDefinition(23, "God Sovereign", RankTier.TRUE_GOD, 175000, "G2"),
        RankDefinition(24, "True God", RankTier.TRUE_GOD, 215000, "TG")
    )

    fun getCurrentRank(xp: Int): RankDefinition {
        var current = ranks.first()
        for (r in ranks) {
            if (xp >= r.requiredXp) {
                current = r
            } else {
                break
            }
        }
        return current
    }

    fun getNextRank(currentRankId: Int): RankDefinition? {
        val index = ranks.indexOfFirst { it.id == currentRankId }
        return if (index >= 0 && index < ranks.size - 1) ranks[index + 1] else null
    }

    fun getProgressPercent(xp: Int, currentRank: RankDefinition, nextRank: RankDefinition?): Float {
        if (nextRank == null) return 1.0f
        val range = nextRank.requiredXp - currentRank.requiredXp
        if (range <= 0) return 1.0f
        val current = xp - currentRank.requiredXp
        return (current.toFloat() / range.toFloat()).coerceIn(0f, 1f)
    }
}
