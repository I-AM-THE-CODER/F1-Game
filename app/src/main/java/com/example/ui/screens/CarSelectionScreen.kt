package com.example.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AppScreen
import com.example.ui.GameViewModel
import com.example.ui.theme.*

@Composable
fun CarSelectionScreen(
    viewModel: GameViewModel,
    onNavigate: (AppScreen) -> Unit
) {
    val profile by viewModel.playerProfile.collectAsState()
    
    // Select the current car index
    val teams = viewModel.teams
    var currentTeamIdx by remember(profile.selectedCarId) {
        val idx = teams.indexOfFirst { it.id == profile.selectedCarId }
        mutableStateOf(if (idx != -1) idx else 0)
    }
    
    val selectedTeam = teams[currentTeamIdx]
    
    // Check if player has selected the current highlighted car
    val isCarActive = selectedTeam.id == profile.selectedCarId

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CarbonDark)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Top Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 32.dp, bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = { onNavigate(AppScreen.MAIN_MENU) },
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(CarbonCard)
                    .testTag("back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = SoftWhite
                )
            }
            
            Text(
                text = "GARAGE & R&D",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp,
                fontStyle = FontStyle.Italic
            )
            
            // Credits Display
            Row(
                modifier = Modifier
                    .clip(CutCornerShape(topStart = 4.dp, bottomEnd = 4.dp))
                    .background(Color(0xFF222510))
                    .border(1.dp, SpeedYellow, CutCornerShape(topStart = 4.dp, bottomEnd = 4.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "CR ",
                    color = SpeedYellow,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = "${profile.credits}",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Car/Team Showcase Carousel
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            colors = CardDefaults.cardColors(containerColor = CarbonCard),
            shape = CutCornerShape(12.dp),
            border = BorderStroke(1.dp, Color(0x15FFFFFF))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Team Title Selector Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            currentTeamIdx = (currentTeamIdx - 1 + teams.size) % teams.size
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowLeft,
                            contentDescription = "Prev Team",
                            tint = SoftWhite,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    
                    Text(
                        text = selectedTeam.name.uppercase(),
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                    
                    IconButton(
                        onClick = {
                            currentTeamIdx = (currentTeamIdx + 1) % teams.size
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowRight,
                            contentDescription = "Next Team",
                            tint = SoftWhite,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
                
                Text(
                    text = selectedTeam.description,
                    color = TextGray,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )

                // 2D Vector F1 Car Graphic Render!
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val color = Color(android.graphics.Color.parseColor(selectedTeam.colorHex))
                        
                        // Draw shadow
                        drawOval(
                            color = Color(0x50000000),
                            topLeft = Offset(cx - 120f, cy + 15f),
                            size = androidx.compose.ui.geometry.Size(240f, 20f)
                        )
                        
                        // Draw F1 Front Wing
                        val frontWing = Path().apply {
                            moveTo(cx + 80f, cy - 25f)
                            lineTo(cx + 110f, cy - 20f)
                            lineTo(cx + 110f, cy + 20f)
                            lineTo(cx + 80f, cy + 25f)
                            close()
                        }
                        drawPath(frontWing, color = Color.DarkGray)
                        
                        // Main Chassis Body
                        val body = Path().apply {
                            moveTo(cx - 100f, cy - 12f)
                            lineTo(cx + 80f, cy - 8f)
                            lineTo(cx + 90f, cy)
                            lineTo(cx + 80f, cy + 8f)
                            lineTo(cx - 100f, cy + 12f)
                            close()
                        }
                        drawPath(body, color = color)
                        
                        // Cockpit Halo
                        drawOval(
                            color = Color.Black,
                            topLeft = Offset(cx - 15f, cy - 7f),
                            size = androidx.compose.ui.geometry.Size(30f, 14f)
                        )
                        
                        // Rear Wing
                        val rearWing = Path().apply {
                            moveTo(cx - 110f, cy - 30f)
                            lineTo(cx - 85f, cy - 30f)
                            lineTo(cx - 85f, cy + 30f)
                            lineTo(cx - 110f, cy + 30f)
                            close()
                        }
                        drawPath(rearWing, color = color)
                        
                        // 4 Slick racing tyres!
                        val tyreW = 28f
                        val tyreH = 18f
                        // Front left
                        drawRoundRect(
                            color = Color(0xFF1E1E1F),
                            topLeft = Offset(cx + 55f, cy - 40f),
                            size = androidx.compose.ui.geometry.Size(tyreW, tyreH),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f)
                        )
                        // Front right
                        drawRoundRect(
                            color = Color(0xFF1E1E1F),
                            topLeft = Offset(cx + 55f, cy + 22f),
                            size = androidx.compose.ui.geometry.Size(tyreW, tyreH),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f)
                        )
                        // Rear left
                        drawRoundRect(
                            color = Color(0xFF151516),
                            topLeft = Offset(cx - 80f, cy - 45f),
                            size = androidx.compose.ui.geometry.Size(tyreW * 1.15f, tyreH * 1.15f),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f)
                        )
                        // Rear right
                        drawRoundRect(
                            color = Color(0xFF151516),
                            topLeft = Offset(cx - 80f, cy + 26f),
                            size = androidx.compose.ui.geometry.Size(tyreW * 1.15f, tyreH * 1.15f),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f)
                        )
                    }
                }

                // Team Stats Radar sliders
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatBar(name = "SPD", value = selectedTeam.speedRating, color = FormulaRed, modifier = Modifier.weight(1f))
                    StatBar(name = "HND", value = selectedTeam.handlingRating, color = SpeedYellow, modifier = Modifier.weight(1f))
                    StatBar(name = "AER", value = selectedTeam.aeroRating, color = ErsTeal, modifier = Modifier.weight(1f))
                }
                
                Spacer(modifier = Modifier.height(16.dp))

                // Contract Transfer Requirements Panel
                if (!isCarActive) {
                    val playerLevel = 1 + (profile.driverXp / 1000)
                    val creditCheck = profile.credits >= selectedTeam.transferPrice
                    val levelCheck = playerLevel >= selectedTeam.minLevel

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF14141E))
                            .border(1.dp, Color(0x10FFFFFF), RoundedCornerShape(6.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "CONTRACT REQUIREMENTS",
                            color = SoftWhite,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "Transfer Price", color = TextGray, fontSize = 11.sp)
                            Text(
                                text = "CR ${selectedTeam.transferPrice}",
                                color = if (creditCheck) ErsTeal else FormulaRed,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "Min License Class", color = TextGray, fontSize = 11.sp)
                            Text(
                                text = "Class L${selectedTeam.minLevel} (Your Class: L$playerLevel)",
                                color = if (levelCheck) ErsTeal else FormulaRed,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        
                        viewModel.transferErrorText?.let { err ->
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = err,
                                color = FormulaRed,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // Select Team Button
                Button(
                    onClick = { viewModel.selectCar(selectedTeam.id) },
                    enabled = !isCarActive,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isCarActive) Color.DarkGray else FormulaRed,
                        disabledContainerColor = Color(0x30E10600)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("select_car_button"),
                    shape = CutCornerShape(8.dp)
                ) {
                    Text(
                        text = if (isCarActive) "CURRENT CONTRACT ACTIVE" else "SIGN CONTRACT WITH TEAM",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isCarActive) TextGray else Color.White
                    )
                }
            }
        }

        // Upgrades / Tech Tree Section
        Text(
            text = "CAR RESEARCH & DEVELOPMENT",
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Black,
            fontStyle = FontStyle.Italic,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
        )

        // 4 Upgrade Items
        UpgradeItem(
            name = "V6 Hybrid Power Unit",
            type = "engine",
            level = profile.engineUpgradeLevel,
            description = "Increases engine horsepower, unlocking higher top speeds on straights.",
            viewModel = viewModel
        )
        UpgradeItem(
            name = "Aerodynamic Floor & Wings",
            type = "aero",
            level = profile.aeroUpgradeLevel,
            description = "Adds downforce proportional to speed, vastly improving high-speed cornering.",
            viewModel = viewModel
        )
        UpgradeItem(
            name = "Carbon-Ceramic Brake Pads",
            type = "brakes",
            level = profile.brakesUpgradeLevel,
            description = "Boosts braking torque, allowing you to brake significantly later into corners.",
            viewModel = viewModel
        )
        UpgradeItem(
            name = "ERS Battery Pack Efficiency",
            type = "ers",
            level = profile.ersUpgradeLevel,
            description = "Increases kinetic energy storage, giving you a longer electric boost.",
            viewModel = viewModel
        )

        // F1 Clash Crate Card Pack Store Banner
        Text(
            text = "R&D COMPONENT SHOP",
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Black,
            fontStyle = FontStyle.Italic,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(top = 24.dp, bottom = 8.dp)
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF15191C)),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, SpeedYellow.copy(alpha = 0.3f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "📦",
                        fontSize = 32.sp,
                        modifier = Modifier.padding(end = 12.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "R&D LEGENDARY CRATE",
                            color = SpeedYellow,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            fontStyle = FontStyle.Italic
                        )
                        Text(
                            text = "Contains 5 to 15 cards for EVERY component type to fast-track your upgrades!",
                            color = SoftWhite,
                            fontSize = 11.sp,
                            lineHeight = 14.sp,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { viewModel.buyCratePack() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE1B12C)),
                    shape = CutCornerShape(4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .testTag("buy_crate_button")
                ) {
                    Text(
                        text = "BUY CRATE PACK  •  CR 2500",
                        color = Color.Black,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                }
            }
        }

        // Crate Unboxing Visual Overlay Modal
        val openCrateRewards = viewModel.openedCrateReward
        if (openCrateRewards != null) {
            AlertDialog(
                onDismissRequest = { viewModel.dismissCrateReward() },
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "🎁 CRATE UNBOXED! 🎁",
                            color = SpeedYellow,
                            fontWeight = FontWeight.Black,
                            fontStyle = FontStyle.Italic,
                            fontSize = 20.sp,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Blueprints successfully registered to garage",
                            color = TextGray,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        openCrateRewards.forEach { (type, reward) ->
                            val (title, color) = when (type) {
                                "engine" -> Pair("Engine Blueprints", SpeedYellow)
                                "aero" -> Pair("Aero Blueprints", FormulaRed)
                                "brakes" -> Pair("Brakes Blueprints", Color(0xFF00E676))
                                else -> Pair("ERS Blueprints", ErsTeal)
                            }
                            
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = CarbonDark),
                                border = BorderStroke(1.dp, color.copy(alpha = 0.5f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(color)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = title,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                    }
                                    
                                    Text(
                                        text = "+$reward",
                                        color = color,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 16.sp
                                    )
                                }
                            }
                        }
                    }
                },
                containerColor = CarbonCard,
                confirmButton = {
                    Button(
                        onClick = { viewModel.dismissCrateReward() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E5D2F)),
                        shape = CutCornerShape(4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("REDEEM ALL", color = Color.White, fontWeight = FontWeight.Black)
                    }
                }
            )
        }

        // Reset Career Progress Section
        var showResetConfirm by remember { mutableStateOf(false) }
        
        if (showResetConfirm) {
            AlertDialog(
                onDismissRequest = { showResetConfirm = false },
                title = {
                    Text(
                        text = "RESET ALL PROGRESS?",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        fontSize = 18.sp
                    )
                },
                text = {
                    Text(
                        text = "This will permanently wipe all your earned credits, active car contract, performance upgrades, and track lap records. This action cannot be undone.",
                        color = TextGray,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                },
                containerColor = CarbonCard,
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.resetGame()
                            showResetConfirm = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = FormulaRed),
                        shape = CutCornerShape(4.dp)
                    ) {
                        Text("YES, WIPE EVERYTHING", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showResetConfirm = false }) {
                        Text("CANCEL", color = SoftWhite, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        HorizontalDivider(color = Color(0x15FFFFFF), thickness = 1.dp)
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = { showResetConfirm = true },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("reset_progress_button"),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = FormulaRed),
            border = BorderStroke(1.dp, FormulaRed.copy(alpha = 0.5f)),
            shape = CutCornerShape(4.dp)
        ) {
            Text(
                text = "RESET CAREER PROGRESS",
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp
            )
        }
        
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun StatBar(name: String, value: Float, color: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = name, color = TextGray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text(text = "${value.toInt()}", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(4.dp))
        // Progress track
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(Color(0xFF22222E))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(value / 100f)
                    .fillMaxHeight()
                    .background(color)
            )
        }
    }
}

