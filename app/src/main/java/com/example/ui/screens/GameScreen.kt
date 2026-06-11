package com.example.ui.screens

import android.graphics.Paint
import android.graphics.Typeface
import android.view.KeyEvent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.GameState
import com.example.game.GameViewModel

@Composable
fun GameScreen(
    viewModel: GameViewModel,
    onNavigateBack: () -> Unit
) {
    val gameState by viewModel.gameState.collectAsState()
    val score by viewModel.score.collectAsState()
    val highScore by viewModel.highScore.collectAsState()
    val lives by viewModel.lives.collectAsState()
    val timeRemainingMillis by viewModel.timeRemainingMillis.collectAsState()
    val speedLevel by viewModel.speedLevel.collectAsState()

    val fallingItems by viewModel.fallingItems.collectAsState()
    val floatingPoints by viewModel.floatingPoints.collectAsState()
    val particles by viewModel.particles.collectAsState()
    val playerX by viewModel.playerX.collectAsState()
    val screenFlash by viewModel.screenFlash.collectAsState()

    val density = LocalDensity.current
    val focusRequester = FocusRequester()

    // Grab focus to support arrow keys/keyboard mapping
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    // Dynamic keyboard mapping (A/D or Arrow Keys)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .focusRequester(focusRequester)
            .onKeyEvent { keyEvent ->
                if (keyEvent.nativeKeyEvent.action == KeyEvent.ACTION_DOWN) {
                    when (keyEvent.nativeKeyEvent.keyCode) {
                        KeyEvent.KEYCODE_A, KeyEvent.KEYCODE_DPAD_LEFT -> {
                            viewModel.keyboardMove(-1)
                            true
                        }
                        KeyEvent.KEYCODE_D, KeyEvent.KEYCODE_DPAD_RIGHT -> {
                            viewModel.keyboardMove(1)
                            true
                        }
                        else -> false
                    }
                } else false
            }
    ) {
        // Main Screen Scaffold
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF07121E)) // Dark cosmic void background
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // --- TOP STATS HEADER BAR ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .background(Color(0x7A142538))
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Score Panel
                Column(horizontalAlignment = Alignment.Start) {
                    Text(
                        text = "SCORE",
                        color = Color(0xFF90CAF9),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "$score",
                        color = Color(0xFFFFB74D), // Sunny orange gold
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.testTag("score_text")
                    )
                }

                VerticalDivider(color = Color(0xFF1E354F), modifier = Modifier.padding(vertical = 12.dp))

                // High score
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "RECORD",
                        color = Color(0xFF90CAF9),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "$highScore",
                        color = Color(0xFF81D4FA),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }

                VerticalDivider(color = Color(0xFF1E354F), modifier = Modifier.padding(vertical = 12.dp))

                // Level / Speed Match Timeline
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "SPEED",
                        color = Color(0xFF90CAF9),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "x${"%.2f".format(1.0f + (speedLevel - 1) * 0.15f)}",
                        color = Color(0xFFFFE082),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }

                VerticalDivider(color = Color(0xFF1E354F), modifier = Modifier.padding(vertical = 12.dp))

                // Match time
                val seconds = (timeRemainingMillis / 1000).toInt()
                val minutes = seconds / 60
                val displaySeconds = seconds % 60
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "TIME",
                        color = Color(0xFF90CAF9),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "%01d:%02d".format(minutes, displaySeconds),
                        color = if (seconds <= 10) Color(0xFFE57373) else Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace
                    )
                }

                VerticalDivider(color = Color(0xFF1E354F), modifier = Modifier.padding(vertical = 12.dp))

                // Lives (paw indicators or hearts)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "🐾".repeat(lives).ifEmpty { "💀" },
                        fontSize = 18.sp,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                }

                // Pause button
                IconButton(
                    onClick = { viewModel.pauseGame() },
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(Color(0xFF37474F)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "⏸",
                            color = Color.White,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // --- MAIN GAMEPLAY CANVAS ---
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(
                        if (screenFlash) Color(0x3BFF5252) else Color.Transparent
                    )
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            viewModel.moveCatcherDelta(dragAmount.x, size.width.toFloat())
                        }
                    }
            ) {
                val canvasWidth = maxWidth
                val canvasHeight = maxHeight

                // Linear gradient for atmospheric Koh Samui twilight sky background
                val sunsetSkyBrush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0F1E36), // Deep ocean sky
                        Color(0xFF1C3A5A), // Soft evening navy
                        Color(0xFF2C557E), // Twilight sunset hue
                        Color(0xFFFFCC80)  // Golden horizon sand line near bottom
                    )
                )

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val actualWidth = size.width
                    val actualHeight = size.height

                    // Coordinate converter matrices
                    val toPixelX = actualWidth / 1000f
                    val toPixelY = actualHeight / 1600f

                    // 1. Draw environmental twilight gradient
                    drawRect(
                        brush = sunsetSkyBrush,
                        topLeft = Offset(0f, 0f),
                        size = size
                    )

                    // 2. Draw Koh Samui ocean rolling waves in the distance
                    drawIntoCanvas { canvas ->
                        val paint = Paint().apply {
                            color = Color(0x240288D1).toArgb() // Ocean wave overlay
                            style = Paint.Style.FILL
                        }
                        // Simple wave curves
                        canvas.nativeCanvas.drawOval(
                            -100f, actualHeight * 0.72f, actualWidth + 100f, actualHeight * 0.98f, paint
                        )
                    }

                    // 3. Draw sunny sandy beach floor at the very bottom
                    drawRect(
                        color = Color(0xFFD7CCC8), // Coral sand beach
                        topLeft = Offset(0f, actualHeight * 0.9f),
                        size = Size(actualWidth, actualHeight * 0.1f)
                    )

                    // 4. Draw player's catcher basket at virtual Y = 1420
                    val pWidthPx = viewModel.playerWidth * toPixelX
                    val pHeightPx = viewModel.playerHeight * toPixelY
                    val px = playerX * toPixelX
                    val py = 1420f * toPixelY

                    // Draw glowing net base
                    drawRoundRect(
                        color = Color(0xFF4DB6AC), // Cyan sea net
                        topLeft = Offset(px, py),
                        size = Size(pWidthPx, pHeightPx),
                        cornerRadius = CornerRadius(14f, 14f)
                    )

                    // Draw inner soft basket cushion layer
                    drawRoundRect(
                        color = Color(0xFFD1C4E9), // Light purple welcoming blanket
                        topLeft = Offset(px + 10f, py + 8f),
                        size = Size(pWidthPx - 20f, pHeightPx - 16f),
                        cornerRadius = CornerRadius(10f, 10f)
                    )

                    // Draw text label on catcher net
                    drawIntoCanvas { canvas ->
                        val paint = Paint().apply {
                            color = Color(0xFF004D40).toArgb()
                            textSize = 12.dp.toPx()
                            typeface = Typeface.DEFAULT_BOLD
                            textAlign = Paint.Align.CENTER
                        }
                        canvas.nativeCanvas.drawText(
                            "🧺 US LAUNDRY NET",
                            px + pWidthPx / 2f,
                            py + pHeightPx * 0.65f,
                            paint
                        )
                    }

                    // 5. Render active falling items (Cats, Avocados, Junk)
                    fallingItems.forEach { item ->
                        val itemPxX = item.x * toPixelX
                        val itemPxY = item.y * toPixelY
                        val sizeRadius = item.size / 2f * toPixelX

                        // Draw distinct glowing neon status halo behind item
                        val haloColor = when (item.emoji) {
                            "🥑" -> Color(0x4481C784) // green splash for avo
                            "🍾", "🐟", "🩴" -> Color(0x55E57373) // red glow for junk
                            else -> Color(0x44FFB74D) // orange warmth for cats
                        }

                        drawCircle(
                            color = haloColor,
                            radius = sizeRadius + 18f,
                            center = Offset(itemPxX, itemPxY)
                        )

                        // Draw centered emoji character with compose-native rotation transform
                        rotate(degrees = item.rotation, pivot = Offset(itemPxX, itemPxY)) {
                            drawIntoCanvas { canvas ->
                                val textPaint = Paint().apply {
                                    textSize = (item.size * 0.72f) * toPixelX
                                    textAlign = Paint.Align.CENTER
                                }
                                val baselineOffset = (textPaint.textSize / 3f)
                                canvas.nativeCanvas.drawText(
                                    item.emoji,
                                    itemPxX,
                                    itemPxY + baselineOffset,
                                    textPaint
                                )
                            }
                        }
                    }

                    // 6. Draw visual fireworks blast particles
                    particles.forEach { particle ->
                        drawCircle(
                            color = particle.color.copy(alpha = (1f - (particle.age.toFloat() / particle.maxAge)).coerceIn(0f, 1f)),
                            radius = particle.size * (1f - (particle.age.toFloat() / particle.maxAge)),
                            center = Offset(particle.x * toPixelX, particle.y * toPixelY)
                        )
                    }

                    // 7. Draw floating popups (+10 scores, -25 warns etc)
                    floatingPoints.forEach { textItem ->
                        drawIntoCanvas { canvas ->
                            val floatPaint = Paint().apply {
                                textSize = 16.dp.toPx()
                                color = textItem.color.toArgb()
                                typeface = Typeface.DEFAULT_BOLD
                                textAlign = Paint.Align.CENTER
                                // Slowly fade out as it ages
                                val progress = textItem.age.toFloat() / textItem.maxAge
                                alpha = ((1f - progress) * 255).toInt().coerceIn(0, 255)
                            }
                            canvas.nativeCanvas.drawText(
                                textItem.text,
                                textItem.x * toPixelX,
                                textItem.y * toPixelY,
                                floatPaint
                            )
                        }
                    }
                }
            }

            // --- BOTTOM CONTROLLER BUTTONS FOR ACCESSIBILITY ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp, horizontal = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Arrow Catcher Controller
                Button(
                    onClick = { viewModel.tapMoveLeft() },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0x56233E5A)),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .size(height = 54.dp, width = 110.dp)
                        .testTag("key_left_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowLeft,
                        contentDescription = "Move Left",
                        tint = Color.White,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Text(
                    text = "🖥️ SWIPE OR TAP TO MOVE",
                    color = Color(0xFF4F7E9F),
                    fontSize = 11.sp,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                // Right Arrow Catcher Controller
                Button(
                    onClick = { viewModel.tapMoveRight() },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0x56233E5A)),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .size(height = 54.dp, width = 110.dp)
                        .testTag("key_right_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowRight,
                        contentDescription = "Move Right",
                        tint = Color.White,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }
        }

        // --- PAUSED OVERLAY GAMESTATE ---
        if (gameState == GameState.PAUSED) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xD0040A10)),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF142435)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 16.dp),
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "🍹 PAUSED",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFFFFB74D),
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        Text(
                            text = "Take a sip of Mojito! Your cats are waiting patiently in Samui hostel bunk beds.",
                            fontSize = 13.sp,
                            color = Color(0xFFCFD8DC),
                            textAlign = TextAlign.Center,
                            lineHeight = 18.sp,
                            modifier = Modifier.padding(bottom = 24.dp)
                        )

                        Button(
                            onClick = { viewModel.resumeGame() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF81C784)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("resume_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Resume Icon",
                                tint = Color(0xFF142435),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "RESUME GAMEPLAY 🎮",
                                color = Color(0xFF142435),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = {
                                viewModel.logout()
                                onNavigateBack()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE57373)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("quit_button")
                        ) {
                            Text(
                                text = "QUIT TO LOBBY 🚪",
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

private fun Paint.isFlipped(): Boolean {
    return false
}
