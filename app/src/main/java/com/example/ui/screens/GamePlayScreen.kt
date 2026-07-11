package com.example.ui.screens

import android.view.KeyEvent
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.Car
import com.example.domain.ParticleType
import com.example.domain.Track
import com.example.domain.TyreCompound
import com.example.domain.GameMode
import com.example.domain.CameraMode
import com.example.domain.RaceResult
import com.example.ui.AppScreen
import com.example.ui.GameViewModel
import com.example.ui.theme.*
import androidx.compose.foundation.BorderStroke
import kotlinx.coroutines.delay
import kotlin.math.*

@Composable
fun GamePlayScreen(
    viewModel: GameViewModel,
    onNavigate: (AppScreen) -> Unit
) {
    val track = viewModel.selectedTrack ?: return
    val player = viewModel.playerCar ?: return

    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current

    // Request keyboard focus immediately on launch
    LaunchedEffect(Unit) {
        delay(150)
        focusRequester.requestFocus()
    }

    // Camera coordinate state interpolation
    var cameraX by remember { mutableFloatStateOf(player.x) }
    var cameraY by remember { mutableFloatStateOf(player.y) }

    // Smooth camera trailing interpolation
    LaunchedEffect(player.x, player.y, player.angle, viewModel.cameraMode) {
        val targetCamX = if (viewModel.cameraMode == CameraMode.COCKPIT) {
            player.x + cos(player.angle) * 35f
        } else {
            player.x + cos(player.angle) * (player.speed * 0.40f)
        }
        val targetCamY = if (viewModel.cameraMode == CameraMode.COCKPIT) {
            player.y + sin(player.angle) * 35f
        } else {
            player.y + sin(player.angle) * (player.speed * 0.40f)
        }
        
        if (viewModel.cameraMode == CameraMode.COCKPIT) {
            cameraX = targetCamX
            cameraY = targetCamY
        } else {
            // Linear interpolation
            cameraX += (targetCamX - cameraX) * 0.12f
            cameraY += (targetCamY - cameraY) * 0.12f
        }
    }

    val density = LocalDensity.current.density

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GrassGreen) // Default canvas background (Runoff area)
            // Handle Keyboard inputs
            .focusRequester(focusRequester)
            .focusable()
            .pointerInput(Unit) {
                detectTapGestures {
                    focusRequester.requestFocus()
                }
            }
            .onKeyEvent { keyEvent ->
                val isDown = keyEvent.type == KeyEventType.KeyDown
                when (keyEvent.key) {
                    Key.W, Key.DirectionUp -> {
                        viewModel.throttleInput = if (isDown) 1.0f else 0.0f
                        true
                    }
                    Key.S, Key.DirectionDown -> {
                        viewModel.brakeInput = if (isDown) 1.0f else 0.0f
                        true
                    }
                    Key.A, Key.DirectionLeft -> {
                        viewModel.steerInput = if (isDown) -1.0f else 0.0f
                        true
                    }
                    Key.D, Key.DirectionRight -> {
                        viewModel.steerInput = if (isDown) 1.0f else 0.0f
                        true
                    }
                    Key.Spacebar -> {
                        viewModel.ersBoostInput = isDown
                        true
                    }
                    Key.ShiftLeft, Key.ShiftRight -> {
                        viewModel.drsInput = isDown
                        true
                    }
                    else -> false
                }
            }
            .testTag("game_canvas_container")
    ) {
        // High-speed 60FPS Game Board Canvas
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val speedScaleFactor = 1f + (player.speed / 300f) * 0.08f // Speed-FOV stretch zoom out
                    when (viewModel.cameraMode) {
                        CameraMode.COCKPIT -> {
                            rotationX = 72f
                            scaleX = 3.8f * speedScaleFactor
                            scaleY = 3.8f * speedScaleFactor
                            cameraDistance = 14f * density
                            transformOrigin = TransformOrigin(0.5f, 0.74f)
                        }
                        CameraMode.CHASE -> {
                            rotationX = 60f
                            scaleX = 2.4f * speedScaleFactor
                            scaleY = 2.4f * speedScaleFactor
                            cameraDistance = 12f * density
                            transformOrigin = TransformOrigin(0.5f, 0.72f)
                        }
                        CameraMode.BIRDS_EYE -> {
                            rotationX = 0f
                            scaleX = 1.0f * speedScaleFactor
                            scaleY = 1.0f * speedScaleFactor
                            transformOrigin = TransformOrigin(0.5f, 0.5f)
                        }
                    }
                }
        ) {
            val screenW = size.width
            val screenH = size.height
            val halfW = screenW / 2f
            val halfH = screenH / 2f

            // 3D/Cinematic Camera Vibration & Shaking
            val timeMs = System.currentTimeMillis()
            var shakeX = 0f
            var shakeY = 0f
            if (viewModel.isGameRunning) {
                val speedFactor = (player.speed / 300f).coerceIn(0f, 1f)
                if (player.speed > 180f) {
                    val freq = 0.08f
                    val amp = 0.5f * speedFactor
                    shakeX += sin(timeMs * freq) * amp
                    shakeY += cos(timeMs * freq) * amp
                }
                if (player.isOffTrack && player.speed > 30f) {
                    val freq = 0.15f
                    val amp = 2.2f * (player.speed / 100f).coerceAtMost(2f)
                    shakeX += sin(timeMs * freq) * amp
                    shakeY += cos(timeMs * freq * 1.3f) * amp
                }
            }

            val finalCamX = cameraX + shakeX
            val finalCamY = cameraY + shakeY

            val playerAngleDegrees = player.angle * (180f / PI.toFloat())
            val cameraRotation = if (viewModel.isChaseCamera) -playerAngleDegrees - 90f else 0f

            rotate(degrees = cameraRotation, pivot = Offset(halfW, halfH)) {
                // 0. Lawnmower grass stripes background in world coordinates
                val stripePeriod = 160f
                val offsetX = (-finalCamX) % stripePeriod
                val offsetY = (-finalCamY) % stripePeriod
                val grassBrush = Brush.linearGradient(
                    colors = listOf(Color(0xFF1E5D2F), Color(0xFF154823)),
                    start = Offset(offsetX, offsetY),
                    end = Offset(offsetX + stripePeriod / 2f, offsetY + stripePeriod / 2f),
                    tileMode = TileMode.Repeated
                )
                drawRect(
                    brush = grassBrush,
                    topLeft = Offset(halfW - screenW * 2f, halfH - screenH * 2f),
                    size = Size(screenW * 4f, screenH * 4f)
                )

                // 1. Draw sand/gravel traps on certain coordinates
                val gravelX = 1800f - finalCamX + halfW
                val gravelY = 1800f - finalCamY + halfH
                val gravelSize = 300f

                // Drop shadow around gravel trap for depth
                drawRect(
                    color = Color.Black.copy(alpha = 0.25f),
                    topLeft = Offset(gravelX - 4f, gravelY - 4f),
                    size = Size(gravelSize + 8f, gravelSize + 8f)
                )
                drawRect(
                    color = GravelBeige,
                    topLeft = Offset(gravelX, gravelY),
                    size = Size(gravelSize, gravelSize)
                )
                // Draw gravel aggregate texture
                drawRect(
                    color = Color(0xFFB59768),
                    topLeft = Offset(gravelX + 8f, gravelY + 8f),
                    size = Size(gravelSize - 16f, gravelSize - 16f),
                    style = Stroke(width = 3f)
                )

                // 2. Draw Track Circuit Asphalt and Curbs
                val waypoints = track.waypoints
                val totalWps = waypoints.size
                if (waypoints.isNotEmpty()) {
                    // To draw smooth connected ribbons, we loop and draw thick lines
                    for (i in waypoints.indices) {
                        val p0 = waypoints[i]
                        val p1 = waypoints[(i + 1) % totalWps]

                        // Camera relative offsets
                        val w0x = p0.x - finalCamX + halfW
                        val w0y = p0.y - finalCamY + halfH
                        val w1x = p1.x - finalCamX + halfW
                        val w1y = p1.y - finalCamY + halfH

                        // Only draw if segment is visible inside screen bounds to optimize rendering!
                        val margin = 300f
                        if (maxOf(w0x, w1x) < -margin || minOf(w0x, w1x) > screenW + margin ||
                            maxOf(w0y, w1y) < -margin || minOf(w0y, w1y) > screenH + margin
                        ) {
                            continue
                        }

                        // A. Red-and-White Curbs (Double underlying outline with 3D Corrugated ridges)
                        val curbColor = if (i % 2 == 0) BarrierRed else BarrierWhite
                        val curbWidth = p0.width + 12f
                        drawLine(
                            color = curbColor,
                            start = Offset(w0x, w0y),
                            end = Offset(w1x, w1y),
                            strokeWidth = curbWidth,
                            cap = StrokeCap.Round
                        )

                        // 3D Corrugated ribbed shadows & highlight overlay on curbs
                        val dx = w1x - w0x
                        val dy = w1y - w0y
                        val len = sqrt(dx * dx + dy * dy)
                        if (len > 0f) {
                            val nx = -dy / len
                            val ny = dx / len
                            val curbHalfWidth = curbWidth / 2f

                            // Outer edge drop-shadow
                            drawLine(
                                color = Color.Black.copy(alpha = 0.35f),
                                start = Offset(w0x + nx * curbHalfWidth, w0y + ny * curbHalfWidth),
                                end = Offset(w1x + nx * curbHalfWidth, w1y + ny * curbHalfWidth),
                                strokeWidth = 2f
                            )
                            drawLine(
                                color = Color.Black.copy(alpha = 0.35f),
                                start = Offset(w0x - nx * curbHalfWidth, w0y - ny * curbHalfWidth),
                                end = Offset(w1x - nx * curbHalfWidth, w1y - ny * curbHalfWidth),
                                strokeWidth = 2f
                            )

                            // Transverse 3D ridges/ribs across the curb
                            val numRibs = (len / 14f).toInt().coerceAtLeast(1)
                            for (r in 0..numRibs) {
                                val t = r.toFloat() / numRibs
                                val rx = w0x + dx * t
                                val ry = w0y + dy * t
                                
                                val curbStartX = rx - nx * curbHalfWidth
                                val curbStartY = ry - ny * curbHalfWidth
                                val curbEndX = rx + nx * curbHalfWidth
                                val curbEndY = ry + ny * curbHalfWidth

                                drawLine(
                                    color = Color.Black.copy(alpha = 0.12f),
                                    start = Offset(curbStartX, curbStartY),
                                    end = Offset(curbEndX, curbEndY),
                                    strokeWidth = 3f
                                )
                            }
                        }

                        // B. Main Asphalt Road
                        drawLine(
                            color = AsphaltGray,
                            start = Offset(w0x, w0y),
                            end = Offset(w1x, w1y),
                            strokeWidth = p0.width,
                            cap = StrokeCap.Round
                        )

                        // B2. Realistic F1 Rubber Buildup / Racing line
                        drawLine(
                            color = Color.Black.copy(alpha = 0.18f),
                            start = Offset(w0x, w0y),
                            end = Offset(w1x, w1y),
                            strokeWidth = p0.width * 0.42f,
                            cap = StrokeCap.Round
                        )

                        // C. White track limit edge lines
                        if (len > 0f) {
                            val nx = -dy / len
                            val ny = dx / len
                            val halfWidth = p0.width / 2f

                            val l0x = w0x + nx * halfWidth
                            val l0y = w0y + ny * halfWidth
                            val l1x = w1x + nx * halfWidth
                            val l1y = w1y + ny * halfWidth

                            val r0x = w0x - nx * halfWidth
                            val r0y = w0y - ny * halfWidth
                            val r1x = w1x - nx * halfWidth
                            val r1y = w1y - ny * halfWidth

                            drawLine(
                                color = Color.White.copy(alpha = 0.85f),
                                start = Offset(l0x, l0y),
                                end = Offset(l1x, l1y),
                                strokeWidth = 3f,
                                cap = StrokeCap.Round
                            )
                            drawLine(
                                color = Color.White.copy(alpha = 0.85f),
                                start = Offset(r0x, r0y),
                                end = Offset(r1x, r1y),
                                strokeWidth = 3f,
                                cap = StrokeCap.Round
                            )

                            // D. Sponsor boards parallel to straights (with shadow & light sheen)
                            val isStraight = i % 8 in 0..2
                            if (isStraight) {
                                val boardOffset = halfWidth + 20f
                                val bx0 = w0x + nx * boardOffset
                                val by0 = w0y + ny * boardOffset
                                val bx1 = w1x + nx * boardOffset
                                val by1 = w1y + ny * boardOffset

                                val sponsorColor = when {
                                    i % 16 < 4 -> FormulaRed       // APEX Red
                                    i % 16 < 8 -> ErsTeal          // PETRONAS Teal
                                    i % 16 < 12 -> GoldWinner      // DHL Gold
                                    else -> Color(0xFF00532F)      // ROLEX Green
                                }

                                // Sponsor board drop shadow
                                drawLine(
                                    color = Color.Black.copy(alpha = 0.4f),
                                    start = Offset(bx0 + ny * 2.5f, by0 - nx * 2.5f),
                                    end = Offset(bx1 + ny * 2.5f, by1 - nx * 2.5f),
                                    strokeWidth = 6.5f,
                                    cap = StrokeCap.Square
                                )
                                // Main board
                                drawLine(
                                    color = sponsorColor,
                                    start = Offset(bx0, by0),
                                    end = Offset(bx1, by1),
                                    strokeWidth = 5f,
                                    cap = StrokeCap.Square
                                )
                                // Inner white design lines
                                drawLine(
                                    color = Color.White.copy(alpha = 0.85f),
                                    start = Offset(bx0, by0),
                                    end = Offset(bx1, by1),
                                    strokeWidth = 1.2f,
                                    cap = StrokeCap.Square
                                )
                            }

                            // E. Grandstands near Start/Finish (waypoint 0)
                            val isStartStraightSegment = (i >= totalWps - 8) || (i <= 6)
                            if (isStartStraightSegment) {
                                val grandstandOffset = halfWidth + 60f
                                val g0x = w0x + nx * grandstandOffset
                                val g0y = w0y + ny * grandstandOffset

                                drawRoundRect(
                                    color = Color(0xFF242430),
                                    topLeft = Offset(g0x - 12f, g0y - 12f),
                                    size = Size(24f, 24f),
                                    cornerRadius = CornerRadius(4f)
                                )
                                drawRoundRect(
                                    color = FormulaRed,
                                    topLeft = Offset(g0x - 14f, g0y - 14f),
                                    size = Size(28f, 4f),
                                    cornerRadius = CornerRadius(1.5f)
                                )
                                drawCircle(color = SpeedYellow, radius = 2f, center = Offset(g0x - 4f, g0y - 2f))
                                drawCircle(color = PitBlue, radius = 2f, center = Offset(g0x + 4f, g0y - 2f))
                            }

                            // F. Parallel Pit Lane & Wall on Right Side of Main Straight
                            val isPitZoneSegment = (i >= totalWps - 18) || (i <= 3)
                            if (isPitZoneSegment) {
                                val wallOffset = halfWidth + 15f
                                val laneOffset = halfWidth + 36f

                                val wx0 = w0x - nx * wallOffset
                                val wy0 = w0y - ny * wallOffset
                                val wx1 = w1x - nx * wallOffset
                                val wy1 = w1y - ny * wallOffset

                                val lx0 = w0x - nx * laneOffset
                                val ly0 = w0y - ny * laneOffset
                                val lx1 = w1x - nx * laneOffset
                                val ly1 = w1y - ny * laneOffset

                                // Concrete wall
                                drawLine(
                                    color = Color.LightGray,
                                    start = Offset(wx0, wy0),
                                    end = Offset(wx1, wy1),
                                    strokeWidth = 6f,
                                    cap = StrokeCap.Round
                                )
                                drawLine(
                                    color = SpeedYellow,
                                    start = Offset(wx0, wy0),
                                    end = Offset(wx1, wy1),
                                    strokeWidth = 1.2f,
                                    cap = StrokeCap.Round
                                )

                                // Pit lane road
                                drawLine(
                                    color = AsphaltGray.copy(alpha = 0.85f),
                                    start = Offset(lx0, ly0),
                                    end = Offset(lx1, ly1),
                                    strokeWidth = 24f,
                                    cap = StrokeCap.Round
                                )
                                drawLine(
                                    color = SpeedYellow.copy(alpha = 0.4f),
                                    start = Offset(lx0, ly0),
                                    end = Offset(lx1, ly1),
                                    strokeWidth = 1.5f,
                                    cap = StrokeCap.Round
                                )
                            }

                            // G. Dynamic Corner Sand/Gravel Traps (Outer curves)
                            val pNext = waypoints[(i + 1) % totalWps]
                            val pPrev = waypoints[(i - 1 + totalWps) % totalWps]
                            val dx0 = p0.x - pPrev.x
                            val dy0 = p0.y - pPrev.y
                            val dx1 = pNext.x - p0.x
                            val dy1 = pNext.y - p0.y
                            val cross = dx0 * dy1 - dy0 * dx1

                            val isSharpCorner = abs(cross) > 1200f
                            if (isSharpCorner && i % 2 == 0) {
                                val sandOutsideDir = if (cross > 0f) -1f else 1f
                                val sandCx = w0x + nx * (halfWidth + 36f) * sandOutsideDir
                                val sandCy = w0y + ny * (halfWidth + 36f) * sandOutsideDir

                                drawCircle(
                                    color = GravelBeige,
                                    radius = 36f,
                                    center = Offset(sandCx, sandCy)
                                )
                            }
                        }

                        // H. Start/Finish grid line crossing and staggered starting boxes (Waypoint index 0)
                        if (i == 0) {
                            // Checkerboard line crossing
                            drawLine(
                                color = Color.White,
                                start = Offset(w0x - p0.width/2f, w0y),
                                end = Offset(w0x + p0.width/2f, w0y),
                                strokeWidth = 14f
                            )
                            drawLine(
                                color = Color.Black,
                                start = Offset(w0x - p0.width/2f, w0y),
                                end = Offset(w0x + p0.width/2f, w0y),
                                strokeWidth = 6f
                            )

                            // 4 Staggered starting boxes behind the line
                            if (len > 0f) {
                                val ux = dx / len
                                val uy = dy / len
                                val nx = -uy
                                val ny = ux
                                
                                for (gridIdx in 1..4) {
                                    val distBehind = gridIdx * 45f
                                    val spotCx = w0x - ux * distBehind
                                    val spotCy = w0y - uy * distBehind
                                    val sideOffset = if (gridIdx % 2 == 1) 20f else -20f
                                    val boxX = spotCx + nx * sideOffset
                                    val boxY = spotCy + ny * sideOffset

                                    drawRect(
                                        color = Color.White.copy(alpha = 0.5f),
                                        topLeft = Offset(boxX - 8f, boxY - 12f),
                                        size = Size(16f, 24f),
                                        style = Stroke(width = 1.5f)
                                    )
                                }
                            }
                        }
                    }
                }

                // 3. Draw Skidmarks & Particles
                synchronized(viewModel.particles) {
                    viewModel.particles.forEach { p ->
                        val px = p.x - finalCamX + halfW
                        val py = p.y - finalCamY + halfH
                        
                        if (p.type == ParticleType.TYRE_MARK) {
                            drawCircle(color = p.color, radius = p.size, center = Offset(px, py))
                        } else if (p.type == ParticleType.SMOKE) {
                            val smokeAlpha = (p.life / p.maxLife) * (p.color.alpha)
                            drawCircle(color = p.color.copy(alpha = smokeAlpha), radius = p.size * (1.5f - p.life/p.maxLife), center = Offset(px, py))
                        } else if (p.type == ParticleType.SPARK) {
                            drawCircle(color = p.color, radius = p.size, center = Offset(px, py))
                        } else if (p.type == ParticleType.RAIN) {
                            drawLine(color = p.color, start = Offset(px, py), end = Offset(px - 15f, py + 20f), strokeWidth = p.size)
                        }
                    }
                }

                // 4. Draw AI Opponents
                viewModel.aiCars.forEach { ai ->
                    drawRacingCar(ai, finalCamX, finalCamY, halfW, halfH, viewModel.isRainingNow)
                }

                // 5. Draw Player Car
                drawRacingCar(player, finalCamX, finalCamY, halfW, halfH, viewModel.isRainingNow)
            }

            // A. Aerodynamic wind tunnel speed lines flying past at high velocity
            if (player.speed > 190f) {
                val numStreaks = 8
                val streakTime = System.currentTimeMillis()
                for (s in 0 until numStreaks) {
                    val angleOffset = (s * (2 * PI / numStreaks)) + (s * 0.45)
                    val streakSeed = (streakTime / 12 + s * 137) % 350
                    val startRadius = 240f + streakSeed * 2.2f
                    val endRadius = startRadius + 30f + (player.speed / 12f)
                    
                    val sx = halfW + cos(angleOffset).toFloat() * startRadius
                    val sy = halfH + sin(angleOffset).toFloat() * startRadius
                    val ex = halfW + cos(angleOffset).toFloat() * endRadius
                    val ey = halfH + sin(angleOffset).toFloat() * endRadius
                    
                    val opacity = ((1.0f - (startRadius / 1000f)) * 0.12f * ((player.speed - 190f) / 110f)).coerceIn(0f, 0.22f)
                    if (opacity > 0.01f) {
                        drawLine(
                            color = Color.White.copy(alpha = opacity),
                            start = Offset(sx, sy),
                            end = Offset(ex, ey),
                            strokeWidth = 2.0f,
                            cap = StrokeCap.Round
                        )
                    }
                }
            }

            // B. Wet-weather dynamic trickling rain droplets overlay
            if (viewModel.isRainingNow) {
                val dropSeed = System.currentTimeMillis()
                val numDrops = 18
                for (d in 0 until numDrops) {
                    val dropId = d * 1613 + 59
                    val startX = (dropId % 100) / 100f * screenW
                    val dropY = ((dropSeed * 0.12f + (dropId % 1000)) % screenH).toFloat()
                    
                    // Droplet head glow
                    drawCircle(
                        color = Color(0x2CACD0FF),
                        radius = 3.5f + (dropId % 3),
                        center = Offset(startX, dropY)
                    )
                    // Running vertical trail
                    drawLine(
                        color = Color(0x12ACD0FF),
                        start = Offset(startX, dropY - 12f),
                        end = Offset(startX, dropY),
                        strokeWidth = 1.8f
                    )
                }
                
                // Immersive dark atmospheric rainstorm slate lens tint
                drawRect(
                    color = Color(0x180D1122)
                )
            }

            // 6. Draw Retro CRT Scanlines & Sepia Filter if selectedGameMode is RETRO_LEGENDS
            if (viewModel.selectedGameMode == GameMode.RETRO_LEGENDS) {
                val scanlineSpacing = 6f
                var yCoord = 0f
                val hLimit = size.height
                while (yCoord < hLimit) {
                    drawLine(
                        color = Color.Black.copy(alpha = 0.08f),
                        start = Offset(0f, yCoord),
                        end = Offset(size.width, yCoord),
                        strokeWidth = 1.5f
                    )
                    yCoord += scanlineSpacing
                }
                // Subtle warm vintage TV broadcast sepia overlay
                drawRect(
                    color = Color(0xFFD2B48C).copy(alpha = 0.04f)
                )
            }
        }

        if (viewModel.cameraMode == CameraMode.COCKPIT) {
            HaloPillar()
            CockpitSteeringWheel(
                viewModel = viewModel,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 60.dp)
            )
        }

        // F1 HUD Overlay Layouts
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // HUD Top Bar: Lap timing, position, delta, DRS indicators
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 28.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    // Left Panel: Timing Sheets
                    Column(
                        modifier = Modifier
                            .clip(CutCornerShape(8.dp))
                            .background(CarbonCard.copy(alpha = 0.85f))
                            .border(1.dp, Color(0x30FFFFFF), CutCornerShape(8.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "LAP ${player.lap} / ${if (viewModel.selectedGameMode == GameMode.PRACTICE) "∞" else viewModel.raceLapLimit}",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            fontStyle = FontStyle.Italic
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "TIME: ${formatTime(viewModel.currentLapMillis)}",
                            color = SpeedYellow,
                            fontSize = 13.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "BEST: ${if (viewModel.bestLapMillis == 0L) "--:--.---" else formatTime(viewModel.bestLapMillis)}",
                            color = ErsTeal,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Medium
                        )
                        
                        // Sector times if active
                        if (viewModel.sector1Millis > 0L) {
                            Text(
                                text = "S1: ${formatTime(viewModel.sector1Millis)}",
                                color = SoftWhite,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        if (viewModel.sector2Millis > 0L) {
                            Text(
                                text = "S2: ${formatTime(viewModel.sector2Millis)}",
                                color = SoftWhite,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        HorizontalDivider(color = Color(0x15FFFFFF), thickness = 1.dp)
                        Spacer(modifier = Modifier.height(4.dp))

                        // Real-time time gaps
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(FormulaRed)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "AHEAD: +${viewModel.gapAheadText}",
                                color = SoftWhite,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(Color(0xFF00E676))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "BEHIND: +${viewModel.gapBehindText}",
                                color = SoftWhite,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Live Standings timing tower
                    if (viewModel.leaderboard.isNotEmpty()) {
                        LiveTimingTower(
                            leaderboard = viewModel.leaderboard,
                            playerCar = viewModel.playerCar,
                            aiCars = viewModel.aiCars,
                            isRetro = viewModel.selectedGameMode == GameMode.RETRO_LEGENDS
                        )
                    }
                }

                // Middle Panel: Race Delta Split
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .clip(CutCornerShape(bottomStart = 6.dp, bottomEnd = 6.dp))
                            .background(if (viewModel.isDeltaNegative) ErsTeal else FormulaRed)
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = viewModel.deltaText,
                            color = if (viewModel.isDeltaNegative) Color.Black else Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    
                    // DRS active popups!
                    if (viewModel.drsState > 0) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (viewModel.drsState == 2) Color(0xFF4CAF50) else Color(0x70000000))
                                .border(1.dp, Color(0xFF4CAF50), RoundedCornerShape(4.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "DRS",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }

                // Right Panel: Standing, Position & Floating live GPS Track Minimap
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.End,
                        modifier = Modifier
                            .clip(CutCornerShape(8.dp))
                            .background(CarbonCard.copy(alpha = 0.85f))
                            .border(1.dp, Color(0x30FFFFFF), CutCornerShape(8.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "POS",
                            color = TextGray,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${viewModel.racePosition}",
                            color = Color.White,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black,
                            fontStyle = FontStyle.Italic,
                            lineHeight = 32.sp
                        )
                        Text(
                            text = "/ ${viewModel.aiCars.size + 1}",
                            color = TextGray,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Embedded high-fidelity GPS Minimap HUD
                    viewModel.selectedTrack?.let { currentTrack ->
                        TrackMinimap(
                            track = currentTrack,
                            player = player,
                            aiCars = viewModel.aiCars
                        )
                    }
                }
            }

            // Flashing Pit Entry Alert Prompt
            if (viewModel.showPitEntryPrompt) {
                val infiniteTransition = rememberInfiniteTransition(label = "pit_flash")
                val flashAlpha by infiniteTransition.animateFloat(
                    initialValue = 0.3f,
                    targetValue = 1.0f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(500, easing = LinearEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "flash"
                )
                
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(top = 8.dp)
                        .clip(CutCornerShape(6.dp))
                        .background(SpeedYellow.copy(alpha = flashAlpha * 0.85f))
                        .border(1.5.dp, Color.Black, CutCornerShape(6.dp))
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "◀ PIT ENTRY: SLOW TO < 95 KM/H TO ENTER PIT STOP",
                        color = Color.Black,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Interactive Live Touch controls (Brake / Steering Dial / ERS / Shift LEDs)
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (viewModel.cameraMode != CameraMode.COCKPIT) {
                    // RPM / Shift LED lights bar
                    F1ShiftLights(rpm = viewModel.rpmValue)

                    Spacer(modifier = Modifier.height(12.dp))

                    // Steering wheel telemetry display
                    Row(
                        modifier = Modifier
                            .width(310.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xE012121E))
                            .border(1.dp, Color(0x30FFFFFF), RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Speed Dial
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "KM/H", color = TextGray, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = viewModel.speedText,
                                color = Color.White,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        // Large Digital Gear Indicator
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.Black)
                                .border(2.dp, FormulaRed, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = viewModel.gearText,
                                color = if (viewModel.gearText == "R") SpeedYellow else Color.White,
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        // Hybrid Battery (ERS) charge
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "ERS BATTERY", color = ErsTeal, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .width(60.dp)
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(Color.DarkGray)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(viewModel.ersPct / 100f)
                                        .fillMaxHeight()
                                        .background(ErsTeal)
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${viewModel.ersPct.toInt()}%",
                                color = ErsTeal,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }

                // Virtual Touchpad Pedals and Dial Controllers
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    // Left Column: Virtual Steer wheel slider (Touch controls)
                    Column(modifier = Modifier.width(150.dp)) {
                        Text(
                            text = "TOUCH TO STEER",
                            color = SoftWhite,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 4.dp),
                            textAlign = TextAlign.Center
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Left steer Button
                            VirtualPedal(
                                label = "◀",
                                color = Color.Gray,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(56.dp)
                            ) { active ->
                                viewModel.steerInput = if (active) -1.0f else 0.0f
                            }
                            // Right steer Button
                            VirtualPedal(
                                label = "▶",
                                color = Color.Gray,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(56.dp)
                            ) { active ->
                                viewModel.steerInput = if (active) 1.0f else 0.0f
                            }
                        }
                    }

                    // Middle Section: ERS and Menu Action Buttons
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // ERS Battery override button
                        Button(
                            onClick = { viewModel.ersBoostInput = !viewModel.ersBoostInput },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (viewModel.ersBoostInput) ErsTeal else Color(0xFF152A25)
                            ),
                            border = BorderStroke(1.dp, ErsTeal),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.size(56.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.FlashOn,
                                contentDescription = "ERS Boost",
                                tint = if (viewModel.ersBoostInput) Color.Black else ErsTeal
                            )
                        }

                        // Camera View Toggle Button
                        Button(
                            onClick = { viewModel.toggleCameraMode() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (viewModel.cameraMode != CameraMode.BIRDS_EYE) PitBlue else Color(0xFF101C24)
                            ),
                            border = BorderStroke(1.dp, PitBlue),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.size(56.dp).testTag("camera_toggle_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Videocam,
                                contentDescription = "Camera Perspective",
                                tint = if (viewModel.cameraMode != CameraMode.BIRDS_EYE) Color.Black else PitBlue
                            )
                        }
                        
                        // Exit/Pause Button
                        IconButton(
                            onClick = { viewModel.exitToMenu() },
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(CarbonCard)
                                .size(56.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Exit",
                                tint = FormulaRed
                            )
                        }
                    }

                    // Right Column: Throttle and Brake virtual pedals
                    Row(
                        modifier = Modifier.width(140.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Brake Pedal (S / Down)
                        VirtualPedal(
                            label = "BRAKE",
                            color = FormulaRed,
                            modifier = Modifier
                                .weight(1f)
                                .height(72.dp)
                        ) { active ->
                            viewModel.brakeInput = if (active) 1.0f else 0.0f
                        }

                        // Throttle Pedal (W / Up)
                        VirtualPedal(
                            label = "GAS",
                            color = ErsTeal,
                            modifier = Modifier
                                .weight(1.1f)
                                .height(84.dp)
                        ) { active ->
                            viewModel.throttleInput = if (active) 1.0f else 0.0f
                        }
                    }
                }
            }
        }

        // --- FLOATING RACE ENGINEER RADIO COMMUNICATION BUBBLE ---
        val engMsg = viewModel.engineerMessage
        AnimatedVisibility(
            visible = engMsg != null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 110.dp)
                .widthIn(max = 480.dp)
                .padding(horizontal = 16.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xEB12161A)),
                border = BorderStroke(1.5.dp, ErsTeal.copy(alpha = 0.8f)),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.size(36.dp), contentAlignment = Alignment.Center) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(ErsTeal.copy(alpha = 0.2f))
                        )
                        Icon(
                            imageVector = Icons.Default.Settings, // Settings acts as gears/radio config
                            contentDescription = "Radio Icon",
                            tint = ErsTeal,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(10.dp))
                    
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "RACE ENGINEER RADIO",
                                color = ErsTeal,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            )
                            // Live blinking indicator
                            val infiniteTransition = rememberInfiniteTransition(label = "radio_blink")
                            val blinkAlpha by infiniteTransition.animateFloat(
                                initialValue = 0.3f,
                                targetValue = 1.0f,
                                animationSpec = infiniteRepeatable(
                                    animation = tween(400, easing = LinearEasing),
                                    repeatMode = RepeatMode.Reverse
                                ),
                                label = "blink"
                            )
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(FormulaRed.copy(alpha = blinkAlpha))
                            )
                        }
                        
                        Text(
                            text = engMsg ?: "",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 16.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    IconButton(
                        onClick = { viewModel.engineerMessage = null },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close Radio",
                            tint = SoftWhite,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun VirtualPedal(
    label: String,
    color: Color,
    modifier: Modifier = Modifier,
    onPressChanged: (Boolean) -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .clip(CutCornerShape(4.dp))
            .background(if (isPressed) color else color.copy(alpha = 0.25f))
            .border(1.dp, color, CutCornerShape(4.dp))
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        try {
                            isPressed = true
                            onPressChanged(true)
                            awaitRelease()
                        } finally {
                            isPressed = false
                            onPressChanged(false)
                        }
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (isPressed) Color.Black else Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Black
        )
    }
}

