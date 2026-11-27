package com.stickman.combat.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stickman.combat.game.SkeletalRenderer
import com.stickman.combat.model.*

@Composable
fun HomeScreen(
    profile: PlayerProfile,
    onStartRanked: () -> Unit,
    onStartQuickMatch: (DifficultyMode) -> Unit,
    onStartTraining: (TrainingType, ArenaMapId) -> Unit,
    onOpenCharacterSelect: () -> Unit,
    onOpenRankLadder: () -> Unit,
    onOpenSupplyWheel: () -> Unit,
    onOpenDailyMissions: () -> Unit
) {
    val currentRank = RankSystem.getCurrentRank(profile.xp)
    val nextRank = RankSystem.getNextRank(currentRank.id)
    val progress = RankSystem.getProgressPercent(profile.xp, currentRank, nextRank)
    val selectedChar = CharacterRoster.getById(profile.selectedCharacterId)

    var quickDifficulty by remember { mutableStateOf(DifficultyMode.MEDIUM) }
    var trainingType by remember { mutableStateOf(TrainingType.DUMMY) }
    var trainingMap by remember { mutableStateOf(ArenaMapId.CLASSIC) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF050508))
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // TOP HEADER: Rank, Streak, Coins
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFF334155), RoundedCornerShape(12.dp))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(currentRank.tier.colorHex)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = currentRank.icon,
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp
                            )
                        }
                        Column {
                            Text(
                                text = currentRank.name,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "Tier: ${currentRank.tier.label}",
                                color = Color(currentRank.tier.colorHex),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    // Win Streak & Coins
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Streak
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFDC2626).copy(alpha = 0.2f))
                                .border(1.dp, Color(0xFFDC2626), RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "🔥 ${profile.winStreak} Streak",
                                color = Color(0xFFF87171),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Coins
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFF59E0B).copy(alpha = 0.2f))
                                .border(1.dp, Color(0xFFF59E0B), RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "🪙 ${profile.coins}",
                                color = Color(0xFFFBBF24),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // XP Progress Bar
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Rank Progress",
                            color = Color(0xFF94A3B8),
                            fontSize = 11.sp
                        )
                        Text(
                            text = "${profile.xp} / ${nextRank?.requiredXp ?: profile.xp} XP",
                            color = Color(0xFFCBD5E1),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = Color(currentRank.tier.colorHex),
                        trackColor = Color(0xFF1E293B)
                    )
                }
            }
        }

        // QUICK ACCESS MENU (Rank Ladder, Supply Wheel, Missions)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onOpenRankLadder,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B)),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(vertical = 10.dp)
            ) {
                Text("🏆 Ladder", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
            Button(
                onClick = onOpenSupplyWheel,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B)),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(vertical = 10.dp)
            ) {
                Text("🎡 Wheel", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFBBF24))
            }
            Button(
                onClick = onOpenDailyMissions,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B)),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(vertical = 10.dp)
            ) {
                Text("🎁 Missions", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF38BDF8))
            }
        }

        // FIGHTER SHOWCASE CARD
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFF334155), RoundedCornerShape(12.dp))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = selectedChar.name,
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = selectedChar.title,
                            color = Color(selectedChar.accentColorHex),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Button(
                        onClick = onOpenCharacterSelect,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Change", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }

                // Fighter Preview Canvas
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF1E293B), Color(0xFF0F172A))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val previewState = FighterCombatState(
                            characterId = selectedChar.id,
                            x = 500f,
                            y = 0f,
                            facingRight = true,
                            actionState = ActionState.IDLE,
                            actionFrame = 10
                        )
                        SkeletalRenderer.drawFighter(
                            drawScope = this,
                            fighter = previewState,
                            character = selectedChar,
                            groundBaselineY = size.height * 0.85f,
                            scaleX = size.width / 1000f
                        )
                    }
                }

                // Stats summary
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StatBadge("SPD", "${selectedChar.stats.speed}/10", Color(0xFF38BDF8))
                    StatBadge("PWR", "${selectedChar.stats.power}/10", Color(0xFFEF4444))
                    StatBadge("CMB", "${selectedChar.stats.combos}/10", Color(0xFFFBBF24))
                    StatBadge("RNG", "${selectedChar.stats.range}/10", Color(0xFF10B981))
                }
            }
        }

        // GAME MODES SECTION
        Text(
            text = "SELECT GAME MODE",
            color = Color(0xFF94A3B8),
            fontSize = 12.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.sp
        )

        // 1. RANKED MATCH
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1B4B)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.5.dp, Color(0xFF6366F1), RoundedCornerShape(12.dp))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "⚔️ RANKED DUEL",
                            color = Color(0xFFA5B4FC),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = "Battle AI scaling with your ${currentRank.name} tier",
                            color = Color(0xFFC7D2FE),
                            fontSize = 12.sp
                        )
                    }
                    Button(
                        onClick = onStartRanked,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("FIGHT", fontWeight = FontWeight.Black, fontSize = 14.sp)
                    }
                }
            }
        }

        // 2. QUICK MATCH
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFF334155), RoundedCornerShape(12.dp))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "⚡ QUICK MATCH",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = "Difficulty: ${quickDifficulty.label}",
                            color = Color(quickDifficulty.colorHex),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Button(
                        onClick = { onStartQuickMatch(quickDifficulty) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("PLAY", fontWeight = FontWeight.Black, fontSize = 14.sp, color = Color(0xFF050508))
                    }
                }

                // Difficulty selector buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DifficultyMode.values().forEach { mode ->
                        val isSelected = quickDifficulty == mode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isSelected) Color(mode.colorHex) else Color(0xFF1E293B))
                                .clickable { quickDifficulty = mode }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = mode.name.take(3),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                color = if (isSelected) Color(0xFF050508) else Color(0xFF94A3B8)
                            )
                        }
                    }
                }
            }
        }

        // 3. TRAINING DOJO
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFF334155), RoundedCornerShape(12.dp))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "🥋 TRAINING DOJO",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = "Practice combos & dual ultimates",
                            color = Color(0xFF94A3B8),
                            fontSize = 12.sp
                        )
                    }
                    Button(
                        onClick = { onStartTraining(trainingType, trainingMap) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("ENTER", fontWeight = FontWeight.Black, fontSize = 14.sp)
                    }
                }

                // Dummy vs Sparring Bot toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { trainingType = TrainingType.DUMMY },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (trainingType == TrainingType.DUMMY) Color(0xFF10B981) else Color(0xFF1E293B)
                        ),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            "Static Dummy",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (trainingType == TrainingType.DUMMY) Color.White else Color(0xFF94A3B8)
                        )
                    }
                    Button(
                        onClick = { trainingType = TrainingType.SPARRING_BOT },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (trainingType == TrainingType.SPARRING_BOT) Color(0xFF10B981) else Color(0xFF1E293B)
                        ),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            "Sparring Bot",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (trainingType == TrainingType.SPARRING_BOT) Color.White else Color(0xFF94A3B8)
                        )
                    }
                }

                // Arena map selection for training
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ArenaMaps.maps.forEach { m ->
                        val isSelected = trainingMap == m.id
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isSelected) Color(m.accentColorHex).copy(alpha = 0.3f) else Color(0xFF1E293B))
                                .border(1.dp, if (isSelected) Color(m.accentColorHex) else Color(0xFF334155), RoundedCornerShape(6.dp))
                                .clickable { trainingMap = m.id }
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = m.shortName,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color(m.accentColorHex) else Color(0xFF94A3B8)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatBadge(label: String, value: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.15f))
            .border(1.dp, color.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = label, color = color, fontSize = 10.sp, fontWeight = FontWeight.Black)
            Text(text = value, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}
