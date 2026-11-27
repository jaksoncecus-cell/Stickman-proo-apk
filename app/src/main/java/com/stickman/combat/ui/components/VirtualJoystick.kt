package com.stickman.combat.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

@Composable
fun VirtualJoystick(
    modifier: Modifier = Modifier,
    sizeDp: Int = 140,
    onMove: (x: Float, y: Float) -> Unit
) {
    val radius = sizeDp / 2f
    var knobOffset by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = modifier
            .size(sizeDp.dp)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset ->
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val delta = offset - center
                        val dist = sqrt(delta.x * delta.x + delta.y * delta.y)
                        val maxDist = size.width / 2f - 20f
                        val angle = atan2(delta.y, delta.x)
                        val clampedDist = dist.coerceAtMost(maxDist)
                        knobOffset = Offset(cos(angle) * clampedDist, sin(angle) * clampedDist)
                        onMove(knobOffset.x / maxDist, knobOffset.y / maxDist)
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val delta = change.position - center
                        val dist = sqrt(delta.x * delta.x + delta.y * delta.y)
                        val maxDist = size.width / 2f - 20f
                        val angle = atan2(delta.y, delta.x)
                        val clampedDist = dist.coerceAtMost(maxDist)
                        knobOffset = Offset(cos(angle) * clampedDist, sin(angle) * clampedDist)
                        onMove(knobOffset.x / maxDist, knobOffset.y / maxDist)
                    },
                    onDragEnd = {
                        knobOffset = Offset.Zero
                        onMove(0f, 0f)
                    },
                    onDragCancel = {
                        knobOffset = Offset.Zero
                        onMove(0f, 0f)
                    }
                )
            }
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val baseRadius = size.width / 2f - 8f

            // Outer ring
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF1E293B).copy(alpha = 0.6f), Color(0xFF0F172A).copy(alpha = 0.85f)),
                    center = center,
                    radius = baseRadius
                ),
                radius = baseRadius,
                center = center
            )
            drawCircle(
                color = Color(0xFFFBBF24).copy(alpha = 0.45f),
                radius = baseRadius,
                center = center,
                style = Stroke(width = 3f)
            )

            // Inner crosshairs
            drawLine(
                color = Color(0xFF64748B).copy(alpha = 0.4f),
                start = Offset(center.x - baseRadius * 0.7f, center.y),
                end = Offset(center.x + baseRadius * 0.7f, center.y),
                strokeWidth = 2f
            )
            drawLine(
                color = Color(0xFF64748B).copy(alpha = 0.4f),
                start = Offset(center.x, center.y - baseRadius * 0.7f),
                end = Offset(center.x, center.y + baseRadius * 0.7f),
                strokeWidth = 2f
            )

            // Knob
            val knobCenter = center + knobOffset
            val knobRadius = 26f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFDE68A), Color(0xFFF59E0B)),
                    center = knobCenter,
                    radius = knobRadius
                ),
                radius = knobRadius,
                center = knobCenter
            )
            drawCircle(
                color = Color.White,
                radius = knobRadius,
                center = knobCenter,
                style = Stroke(width = 2.5f)
            )
        }
    }
}