@Composable
fun F1ShiftLights(rpm: Float) {
    // 10 lights on an F1 wheel: 3 Green, 3 Red, 4 Blue (shifter flashes)
    val maxRpm = 15000f
    
    Row(
        modifier = Modifier
            .width(220.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color.Black)
            .padding(vertical = 4.dp, horizontal = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 0 until 10) {
            val lightRpmThreshold = 6000f + (i * 900f)
            val isLightOn = rpm > lightRpmThreshold
            
            val ledColor = when {
                !isLightOn -> Color(0xFF1B1B22)
                i < 3 -> Color(0xFF00FF66) // Neon Green
                i < 6 -> Color(0xFFFF2A2A) // Formula Red
                else -> Color(0xFF00D2FF)  // Electric Cyan-Blue
            }
            
            Box(
                modifier = Modifier
                    .size(11.dp)
                    .clip(RoundedCornerShape(5.5.dp))
                    .background(
                        Brush.radialGradient(
                            colors = if (isLightOn) {
                                listOf(Color.White, ledColor, ledColor.copy(alpha = 0.4f))
                            } else {
                                listOf(ledColor, ledColor.copy(alpha = 0.2f))
                            },
                            radius = 16f
                        )
                    )
                    .border(
                        1.dp,
                        if (isLightOn) ledColor.copy(alpha = 0.5f) else Color(0x30FFFFFF),
                        RoundedCornerShape(5.5.dp)
                    )
            )
        }
    }
}

