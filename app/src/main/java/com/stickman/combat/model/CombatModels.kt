package com.stickman.combat.model

enum class ActionState {
    IDLE,
    WALK,
    DASH,
    JAB,
    PUNCH_2,
    HEAVY_KICK,
    UPPERCUT,
    BLOCK,
    HURT,
    KNOCKDOWN,
    RECOVERY,
    ULT1_CAST,
    ULT2_CAST,
    WIN,
    DEAD
}

enum class GameMode {
    RANKED,
    QUICK,
    TRAINING
}

enum class TrainingType {
    DUMMY,
    SPARRING_BOT
}

data class FighterCombatState(
    var characterId: String = "white",
    var x: Float = 200f,
    var y: Float = 0f,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var facingRight: Boolean = true,
    var hp: Float = 100f,
    var maxHp: Float = 100f,
    var evadeCharges: Int = 3,
    var evadeCooldown: Int = 0,
    var ult1Charge: Float = 0f,
    var ult2Charge: Float = 0f,
    var actionState: ActionState = ActionState.IDLE,
    var actionFrame: Int = 0,
    var isGrounded: Boolean = true,
    var comboHits: Int = 0,
    var comboTimer: Int = 0,
    var wallBounceCount: Int = 0,
    var isBlocking: Boolean = false,
    var blockHitSpark: Int = 0,
    var damageAmp: Float = 1.0f,
    var defenseAmp: Float = 1.0f,
    var speedAmp: Float = 1.0f,
    var aiDecisionTimer: Int = 0,
    var aiNextDecision: Int = 15
)

data class Projectile(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val radius: Float,
    val colorHex: Long,
    val damage: Float,
    val isPlayer: Boolean,
    var active: Boolean = true,
    val effectType: String = "bullet",
    var lifetime: Int = 60
)

data class CombatParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val colorHex: Long,
    val size: Float,
    var life: Int,
    val maxLife: Int,
    val text: String? = null
)

data class MatchResult(
    val isPlayerWinner: Boolean,
    val isDraw: Boolean,
    val xpEarned: Int,
    val coinsEarned: Int,
    val rankBeforeId: Int,
    val rankAfterId: Int,
    val newStreak: Int,
    val playerHpRemaining: Float,
    val opponentHpRemaining: Float
)
