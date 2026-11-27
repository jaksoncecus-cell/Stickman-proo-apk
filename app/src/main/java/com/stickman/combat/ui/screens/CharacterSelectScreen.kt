package com.stickman.combat.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharacterSelectScreen(
    profile: PlayerProfile,
    onSelectCharacter: (String) -> Unit,
    onUnlockCharacter: (String, Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var selectedId by remember { mutableStateOf(profile.selectedCharacterId) }
    var selectedCategory by remember { mutableStateOf(CharacterCategory.ALL) }

    val filteredCharacters = remember(selectedCategory) {
        if (selectedCategory == CharacterCategory.ALL) {
            CharacterRoster.characters
        } else {
            CharacterRoster.characters.filter { it.category == selectedCategory }
        }
    }

    val currentChar = CharacterRoster.getById(selectedId)
    val isUnlocked = profile.unlockedCharacterIds.contains(currentChar.id) || currentChar.isFree
    val isEquipped = profile.selectedCharacterId == currentChar.id
    val canAfford = profile.coins >= currentChar.price

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "CHOOSE FIGHTER",
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    Box(
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFFF59E0B).copy(alpha = 0.2f))
                            .border(1.dp, Color(0xFFF59E0B), RoundedCornerShape(6.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            "🪙 ${profile.coins}",
                            color = Color(0xFFFBBF24),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0F172A))
            )
        },
        containerColor = Color(0xFF050508)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Category filter chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CharacterCategory.values().forEach { cat ->
                    val isCatSelected = selectedCategory == cat
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isCatSelected) Color(0xFFFBBF24) else Color(0xFF1E293B))
                            .clickable { selectedCategory = cat }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = cat.label,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isCatSelected) Color(0xFF050508) else Color(0xFF94A3B8)
                        )
                    }
                }
            }

            // Character Roster Horizontal Carousel
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredCharacters) { c ->
                    val isItemCurrent = c.id == selectedId
                    val isItemUnlocked = profile.unlockedCharacterIds.contains(c.id) || c.isFree

                    Card(
                        modifier = Modifier
                            .width(110.dp)
                            .border(
                                width = if (isItemCurrent) 2.dp else 1.dp,
                                color = if (isItemCurrent) Color(c.accentColorHex) else Color(0xFF334155),
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { selectedId = c.id },
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A))
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(CircleShape)
                                    .background(Color(c.colorHex).copy(alpha = 0.2f))
                                    .border(1.5.dp, Color(c.colorHex), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (!isItemUnlocked) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = "Locked",
                                        tint = Color(0xFF94A3B8),
                                        modifier = Modifier.size(20.dp)
                                    )
                                } else {
                                    Text(
                                        text = c.name.take(2).uppercase(),
                                        fontWeight = FontWeight.Black,
                                        color = Color(c.accentColorHex),
                                        fontSize = 14.sp
                                    )
                                }
                            }

                            Text(
                                text = c.name,
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )

                            Text(
                                text = if (isItemUnlocked) "UNLOCKED" else "🪙 ${c.price}",
                                color = if (isItemUnlocked) Color(0xFF22C55E) else Color(0xFFFBBF24),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Preview Canvas for Selected Fighter
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(currentChar.accentColorHex).copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = currentChar.name,
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                text = currentChar.title,
                                color = Color(currentChar.accentColorHex),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF334155))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = currentChar.difficulty,
                                color = Color(0xFFE2E8F0),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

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
                            val preview = FighterCombatState(
                                characterId = currentChar.id,
                                x = 500f,
                                y = 0f,
                                facingRight = true,
                                actionState = ActionState.IDLE,
                                actionFrame = 12
                            )
                            SkeletalRenderer.drawFighter(
                                drawScope = this,
                                fighter = preview,
                                character = currentChar,
                                groundBaselineY = size.height * 0.85f,
                                scaleX = size.width / 1000f
                            )
                        }
                    }

                    Text(
                        text = currentChar.tagline,
                        color = Color(0xFFCBD5E1),
                        fontSize = 12.sp
                    )

                    // Stats bars
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatBar("Speed", currentChar.stats.speed, Color(0xFF38BDF8))
                        StatBar("Power", currentChar.stats.power, Color(0xFFEF4444))
                        StatBar("Combos", currentChar.stats.combos, Color(0xFFFBBF24))
                        StatBar("Range", currentChar.stats.range, Color(0xFF10B981))
                    }

                    // Dual Ultimates Details
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF1E293B))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("DUAL ULTIMATES", fontSize = 11.sp, fontWeight = FontWeight.Black, color = Color(0xFF94A3B8))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("⚡ ${currentChar.ult1.name}:", fontWeight = FontWeight.Bold, color = Color(0xFFFBBF24), fontSize = 11.sp)
                            Text(currentChar.ult1.description, color = Color(0xFFCBD5E1), fontSize = 11.sp)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("💥 ${currentChar.ult2.name}:", fontWeight = FontWeight.Bold, color = Color(0xFFA855F7), fontSize = 11.sp)
                            Text(currentChar.ult2.description, color = Color(0xFFCBD5E1), fontSize = 11.sp)
                        }
                    }

                    // Action Button (Equip / Unlock)
                    if (isUnlocked) {
                        Button(
                            onClick = { onSelectCharacter(currentChar.id) },
                            enabled = !isEquipped,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isEquipped) Color(0xFF334155) else Color(0xFFFBBF24)
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = if (isEquipped) "EQUIPPED" else "SELECT FIGHTER",
                                color = if (isEquipped) Color(0xFF94A3B8) else Color(0xFF050508),
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp
                            )
                        }
                    } else {
                        Button(
                            onClick = { onUnlockCharacter(currentChar.id, currentChar.price) },
                            enabled = canAfford,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = if (canAfford) "UNLOCK FOR 🪙 ${currentChar.price}" else "NEED 🪙 ${currentChar.price} (Not Enough Coins)",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatBar(label: String, value: Int, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, color = Color(0xFF94A3B8), fontSize = 11.sp, modifier = Modifier.width(60.dp))
        LinearProgressIndicator(
            progress = { value / 10f },
            modifier = Modifier
                .weight(1f)
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = color,
            trackColor = Color(0xFF334155)
        )
        Text(
            text = "$value/10",
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.width(40.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.End
        )
    }
}