/**
 * Custom function to draw a micro top-down racing car on the canvas board!
 */
fun androidx.compose.ui.graphics.drawscope.DrawScope.drawRacingCar(
    car: Car,
    camX: Float,
    camY: Float,
    halfW: Float,
    halfH: Float,
    isRaining: Boolean = false
) {
    val cx = car.x - camX + halfW
    val cy = car.y - camY + halfH
    val carColor = Color(android.graphics.Color.parseColor(car.teamColorHex))

    // Push coordinates matrix & Rotate heading
    rotate(degrees = car.angle * (180f / PI.toFloat()), pivot = Offset(cx, cy)) {
        // Shadow offset for realistic depth (Layered Ambient Occlusion Contact Shadow)
        drawOval(
            color = Color(0x45000000),
            topLeft = Offset(cx - 24f, cy - 9f),
            size = Size(48f, 18f)
        )
        drawOval(
            color = Color(0x30000000),
            topLeft = Offset(cx - 21f, cy - 7f),
            size = Size(42f, 14f)
        )
        
        // 0. High-Fidelity Suspension Arms (Grey carbon steel)
        val suspensionColor = Color(0xFF4A4A4A)
        // Front suspension
        drawLine(color = suspensionColor, start = Offset(cx + 10f, cy - 3f), end = Offset(cx + 12f, cy - 12f), strokeWidth = 1.5f)
        drawLine(color = suspensionColor, start = Offset(cx + 10f, cy + 3f), end = Offset(cx + 12f, cy + 12f), strokeWidth = 1.5f)
        // Rear suspension
        drawLine(color = suspensionColor, start = Offset(cx - 15f, cy - 3f), end = Offset(cx - 14f, cy - 13f), strokeWidth = 1.5f)
        drawLine(color = suspensionColor, start = Offset(cx - 15f, cy + 3f), end = Offset(cx - 14f, cy + 13f), strokeWidth = 1.5f)

        // 1. Draw Front Wing
        val frontWing = Path().apply {
            moveTo(cx + 16f, cy - 14f)
            lineTo(cx + 25f, cy - 11f)
            lineTo(cx + 25f, cy + 11f)
            lineTo(cx + 16f, cy + 14f)
            close()
        }
        drawPath(frontWing, color = Color(0xFF1E1E1E)) // Carbon black front wing
        
        // Front Wing Endplates
        drawRect(color = carColor, topLeft = Offset(cx + 21f, cy - 14.5f), size = Size(4f, 1.5f))
        drawRect(color = carColor, topLeft = Offset(cx + 21f, cy + 13f), size = Size(4f, 1.5f))
        
        // 2. Draw Main Aero Sidepods / Body (PBR metallic body shading)
        val body = Path().apply {
            moveTo(cx - 20f, cy - 4f)
            lineTo(cx + 16f, cy - 3f)
            lineTo(cx + 18f, cy)
            lineTo(cx + 16f, cy + 3f)
            lineTo(cx - 20f, cy + 4f)
            close()
        }
        drawPath(body, color = carColor)

        // 2b. Metallic paint glint highlight overlay (PBR simulation)
        drawLine(
            color = Color.White.copy(alpha = 0.4f),
            start = Offset(cx - 16f, cy - 2f),
            end = Offset(cx + 14f, cy - 1.5f),
            strokeWidth = 1f
        )
        drawLine(
            color = Color.Black.copy(alpha = 0.25f),
            start = Offset(cx - 16f, cy + 2f),
            end = Offset(cx + 14f, cy + 2.5f),
            strokeWidth = 1f
        )
        
        // 3. Draw Cockpit / Black Halo ring
        drawCircle(
            color = Color(0xFF121212),
            radius = 3.5f,
            center = Offset(cx, cy)
        )
        // Driver helmet indicator in cockpit
        drawCircle(
            color = SpeedYellow,
            radius = 1.8f,
            center = Offset(cx - 1.5f, cy)
        )
        // Helmet design detail
        drawCircle(
            color = Color.Red,
            radius = 0.8f,
            center = Offset(cx - 1.2f, cy - 0.6f)
        )
        
        // 4. Rear Wing
        val rearWing = Path().apply {
            moveTo(cx - 24f, cy - 13f)
            lineTo(cx - 18f, cy - 13f)
            lineTo(cx - 18f, cy + 13f)
            lineTo(cx - 24f, cy + 13f)
            close()
        }
        drawPath(rearWing, color = carColor)
        
        // Rear Wing Endplates
        drawRect(color = Color(0xFF1F1F1F), topLeft = Offset(cx - 24f, cy - 14f), size = Size(6f, 1.5f))
        drawRect(color = Color(0xFF1F1F1F), topLeft = Offset(cx - 24f, cy + 12.5f), size = Size(6f, 1.5f))
        
        // DRS Open slot
        if (car.drsActive) {
            drawLine(color = Color.Black, start = Offset(cx - 21f, cy - 8f), end = Offset(cx - 21f, cy + 8f), strokeWidth = 2f)
        }

        // 5. Draw Wheels (Fronts and thicker Rears)
        val tyreW = 8f
        val tyreH = 5f
        // Front Left
        drawRoundRect(
            color = Color(0xFF1C1C1C),
            topLeft = Offset(cx + 8f, cy - 15f),
            size = Size(tyreW, tyreH),
            cornerRadius = CornerRadius(1.5f)
        )
        // Front Right
        drawRoundRect(
            color = Color(0xFF1C1C1C),
            topLeft = Offset(cx + 8f, cy + 10f),
            size = Size(tyreW, tyreH),
            cornerRadius = CornerRadius(1.5f)
        )
        // Rear Left (Slightly larger tyres)
        drawRoundRect(
            color = Color(0xFF121212),
            topLeft = Offset(cx - 18f, cy - 16f),
            size = Size(tyreW * 1.2f, tyreH * 1.3f),
            cornerRadius = CornerRadius(1.5f)
        )
        // Rear Right (Slightly larger tyres)
        drawRoundRect(
            color = Color(0xFF121212),
            topLeft = Offset(cx - 18f, cy + 11f),
            size = Size(tyreW * 1.2f, tyreH * 1.3f),
            cornerRadius = CornerRadius(1.5f)
        )
        
        // Tire Hubs and sidewall color ring (Soft Red, Medium Yellow, Hard White, Wet Blue)
        val compoundColor = Color(android.graphics.Color.parseColor(car.tyreCompound.colorHex))
        
        // Front Left Wheel detailing
        drawCircle(color = Color(0xFF383838), radius = 1.8f, center = Offset(cx + 12f, cy - 12.5f))
        drawCircle(color = compoundColor, radius = 1.3f, center = Offset(cx + 12f, cy - 12.5f), style = Stroke(width = 0.6f))
        
        // Front Right Wheel detailing
        drawCircle(color = Color(0xFF383838), radius = 1.8f, center = Offset(cx + 12f, cy + 12.5f))
        drawCircle(color = compoundColor, radius = 1.3f, center = Offset(cx + 12f, cy + 12.5f), style = Stroke(width = 0.6f))
        
        // Rear Left Wheel detailing
        drawCircle(color = Color(0xFF2C2C2C), radius = 2.2f, center = Offset(cx - 14f, cy - 13.5f))
        drawCircle(color = compoundColor, radius = 1.5f, center = Offset(cx - 14f, cy - 13.5f), style = Stroke(width = 0.7f))
        
        // Rear Right Wheel detailing
        drawCircle(color = Color(0xFF2C2C2C), radius = 2.2f, center = Offset(cx - 14f, cy + 13.5f))
        drawCircle(color = compoundColor, radius = 1.5f, center = Offset(cx - 14f, cy + 13.5f), style = Stroke(width = 0.7f))
        
        // 5b. Dynamic Brake Disc Glow (Fiery orange ring inside wheels during braking)
        if (car.isBraking && abs(car.speed) > 40f) {
            val glowColor = Color(0xFFFF4D00).copy(alpha = 0.85f)
            drawCircle(color = glowColor, radius = 1.2f, center = Offset(cx + 12f, cy - 12.5f))
            drawCircle(color = glowColor, radius = 1.2f, center = Offset(cx + 12f, cy + 12.5f))
            drawCircle(color = glowColor, radius = 1.4f, center = Offset(cx - 14f, cy - 13.5f))
            drawCircle(color = glowColor, radius = 1.4f, center = Offset(cx - 14f, cy + 13.5f))
        }

        // Active ERS boost cyan exhaust glow flare
        if (car.speed > 80f && car.ersEnergy > 5f && (if (car.isAi) car.speed > 200f else car.ersEnergy < 95f)) {
            drawCircle(color = ErsTeal.copy(alpha = 0.7f), radius = 4f, center = Offset(cx - 25f, cy))
            drawLine(color = ErsTeal, start = Offset(cx - 24f, cy), end = Offset(cx - 32f, cy), strokeWidth = 2f)
        }
        
        // Active rain flashing red safety light on the back of the car (with glowing bloom halo)
        if (isRaining) {
            val isLightOn = (System.currentTimeMillis() / 250) % 2 == 0L
            if (isLightOn) {
                drawCircle(color = Color.Red, radius = 2.5f, center = Offset(cx - 24f, cy))
                drawCircle(color = Color.Red.copy(alpha = 0.35f), radius = 6f, center = Offset(cx - 24f, cy))
                drawCircle(color = Color.Red.copy(alpha = 0.15f), radius = 12f, center = Offset(cx - 24f, cy))
            }
        }
    }
}

