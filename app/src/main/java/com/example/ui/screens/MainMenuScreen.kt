package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.GameMode
import com.example.domain.GameDifficulty
import com.example.ui.AppScreen
import com.example.ui.GameViewModel
import com.example.ui.theme.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

@Composable
fun MainMenuScreen(
    viewModel: GameViewModel,
    onNavigate: (AppScreen) -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "racingGrid")
    val gridOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 100f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "gridOffset"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CarbonDark)
    ) {
        // Dynamic futuristic racing background pattern
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            
            // Draw speed grid lines flying outwards
            val step = 80f
            var y = gridOffset
            while (y < height) {
                drawLine(
                    color = Color(0x12E10600),
                    start = Offset(0f, y),
                    end = Offset(width, y),
                    strokeWidth = 2f
                )
                y += step
            }
            
            // Angular speed racing lines
            val speedLinePath = Path().apply {
                moveTo(width * 0.3f, 0f)
                lineTo(width * 0.1f, height)
                moveTo(width * 0.8f, 0f)
                lineTo(width * 0.6f, height)
                moveTo(width * 0.95f, 0f)
                lineTo(width * 0.85f, height)
            }
            drawPath(
                path = speedLinePath,
                color = Color(0x0AE10600),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 6f)
            )
        }

        // Main overlay column
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header / App Title Block
            Column(
                modifier = Modifier
                    .padding(top = 48.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Formula 1 Styled Subtitle
                Text(
                    text = "APEX CHAMPIONSHIP",
                    color = FormulaRed,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 6.sp,
                    fontStyle = FontStyle.Italic,
                    textAlign = TextAlign.Center
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Bold italic racing heading
                Text(
                    text = "FORMULA RACER",
                    color = Color.White,
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                    letterSpacing = 1.sp,
                    textAlign = TextAlign.Center
                )
                
                // Sleek dividing line
                Box(
                    modifier = Modifier
                        .padding(top = 16.dp)
                        .width(120.dp)
                        .height(4.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(FormulaRed, SpeedYellow, Color.Transparent)
                            )
                        )
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Premium high-fidelity neon F1 motorsport hero banner
                androidx.compose.foundation.Image(
                    painter = androidx.compose.ui.res.painterResource(id = com.example.R.drawable.img_f1_banner),
                    contentDescription = "Futuristic F1 Neon Racer",
                    modifier = Modifier
                        .fillMaxWidth(0.92f)
                        .height(118.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .border(1.dp, Color(0x30FFFFFF), RoundedCornerShape(8.dp)),
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                )
            }

            // Central Game Mode Selection Panel
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Opponent Difficulty Selector Segmented Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = CarbonCard),
                    shape = CutCornerShape(8.dp),
                    border = BorderStroke(1.dp, Color(0x15FFFFFF))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Difficulty",
                                tint = SpeedYellow,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "OPPONENT DIFFICULTY",
                                color = SoftWhite,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(10.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            GameDifficulty.values().forEach { diff ->
                                val isSelected = viewModel.selectedDifficulty == diff
                                val selectColor = when (diff) {
                                    GameDifficulty.EASY -> Color(0xFF4CAF50)
                                    GameDifficulty.MEDIUM -> SpeedYellow
                                    GameDifficulty.HARD -> Color(0xFFFF9800)
                                    GameDifficulty.LEGEND -> FormulaRed
                                }
                                
                                Button(
                                    onClick = { viewModel.selectedDifficulty = diff },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(38.dp)
                                        .testTag("difficulty_${diff.name.lowercase()}"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isSelected) selectColor else Color(0xFF14141E)
                                    ),
                                    shape = RoundedCornerShape(4.dp),
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Text(
                                        text = diff.displayName,
                                        color = if (isSelected) Color.Black else SoftWhite,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Text(
                            text = viewModel.selectedDifficulty.description,
                            color = TextGray,
                            fontSize = 11.sp,
                            lineHeight = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // Championship and Driver Hub Card Banner
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigate(AppScreen.CHAMPIONSHIP_STANDINGS) }
                        .testTag("championship_hub_button"),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF101C2B)),
                    shape = CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp),
                    border = BorderStroke(1.dp, ErsTeal.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Championship Hub",
                                tint = SpeedYellow,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "CHAMPIONSHIP & DRIVERS HUB",
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Black,
                                    fontStyle = FontStyle.Italic
                                )
                                Text(
                                    text = "Season Mode, Driver Account & Standings",
                                    color = TextGray,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Go",
                            tint = ErsTeal,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Game Mode Card Selections
                GameModeButton(
                    title = "RETRO LEGENDS CHAMPIONS",
                    subtitle = "Race 3 laps against legendary historical icons (Senna, Schumacher)!",
                    color = Color(0xFFFFD700), // Pure Gold
                    isSelected = viewModel.selectedGameMode == GameMode.RETRO_LEGENDS,
                    testTag = "retro_mode_button"
                ) {
                    viewModel.selectedGameMode = GameMode.RETRO_LEGENDS
                }

                GameModeButton(
                    title = "GRAND PRIX RACE",
                    subtitle = "Complete 4-lap Grand Prix with tire strategy!",
                    color = FormulaRed,
                    isSelected = viewModel.selectedGameMode == GameMode.RACE,
                    testTag = "race_mode_button"
                ) {
                    viewModel.selectedGameMode = GameMode.RACE
                }
                
                GameModeButton(
                    title = "F1 SPRINT RACE",
                    subtitle = "Intense 2-lap sprint with aggressive AI opponents!",
                    color = Color(0xFFFF5722),
                    isSelected = viewModel.selectedGameMode == GameMode.SPRINT,
                    testTag = "sprint_mode_button"
                ) {
                    viewModel.selectedGameMode = GameMode.SPRINT
                }
                
                GameModeButton(
                    title = "QUALIFYING SESSION",
                    subtitle = "One hot-lap with DRS. Aim for pole position!",
                    color = SpeedYellow,
                    isSelected = viewModel.selectedGameMode == GameMode.QUALIFYING,
                    testTag = "qualifying_mode_button"
                ) {
                    viewModel.selectedGameMode = GameMode.QUALIFYING
                }
                
                GameModeButton(
                    title = "FREE PRACTICE",
                    subtitle = "Test different tyre compounds and learn the tracks",
                    color = ErsTeal,
                    isSelected = viewModel.selectedGameMode == GameMode.PRACTICE,
                    testTag = "practice_mode_button"
                ) {
                    viewModel.selectedGameMode = GameMode.PRACTICE
                }
            }

            // Bottom Navigation Actions
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Car/Upgrades button
                Button(
                    onClick = { onNavigate(AppScreen.CAR_SELECTION) },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .testTag("garage_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = CarbonCard),
                    shape = CutCornerShape(8.dp),
                    border = BorderStroke(1.dp, Color(0x30E3E3EC))
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Garage",
                        tint = SpeedYellow
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "GARAGE & UPGRADES",
                        color = SoftWhite,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Race/Start button
                Button(
                    onClick = { onNavigate(AppScreen.TRACK_SELECTION) },
                    modifier = Modifier
                        .weight(1.2f)
                        .height(56.dp)
                        .testTag("next_screen_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = FormulaRed),
                    shape = CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Race",
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "SELECT TRACK",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }
    }
}

@Composable
fun GameModeButton(
    title: String,
    subtitle: String,
    color: Color,
    isSelected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val borderAlpha by animateFloatAsState(
        targetValue = if (isSelected) 1.0f else 0.2f,
        animationSpec = tween(300),
        label = "borderAlpha"
    )
    val scaleFactor by animateFloatAsState(
        targetValue = if (isSelected) 1.02f else 1.0f,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "scale"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(84.dp)
            .clip(CutCornerShape(8.dp))
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) color else color.copy(alpha = 0.25f),
                shape = CutCornerShape(8.dp)
            )
            .clickable { onClick() }
            .testTag(testTag),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) CarbonCard else Color(0xFF101018)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Visual indicator colored pill
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(color, RoundedCornerShape(3.dp))
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    color = TextGray,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            
            // Selection indicator circle
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .border(
                        width = 2.dp,
                        color = if (isSelected) color else Color(0x30FFFFFF),
                        shape = RoundedCornerShape(10.dp)
                    )
                    .background(
                        if (isSelected) color else Color.Transparent,
                        shape = RoundedCornerShape(10.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(Color.White, RoundedCornerShape(4.dp))
                    )
                }
            }
        }
    }
}