@Composable
fun UpgradeItem(
    name: String,
    type: String,
    level: Int,
    description: String,
    viewModel: GameViewModel
) {
    val profile by viewModel.playerProfile.collectAsState()
    val maxLevel = 10
    
    val currentCards = viewModel.getCardsForType(profile, type)
    val reqCards = viewModel.getRequiredCards(level)
    val cost = viewModel.getUpgradeCost(level)
    
    val canUpgrade = level < maxLevel && currentCards >= reqCards && profile.credits >= cost
    val isUpgradeReady = level < maxLevel && currentCards >= reqCards

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = CarbonCard),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(
            1.dp, 
            if (isUpgradeReady) SpeedYellow.copy(alpha = 0.5f) else Color(0x10FFFFFF)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = name,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFF2E2E3C))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "LVL $level",
                            color = SpeedYellow,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }

                Text(
                    text = description,
                    color = TextGray,
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    modifier = Modifier.padding(vertical = 4.dp)
                )

                Spacer(modifier = Modifier.height(4.dp))

                // F1 Clash Style Card Progress Bar
                if (level < maxLevel) {
                    val progressFraction = (currentCards.toFloat() / reqCards.toFloat()).coerceIn(0f, 1f)
                    val progressColor = if (isUpgradeReady) Color(0xFF00E676) else Color(0xFF00B0FF)
                    
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isUpgradeReady) "UPGRADE READY!" else "COLLECTING BLUEPRINTS",
                                color = if (isUpgradeReady) Color(0xFF00E676) else TextGray,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                text = "$currentCards / $reqCards",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(4.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFF1E1E28))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(progressFraction)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(progressColor)
                            )
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFF1E2F23))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("MAXIMUM RESEARCH REACHED", color = ErsTeal, fontSize = 9.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            // Purchase/Upgrade Action (F1 Clash Style)
            if (level < maxLevel) {
                Button(
                    onClick = { viewModel.buyUpgrade(type) },
                    enabled = canUpgrade,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (canUpgrade) Color(0xFF1E5D2F) else Color(0xFF2E2E3C),
                        disabledContainerColor = Color(0xFF23232E)
                    ),
                    shape = CutCornerShape(4.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("upgrade_button_${type}")
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (currentCards < reqCards) "CARDS REQ." else "UPGRADE", 
                            fontSize = 9.sp, 
                            fontWeight = FontWeight.Bold, 
                            color = if (canUpgrade) Color.White else TextGray
                        )
                        Text(
                            text = "CR $cost", 
                            fontSize = 10.sp, 
                            fontWeight = FontWeight.Black, 
                            color = if (canUpgrade) SpeedYellow else TextGray.copy(alpha = 0.5f)
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .clip(CutCornerShape(4.dp))
                        .background(Color(0xFF1E2F23))
                        .border(1.dp, ErsTeal, CutCornerShape(4.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text("MAXED", color = ErsTeal, fontSize = 10.sp, fontWeight = FontWeight.Black)
                }
            }
        }
    }
}