@Composable
fun LiveTimingTower(
    leaderboard: List<RaceResult>,
    playerCar: Car?,
    aiCars: List<Car>,
    modifier: Modifier = Modifier,
    isRetro: Boolean = false
) {
    Column(
        modifier = modifier
            .width(115.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (isRetro) Color(0xD01E251E) else CarbonCard.copy(alpha = 0.85f))
            .border(1.dp, if (isRetro) Color(0xFF00FF00).copy(alpha = 0.5f) else Color(0x30FFFFFF), RoundedCornerShape(8.dp))
            .padding(4.dp)
    ) {
        // Tower Title
        Text(
            text = if (isRetro) "• RETRO TOWER •" else "TIMING TOWER",
            color = if (isRetro) Color(0xFF00FF00) else SoftWhite,
            fontSize = 9.sp,
            fontWeight = FontWeight.Black,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            fontFamily = if (isRetro) FontFamily.Monospace else FontFamily.Default
        )
        
        Spacer(modifier = Modifier.height(2.dp))
        
        leaderboard.take(10).forEach { res ->
            val car = if (res.isPlayer) playerCar else aiCars.find { it.name == res.carName }
            val compound = car?.tyreCompound ?: TyreCompound.MEDIUM
            val abbr = getDriverAbbreviation(res.carName)
            val teamColor = Color(android.graphics.Color.parseColor(res.teamColorHex))
            
            val rowBg = when {
                res.isPlayer && isRetro -> Color(0xFF00FF00).copy(alpha = 0.25f)
                res.isPlayer -> FormulaRed.copy(alpha = 0.25f)
                else -> Color.Transparent
            }
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(18.dp)
                    .background(rowBg)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Position and Team color bar
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${res.position}",
                        color = if (isRetro) Color(0xFF00FF00) else Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.width(12.dp)
                    )
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(10.dp)
                            .background(teamColor)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = abbr,
                        color = if (isRetro) Color(0xFF00FF00) else Color.White,
                        fontSize = 10.sp,
                        fontWeight = if (res.isPlayer) FontWeight.ExtraBold else FontWeight.Medium,
                        fontFamily = if (isRetro) FontFamily.Monospace else FontFamily.Default
                    )
                }
                
                // Tyre compound dot (S, M, H, W)
                val tyreLabel = when (compound) {
                    TyreCompound.SOFT -> "S"
                    TyreCompound.MEDIUM -> "M"
                    TyreCompound.HARD -> "H"
                    TyreCompound.WET -> "W"
                    else -> "M"
                }
                val tyreColor = Color(android.graphics.Color.parseColor(compound.colorHex))
                
                Box(
                    modifier = Modifier
                        .size(11.dp)
                        .background(tyreColor, RoundedCornerShape(5.5.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tyreLabel,
                        color = if (compound == TyreCompound.MEDIUM) Color.Black else Color.White,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

fun getDriverAbbreviation(fullName: String): String {
    val clean = fullName.trim()
    if (clean.equals("Player", ignoreCase = true) || clean.equals("You", ignoreCase = true)) {
        return "YOU"
    }
    val parts = clean.split(" ")
    return if (parts.size >= 2) {
        val lastName = parts.last()
        if (lastName.length >= 3) {
            lastName.substring(0, 3).uppercase()
        } else {
            lastName.uppercase()
        }
    } else {
        if (clean.length >= 3) {
            clean.substring(0, 3).uppercase()
        } else {
            clean.uppercase()
        }
    }
}

@Composable
fun HaloPillar() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth(0.08f)
                .fillMaxHeight(0.55f)
                .align(Alignment.TopCenter)
        ) {
            val w = size.width
            val h = size.height
            
            // Stylized F1 center halo column path
            val haloPath = Path().apply {
                moveTo(w * 0.40f, 0f)
                lineTo(w * 0.60f, 0f)
                lineTo(w * 0.54f, h)
                lineTo(w * 0.46f, h)
                close()
            }
            
            // Halo drop shadow
            drawPath(
                path = haloPath,
                color = Color.Black.copy(alpha = 0.45f)
            )
            
            // Main structure (carbon black/grey)
            drawPath(
                path = haloPath,
                color = Color(0xFF141517)
            )
            
            // Left edge highlight
            drawLine(
                color = Color.White.copy(alpha = 0.12f),
                start = Offset(w * 0.45f, 0f),
                end = Offset(w * 0.48f, h),
                strokeWidth = 1.5f
            )
            
            // Right edge highlight
            drawLine(
                color = Color.Black.copy(alpha = 0.4f),
                start = Offset(w * 0.55f, 0f),
                end = Offset(w * 0.52f, h),
                strokeWidth = 2f
            )
        }
    }
}

