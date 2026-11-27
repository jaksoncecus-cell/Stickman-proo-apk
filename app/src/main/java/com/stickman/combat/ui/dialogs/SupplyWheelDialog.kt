package com.stickman.combat.ui.dialogs

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

data class WheelPrize(
    val name: String,
    val coinReward: Int,
    val xpReward: Int,
    val color: Color
)

@Composable
fun SupplyWheelDialog(
    onClaimReward: (coins: Int, xp: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val prizes = listOf(
        WheelPrize("+500 🪙", 500, 50, Color(0xFFF59E0B)),
        WheelPrize("+150 XP", 0, 150, Color(0xFF38BDF8)),
        WheelPrize("+1,000 🪙", 1000, 100, Color(0xFF10B981)),
        WheelPrize("+250 XP", 0, 250, Color(0xFFA855F7)),
        WheelPrize("+2,500 🪙", 2500, 250, Color(0xFFEF4444)),
        WheelPrize("+500 XP", 0, 500, Color(0xFFEC4899))
    )

    var isSpinning by remember { mutableStateOf(false) }
    var wonPrize by remember { mutableStateOf<WheelPrize?>(null) }
    val rotation = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .border(2.dp, Color(0xFFFBBF24), RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    "🎡 SUPPLY WHEEL",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFFFBBF24)
                )

                Text(
                    "Spin to win instant coins, boosters, and combat XP!",
                    fontSize = 12.sp,
                    color = Color(0xFF94A3B8)
                )

                // Wheel Canvas
                Box(
                    modifier = Modifier
                        .size(200.dp)
                        .clip(CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                rotationZ = rotation.value
                            }
                    ) {
                        val sliceAngle = 360f / prizes.size
                        prizes.forEachIndexed { i, p ->
                            drawArc(
                                color = p.color,
                                startAngle = i * sliceAngle,
                                sweepAngle = sliceAngle,
                                useCenter = true,
                                size = size
                            )
                            drawArc(
                                color = Color.White.copy(alpha = 0.3f),
                                startAngle = i * sliceAngle,
                                sweepAngle = sliceAngle,
                                useCenter = true,
                                size = size,
                                style = Stroke(width = 2f)
                            )
                        }
                    }

                    // Center peg & indicator needle
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF050508))
                            .border(2.dp, Color(0xFFFBBF24), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("SPIN", fontSize = 9.sp, fontWeight = FontWeight.Black, color = Color.White)
                    }
                }

                if (wonPrize != null) {
                    Text(
                        "🎉 You Won: ${wonPrize?.name}!",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF34D399)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("CLOSE", fontWeight = FontWeight.Bold, color = Color.White)
                    }

                    Button(
                        onClick = {
                            if (!isSpinning) {
                                isSpinning = true
                                wonPrize = null
                                scope.launch {
                                    val prizeIdx = kotlin.random.Random.nextInt(prizes.size)
                                    val sliceAngle = 360f / prizes.size
                                    val targetRotation = 360f * 4 + (360f - (prizeIdx * sliceAngle + sliceAngle / 2f))
                                    rotation.animateTo(
                                        targetValue = targetRotation,
                                        animationSpec = tween(durationMillis = 3000, easing = FastOutSlowInEasing)
                                    )
                                    wonPrize = prizes[prizeIdx]
                                    onClaimReward(prizes[prizeIdx].coinReward, prizes[prizeIdx].xpReward)
                                    isSpinning = false
                                }
                            }
                        },
                        enabled = !isSpinning,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            if (isSpinning) "SPINNING..." else "SPIN FREE",
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF050508)
                        )
                    }
                }
            }
        }
    }
}
