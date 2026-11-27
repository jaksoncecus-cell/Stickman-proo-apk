package com.stickman.combat.game

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import com.stickman.combat.model.*
import kotlin.math.*

object SkeletalRenderer {

    fun drawArena(drawScope: DrawScope, map: ArenaMapConfig, arenaWidth: Float, groundBaselineY: Float) {
        val width = drawScope.size.width
        val height = drawScope.size.height

        // Sky gradient
        drawScope.drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(map.skyTopHex), Color(map.skyBottomHex)),
                startY = 0f,
                endY = groundBaselineY
            ),
            size = Size(width, groundBaselineY)
        )

        // Floor / Ground
        drawScope.drawRect(
            color = Color(map.floorColorHex),
            topLeft = Offset(0f, groundBaselineY),
            size = Size(width, height - groundBaselineY)
        )

        // Platform top boundary line
        drawScope.drawLine(
            color = Color(map.accentColorHex),
            start = Offset(0f, groundBaselineY),
            end = Offset(width, groundBaselineY),
            strokeWidth = 4f
        )

        // Grid lines on ground for 3D perspective
        val step = width / 12f
        for (i in 0..12) {
            val gx = i * step
            drawScope.drawLine(
                color = Color(map.accentColorHex).copy(alpha = 0.25f),
                start = Offset(gx, groundBaselineY),
                end = Offset(gx + (gx - width / 2f) * 0.4f, height),
                strokeWidth = 2f
            )
        }

        // Horizontal ground lines
        val gh1 = groundBaselineY + (height - groundBaselineY) * 0.35f
        val gh2 = groundBaselineY + (height - groundBaselineY) * 0.70f
        drawScope.drawLine(
            color = Color(map.accentColorHex).copy(alpha = 0.2f),
            start = Offset(0f, gh1),
            end = Offset(width, gh1),
            strokeWidth = 1.5f
        )
        drawScope.drawLine(
            color = Color(map.accentColorHex).copy(alpha = 0.15f),
            start = Offset(0f, gh2),
            end = Offset(width, gh2),
            strokeWidth = 1.5f
        )

        // Left & Right Wall energy barriers
        val leftX = width * 0.08f
        val rightX = width * 0.92f
        drawScope.drawLine(
            color = Color(map.accentColorHex).copy(alpha = 0.45f),
            start = Offset(leftX, 0f),
            end = Offset(leftX, groundBaselineY),
            strokeWidth = 3f
        )
        drawScope.drawLine(
            color = Color(map.accentColorHex).copy(alpha = 0.45f),
            start = Offset(rightX, 0f),
            end = Offset(rightX, groundBaselineY),
            strokeWidth = 3f
        )
    }

    fun drawFighter(
        drawScope: DrawScope,
        fighter: FighterCombatState,
        character: CharacterConfig,
        groundBaselineY: Float,
        scaleX: Float
    ) {
        val screenX = fighter.x * scaleX
        val screenY = groundBaselineY - (fighter.y * 1.0f) // higher y in combat = higher in air
        val facing = if (fighter.facingRight) 1f else -1f
        val mainColor = Color(character.colorHex)
        val accentColor = Color(character.accentColorHex)

        // Ground shadow
        val shadowAlpha = (0.45f - (fighter.y / 250f) * 0.35f).coerceIn(0.1f, 0.45f)
        val shadowWidth = max(20f, 60f - (fighter.y / 200f) * 30f)
        drawScope.drawOval(
            color = Color.Black.copy(alpha = shadowAlpha),
            topLeft = Offset(screenX - shadowWidth / 2f, groundBaselineY - 5f),
            size = Size(shadowWidth, 12f)
        )

        // Dash trail afterimages
        if (fighter.actionState == ActionState.DASH) {
            val trailOffset = -facing * 35f
            drawStickmanSkeleton(
                drawScope = drawScope,
                x = screenX + trailOffset,
                y = screenY,
                facing = facing,
                state = fighter.actionState,
                frame = fighter.actionFrame,
                color = accentColor.copy(alpha = 0.35f),
                lineWidth = 4f
            )
        }

        // Blocking energy shield
        if (fighter.isBlocking || fighter.actionState == ActionState.BLOCK) {
            val shieldX = screenX + facing * 32f
            val shieldY = screenY - 45f
            drawScope.drawArc(
                color = Color(0xFF38BDF8).copy(alpha = 0.65f),
                startAngle = if (fighter.facingRight) -75f else 105f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(shieldX - 25f, shieldY - 45f),
                size = Size(50f, 90f),
                style = Stroke(width = 6f, cap = StrokeCap.Round)
            )
        }

        // Main skeletal body
        drawStickmanSkeleton(
            drawScope = drawScope,
            x = screenX,
            y = screenY,
            facing = facing,
            state = fighter.actionState,
            frame = fighter.actionFrame,
            color = mainColor,
            lineWidth = 6f
        )

        // Glow head / eye
        val headRadius = 14f
        val headCenterY = screenY - 80f
        drawScope.drawCircle(
            color = mainColor,
            radius = headRadius,
            center = Offset(screenX, headCenterY)
        )
        // Glowing fighter eye
        drawScope.drawCircle(
            color = accentColor,
            radius = 3f,
            center = Offset(screenX + facing * 6f, headCenterY - 1f)
        )
    }

    private fun drawStickmanSkeleton(
        drawScope: DrawScope,
        x: Float,
        y: Float,
        facing: Float,
        state: ActionState,
        frame: Int,
        color: Color,
        lineWidth: Float
    ) {
        val hipY = y - 45f
        val neckY = y - 68f
        val headY = y - 80f

        // Compute joints based on animation state
        var leadHandX = x + facing * 18f
        var leadHandY = neckY + 12f
        var rearHandX = x - facing * 12f
        var rearHandY = neckY + 15f

        var leadKneeX = x + facing * 10f
        var leadKneeY = hipY + 22f
        var leadFootX = x + facing * 14f
        var leadFootY = y

        var rearKneeX = x - facing * 8f
        var rearKneeY = hipY + 20f
        var rearFootX = x - facing * 12f
        var rearFootY = y

        when (state) {
            ActionState.IDLE -> {
                val breath = sin(frame * 0.12f) * 2f
                leadHandX = x + facing * 20f
                leadHandY = neckY + 10f + breath
                rearHandX = x + facing * 8f
                rearHandY = neckY + 18f + breath
            }
            ActionState.WALK -> {
                val walkCycle = sin(frame * 0.25f)
                leadFootX = x + facing * (walkCycle * 22f)
                leadFootY = y - abs(cos(frame * 0.25f)) * 8f
                rearFootX = x - facing * (walkCycle * 22f)
                rearFootY = y - abs(sin(frame * 0.25f)) * 8f
                leadHandX = x - facing * (walkCycle * 18f)
                rearHandX = x + facing * (walkCycle * 18f)
            }
            ActionState.DASH -> {
                leadHandX = x + facing * 32f
                leadHandY = neckY + 14f
                rearHandX = x - facing * 24f
                rearHandY = neckY + 25f
                leadFootX = x + facing * 28f
                rearFootX = x - facing * 30f
                leadFootY = y - 6f
                rearFootY = y - 10f
            }
            ActionState.JAB -> {
                val ext = if (frame < 5) (frame / 5f) else max(0f, 1f - (frame - 5) / 9f)
                leadHandX = x + facing * (20f + ext * 45f)
                leadHandY = neckY + 4f
                // Slash effect line
                if (ext > 0.6f) {
                    drawScope.drawLine(
                        color = Color.White.copy(alpha = 0.8f),
                        start = Offset(leadHandX - facing * 18f, leadHandY - 6f),
                        end = Offset(leadHandX + facing * 12f, leadHandY),
                        strokeWidth = 3f,
                        cap = StrokeCap.Round
                    )
                }
            }
            ActionState.PUNCH_2 -> {
                val ext = if (frame < 6) (frame / 6f) else max(0f, 1f - (frame - 6) / 10f)
                rearHandX = x + facing * (15f + ext * 50f)
                rearHandY = neckY + 8f
                if (ext > 0.6f) {
                    drawScope.drawLine(
                        color = Color(0xFFF59E0B).copy(alpha = 0.85f),
                        start = Offset(rearHandX - facing * 20f, rearHandY - 4f),
                        end = Offset(rearHandX + facing * 15f, rearHandY + 2f),
                        strokeWidth = 4f,
                        cap = StrokeCap.Round
                    )
                }
            }
            ActionState.HEAVY_KICK -> {
                val kickExt = if (frame < 7) (frame / 7f) else max(0f, 1f - (frame - 7) / 13f)
                leadFootX = x + facing * (20f + kickExt * 55f)
                leadFootY = hipY - kickExt * 30f
                leadKneeX = x + facing * (15f + kickExt * 30f)
                leadKneeY = hipY - kickExt * 12f
                if (kickExt > 0.6f) {
                    drawScope.drawArc(
                        color = Color(0xFFEF4444).copy(alpha = 0.8f),
                        startAngle = if (facing > 0) -45f else 135f,
                        sweepAngle = 70f,
                        useCenter = false,
                        topLeft = Offset(leadFootX - 35f, leadFootY - 35f),
                        size = Size(70f, 70f),
                        style = Stroke(width = 4f, cap = StrokeCap.Round)
                    )
                }
            }
            ActionState.UPPERCUT -> {
                val upExt = if (frame < 6) (frame / 6f) else max(0f, 1f - (frame - 6) / 16f)
                leadHandX = x + facing * 15f
                leadHandY = neckY - upExt * 45f
                leadFootY = y - upExt * 15f
                rearFootY = y - upExt * 15f
            }
            ActionState.BLOCK -> {
                leadHandX = x + facing * 14f
                leadHandY = neckY + 2f
                rearHandX = x + facing * 16f
                rearHandY = neckY + 12f
            }
            ActionState.HURT -> {
                leadHandX = x - facing * 20f
                rearHandX = x - facing * 25f
                leadHandY = neckY + 25f
                rearHandY = neckY + 28f
            }
            ActionState.KNOCKDOWN -> {
                leadFootX = x - facing * 40f
                rearFootX = x - facing * 35f
                leadFootY = y - 10f
                rearFootY = y - 6f
                leadHandX = x + facing * 15f
                leadHandY = y - 8f
            }
            ActionState.WIN -> {
                val victorySway = sin(frame * 0.15f) * 3f
                leadHandX = x + facing * 18f
                leadHandY = neckY - 38f + victorySway
                rearHandX = x - facing * 14f
                rearHandY = hipY
            }
            ActionState.DEAD -> {
                leadFootX = x - 35f
                rearFootX = x - 25f
                leadHandX = x + 25f
                leadHandY = y - 4f
                rearHandX = x + 30f
                rearHandY = y - 4f
            }
            else -> {}
        }

        // Draw Spine
        drawScope.drawLine(
            color = color,
            start = Offset(x, neckY),
            end = Offset(x, hipY),
            strokeWidth = lineWidth,
            cap = StrokeCap.Round
        )

        // Draw Arms
        // Lead arm
        drawScope.drawLine(
            color = color,
            start = Offset(x, neckY + 4f),
            end = Offset(leadHandX, leadHandY),
            strokeWidth = lineWidth * 0.85f,
            cap = StrokeCap.Round
        )
        // Rear arm
        drawScope.drawLine(
            color = color.copy(alpha = 0.75f),
            start = Offset(x, neckY + 4f),
            end = Offset(rearHandX, rearHandY),
            strokeWidth = lineWidth * 0.75f,
            cap = StrokeCap.Round
        )

        // Draw Legs
        // Lead leg
        drawScope.drawLine(
            color = color,
            start = Offset(x, hipY),
            end = Offset(leadKneeX, leadKneeY),
            strokeWidth = lineWidth * 0.9f,
            cap = StrokeCap.Round
        )
        drawScope.drawLine(
            color = color,
            start = Offset(leadKneeX, leadKneeY),
            end = Offset(leadFootX, leadFootY),
            strokeWidth = lineWidth * 0.85f,
            cap = StrokeCap.Round
        )

        // Rear leg
        drawScope.drawLine(
            color = color.copy(alpha = 0.75f),
            start = Offset(x, hipY),
            end = Offset(rearKneeX, rearKneeY),
            strokeWidth = lineWidth * 0.8f,
            cap = StrokeCap.Round
        )
        drawScope.drawLine(
            color = color.copy(alpha = 0.75f),
            start = Offset(rearKneeX, rearKneeY),
            end = Offset(rearFootX, rearFootY),
            strokeWidth = lineWidth * 0.75f,
            cap = StrokeCap.Round
        )
    }

    fun drawProjectiles(drawScope: DrawScope, projectiles: List<Projectile>, groundBaselineY: Float, scaleX: Float) {
        for (p in projectiles) {
            val px = p.x * scaleX
            val py = groundBaselineY - p.y
            val color = Color(p.colorHex)

            // Outer glow
            drawScope.drawCircle(
                color = color.copy(alpha = 0.35f),
                radius = p.radius * 1.6f,
                center = Offset(px, py)
            )
            // Core
            drawScope.drawCircle(
                color = color,
                radius = p.radius,
                center = Offset(px, py)
            )
            // Inner hot center
            drawScope.drawCircle(
                color = Color.White,
                radius = p.radius * 0.5f,
                center = Offset(px, py)
            )
        }
    }

    fun drawParticles(drawScope: DrawScope, particles: List<CombatParticle>, groundBaselineY: Float, scaleX: Float) {
        for (part in particles) {
            val px = part.x * scaleX
            val py = groundBaselineY - part.y
            val alpha = (part.life.toFloat() / part.maxLife.toFloat()).coerceIn(0f, 1f)
            val color = Color(part.colorHex).copy(alpha = alpha)

            if (part.text != null) {
                // Floating text using native canvas
                drawScope.drawContext.canvas.nativeCanvas.apply {
                    val paint = android.graphics.Paint().apply {
                        this.color = android.graphics.Color.argb(
                            (alpha * 255).toInt(),
                            (part.colorHex shr 16 and 0xFF).toInt(),
                            (part.colorHex shr 8 and 0xFF).toInt(),
                            (part.colorHex and 0xFF).toInt()
                        )
                        textSize = 28f
                        isFakeBoldText = true
                        textAlign = android.graphics.Paint.Align.CENTER
                    }
                    drawText(part.text, px, py, paint)
                }
            } else {
                drawScope.drawCircle(
                    color = color,
                    radius = part.size * alpha,
                    center = Offset(px, py)
                )
            }
        }
    }
}
