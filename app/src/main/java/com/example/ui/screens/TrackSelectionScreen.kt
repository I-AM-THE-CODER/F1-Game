package com.example.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.Track
import com.example.domain.TrackGenerator
import com.example.domain.TyreCompound
import com.example.domain.Weather
import com.example.ui.AppScreen
import com.example.ui.GameViewModel
import com.example.ui.theme.*

@Composable
fun TrackSelectionScreen(
    viewModel: GameViewModel,
    onNavigate: (AppScreen) -> Unit
) {
    val tracks = TrackGenerator.getAvailableTracks()
    var selectedIdx by remember { mutableStateOf(0) }
    val track = tracks[selectedIdx]
    
    // Read personal best lap records from Room database
    val lapRecords by viewModel.bestLapRecords.collectAsState()
    val personalRecord = lapRecords.firstOrNull { it.trackId == track.id }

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
                .padding(top = 32.dp, bottom = 12.dp),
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
            
            Text(
                text = "CHOOSE CIRCUIT",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp,
                fontStyle = FontStyle.Italic
            )
        }

        // Track Carousel Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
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
                // Header Selector Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            selectedIdx = (selectedIdx - 1 + tracks.size) % tracks.size
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowLeft,
                            contentDescription = "Prev Track",
                            tint = SoftWhite,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = getTrackFlag(track.id),
                            fontSize = 22.sp,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text(
                            text = track.name.uppercase(),
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            fontStyle = FontStyle.Italic,
                            textAlign = TextAlign.Center
                        )
                    }
                    
                    IconButton(
                        onClick = {
                            selectedIdx = (selectedIdx + 1) % tracks.size
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowRight,
                            contentDescription = "Next Track",
                            tint = SoftWhite,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
                
                val isSprintVenue = track.id in listOf("spa", "redbullring", "interlagos")
                if (isSprintVenue) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Box(
                        modifier = Modifier
                            .clip(CutCornerShape(4.dp))
                            .background(Color(0xFFFF5722).copy(alpha = 0.15f))
                            .border(1.dp, Color(0xFFFF5722), CutCornerShape(4.dp))
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Sprint Weekend",
                                tint = Color(0xFFFF5722),
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "OFFICIAL F1 SPRINT VENUE",
                                color = Color(0xFFFF5722),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                }
                
                Text(
                    text = track.description,
                    color = TextGray,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )

                // Render dynamic track outline onto Canvas!
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val waypoints = track.waypoints
                        if (waypoints.isNotEmpty()) {
                            // Scale/fit track points into Canvas viewport automatically
                            var minX = Float.MAX_VALUE
                            var maxX = Float.MIN_VALUE
                            var minY = Float.MAX_VALUE
                            var maxY = Float.MIN_VALUE
                            
                            waypoints.forEach { wp ->
                                if (wp.x < minX) minX = wp.x
                                if (wp.x > maxX) maxX = wp.x
                                if (wp.y < minY) minY = wp.y
                                if (wp.y > maxY) maxY = wp.y
                            }
                            
                            val tWidth = maxX - minX
                            val tHeight = maxY - minY
                            
                            val padding = 30f
                            val scaleX = (size.width - padding * 2) / tWidth
                            val scaleY = (size.height - padding * 2) / tHeight
                            val scale = minOf(scaleX, scaleY)
                            
                            val offsetX = (size.width - tWidth * scale) / 2f - minX * scale
                            val offsetY = (size.height - tHeight * scale) / 2f - minY * scale
                            
                            val trackPath = Path()
                            val startPt = waypoints[0]
                            trackPath.moveTo(startPt.x * scale + offsetX, startPt.y * scale + offsetY)
                            
                            for (i in 1 until waypoints.size) {
                                val pt = waypoints[i]
                                trackPath.lineTo(pt.x * scale + offsetX, pt.y * scale + offsetY)
                            }
                            trackPath.close()
                            
                            // Draw a soft drop shadow under the circuit outline for elevation depth
                            drawPath(
                                path = trackPath,
                                color = Color.Black.copy(alpha = 0.5f),
                                style = androidx.compose.ui.graphics.drawscope.Stroke(
                                    width = 22f,
                                    cap = androidx.compose.ui.graphics.StrokeCap.Round,
                                    join = androidx.compose.ui.graphics.StrokeJoin.Round
                                )
                            )
                            // Draw nice thick racing circuit path outline
                            drawPath(
                                path = trackPath,
                                color = AsphaltGray,
                                style = androidx.compose.ui.graphics.drawscope.Stroke(
                                    width = 14f,
                                    cap = androidx.compose.ui.graphics.StrokeCap.Round,
                                    join = androidx.compose.ui.graphics.StrokeJoin.Round
                                )
                            )
                            // Elegant inner color line matching track origin
                            drawPath(
                                path = trackPath,
                                color = getTrackCountryColor(track.id),
                                style = androidx.compose.ui.graphics.drawscope.Stroke(
                                    width = 3.5f,
                                    cap = androidx.compose.ui.graphics.StrokeCap.Round,
                                    join = androidx.compose.ui.graphics.StrokeJoin.Round
                                )
                            )
                            
                            // Draw Start/Finish grid indicator
                            val startX = startPt.x * scale + offsetX
                            val startY = startPt.y * scale + offsetY
                            drawCircle(
                                color = SpeedYellow,
                                radius = 8f,
                                center = Offset(startX, startY)
                            )
                        }
                    }
                }

                // Track Telemetry details (Length, difficulty, records)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    TrackDetailItem("LENGTH", "${track.lengthMeters} m", modifier = Modifier.weight(1f))
                    TrackDetailItem("DIFFICULTY", track.difficulty, color = if (track.difficulty == "Expert") FormulaRed else ErsTeal, modifier = Modifier.weight(1f))
                    TrackDetailItem("LAP RECORD", formatTime(track.recordTime), modifier = Modifier.weight(1.2f))
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Personal Best timing display
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF141A16))
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "PERSONAL BEST LAP RECORD",
                        color = TextGray,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (personalRecord != null) formatTime(personalRecord.bestLapTimeMillis) else "NO RECORD",
                        color = if (personalRecord != null) ErsTeal else SoftWhite,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic
                    )
                }
            }
        }

        // RACE STRATEGY PANEL (Weather, Tyre Choices)
        Text(
            text = "RACE STRATEGY",
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Black,
            fontStyle = FontStyle.Italic,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
        )

        // Weather choice Segment
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CarbonCard),
            shape = RoundedCornerShape(8.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(text = "SESSION WEATHER FORECAST", color = SoftWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WeatherOption("DRY", Weather.DRY, viewModel.selectedWeather == Weather.DRY, modifier = Modifier.weight(1f)) {
                        viewModel.selectedWeather = Weather.DRY
                    }
                    WeatherOption("RAIN", Weather.RAIN, viewModel.selectedWeather == Weather.RAIN, modifier = Modifier.weight(1f)) {
                        viewModel.selectedWeather = Weather.RAIN
                    }
                    WeatherOption("DYNAMIC", Weather.DYNAMIC, viewModel.selectedWeather == Weather.DYNAMIC, modifier = Modifier.weight(1f)) {
                        viewModel.selectedWeather = Weather.DYNAMIC
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Tyre choice Segment
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CarbonCard),
            shape = RoundedCornerShape(8.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(text = "TYRE COMPOUND STRATEGY", color = SoftWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TyreOption("SOFT", TyreCompound.SOFT, viewModel.selectedTyreCompound == TyreCompound.SOFT, modifier = Modifier.weight(1f)) {
                        viewModel.selectedTyreCompound = TyreCompound.SOFT
                    }
                    TyreOption("MEDIUM", TyreCompound.MEDIUM, viewModel.selectedTyreCompound == TyreCompound.MEDIUM, modifier = Modifier.weight(1f)) {
                        viewModel.selectedTyreCompound = TyreCompound.MEDIUM
                    }
                    TyreOption("HARD", TyreCompound.HARD, viewModel.selectedTyreCompound == TyreCompound.HARD, modifier = Modifier.weight(1f)) {
                        viewModel.selectedTyreCompound = TyreCompound.HARD
                    }
                    TyreOption("WET", TyreCompound.WET, viewModel.selectedTyreCompound == TyreCompound.WET, modifier = Modifier.weight(1f)) {
                        viewModel.selectedTyreCompound = TyreCompound.WET
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Start Race Button!
        Button(
            onClick = {
                viewModel.selectTrack(track)
                onNavigate(AppScreen.PLAYING)
            },
            colors = ButtonDefaults.buttonColors(containerColor = FormulaRed),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("start_game_button"),
            shape = CutCornerShape(8.dp)
        ) {
            Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Start", tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "START SESSION",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic
            )
        }
    }
}

@Composable
fun TrackDetailItem(label: String, value: String, color: Color = Color.White, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = label, color = TextGray, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = value, color = color, fontSize = 13.sp, fontWeight = FontWeight.Black, fontStyle = FontStyle.Italic)
    }
}

