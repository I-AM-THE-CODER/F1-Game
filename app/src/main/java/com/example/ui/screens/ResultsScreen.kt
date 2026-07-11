package com.example.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.GameMode
import com.example.ui.AppScreen
import com.example.ui.GameViewModel
import com.example.ui.theme.*

@Composable
fun ResultsScreen(
    viewModel: GameViewModel,
    onNavigate: (AppScreen) -> Unit
) {
    val playerCar = viewModel.playerCar
    val isDnf = (playerCar?.damage ?: 0f) >= 0.95f
    val position = viewModel.racePosition

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CarbonDark)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Title banner
        Text(
            text = "SESSION COMPLETED",
            color = FormulaRed,
            fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 4.sp,
            fontStyle = FontStyle.Italic,
            modifier = Modifier.padding(top = 48.dp)
        )
        
        Text(
            text = if (isDnf) "DID NOT FINISH (DNF)" else when (viewModel.selectedGameMode) {
                GameMode.SPRINT -> "SPRINT STANDINGS"
                GameMode.QUALIFYING -> "QUALIFYING RESULTS"
                GameMode.PRACTICE -> "PRACTICE SESSION"
                GameMode.RETRO_LEGENDS -> "RETRO LEGENDS STANDINGS"
                else -> "GRAND PRIX STANDINGS"
            },
            color = Color.White,
            fontSize = 32.sp,
            fontWeight = FontWeight.Black,
            fontStyle = FontStyle.Italic,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        // Winner Podium visual indicator if player came Top 3
        if (!isDnf && position <= 3) {
            val titleText = when (viewModel.selectedGameMode) {
                GameMode.SPRINT -> "⚡ SPRINT PODIUM: P$position!"
                GameMode.QUALIFYING -> "⏱️ FRONT ROW START: P$position!"
                GameMode.RETRO_LEGENDS -> "🏁 RETRO LEGEND BEATER: P$position!"
                else -> "🏆 GRAND PRIX PODIUM: P$position!"
            }
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF222010))
                    .border(1.dp, GoldWinner, RoundedCornerShape(8.dp))
                    .padding(horizontal = 24.dp, vertical = 8.dp)
            ) {
                Text(
                    text = titleText,
                    color = GoldWinner,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Race Standings Leaderboard Board
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            colors = CardDefaults.cardColors(containerColor = CarbonCard),
            shape = CutCornerShape(12.dp),
            border = BorderStroke(1.dp, Color(0x15FFFFFF))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                // Header Label Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "POS / CAR", color = TextGray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                        Text(text = "BEST LAP", color = TextGray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(text = "PTS", color = TextGray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
                
                // Rows list
                viewModel.leaderboard.forEach { res ->
                    val colorBlock = Color(android.graphics.Color.parseColor(res.teamColorHex))
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (res.isPlayer) Color(0x15E10600) else Color.Transparent)
                            .border(1.dp, if (res.isPlayer) FormulaRed.copy(alpha = 0.35f) else Color.Transparent, RoundedCornerShape(6.dp))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Standing number block
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (res.position == 1) GoldWinner else Color(0xFF2B2B38)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${res.position}",
                                    color = if (res.position == 1) Color.Black else Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                            
                            Spacer(modifier = Modifier.width(12.dp))
                            
                            // Team Color Pill
                            Box(
                                modifier = Modifier
                                    .width(6.dp)
                                    .height(18.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(colorBlock)
                            )
                            
                            Spacer(modifier = Modifier.width(12.dp))
                            
                            Text(
                                text = res.carName,
                                color = if (res.isPlayer) Color.White else SoftWhite,
                                fontSize = 13.sp,
                                fontWeight = if (res.isPlayer) FontWeight.Black else FontWeight.Bold
                            )
                        }
                        
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(24.dp)
                        ) {
                            Text(
                                text = if (res.status == "DNF") "DNF" else if (res.bestLapTime == 0L) "--:--.---" else formatTime(res.bestLapTime),
                                color = if (res.isPlayer) SpeedYellow else SoftWhite,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "+${res.points}",
                                color = ErsTeal,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Credits payout summary
        if (!isDnf) {
            val prize = when (viewModel.selectedGameMode) {
                GameMode.RETRO_LEGENDS -> when (position) {
                    1 -> 25000
                    2 -> 18000
                    3 -> 12000
                    else -> 6000
                }
                GameMode.RACE -> when (position) {
                    1 -> 15000
                    2 -> 10000
                    3 -> 7500
                    else -> 4000
                }
                GameMode.SPRINT -> when (position) {
                    1 -> 8000
                    2 -> 5500
                    3 -> 4000
                    else -> 2000
                }
                else -> when (position) { // Qualifying
                    1 -> 4000
                    2 -> 3000
                    3 -> 2000
                    else -> 1000
                }
            }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF141F16)),
                border = BorderStroke(1.dp, ErsTeal.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        val sessionLabel = when (viewModel.selectedGameMode) {
                            GameMode.RETRO_LEGENDS -> "RETRO BATTLE LEGENDARY REWARD"
                            GameMode.RACE -> "GRAND PRIX PRIZE REWARD"
                            GameMode.SPRINT -> "F1 SPRINT PRIZE REWARD"
                            else -> "QUALIFYING SESSION PAYOUT"
                        }
                        Text(text = sessionLabel, color = ErsTeal, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text("Paid to your Racing Wallet", color = TextGray, fontSize = 11.sp)
                    }
                    Text(
                        text = "+CR $prize",
                        color = SpeedYellow,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic
                    )
                }
            }
        }

        // F1 Clash Style Blueprint Card Rewards
        val cardRewards = viewModel.raceRewardsCards
        if (!isDnf && cardRewards != null && cardRewards.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF14181F)),
                border = BorderStroke(1.dp, Color(0xFF00B0FF).copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "📦 R&D VICTORY CRATE UNBOXED",
                        color = Color(0xFF00B0FF),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Blueprints earned from this session",
                        color = TextGray,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        cardRewards.forEach { (type, reward) ->
                            val (label, color) = when (type) {
                                "engine" -> Pair("ENG", SpeedYellow)
                                "aero" -> Pair("AER", FormulaRed)
                                "brakes" -> Pair("BRK", Color(0xFF00E676))
                                else -> Pair("ERS", ErsTeal)
                            }

                            Card(
                                modifier = Modifier.weight(1f),
                                colors = CardDefaults.cardColors(containerColor = CarbonDark),
                                border = BorderStroke(1.dp, color.copy(alpha = 0.3f))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = label,
                                        color = color,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "+$reward",
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Navigation Actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(
                onClick = { onNavigate(AppScreen.MAIN_MENU) },
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("home_button"),
                colors = ButtonDefaults.buttonColors(containerColor = CarbonCard),
                shape = CutCornerShape(8.dp),
                border = BorderStroke(1.dp, Color(0x30FFFFFF))
            ) {
                Icon(imageVector = Icons.Default.Home, contentDescription = "Home", tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("MAIN MENU", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = { onNavigate(AppScreen.CAR_SELECTION) },
                modifier = Modifier
                    .weight(1.1f)
                    .height(50.dp)
                    .testTag("garage_and_upgrades_button"),
                colors = ButtonDefaults.buttonColors(containerColor = FormulaRed),
                shape = CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp)
            ) {
                Icon(imageVector = Icons.Default.Settings, contentDescription = "R&D", tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("GARAGE / R&D", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
