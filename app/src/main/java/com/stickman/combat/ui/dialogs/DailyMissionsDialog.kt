package com.stickman.combat.ui.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

data class DailyMission(
    val id: String,
    val title: String,
    val description: String,
    val progress: Int,
    val maxProgress: Int,
    val rewardCoins: Int,
    var isClaimed: Boolean = false
)

@Composable
fun DailyMissionsDialog(
    onClaimMission: (coins: Int) -> Unit,
    onDismiss: () -> Unit
) {
    var missions by remember {
        mutableStateOf(
            listOf(
                DailyMission("m1", "Combat Training", "Win 1 Ranked match", 1, 1, 800),
                DailyMission("m2", "Strike Master", "Perform a 5-hit combo in combat", 5, 5, 1200),
                DailyMission("m3", "Ultimate Surge", "Unleash 2 Ultimates", 2, 2, 1500),
                DailyMission("m4", "Sparring Discipline", "Complete 1 session in Training Dojo", 1, 1, 500)
            )
        )
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .border(1.dp, Color(0xFF334155), RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "🎁 DAILY MISSIONS",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B)),
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("CLOSE", fontSize = 11.sp, color = Color.White)
                    }
                }

                Text(
                    "Complete daily objectives to earn bonus coins for character unlocks.",
                    color = Color(0xFF94A3B8),
                    fontSize = 12.sp
                )

                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(missions) { mission ->
                        val isComplete = mission.progress >= mission.maxProgress

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF1E293B))
                                .border(1.dp, Color(0xFF334155), RoundedCornerShape(8.dp))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = mission.title,
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = mission.description,
                                    color = Color(0xFF94A3B8),
                                    fontSize = 11.sp
                                )
                                Text(
                                    text = "Reward: 🪙 ${mission.rewardCoins}",
                                    color = Color(0xFFFBBF24),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Button(
                                onClick = {
                                    if (isComplete && !mission.isClaimed) {
                                        missions = missions.map {
                                            if (it.id == mission.id) it.copy(isClaimed = true) else it
                                        }
                                        onClaimMission(mission.rewardCoins)
                                    }
                                },
                                enabled = isComplete && !mission.isClaimed,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (mission.isClaimed) Color(0xFF334155) else Color(0xFF10B981)
                                ),
                                shape = RoundedCornerShape(6.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = if (mission.isClaimed) "CLAIMED" else if (isComplete) "CLAIM" else "${mission.progress}/${mission.maxProgress}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