@Composable
fun WeatherOption(
    name: String,
    weather: Weather,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (isSelected) FormulaRed else AsphaltGray)
            .border(1.dp, if (isSelected) FormulaRed else Color.Transparent, RoundedCornerShape(6.dp))
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = name,
            color = if (isSelected) Color.White else SoftWhite,
            fontSize = 11.sp,
            fontWeight = FontWeight.Black
        )
    }
}

@Composable
fun TyreOption(
    name: String,
    compound: TyreCompound,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val tireColor = Color(android.graphics.Color.parseColor(compound.colorHex))
    
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (isSelected) CarbonDark else AsphaltGray)
            .border(2.dp, if (isSelected) tireColor else Color.Transparent, RoundedCornerShape(6.dp))
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = name,
                color = if (isSelected) Color.White else SoftWhite,
                fontSize = 11.sp,
                fontWeight = FontWeight.Black
            )
            Spacer(modifier = Modifier.height(4.dp))
            // Colorful tire compound dot
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(tireColor, RoundedCornerShape(4.dp))
            )
        }
    }
}

fun formatTime(timeMillis: Long): String {
    if (timeMillis == 0L || timeMillis == Long.MAX_VALUE) return "--:--.---"
    val mins = timeMillis / 60000
    val secs = (timeMillis % 60000) / 1000
    val millis = timeMillis % 1000
    return String.format("%02d:%02d.%03d", mins, secs, millis)
}