@Composable
fun CockpitSteeringWheel(
    viewModel: GameViewModel,
    modifier: Modifier = Modifier
) {
    // Highly responsive animation for steering wheel rotation (limits to 40 degrees)
    val wheelRotation by animateFloatAsState(
        targetValue = viewModel.steerInput * 40f,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = 140f),
        label = "steering_wheel_rot"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(260.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Box(
            modifier = Modifier
                .size(280.dp)
                .graphicsLayer {
                    rotationZ = wheelRotation
                    translationY = 45.dp.toPx()
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val cx = w / 2f
                val cy = h / 2f

                // Draw physical comfortable black hand grips (left and right)
                // Left Grip handles
                drawRoundRect(
                    color = Color(0xFF1E1F22),
                    topLeft = Offset(cx - 120f, cy - 75f),
                    size = Size(50f, 150f),
                    cornerRadius = CornerRadius(22f, 22f)
                )
                // Right Grip handles
                drawRoundRect(
                    color = Color(0xFF1E1F22),
                    topLeft = Offset(cx + 70f, cy - 75f),
                    size = Size(50f, 150f),
                    cornerRadius = CornerRadius(22f, 22f)
                )

                // Indent ribbed lines on grips for professional texture
                for (i in -3..3) {
                    val ribY = cy + i * 15f
                    drawLine(color = Color(0xFF111214), start = Offset(cx - 120f, ribY), end = Offset(cx - 70f, ribY), strokeWidth = 3f)
                    drawLine(color = Color(0xFF111214), start = Offset(cx + 70f, ribY), end = Offset(cx + 120f, ribY), strokeWidth = 3f)
                }

                // Main carbon fiber-look plate body
                drawRoundRect(
                    color = Color(0xFF121315),
                    topLeft = Offset(cx - 85f, cy - 60f),
                    size = Size(170f, 120f),
                    cornerRadius = CornerRadius(14f, 14f)
                )

                // Red dynamic racing trim outline
                drawRoundRect(
                    color = Color(0xFFE10600),
                    topLeft = Offset(cx - 85f, cy - 60f),
                    size = Size(170f, 120f),
                    cornerRadius = CornerRadius(14f, 14f),
                    style = Stroke(width = 2.5f)
                )

                // Realistic colored buttons
                // Yellow buttons
                drawCircle(color = Color(0xFFFFEB3B), radius = 9f, center = Offset(cx - 55f, cy - 30f))
                // Blue buttons
                drawCircle(color = Color(0xFF2196F3), radius = 9f, center = Offset(cx + 55f, cy - 30f))
                // Green (DRS) buttons
                val drsButtonColor = if (viewModel.drsState > 0) Color(0xFF4CAF50) else Color(0x354CAF50)
                drawCircle(color = drsButtonColor, radius = 9f, center = Offset(cx - 55f, cy + 30f))
                // Purple (ERS) buttons
                val ersButtonColor = if (viewModel.ersBoostInput) Color(0xFF9C27B0) else Color(0x359C27B0)
                drawCircle(color = ersButtonColor, radius = 9f, center = Offset(cx + 55f, cy + 30f))

                // Rotary dials in center
                drawCircle(color = Color.DarkGray, radius = 10f, center = Offset(cx - 25f, cy + 40f))
                drawCircle(color = Color.White, radius = 4f, center = Offset(cx - 25f, cy + 40f))
                drawCircle(color = Color.DarkGray, radius = 10f, center = Offset(cx + 25f, cy + 40f))
                drawCircle(color = Color.White, radius = 4f, center = Offset(cx + 25f, cy + 40f))
            }

            // High-fidelity glowing central telemetry screen
            Box(
                modifier = Modifier
                    .size(width = 126.dp, height = 80.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFF08090C))
                    .border(1.5.dp, Color(0xFF2B2D31), RoundedCornerShape(6.dp))
                    .align(Alignment.Center)
                    .padding(5.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Row 1: Embedded Shift Lights inside LCD
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        for (i in 0 until 8) {
                            val lightRpmThreshold = 6000f + (i * 1100f)
                            val isLightOn = viewModel.rpmValue > lightRpmThreshold
                            val ledColor = when {
                                !isLightOn -> Color(0xFF131418)
                                i < 3 -> Color(0xFF00FF66)
                                i < 6 -> Color(0xFFFF2A2A)
                                else -> Color(0xFF00D2FF)
                            }
                            Box(
                                modifier = Modifier
                                    .size(width = 10.dp, height = 5.dp)
                                    .clip(RoundedCornerShape(1.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            colors = if (isLightOn) {
                                                listOf(Color.White, ledColor)
                                            } else {
                                                listOf(ledColor, ledColor.copy(alpha = 0.25f))
                                            }
                                        )
                                    )
                            )
                        }
                    }

                    // Row 2: Live telemetry digits
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(vertical = 1.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Left telemetry (Speed)
                        Column(
                            horizontalAlignment = Alignment.Start,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "SPEED",
                                color = Color.Gray,
                                fontSize = 7.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = viewModel.speedText,
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "KM/H",
                                color = Color.DarkGray,
                                fontSize = 6.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        // Center gear box
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFF14171E)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = viewModel.gearText,
                                color = if (viewModel.gearText == "N" || viewModel.gearText == "R") SpeedYellow else Color(0xFFE10600),
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        // Right telemetry (Battery / ERS)
                        Column(
                            horizontalAlignment = Alignment.End,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "BATTERY",
                                color = Color.Gray,
                                fontSize = 7.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${viewModel.ersPct.toInt()}%",
                                color = ErsTeal,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = if (viewModel.ersBoostInput) "BOOST" else "HARVEST",
                                color = if (viewModel.ersBoostInput) ErsTeal else Color.DarkGray,
                                fontSize = 6.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Row 3: Status / flags / damage
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF0F1116))
                            .padding(vertical = 1.dp, horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val drsLabel = when (viewModel.drsState) {
                            0 -> "DRS OFF"
                            1 -> "DRS AVL"
                            else -> "DRS ACT"
                        }
                        val drsColor = when (viewModel.drsState) {
                            0 -> Color.DarkGray
                            1 -> SpeedYellow
                            else -> Color(0xFF4CAF50)
                        }
                        Text(
                            text = drsLabel,
                            color = drsColor,
                            fontSize = 7.5.sp,
                            fontWeight = FontWeight.Bold
                        )

                        val damageText = "DMG: ${(viewModel.damagePct * 100).toInt()}%"
                        val damageColor = if (viewModel.damagePct > 0.4f) FormulaRed else if (viewModel.damagePct > 0f) SpeedYellow else Color.Gray
                        Text(
                            text = damageText,
                            color = damageColor,
                            fontSize = 7.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TrackMinimap(
    track: Track,
    player: Car,
    aiCars: List<Car>,
    modifier: Modifier = Modifier
) {
    val waypoints = track.waypoints
    if (waypoints.isEmpty()) return

    // Find bounds
    var minX = Float.MAX_VALUE
    var maxX = Float.MIN_VALUE
    var minY = Float.MAX_VALUE
    var maxY = Float.MIN_VALUE
    for (wp in waypoints) {
        if (wp.x < minX) minX = wp.x
        if (wp.x > maxX) maxX = wp.x
        if (wp.y < minY) minY = wp.y
        if (wp.y > maxY) maxY = wp.y
    }

    val widthRange = (maxX - minX).coerceAtLeast(1f)
    val heightRange = (maxY - minY).coerceAtLeast(1f)

    Box(
        modifier = modifier
            .size(105.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xC007070B))
            .border(1.dp, Color(0x25FFFFFF), RoundedCornerShape(8.dp))
            .padding(6.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val canvasW = size.width
            val canvasH = size.height

            // Scale to fit canvas, keeping aspect ratio centered
            val scale = minOf(canvasW / widthRange, canvasH / heightRange) * 0.85f
            val offsetX = (canvasW - widthRange * scale) / 2f - minX * scale
            val offsetY = (canvasH - heightRange * scale) / 2f - minY * scale

            // 1. Draw track layout outline
            val path = Path()
            val first = waypoints.first()
            path.moveTo(first.x * scale + offsetX, first.y * scale + offsetY)
            for (i in 1 until waypoints.size) {
                val wp = waypoints[i]
                path.lineTo(wp.x * scale + offsetX, wp.y * scale + offsetY)
            }
            path.close()

            // Outer thick subtle glow
            drawPath(
                path = path,
                color = Color.White.copy(alpha = 0.12f),
                style = Stroke(width = 5.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // Inner solid sharp line
            drawPath(
                path = path,
                color = Color.White.copy(alpha = 0.75f),
                style = Stroke(width = 2.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // 2. Draw AI dots
            aiCars.forEach { ai ->
                val ax = ai.x * scale + offsetX
                val ay = ai.y * scale + offsetY
                val col = try { Color(android.graphics.Color.parseColor(ai.teamColorHex)) } catch (e: Exception) { FormulaRed }
                drawCircle(
                    color = col,
                    radius = 3f,
                    center = Offset(ax, ay)
                )
            }

            // 3. Draw Player dot
            val px = player.x * scale + offsetX
            val py = player.y * scale + offsetY
            
            // Pulsing highlight
            drawCircle(
                color = ErsTeal.copy(alpha = 0.5f),
                radius = 6f,
                center = Offset(px, py)
            )
            drawCircle(
                color = Color.White,
                radius = 3.2f,
                center = Offset(px, py)
            )
        }
    }
}
