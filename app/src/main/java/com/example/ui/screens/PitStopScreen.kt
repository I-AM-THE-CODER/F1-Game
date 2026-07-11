package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.TyreCompound
import com.example.ui.GameViewModel
import com.example.ui.theme.*
import kotlin.math.*

@Composable
fun PitStopScreen(viewModel: GameViewModel) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CarbonDark),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Header
            Text(
                text = "APEX FORMULA PIT LANE",
                color = FormulaRed,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 4.sp,
                fontStyle = FontStyle.Italic
            )
            Spacer(modifier = Modifier.height(16.dp))

            when (viewModel.pitStopStage) {
                1 -> {
                    // STAGE 1: TYRE SELECTION
                    TyreSelectionStage(viewModel)
                }
                2, 3, 4 -> {
                    // STAGES 2..4: ACTIVE QTE WHEEL-GUN DIAL
                    ActiveQteStage(viewModel)
                }
                5 -> {
                    // STAGE 5: RELEASE / SUCCESS SUMMARY
                    ReleaseStage(viewModel)
                }
            }
        }
    }
}

@Composable
fun TyreSelectionStage(viewModel: GameViewModel) {
    var tempSelectedCompound by remember { mutableStateOf(TyreCompound.MEDIUM) }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CarbonCard)
            .border(1.dp, Color(0x20FFFFFF), RoundedCornerShape(16.dp))
            .padding(20.dp)
    ) {
        Text(
            text = "CHOOSE NEXT TYRE COMPOUND",
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Black,
            fontStyle = FontStyle.Italic,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Select the best tires for the current conditions. Match wet tires if raining!",
            color = TextGray,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))

        // Compound Cards list
        val compounds = listOf(
            TyreCompound.SOFT to Pair("★ Max grip sprint tires", "★★★★★"),
            TyreCompound.MEDIUM to Pair("★ Balanced pace & wear", "★★★★☆"),
            TyreCompound.HARD to Pair("★ Slow wear, lower grip", "★★★☆☆"),
            TyreCompound.WET to Pair("★ Rain treaded grip", "★★★★★ (Wet)")
        )

        compounds.forEach { (compound, details) ->
            val isSelected = tempSelectedCompound == compound
            val ringColor = Color(android.graphics.Color.parseColor(compound.colorHex))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isSelected) Color(0x15FFFFFF) else Color(0x05FFFFFF))
                    .border(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) ringColor else Color(0x10FFFFFF),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable { tempSelectedCompound = compound }
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Colored tire ring indicator
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.Black)
                        .border(4.dp, ringColor, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(Color.DarkGray)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = compound.name,
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(ringColor.copy(alpha = 0.15f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "Grip: ${details.second}",
                                color = ringColor,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = details.first,
                        color = TextGray,
                        fontSize = 11.sp
                    )
                }

                if (isSelected) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Selected",
                        tint = ringColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Confirm Button
        Button(
            onClick = { viewModel.confirmTyresAndStart(tempSelectedCompound) },
            colors = ButtonDefaults.buttonColors(containerColor = FormulaRed),
            shape = CutCornerShape(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("confirm_pit_stop_button")
        ) {
            Text(
                text = "ENTER PIT BOX ◀ FIT ${tempSelectedCompound.name} S",
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic
            )
        }
    }
}

