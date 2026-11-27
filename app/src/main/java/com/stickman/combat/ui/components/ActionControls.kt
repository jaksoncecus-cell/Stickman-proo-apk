package com.stickman.combat.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ActionControls(
    modifier: Modifier = Modifier,
    onJab: () -> Unit,
    onKick: () -> Unit,
    onUppercut: () -> Unit,
    onDash: () -> Unit,
    onBlockChange: (isBlocking: Boolean) -> Unit,
    onUlt1: () -> Unit,
    onUlt2: () -> Unit,
    ult1Ready: Boolean,
    ult2Ready: Boolean,
    evadeCharges: Int
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Top row: Dual Ultimates
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            UltButton(
                label = "ULT 1",
                subtext = "BLAST",
                ready = ult1Ready,
                color = Color(0xFFF59E0B),
                onClick = onUlt1
            )
            UltButton(
                label = "ULT 2",
                subtext = "RUSH",
                ready = ult2Ready,
                color = Color(0xFFA855F7),
                onClick = onUlt2
            )
        }

        // Middle row: DASH, UPPERCUT, BLOCK
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ArcadeButton(
                label = "DASH",
                sublabel = "x$evadeCharges",
                color = Color(0xFF0284C7),
                sizeDp = 54,
                onClick = onDash
            )
            ArcadeButton(
                label = "UPPER",
                sublabel = "LAUNCH",
                color = Color(0xFFD97706),
                sizeDp = 54,
                onClick = onUppercut
            )
            // Block is hold-to-guard
            HoldButton(
                label = "GUARD",
                sublabel = "BLOCK",
                color = Color(0xFF2563EB),
                sizeDp = 54,
                onHoldChange = onBlockChange
            )
        }

        // Bottom row: Primary strikes JAB & KICK
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ArcadeButton(
                label = "KICK",
                sublabel = "HEAVY",
                color = Color(0xFFDC2626),
                sizeDp = 62,
                onClick = onKick
            )
            ArcadeButton(
                label = "JAB",
                sublabel = "STRIKE",
                color = Color(0xFFEAB308),
                sizeDp = 68,
                onClick = onJab
            )
        }
    }
}

@Composable
fun ArcadeButton(
    label: String,
    sublabel: String,
    color: Color,
    sizeDp: Int = 54,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(color.copy(alpha = 0.85f), color.copy(alpha = 0.5f))
                )
            )
            .border(2.dp, Color.White.copy(alpha = 0.8f), CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = label,
                color = Color.White,
                fontSize = if (sizeDp > 60) 14.sp else 12.sp,
                fontWeight = FontWeight.Black
            )
            if (sublabel.isNotEmpty()) {
                Text(
                    text = sublabel,
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun HoldButton(
    label: String,
    sublabel: String,
    color: Color,
    sizeDp: Int = 54,
    onHoldChange: (Boolean) -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(
                if (isPressed) color else color.copy(alpha = 0.5f)
            )
            .border(
                2.dp,
                if (isPressed) Color(0xFF67E8F9) else Color.White.copy(alpha = 0.7f),
                CircleShape
            )
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        onHoldChange(true)
                        tryAwaitRelease()
                        isPressed = false
                        onHoldChange(false)
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = label,
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                text = sublabel,
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun UltButton(
    label: String,
    subtext: String,
    ready: Boolean,
    color: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .width(82.dp)
            .height(44.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(
                if (ready) color else Color(0xFF1E293B)
            )
            .border(
                2.dp,
                if (ready) Color.White else Color(0xFF475569),
                RoundedCornerShape(8.dp)
            )
            .clickable(enabled = ready, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = label,
                color = if (ready) Color.White else Color(0xFF94A3B8),
                fontSize = 12.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                text = if (ready) "READY!" else subtext,
                color = if (ready) Color(0xFFFEF3C7) else Color(0xFF64748B),
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}
