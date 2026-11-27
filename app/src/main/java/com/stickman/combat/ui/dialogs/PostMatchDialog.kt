package com.stickman.combat.ui.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.stickman.combat.model.MatchResult
import com.stickman.combat.model.RankSystem

@Composable
fun PostMatchDialog(
    result: MatchResult,
    onRematch: () -> Unit,
    onHome: () -> Unit
) {
    val isWin = result.isPlayerWinner
    val rankAfter = RankSystem.ranks.find { it.id == result.rankAfterId } ?: RankSystem.ranks.first()

    Dialog(onDismissRequest = onHome) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .border(
                    2.dp,
                    if (isWin) Color(0xFFFBBF24) else Color(0xFFEF4444),
                    RoundedCornerShape(16.dp)
                ),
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
                // Title Banner
                Text(
                    text = if (result.isDraw) "DRAW!" else if (isWin) "VICTORY!" else "DEFEAT",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    color = if (result.isDraw) Color(0xFF94A3B8) else if (isWin) Color(0xFFFBBF24) else Color(0xFFEF4444)
                )

                // Rewards summary
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF1E293B))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("XP Gained", color = Color(0xFF94A3B8), fontSize = 13.sp)
                        Text("+${result.xpEarned} XP", color = Color(0xFF38BDF8), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Coins Earned", color = Color(0xFF94A3B8), fontSize = 13.sp)
                        Text("+${result.coinsEarned} 🪙", color = Color(0xFFFBBF24), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Win Streak", color = Color(0xFF94A3B8), fontSize = 13.sp)
                        Text("🔥 ${result.newStreak}", color = Color(0xFFF87171), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Rank Standing", color = Color(0xFF94A3B8), fontSize = 13.sp)
                        Text(rankAfter.name, color = Color(rankAfter.tier.colorHex), fontWeight = FontWeight.Black, fontSize = 14.sp)
                    }
                }

                // Action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onHome,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("HOME", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Button(
                        onClick = onRematch,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isWin) Color(0xFFF59E0B) else Color(0xFFDC2626)
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            "REMATCH",
                            fontWeight = FontWeight.Black,
                            color = if (isWin) Color(0xFF050508) else Color.White
                        )
                    }
                }
            }
        }
    }
}