@Composable
fun ActiveQteStage(viewModel: GameViewModel) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CarbonCard)
            .border(1.dp, Color(0x20FFFFFF), RoundedCornerShape(16.dp))
            .padding(20.dp)
    ) {
        // Active task stage name
        val stageLabel = when (viewModel.pitStopStage) {
            2 -> "STAGE 1/3: RAISING JACKS"
            3 -> "STAGE 2/3: REPLACING WHEELS"
            else -> "STAGE 3/3: LOWERING CAR"
        }

        Text(
            text = stageLabel,
            color = TextGray,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )

        Spacer(modifier = Modifier.height(4.dp))

        // Digital stopwatch
        Text(
            text = "${String.format("%.3f", viewModel.pitStopTimer)}s",
            color = ErsTeal,
            fontSize = 44.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.testTag("pit_stop_stopwatch")
        )

        Spacer(modifier = Modifier.height(16.dp))

        // QTE Dial Graphic on Canvas
        Box(
            modifier = Modifier
                .size(200.dp, 120.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height - 10f
                val radius = 90.dp.toPx()

                // Draw background arc (0 to 180 degrees)
                drawArc(
                    color = Color.DarkGray.copy(alpha = 0.5f),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(cx - radius, cy - radius),
                    size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2),
                    style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
                )

                // Draw Sweet Spot (Green Target Zone)
                drawArc(
                    color = ErsTeal,
                    startAngle = 180f + viewModel.qteTargetAngleStart,
                    sweepAngle = viewModel.qteTargetAngleEnd - viewModel.qteTargetAngleStart,
                    useCenter = false,
                    topLeft = Offset(cx - radius, cy - radius),
                    size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2),
                    style = Stroke(width = 18.dp.toPx(), cap = StrokeCap.Round)
                )

                // Draw sweeping needle
                val needleAngleRad = (180f + viewModel.qteNeedleAngle) * (PI / 180f)
                val nx = cx + cos(needleAngleRad).toFloat() * (radius - 10f)
                val ny = cy + sin(needleAngleRad).toFloat() * (radius - 10f)

                drawLine(
                    color = FormulaRed,
                    start = Offset(cx, cy),
                    end = Offset(nx, ny),
                    strokeWidth = 5.dp.toPx(),
                    cap = StrokeCap.Round
                )

                // Center node
                drawCircle(color = Color.Black, radius = 10f, center = Offset(cx, cy))
                drawCircle(color = FormulaRed, radius = 5f, center = Offset(cx, cy))
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = viewModel.pitPromptText,
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        // Feedback / Result popup
        if (viewModel.pitStopResultText.isNotEmpty()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = viewModel.pitStopResultText,
                color = if (viewModel.pitStopResultText.contains("PERFECT")) ErsTeal else FormulaRed,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                fontStyle = FontStyle.Italic,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Action Trigger Button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .clip(CutCornerShape(8.dp))
                .background(if (viewModel.qteNeedleAngle in viewModel.qteTargetAngleStart..viewModel.qteTargetAngleEnd) ErsTeal else Color(0xFF1E5D2F))
                .border(2.dp, SpeedYellow, CutCornerShape(8.dp))
                .clickable { viewModel.onPitStopTap() }
                .testTag("pit_action_button"),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.Build, contentDescription = "Tap", tint = SpeedYellow)
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "RELEASE TRIGGER (TAP!)",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Status Nodes
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            PitStopStatusNode("JACKS UP", active = viewModel.pitStopStage >= 2, completed = viewModel.pitStopStage > 2)
            PitStopStatusNode("SWAP WHEELS", active = viewModel.pitStopStage >= 3, completed = viewModel.pitStopStage > 3)
            PitStopStatusNode("JACKS DOWN", active = viewModel.pitStopStage >= 4, completed = viewModel.pitStopStage > 4)
        }
    }
}

@Composable
fun ReleaseStage(viewModel: GameViewModel) {
    val rating = when {
        viewModel.pitStopTimer < 2.5f -> "GOLD MEDAL - LEGENDARY SPEED! 🏆"
        viewModel.pitStopTimer < 4.5f -> "SILVER MEDAL - EXCELLENT WORK! 🥈"
        else -> "BRONZE MEDAL - NUT JAMMED PENALTY! 🥉"
    }

    val ratingColor = when {
        viewModel.pitStopTimer < 2.5f -> GoldWinner
        viewModel.pitStopTimer < 4.5f -> ErsTeal
        else -> FormulaRed
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CarbonCard)
            .border(2.dp, ratingColor, RoundedCornerShape(16.dp))
            .padding(24.dp)
    ) {
        Text(
            text = "PIT STOP SUMMARY",
            color = ratingColor,
            fontSize = 18.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 2.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Large final stopwatch numbers
        Text(
            text = "${String.format("%.3f", viewModel.pitStopTimer)}s",
            color = Color.White,
            fontSize = 48.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = rating,
            color = ratingColor,
            fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold,
            fontStyle = FontStyle.Italic,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(12.dp))

        Divider(color = Color(0x15FFFFFF), thickness = 1.dp)

        Spacer(modifier = Modifier.height(12.dp))

        // Details Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = "FITTED TYRES", color = TextGray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(text = viewModel.selectedPitTyre.name, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Black)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = "CAR DAMAGE", color = TextGray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(text = "0% (REPAIRED)", color = ErsTeal, fontSize = 12.sp, fontWeight = FontWeight.Black)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = "TYRE WEAR", color = TextGray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(text = "0% (NEW)", color = ErsTeal, fontSize = 12.sp, fontWeight = FontWeight.Black)
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Release Button
        Button(
            onClick = { viewModel.completePitStopAndResume() },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
            shape = CutCornerShape(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("release_car_button")
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.FlashOn, contentDescription = "Go", tint = Color.Black)
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "RELEASE VEHICLE! ◀ LAUNCH CAR",
                    color = Color.Black,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic
                )
            }
        }
    }
}

@Composable
fun PitStopStatusNode(label: String, active: Boolean, completed: Boolean) {
    val nodeColor = when {
        completed -> ErsTeal
        active -> SpeedYellow
        else -> Color.DarkGray
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(18.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(nodeColor)
                .border(1.dp, Color(0x30FFFFFF), RoundedCornerShape(9.dp))
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            color = if (active || completed) Color.White else TextGray,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
