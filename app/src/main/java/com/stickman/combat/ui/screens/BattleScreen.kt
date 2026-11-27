package com.stickman.combat.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stickman.combat.game.CombatEngine
import com.stickman.combat.game.SkeletalRenderer
import com.stickman.combat.model.*
import com.stickman.combat.ui.components.ActionControls
import com.stickman.combat.ui.components.VirtualJoystick
import kotlinx.coroutines.isActive
import kotlin.math.max

@Composable
fun BattleScreen(
    engine: CombatEngine,
    onMatchFinished: (MatchResult) -> Unit,
    onExit: () -> Unit
) {
    BackHandler { onExit() }

    // Game loop tick state
    var tick by remember { mutableStateOf(0L) }
    var moveX by remember { mutableStateOf(0f) }
    var moveY by remember { mutableStateOf(0f) }
    var isHoldingBlock by remember { mutableStateOf(false) }

    // One-shot triggers
    var trigJab by remember { mutableStateOf(false) }
    var trigKick by remember { mutableStateOf(false) }
    var trigUpper by remember { mutableStateOf(false) }
    var trigDash by remember { mutableStateOf(false) }
    var trigUlt1 by remember { mutableStateOf(false) }
    var trigUlt2 by remember { mutableStateOf(false) }

    // 60 FPS Game Loop
    LaunchedEffect(engine) {
        var prevTime = 0L
        while (isActive) {
            withFrameNanos { now ->
                if (prevTime == 0L || (now - prevTime) >= 16_000_000L) {
                    prevTime = now
                    engine.update(
                        inputX = moveX,
                        inputY = moveY,
                        triggerJab = trigJab,
                        triggerKick = trigKick,
                        triggerUppercut = trigUpper,
                        triggerDash = trigDash,
                        holdingBlock = isHoldingBlock,
                        triggerUlt1 = trigUlt1,
                        triggerUlt2 = trigUlt2
                    )

                    // Reset one-shot triggers
                    trigJab = false
                    trigKick = false
                    trigUpper = false
                    trigDash = false
                    trigUlt1 = false
                    trigUlt2 = false

                    tick++
                }
            }
        }
    }

    // Check match completion
    LaunchedEffect(engine.isMatchOver) {
        if (engine.isMatchOver) {
            val result = engine.buildMatchResult(PlayerProfile())
            onMatchFinished(result)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // 1. GAME CANVAS
        Canvas(modifier = Modifier.fillMaxSize()) {
            val groundBaseline = size.height * 0.70f
            val scaleX = size.width / engine.arenaWidth

            // Apply camera shake if any
            val shakeOffsetX = if (engine.cameraShake > 0) (kotlin.random.Random.nextFloat() - 0.5f) * engine.cameraShake * 4f else 0f
            val shakeOffsetY = if (engine.cameraShake > 0) (kotlin.random.Random.nextFloat() - 0.5f) * engine.cameraShake * 4f else 0f

            drawContext.canvas.save()
            drawContext.canvas.translate(shakeOffsetX, shakeOffsetY)

            // Draw arena environment
            SkeletalRenderer.drawArena(
                drawScope = this,
                map = engine.arenaMap,
                arenaWidth = engine.arenaWidth,
                groundBaselineY = groundBaseline
            )

            // Draw fighters
            SkeletalRenderer.drawFighter(
                drawScope = this,
                fighter = engine.p1,
                character = engine.playerChar,
                groundBaselineY = groundBaseline,
                scaleX = scaleX
            )

            SkeletalRenderer.drawFighter(
                drawScope = this,
                fighter = engine.p2,
                character = engine.opponentChar,
                groundBaselineY = groundBaseline,
                scaleX = scaleX
            )

            // Draw projectiles
            SkeletalRenderer.drawProjectiles(
                drawScope = this,
                projectiles = engine.projectiles,
                groundBaselineY = groundBaseline,
                scaleX = scaleX
            )

            // Draw particles & combat floating text
            SkeletalRenderer.drawParticles(
                drawScope = this,
                particles = engine.particles,
                groundBaselineY = groundBaseline,
                scaleX = scaleX
            )

            drawContext.canvas.restore()
        }

        // 2. TOP HUD (Health Bars, Ultimates, Timer, Combo Counter)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // P1 Info & Health
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = engine.playerChar.name,
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp
                        )
                        // Evade pips
                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            for (i in 1..3) {
                                val filled = i <= engine.p1.evadeCharges
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(if (filled) Color(0xFF38BDF8) else Color(0xFF334155))
                                )
                            }
                        }
                    }
                    val p1HpPct = (engine.p1.hp / engine.p1.maxHp).coerceIn(0f, 1f)
                    val animP1Hp by animateFloatAsState(targetValue = p1HpPct, label = "p1Hp")
                    LinearProgressIndicator(
                        progress = { animP1Hp },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .border(1.dp, Color(0xFF475569), RoundedCornerShape(4.dp)),
                        color = if (animP1Hp > 0.4f) Color(0xFF22C55E) else Color(0xFFEF4444),
                        trackColor = Color(0xFF1E293B)
                    )
                    // Dual Ult Meters
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        LinearProgressIndicator(
                            progress = { engine.p1.ult1Charge / 100f },
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp)),
                            color = Color(0xFFF59E0B),
                            trackColor = Color(0xFF334155)
                        )
                        LinearProgressIndicator(
                            progress = { engine.p1.ult2Charge / 100f },
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp)),
                            color = Color(0xFFA855F7),
                            trackColor = Color(0xFF334155)
                        )
                    }
                }

                // CENTER TIMER & PAUSE
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    IconButton(onClick = onExit, modifier = Modifier.size(24.dp)) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Exit", tint = Color(0xFF94A3B8))
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF0F172A))
                            .border(1.dp, Color(0xFF334155), RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (engine.mode == GameMode.TRAINING) "∞" else "${engine.matchTimerSec}s",
                            color = Color(0xFFFBBF24),
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp
                        )
                    }
                }

                // P2 Info & Health
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = if (engine.mode == GameMode.TRAINING && engine.trainingType == TrainingType.DUMMY) "TRAINING DUMMY" else engine.opponentChar.name,
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp
                    )
                    val p2HpPct = (engine.p2.hp / engine.p2.maxHp).coerceIn(0f, 1f)
                    val animP2Hp by animateFloatAsState(targetValue = p2HpPct, label = "p2Hp")
                    LinearProgressIndicator(
                        progress = { animP2Hp },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .border(1.dp, Color(0xFF475569), RoundedCornerShape(4.dp)),
                        color = if (animP2Hp > 0.4f) Color(0xFFEF4444) else Color(0xFFB91C1C),
                        trackColor = Color(0xFF1E293B)
                    )
                    LinearProgressIndicator(
                        progress = { engine.p2.ult1Charge / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp)),
                        color = Color(0xFFEF4444),
                        trackColor = Color(0xFF334155)
                    )
                }
            }

            // Combo Banner
            if (engine.p1.comboHits > 1) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFFDC2626).copy(alpha = 0.85f))
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "🔥 ${engine.p1.comboHits} HITS! COMBO",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp
                    )
                }
            }
        }

        // 3. ON-SCREEN CONTROLS
        // Virtual Joystick (Left)
        VirtualJoystick(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 16.dp, bottom = 24.dp),
            sizeDp = 130,
            onMove = { x, y ->
                moveX = x
                moveY = y
            }
        )

        // Action Controls (Right)
        ActionControls(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 20.dp),
            onJab = { trigJab = true },
            onKick = { trigKick = true },
            onUppercut = { trigUpper = true },
            onDash = { trigDash = true },
            onBlockChange = { isHoldingBlock = it },
            onUlt1 = { trigUlt1 = true },
            onUlt2 = { trigUlt2 = true },
            ult1Ready = engine.p1.ult1Charge >= 100f,
            ult2Ready = engine.p1.ult2Charge >= 100f,
            evadeCharges = engine.p1.evadeCharges
        )
    }
}
