package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.GameMode
import com.example.domain.TrackGenerator
import com.example.ui.AppScreen
import com.example.ui.GameViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChampionshipStandingsScreen(
    viewModel: GameViewModel,
    onNavigate: (AppScreen) -> Unit
) {
    val profile by viewModel.playerProfile.collectAsState()
    val standings by viewModel.driverStandings.collectAsState()
    
    var selectedTab by remember { mutableStateOf(0) }
    val tabTitles = listOf("CHAMPIONSHIP", "MY ACCOUNT", "SEASON MODE")
    
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CarbonDark)
    ) {
        // Safe drawing top padding
        Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.safeDrawing))

        // Top Toolbar Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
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
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column {
                Text(
                    text = "DRIVERS HUB",
                    color = FormulaRed,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.5.sp
                )
                Text(
                    text = "CHAMPIONSHIP & ACCOUNT",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic
                )
            }
        }

        // Animated Tab Selector Strip
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color(0xFF14141E),
            contentColor = FormulaRed,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = FormulaRed,
                    height = 3.dp
                )
            },
            divider = { HorizontalDivider(color = Color(0x15FFFFFF)) }
        ) {
            tabTitles.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("hub_tab_$index"),
                    text = {
                        Text(
                            text = title,
                            fontSize = 12.sp,
                            fontWeight = if (selectedTab == index) FontWeight.Black else FontWeight.Bold,
                            color = if (selectedTab == index) Color.White else TextGray
                        )
                    }
                )
            }
        }

        // Tab Content Frame
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (selectedTab) {
                0 -> StandingsTab(standings, profile.driverName, viewModel)
                1 -> AccountTab(profile, viewModel)
                2 -> SeasonTab(viewModel, onNavigate)
            }
        }
    }
}