fun getTrackFlag(trackId: String): String {
    return when (trackId) {
        "sakhir" -> "🇧🇭"
        "jeddah" -> "🇸🇦"
        "melbourne" -> "🇦🇺"
        "suzuka" -> "🇯🇵"
        "shanghai" -> "🇨🇳"
        "miami" -> "🇺🇸"
        "imola" -> "🇸🇲"
        "monaco" -> "🇲🇨"
        "montreal" -> "🇨🇦"
        "barcelona" -> "🇪🇸"
        "redbullring" -> "🇦🇹"
        "silverstone" -> "🇬🇧"
        "hungaroring" -> "🇭🇺"
        "spa" -> "🇧🇪"
        "zandvoort" -> "🇳🇱"
        "monza" -> "🇮🇹"
        "baku" -> "🇦🇿"
        "singapore" -> "🇸🇬"
        "cota" -> "🇺🇸"
        "mexicocity" -> "🇲🇽"
        "interlagos" -> "🇧🇷"
        "lasvegas" -> "🇺🇸"
        "lusail" -> "🇶🇦"
        "yasmarina" -> "🇦🇪"
        "nordschleife" -> "🇩🇪"
        else -> "🏁"
    }
}

fun getTrackCountryColor(trackId: String): Color {
    return when (trackId) {
        "sakhir" -> Color(0xFFCE1126)
        "jeddah" -> Color(0xFF006C35)
        "melbourne" -> Color(0xFFFFCD00)
        "suzuka" -> Color(0xFFBC002D)
        "shanghai" -> Color(0xFFDE2910)
        "miami" -> Color(0xFF00A3E0) // Miami Cyan
        "imola" -> Color(0xFF009EE0)
        "monaco" -> Color(0xFFD80500)
        "montreal" -> Color(0xFFD80500)
        "barcelona" -> Color(0xFFC60B1E)
        "redbullring" -> Color(0xFFED2939)
        "silverstone" -> Color(0xFF00247D)
        "hungaroring" -> Color(0xFF436F4D)
        "spa" -> Color(0xFFFAE042)
        "zandvoort" -> Color(0xFFFF4F00) // Dutch Orange
        "monza" -> Color(0xFF008C45)
        "baku" -> Color(0xFF00B5E2)
        "singapore" -> Color(0xFFEF3340)
        "cota" -> Color(0xFF002F6C)
        "mexicocity" -> Color(0xFF006847)
        "interlagos" -> Color(0xFF009739)
        "lasvegas" -> Color(0xFFFF007F) // Vegas Neon Pink
        "lusail" -> Color(0xFF8A1538)
        "yasmarina" -> Color(0xFF00732F)
        "nordschleife" -> Color(0xFFFFCC00)
        else -> Color(0xFF00B0FF)
    }
}
