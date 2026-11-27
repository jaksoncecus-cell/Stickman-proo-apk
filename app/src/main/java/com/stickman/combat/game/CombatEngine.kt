package com.stickman.combat.game

import com.stickman.combat.model.*
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

class CombatEngine(
    val playerChar: CharacterConfig,
    val opponentChar: CharacterConfig,
    val mode: GameMode,
    val difficulty: DifficultyMode,
    val arenaMap: ArenaMapConfig,
    val trainingType: TrainingType = TrainingType.DUMMY
) {
    val arenaWidth = 1000f
    val groundY = 0f
    val leftWall = 80f
    val rightWall = 920f

    val p1 = FighterCombatState(
        characterId = playerChar.id,
        x = 300f,
        y = 0f,
        facingRight = true,
        hp = 100f,
        maxHp = 100f,
        damageAmp = 1.0f,
        defenseAmp = 1.0f,
        speedAmp = 1.0f
    )

    val p2 = FighterCombatState(
        characterId = opponentChar.id,
        x = 700f,
        y = 0f,
        facingRight = false,
        hp = 100f * difficulty.hpMultiplier,
        maxHp = 100f * difficulty.hpMultiplier,
        damageAmp = difficulty.damageMultiplier,
        defenseAmp = 1.0f,
        speedAmp = 1.0f
    )

    var matchTimerSec = 90
    private var frameCount = 0
    var isMatchOver = false
    var isPlayerWinner = false
    var isDraw = false

    var cameraShake = 0f
    val projectiles = mutableListOf<Projectile>()
    val particles = mutableListOf<CombatParticle>()

    fun applyBoosters(activeBoosters: Set<String>) {
        if (activeBoosters.contains(BoosterId.DAMAGE_AMP.idStr)) {
            p1.damageAmp *= 1.25f
        }
        if (activeBoosters.contains(BoosterId.IRON_ARMOR.idStr)) {
            p1.defenseAmp *= 0.80f
        }
        if (activeBoosters.contains(BoosterId.HASTE_DASH.idStr)) {
            p1.speedAmp *= 1.30f
        }
        if (activeBoosters.contains(BoosterId.ULT_SPARK.idStr)) {
            p1.ult1Charge = 50f
            p1.ult2Charge = 50f
        }
        if (activeBoosters.contains(BoosterId.HEALTH_SURGE.idStr)) {
            p1.maxHp += 35f
            p1.hp = p1.maxHp
        }
    }

    fun update(
        inputX: Float,
        inputY: Float,
        triggerJab: Boolean,
        triggerKick: Boolean,
        triggerUppercut: Boolean,
        triggerDash: Boolean,
        holdingBlock: Boolean,
        triggerUlt1: Boolean,
        triggerUlt2: Boolean
    ) {
        if (isMatchOver) return

        frameCount++
        if (mode != GameMode.TRAINING && frameCount % 60 == 0) {
            matchTimerSec--
            if (matchTimerSec <= 0) {
                endMatchTimeOver()
                return
            }
        }

        if (cameraShake > 0f) {
            cameraShake = max(0f, cameraShake - 0.5f)
        }

        // Evade charge recovery
        updateEvades(p1)
        updateEvades(p2)

        // Process Player 1
        processPlayerInput(
            p1, p2, inputX, inputY,
            triggerJab, triggerKick, triggerUppercut,
            triggerDash, holdingBlock, triggerUlt1, triggerUlt2
        )

        // Process AI / P2
        processAiOpponent(p2, p1)

        // Update Physics
        updateFighterPhysics(p1)
        updateFighterPhysics(p2)

        // Keep fighters facing each other if not dashing/attacking
        if (canChangeFacing(p1)) {
            p1.facingRight = p1.x < p2.x
        }
        if (canChangeFacing(p2)) {
            p2.facingRight = p2.x < p1.x
        }

        // Action Frame Advances & Hit Detection
        updateFighterAction(p1, p2, isPlayer = true)
        updateFighterAction(p2, p1, isPlayer = false)

        // Projectiles
        updateProjectiles()

        // Particles
        updateParticles()

        // Check Victory / Defeat
        if (p1.hp <= 0f || p2.hp <= 0f) {
            if (mode == GameMode.TRAINING && trainingType == TrainingType.DUMMY) {
                // In dummy training, instantly restore HP
                if (p2.hp <= 0f) {
                    p2.hp = p2.maxHp
                    p2.actionState = ActionState.IDLE
                    addParticle(p2.x, p2.y + 60f, 0xFF38BDF8, 0f, 3f, 40, "DUMMY RESET")
                }
            } else {
                endMatchHpZero()
            }
        }
    }

    private fun canChangeFacing(f: FighterCombatState): Boolean {
        return f.actionState == ActionState.IDLE || f.actionState == ActionState.WALK
    }

    private fun updateEvades(f: FighterCombatState) {
        if (f.evadeCharges < 3) {
            f.evadeCooldown++
            if (f.evadeCooldown >= 180) { // 3 seconds
                f.evadeCharges++
                f.evadeCooldown = 0
            }
        }
    }

    private fun processPlayerInput(
        f: FighterCombatState,
        opp: FighterCombatState,
        inputX: Float,
        inputY: Float,
        triggerJab: Boolean,
        triggerKick: Boolean,
        triggerUppercut: Boolean,
        triggerDash: Boolean,
        holdingBlock: Boolean,
        triggerUlt1: Boolean,
        triggerUlt2: Boolean
    ) {
        if (f.actionState == ActionState.HURT || f.actionState == ActionState.KNOCKDOWN || f.actionState == ActionState.DEAD) {
            return
        }

        f.isBlocking = holdingBlock && f.isGrounded

        if (triggerUlt1 && f.ult1Charge >= 100f && f.actionState != ActionState.ULT1_CAST && f.actionState != ActionState.ULT2_CAST) {
            f.ult1Charge = 0f
            f.actionState = ActionState.ULT1_CAST
            f.actionFrame = 0
            cameraShake = 8f
            addParticle(f.x, f.y + 70f, 0xFFF59E0B, 0f, 2f, 30, "MEGA PUNCH!")
            return
        }

        if (triggerUlt2 && f.ult2Charge >= 100f && f.actionState != ActionState.ULT1_CAST && f.actionState != ActionState.ULT2_CAST) {
            f.ult2Charge = 0f
            f.actionState = ActionState.ULT2_CAST
            f.actionFrame = 0
            cameraShake = 12f
            addParticle(f.x, f.y + 70f, 0xFFA855F7, 0f, 2f, 30, "LOCK-ON RUSH!")
            return
        }

        if (triggerDash && f.evadeCharges > 0 && f.actionState != ActionState.DASH) {
            f.evadeCharges--
            f.actionState = ActionState.DASH
            f.actionFrame = 0
            val dashDir = if (inputX != 0f) (if (inputX > 0) 1f else -1f) else (if (f.facingRight) 1f else -1f)
            f.vx = dashDir * playerChar.dashSpeed * f.speedAmp
            addParticle(f.x, f.y + 40f, 0xFF38BDF8, -dashDir * 4f, 0f, 20, "DASH")
            return
        }

        if (f.actionState == ActionState.DASH || f.actionState == ActionState.ULT1_CAST || f.actionState == ActionState.ULT2_CAST) {
            return
        }

        if (triggerUppercut && f.actionState != ActionState.UPPERCUT) {
            f.actionState = ActionState.UPPERCUT
            f.actionFrame = 0
            f.vy = 14f
            f.isGrounded = false
            return
        }

        if (triggerKick && f.actionState != ActionState.HEAVY_KICK) {
            f.actionState = ActionState.HEAVY_KICK
            f.actionFrame = 0
            return
        }

        if (triggerJab && f.actionState != ActionState.JAB && f.actionState != ActionState.PUNCH_2) {
            if (f.comboHits % 2 == 1) {
                f.actionState = ActionState.PUNCH_2
            } else {
                f.actionState = ActionState.JAB
            }
            f.actionFrame = 0
            return
        }

        // Movement
        if (f.actionState == ActionState.IDLE || f.actionState == ActionState.WALK) {
            if (f.isBlocking) {
                f.vx = 0f
                f.actionState = ActionState.BLOCK
            } else {
                if (abs(inputX) > 0.15f) {
                    val moveSpeed = playerChar.speed * f.speedAmp
                    f.vx = (if (inputX > 0) 1f else -1f) * moveSpeed
                    f.actionState = ActionState.WALK
                } else {
                    f.vx = 0f
                    f.actionState = ActionState.IDLE
                }

                // Jump
                if (inputY < -0.6f && f.isGrounded) {
                    f.vy = 19f
                    f.isGrounded = false
                }
            }
        }
    }

    private fun processAiOpponent(bot: FighterCombatState, player: FighterCombatState) {
        if (bot.actionState == ActionState.HURT || bot.actionState == ActionState.KNOCKDOWN || bot.actionState == ActionState.DEAD) {
            return
        }

        if (mode == GameMode.TRAINING && trainingType == TrainingType.DUMMY) {
            bot.actionState = ActionState.IDLE
            bot.vx = 0f
            return
        }

        bot.aiDecisionTimer++
        val dist = abs(bot.x - player.x)
        val dirToPlayer = if (player.x > bot.x) 1f else -1f

        if (bot.aiDecisionTimer >= bot.aiNextDecision) {
            bot.aiDecisionTimer = 0
            bot.aiNextDecision = Random.nextInt(difficulty.reactionDelayMin, difficulty.reactionDelayMax + 1)

            // Ultimate trigger
            if (bot.ult1Charge >= 100f && dist < 220f && Random.nextFloat() < 0.6f) {
                bot.ult1Charge = 0f
                bot.actionState = ActionState.ULT1_CAST
                bot.actionFrame = 0
                cameraShake = 8f
                addParticle(bot.x, bot.y + 70f, 0xFFEF4444, 0f, 2f, 30, "BOT ULT 1!")
                return
            }

            // Dash away or cross-up
            if (bot.evadeCharges > 0 && Random.nextFloat() < difficulty.dashChance) {
                bot.evadeCharges--
                bot.actionState = ActionState.DASH
                bot.actionFrame = 0
                val dashDir = if (dist < 100f && Random.nextBoolean()) -dirToPlayer else dirToPlayer
                bot.vx = dashDir * opponentChar.dashSpeed * bot.speedAmp
                return
            }

            // Attack if close
            if (dist < 110f) {
                val rand = Random.nextFloat()
                if (rand < difficulty.attackAggression * 0.4f) {
                    bot.actionState = ActionState.JAB
                    bot.actionFrame = 0
                } else if (rand < difficulty.attackAggression * 0.7f) {
                    bot.actionState = ActionState.HEAVY_KICK
                    bot.actionFrame = 0
                } else if (rand < difficulty.attackAggression * 0.9f) {
                    bot.actionState = ActionState.UPPERCUT
                    bot.actionFrame = 0
                    bot.vy = 14f
                    bot.isGrounded = false
                } else {
                    // Block
                    bot.actionState = ActionState.BLOCK
                    bot.isBlocking = true
                }
            } else {
                // Approach player
                bot.vx = dirToPlayer * opponentChar.speed * 0.85f * bot.speedAmp
                bot.actionState = ActionState.WALK

                // Random jump approach
                if (Random.nextFloat() < 0.08f && bot.isGrounded) {
                    bot.vy = 18f
                    bot.isGrounded = false
                }
            }
        }
    }

    private fun updateFighterPhysics(f: FighterCombatState) {
        // Gravity
        if (!f.isGrounded) {
            f.vy -= 0.9f
            f.y += f.vy
            if (f.y <= groundY) {
                f.y = groundY
                f.vy = 0f
                f.isGrounded = true
                if (f.actionState == ActionState.KNOCKDOWN) {
                    f.actionFrame = 0
                }
            }
        }

        // Horizontal velocity
        f.x += f.vx
        val friction = if (f.isGrounded) 0.86f else 0.95f
        f.vx *= friction
        if (abs(f.vx) < 0.2f) f.vx = 0f

        // Arena boundary collisions
        if (f.x < leftWall) {
            val impactSpeed = abs(f.vx)
            f.x = leftWall
            if (impactSpeed > 10f && f.actionState == ActionState.HURT) {
                f.vx = impactSpeed * 0.75f
                cameraShake = 7f
                f.wallBounceCount++
                addParticle(f.x, f.y + 60f, 0xFFEF4444, 4f, 2f, 25, "WALL BOUNCE!")
            } else {
                f.vx = 0f
            }
        } else if (f.x > rightWall) {
            val impactSpeed = abs(f.vx)
            f.x = rightWall
            if (impactSpeed > 10f && f.actionState == ActionState.HURT) {
                f.vx = -impactSpeed * 0.75f
                cameraShake = 7f
                f.wallBounceCount++
                addParticle(f.x, f.y + 60f, 0xFFEF4444, -4f, 2f, 25, "WALL BOUNCE!")
            } else {
                f.vx = 0f
            }
        }

        // Combo timer decrement
        if (f.comboTimer > 0) {
            f.comboTimer--
            if (f.comboTimer <= 0) {
                f.comboHits = 0
                f.wallBounceCount = 0
            }
        }
    }

    private fun updateFighterAction(f: FighterCombatState, opp: FighterCombatState, isPlayer: Boolean) {
        f.actionFrame++

        when (f.actionState) {
            ActionState.DASH -> {
                if (f.actionFrame >= 12) {
                    f.actionState = ActionState.IDLE
                    f.actionFrame = 0
                }
            }
            ActionState.JAB -> {
                if (f.actionFrame == 5) {
                    checkMeleeHit(
                        attacker = f,
                        defender = opp,
                        range = 95f,
                        baseDamage = 14f,
                        knockbackX = 8f,
                        knockbackY = 2f,
                        ultGain = 10f,
                        isPlayer = isPlayer,
                        moveName = "JAB"
                    )
                }
                if (f.actionFrame >= 14) {
                    f.actionState = ActionState.IDLE
                    f.actionFrame = 0
                }
            }
            ActionState.PUNCH_2 -> {
                if (f.actionFrame == 6) {
                    checkMeleeHit(
                        attacker = f,
                        defender = opp,
                        range = 100f,
                        baseDamage = 18f,
                        knockbackX = 12f,
                        knockbackY = 3f,
                        ultGain = 12f,
                        isPlayer = isPlayer,
                        moveName = "CROSS"
                    )
                }
                if (f.actionFrame >= 16) {
                    f.actionState = ActionState.IDLE
                    f.actionFrame = 0
                }
            }
            ActionState.HEAVY_KICK -> {
                if (f.actionFrame == 7) {
                    checkMeleeHit(
                        attacker = f,
                        defender = opp,
                        range = 110f,
                        baseDamage = 24f,
                        knockbackX = 18f,
                        knockbackY = 6f,
                        ultGain = 15f,
                        isPlayer = isPlayer,
                        moveName = "ROUNDHOUSE"
                    )
                }
                if (f.actionFrame >= 20) {
                    f.actionState = ActionState.IDLE
                    f.actionFrame = 0
                }
            }
            ActionState.UPPERCUT -> {
                if (f.actionFrame == 5) {
                    checkMeleeHit(
                        attacker = f,
                        defender = opp,
                        range = 90f,
                        baseDamage = 26f,
                        knockbackX = 6f,
                        knockbackY = 20f,
                        ultGain = 18f,
                        isPlayer = isPlayer,
                        moveName = "UPPERCUT!"
                    )
                }
                if (f.actionFrame >= 22) {
                    f.actionState = ActionState.IDLE
                    f.actionFrame = 0
                }
            }
            ActionState.ULT1_CAST -> {
                // Charging shockwave then blast
                if (f.actionFrame == 18) {
                    val dir = if (f.facingRight) 1f else -1f
                    projectiles.add(
                        Projectile(
                            x = f.x + dir * 50f,
                            y = f.y + 55f,
                            vx = dir * 22f,
                            vy = 0f,
                            radius = 28f,
                            colorHex = 0xFFF59E0B,
                            damage = 95f * f.damageAmp,
                            isPlayer = isPlayer,
                            effectType = "blast"
                        )
                    )
                    cameraShake = 14f
                    for (i in 0..8) {
                        addParticle(f.x + dir * 40f, f.y + 55f, 0xFFF59E0B, dir * Random.nextFloat() * 8f, (Random.nextFloat() - 0.5f) * 6f, 25)
                    }
                }
                if (f.actionFrame >= 42) {
                    f.actionState = ActionState.IDLE
                    f.actionFrame = 0
                }
            }
            ActionState.ULT2_CAST -> {
                // Lock on teleport strike
                if (f.actionFrame == 12) {
                    val dir = if (opp.facingRight) -1f else 1f
                    f.x = opp.x + dir * 65f
                    f.facingRight = f.x < opp.x
                    cameraShake = 16f
                    checkMeleeHit(
                        attacker = f,
                        defender = opp,
                        range = 140f,
                        baseDamage = 95f,
                        knockbackX = 24f,
                        knockbackY = 16f,
                        ultGain = 0f,
                        isPlayer = isPlayer,
                        moveName = "ORBITAL IMPACT!"
                    )
                }
                if (f.actionFrame >= 48) {
                    f.actionState = ActionState.IDLE
                    f.actionFrame = 0
                }
            }
            ActionState.HURT -> {
                if (f.actionFrame >= 18) {
                    f.actionState = ActionState.IDLE
                    f.actionFrame = 0
                }
            }
            ActionState.KNOCKDOWN -> {
                if (f.actionFrame >= 35) {
                    f.actionState = ActionState.RECOVERY
                    f.actionFrame = 0
                }
            }
            ActionState.RECOVERY -> {
                if (f.actionFrame >= 14) {
                    f.actionState = ActionState.IDLE
                    f.actionFrame = 0
                }
            }
            else -> {}
        }
    }

    private fun checkMeleeHit(
        attacker: FighterCombatState,
        defender: FighterCombatState,
        range: Float,
        baseDamage: Float,
        knockbackX: Float,
        knockbackY: Float,
        ultGain: Float,
        isPlayer: Boolean,
        moveName: String
    ) {
        val dist = abs(attacker.x - defender.x)
        val dir = if (attacker.facingRight) 1f else -1f

        // Check if defender is in front of attacker and within reach
        val isInFront = if (attacker.facingRight) (defender.x >= attacker.x - 20f) else (defender.x <= attacker.x + 20f)
        if (!isInFront || dist > range) return

        // Defender invulnerable during dash
        if (defender.actionState == ActionState.DASH) return

        attacker.comboHits++
        attacker.comboTimer = 75
        attacker.ult1Charge = min(100f, attacker.ult1Charge + ultGain)
        attacker.ult2Charge = min(100f, attacker.ult2Charge + ultGain)

        val isBlocked = defender.isBlocking && ((defender.facingRight && dir < 0) || (!defender.facingRight && dir > 0))

        if (isBlocked) {
            val chip = (baseDamage * attacker.damageAmp * 0.20f) * defender.defenseAmp
            defender.hp = max(0f, defender.hp - chip)
            defender.vx += dir * knockbackX * 0.35f
            defender.blockHitSpark = 10
            cameraShake = 3f
            addParticle(defender.x, defender.y + 60f, 0xFF38BDF8, dir * 2f, 2f, 20, "BLOCKED!")
        } else {
            val finalDamage = (baseDamage * attacker.damageAmp) * defender.defenseAmp
            defender.hp = max(0f, defender.hp - finalDamage)
            defender.vx += dir * knockbackX
            defender.vy += knockbackY
            if (knockbackY > 6f) {
                defender.isGrounded = false
                defender.actionState = ActionState.KNOCKDOWN
            } else {
                defender.actionState = ActionState.HURT
            }
            defender.actionFrame = 0
            cameraShake = if (finalDamage > 20f) 8f else 4f

            // Floating combat text & sparks
            val sparkColor = if (isPlayer) 0xFFF59E0B else 0xFFEF4444
            addParticle(defender.x, defender.y + 65f, sparkColor, dir * 3f, 4f, 30, "-${finalDamage.toInt()}")
            for (i in 0..5) {
                addParticle(defender.x, defender.y + 60f, sparkColor, (Random.nextFloat() - 0.5f) * 8f, (Random.nextFloat() - 0.5f) * 8f, 20)
            }
        }
    }

    private fun updateProjectiles() {
        val iter = projectiles.iterator()
        while (iter.hasNext()) {
            val p = iter.next()
            p.x += p.vx
            p.y += p.vy
            p.lifetime--

            val target = if (p.isPlayer) p2 else p1
            val dist = abs(p.x - target.x)

            if (p.active && dist < (p.radius + 35f) && abs(p.y - (target.y + 50f)) < 60f) {
                p.active = false
                val dir = if (p.vx > 0) 1f else -1f
                val finalDamage = p.damage * target.defenseAmp
                target.hp = max(0f, target.hp - finalDamage)
                target.vx += dir * 18f
                target.vy += 8f
                target.isGrounded = false
                target.actionState = ActionState.KNOCKDOWN
                target.actionFrame = 0
                cameraShake = 12f
                addParticle(target.x, target.y + 60f, 0xFFEF4444, dir * 4f, 4f, 35, "-${finalDamage.toInt()} EXPLOSION!")
            }

            if (!p.active || p.lifetime <= 0 || p.x < leftWall - 20f || p.x > rightWall + 20f) {
                iter.remove()
            }
        }
    }

    private fun updateParticles() {
        val iter = particles.iterator()
        while (iter.hasNext()) {
            val part = iter.next()
            part.x += part.vx
            part.y += part.vy
            part.life--
            if (part.text != null) {
                part.vy += 0.05f // gently float upward
            }
            if (part.life <= 0) {
                iter.remove()
            }
        }
    }

    private fun addParticle(x: Float, y: Float, color: Long, vx: Float, vy: Float, maxLife: Int, text: String? = null) {
        if (particles.size < 60) {
            particles.add(
                CombatParticle(
                    x = x,
                    y = y,
                    vx = vx,
                    vy = vy,
                    colorHex = color,
                    size = if (text != null) 0f else Random.nextFloat() * 5f + 3f,
                    life = maxLife,
                    maxLife = maxLife,
                    text = text
                )
            )
        }
    }

    private fun endMatchHpZero() {
        isMatchOver = true
        if (p1.hp <= 0f && p2.hp <= 0f) {
            isDraw = true
            p1.actionState = ActionState.DEAD
            p2.actionState = ActionState.DEAD
        } else if (p2.hp <= 0f) {
            isPlayerWinner = true
            p2.actionState = ActionState.DEAD
            p1.actionState = ActionState.WIN
        } else {
            isPlayerWinner = false
            p1.actionState = ActionState.DEAD
            p2.actionState = ActionState.WIN
        }
    }

    private fun endMatchTimeOver() {
        isMatchOver = true
        if (abs(p1.hp - p2.hp) < 1f) {
            isDraw = true
        } else if (p1.hp > p2.hp) {
            isPlayerWinner = true
            p1.actionState = ActionState.WIN
        } else {
            isPlayerWinner = false
            p2.actionState = ActionState.WIN
        }
    }

    fun buildMatchResult(profile: PlayerProfile): MatchResult {
        val xpGain = if (isPlayerWinner) difficulty.xpReward else (difficulty.xpReward / 3)
        val coinGain = if (isPlayerWinner) difficulty.coinReward else (difficulty.coinReward / 4)
        val rankBefore = RankSystem.getCurrentRank(profile.xp)
        val rankAfter = RankSystem.getCurrentRank(profile.xp + xpGain)
        val newStreak = if (isPlayerWinner) profile.winStreak + 1 else 0

        return MatchResult(
            isPlayerWinner = isPlayerWinner,
            isDraw = isDraw,
            xpEarned = xpGain,
            coinsEarned = coinGain,
            rankBeforeId = rankBefore.id,
            rankAfterId = rankAfter.id,
            newStreak = newStreak,
            playerHpRemaining = p1.hp,
            opponentHpRemaining = p2.hp
        )
    }
}