@Composable
fun StandingsTab(
    standings: List<com.example.data.DriverStanding>,
    playerDriverName: String,
    viewModel: GameViewModel
) {
    if (standings.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = FormulaRed)
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "STANDINGS LEADERBOARD",
                color = SoftWhite,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Season scoring info",
                    tint = TextGray,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "F1 Scoring (25, 18, 15, 12, 10...)",
                    color = TextGray,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            itemsIndexed(standings) { index, standing ->
                val isPlayer = standing.driverName == playerDriverName
                val team = viewModel.teams.find { it.id == standing.teamId }
                val teamColorHex = team?.colorHex ?: "#FFFFFF"
                val teamColor = Color(android.graphics.Color.parseColor(teamColorHex))

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("standing_item_$index"),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isPlayer) Color(0x22E10600) else CarbonCard
                    ),
                    shape = CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isPlayer) FormulaRed else Color(0x15FFFFFF)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Rank Number
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(
                                        when (index) {
                                            0 -> GoldWinner
                                            1 -> Color(0xFFC0C0C0) // Silver
                                            2 -> Color(0xFFCD7F32) // Bronze
                                            else -> Color(0xFF20202F)
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${index + 1}",
                                    color = if (index < 3) Color.Black else Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                            
                            Spacer(modifier = Modifier.width(12.dp))
                            
                            // Team Color Strip
                            Box(
                                modifier = Modifier
                                    .width(6.dp)
                                    .height(20.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(teamColor)
                            )
                            
                            Spacer(modifier = Modifier.width(12.dp))
                            
                            Column {
                                Text(
                                    text = if (isPlayer) "${standing.driverName} (YOU)" else standing.driverName,
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = if (isPlayer) FontWeight.Black else FontWeight.Bold
                                )
                                Text(
                                    text = team?.name ?: "Unknown Team",
                                    color = TextGray,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        // Points Badge
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${standing.points}",
                                color = if (isPlayer) SpeedYellow else Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Italic
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "PTS",
                                color = TextGray,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AccountTab(
    profile: com.example.data.PlayerProfile,
    viewModel: GameViewModel
) {
    var editNameState by remember(profile.driverName) { mutableStateOf(profile.driverName) }
    var showSavedMessage by remember { mutableStateOf(false) }
    
    val driverLevel = 1 + (profile.driverXp / 1000)
    val nextLevelXp = driverLevel * 1000
    val prevLevelXp = (driverLevel - 1) * 1000
    val currentLevelProgress = profile.driverXp - prevLevelXp
    val progressPct = currentLevelProgress.toFloat() / 1000f

    val titleClass = when (driverLevel) {
        1 -> "ROOKIE DRIVER"
        2 -> "AMATEUR RACER"
        3 -> "PRO CLUB RACER"
        4 -> "FORMULA CONTENDER"
        5 -> "GRAND PRIX PROFESSIONAL"
        6 -> "ELITE CHAMPION"
        7 -> "WORLD CONQUEROR"
        else -> "FORMULA HALL OF FAMER"
    }
    
    val licenseBadgeColor = when (driverLevel) {
        1 -> Color(0xFF8B8B8B)
        2 -> Color(0xFFCD7F32)
        3 -> Color(0xFFC0C0C0)
        4 -> SpeedYellow
        5 -> ErsTeal
        6 -> Color(0xFFFF4500)
        7 -> FormulaRed
        else -> GoldWinner
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // License Class Header Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CarbonCard),
            shape = CutCornerShape(8.dp),
            border = BorderStroke(1.dp, licenseBadgeColor.copy(alpha = 0.35f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "F1 DRIVER LICENSE",
                            color = licenseBadgeColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.5.sp
                        )
                        Text(
                            text = titleClass,
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            fontStyle = FontStyle.Italic
                        )
                    }
                    
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(licenseBadgeColor)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "CLASS L${driverLevel}",
                            color = Color.Black,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "DRIVER EXP: ${profile.driverXp} XP",
                        color = SoftWhite,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "NEXT CLASS: $nextLevelXp XP",
                        color = TextGray,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                
                Spacer(modifier = Modifier.height(6.dp))
                
                // Progress Bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFF22222E))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progressPct)
                            .fillMaxHeight()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(licenseBadgeColor, licenseBadgeColor.copy(alpha = 0.5f))
                                )
                            )
                    )
                }
            }
        }

        // Stats Card Grid
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CarbonCard),
            shape = CutCornerShape(8.dp),
            border = BorderStroke(1.dp, Color(0x15FFFFFF))
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "CAREER STATISTICS",
                    color = SoftWhite,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatBox(label = "RACES", value = "${profile.racesCompleted}", icon = Icons.Default.PlayArrow, color = FormulaRed, modifier = Modifier.weight(1f))
                    StatBox(label = "WINS", value = "${profile.wins}", icon = Icons.Default.Star, color = GoldWinner, modifier = Modifier.weight(1f))
                    StatBox(label = "PODIUMS", value = "${profile.podiums}", icon = Icons.Default.ThumbUp, color = ErsTeal, modifier = Modifier.weight(1f))
                }
            }
        }

        // Profile Personalization section
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CarbonCard),
            shape = CutCornerShape(8.dp),
            border = BorderStroke(1.dp, Color(0x15FFFFFF))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "EDIT DRIVER ACCOUNT NAME",
                    color = SoftWhite,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                
                OutlinedTextField(
                    value = editNameState,
                    onValueChange = { editNameState = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("driver_name_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = FormulaRed,
                        unfocusedBorderColor = Color(0x35FFFFFF),
                        focusedLabelColor = FormulaRed,
                        cursorColor = FormulaRed,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    maxLines = 1,
                    placeholder = { Text("Driver Name") }
                )
                
                Button(
                    onClick = {
                        viewModel.updateDriverName(editNameState)
                        showSavedMessage = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .testTag("save_name_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = FormulaRed),
                    shape = CutCornerShape(4.dp)
                ) {
                    Text("SAVE PROFILE NAME", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }

                AnimatedVisibility(
                    visible = showSavedMessage,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Text(
                        text = "Profile name successfully saved & updated!",
                        color = ErsTeal,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    LaunchedEffect(showSavedMessage) {
                        if (showSavedMessage) {
                            kotlinx.coroutines.delay(3000)
                            showSavedMessage = false
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SeasonTab(
    viewModel: GameViewModel,
    onNavigate: (AppScreen) -> Unit
) {
    val tracks = remember { TrackGenerator.getAvailableTracks() }
    val round = viewModel.activeSeasonRound
    val isSeason = viewModel.isSeasonActive

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Season Status Banner Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = if (isSeason) Color(0xFF0F1E24) else Color(0xFF1E1010)
            ),
            shape = CutCornerShape(8.dp),
            border = BorderStroke(1.dp, if (isSeason) ErsTeal.copy(alpha = 0.5f) else FormulaRed.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (isSeason) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Season Active",
                        tint = ErsTeal,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "CHAMPIONSHIP SEASON IN PROGRESS",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic
                    )
                    Text(
                        text = "Round $round of 6 - Up next: ${tracks[round - 1].name}",
                        color = ErsTeal,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Button(
                        onClick = {
                            viewModel.selectTrack(tracks[round - 1])
                            viewModel.selectedGameMode = GameMode.RACE
                            onNavigate(AppScreen.PLAYING)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("continue_season_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = ErsTeal),
                        shape = CutCornerShape(4.dp)
                    ) {
                        Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Continue", tint = Color.Black)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "LAUNCH ROUND $round: ${tracks[round - 1].name.uppercase()}",
                            color = Color.Black,
                            fontWeight = FontWeight.Black,
                            fontSize = 11.sp
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    OutlinedButton(
                        onClick = {
                            // Abandon Season resets season progression and driver points back to zero
                            viewModel.isSeasonActive = false
                            viewModel.activeSeasonRound = 1
                            viewModel.initializeStandings()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("abandon_season_button"),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = FormulaRed),
                        border = BorderStroke(1.dp, FormulaRed.copy(alpha = 0.4f)),
                        shape = CutCornerShape(4.dp)
                    ) {
                        Text(
                            text = "ABANDON SEASON PROGRESS",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                } else {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "No Season",
                        tint = FormulaRed,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "NO ACTIVE SEASON",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic
                    )
                    Text(
                        text = "Start a 6-race authentic season championship across Monza, Monaco, Spa, and more! Earn cumulative points, championship glory, and a big CR 25,000 winner bonus!",
                        color = TextGray,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Button(
                        onClick = {
                            // Start new season
                            viewModel.isSeasonActive = true
                            viewModel.activeSeasonRound = 1
                            viewModel.initializeStandings()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("start_season_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = FormulaRed),
                        shape = CutCornerShape(4.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Start", tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "START NEW F1 CHAMPIONSHIP SEASON",
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        // Season Schedule Tracks List
        Text(
            text = "CHAMPIONSHIP CIRCUIT SCHEDULE",
            color = SoftWhite,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
        
        tracks.forEachIndexed { idx, track ->
            val isCurrent = isSeason && (idx + 1 == round)
            val isCompleted = isSeason && (idx + 1 < round)
            
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (isCurrent) Color(0x1500A3E0) else CarbonCard
                ),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isCurrent) ErsTeal else Color(0x05FFFFFF)
                )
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
                                .size(24.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (isCurrent) ErsTeal else if (isCompleted) Color(0xFF1E2E20) else Color(0xFF23232C)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isCompleted) {
                                Icon(imageVector = Icons.Default.Check, contentDescription = "Completed", tint = Color(0xFF4CAF50), modifier = Modifier.size(14.dp))
                            } else {
                                Text(
                                    text = "${idx + 1}",
                                    color = if (isCurrent) Color.Black else Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.width(12.dp))
                        
                        Column {
                            Text(
                                text = track.name.uppercase(),
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                text = "${track.lengthMeters}m | Difficulty: ${track.difficulty}",
                                color = TextGray,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                    
                    if (isCurrent) {
                        Text(
                            text = "ACTIVE ROUND",
                            color = ErsTeal,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.5.sp
                        )
                    } else if (isCompleted) {
                        Text(
                            text = "COMPLETED",
                            color = Color(0xFF4CAF50),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Text(
                            text = "SCHEDULED",
                            color = TextGray,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StatBox(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color(0xFF14141E)),
        border = BorderStroke(1.dp, Color(0x05FFFFFF))
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = color,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                text = label,
                color = TextGray,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
