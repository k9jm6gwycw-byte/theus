package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.GameData
import com.example.game.GameViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun EndScreen(
    viewModel: GameViewModel,
    onRestart: () -> Unit
) {
    val context = LocalContext.current
    val score by viewModel.score.collectAsState()
    val highScore by viewModel.highScore.collectAsState()
    val performancePercentage by viewModel.performancePercentage.collectAsState()
    val rewardUnlocked by viewModel.unlockedReward.collectAsState()
    val leaderboardEntries by viewModel.leaderboardEntries.collectAsState(initial = emptyList())
    val userEmail by viewModel.userEmail.collectAsState()

    val bgGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF0F172A), // Soft dark slate background
            Color(0xFF1E293B),
            Color(0xFF0F172A)
        )
    )

    // Helper to launch links safely
    val openUrl = { urlStr: String ->
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(urlStr))
            context.startActivity(intent)
        } catch (_: Exception) {
            // fallback
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgGradient)
            .padding(16.dp)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Match Result Banner
            item {
                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "🏆 MATCH OVER 🏆",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFFFFB74D), // Golden Sand Accent
                    fontFamily = FontFamily.SansSerif,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                Text(
                    text = "US HOSTEL CAT DROP CHALLENGE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF94A3B8),
                    letterSpacing = 1.5.sp,
                    modifier = Modifier.padding(bottom = 20.dp)
                )
            }

            // Stats Cards Row
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Final Score Box
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "FINAL SCORE",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF94A3B8)
                            )
                            Text(
                                text = "$score",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFFFFB74D),
                                modifier = Modifier.testTag("final_score_text")
                            )
                        }
                    }

                    // Performance Ratio Box
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "PERFORMANCE",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF94A3B8)
                            )
                            Text(
                                text = "${"%.1f".format(performancePercentage)}%",
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Black,
                                color = if (rewardUnlocked) Color(0xFF81C784) else Color(0xFFE57373)
                            )
                        }
                    }
                }
            }

            // --- VOUCHER REWARD BLOCK ---
            item {
                if (rewardUnlocked) {
                    // Beautiful Golden glow voucher Card!
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1B3A24)), // Dark emerald base
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(2.dp, Color(0xFF81C784), RoundedCornerShape(20.dp))
                            .padding(bottom = 24.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "🎟️ US HOSTEL VOUCHER UNLOCKED 🎟️",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF81C784),
                                letterSpacing = 1.sp,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )

                            Text(
                                text = "25% DISCOUNT",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )

                            Text(
                                text = "at US Hostel Restaurant & Pool Bar",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFFA5D6A7),
                                modifier = Modifier.padding(bottom = 12.dp)
                            )

                            // Voucher ticket style dashed line separation
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(2.dp)
                                    .background(Color(0xFF81C784))
                                    .padding(vertical = 12.dp)
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "CLAIM VOUCHER V-CODE",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFA5D6A7)
                            )

                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0x3B000000)),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.padding(vertical = 6.dp)
                            ) {
                                Text(
                                    text = "USCATDROP25",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = Color(0xFFFFD54F),
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                                )
                            }

                            Text(
                                text = "Take a screenshot of this screen and present it to the reception desk or front pool bar staff at US Hostel Samui, Thailand to claim!",
                                fontSize = 11.sp,
                                color = Color(0xFFE8F5E9),
                                textAlign = TextAlign.Center,
                                lineHeight = 15.sp,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }
                    }
                } else {
                    // Try again teaser card
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF2C1E1E)), // alert crimson glow
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFFEF5350), RoundedCornerShape(16.dp))
                            .padding(bottom = 24.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "😿",
                                fontSize = 28.sp,
                                modifier = Modifier.padding(end = 12.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "ALMOST THERE!",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFFEF5350)
                                )
                                Text(
                                    text = "You scored $score pts (${"%.1f".format(performancePercentage)}%). Score at least ${GameData.TARGET_SCORE} (95% performance) to unlock the voucher reward!",
                                    fontSize = 12.sp,
                                    color = Color(0xFFFFCDD2),
                                    lineHeight = 15.sp
                                )
                            }
                        }
                    }
                }
            }

            // --- SOCIAL CHANNELS INTERACTION SHARDS ---
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xF0101F30)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "CONNECT WITH US HOSTEL SAMUI 🏝️",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF64B5F6),
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        // 1. Web Link Button
                        Button(
                            onClick = { openUrl("https://ushostelsamui.com") },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF155E75)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("open_website_button")
                        ) {
                            Text(
                                text = "🌐 OPEN OFFICIAL WEBSITE",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // 2. Instagram Link Button
                        Button(
                            onClick = { openUrl("https://www.instagram.com/us_hostel_samui/") },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB91C1C)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("open_instagram_button")
                        ) {
                            Text(
                                text = "📸 OPEN INSTAGRAM PROFILE",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // 3. YouTube Link Button
                        Button(
                            onClick = { openUrl("https://www.youtube.com/@UsHostelSamu%C4%B1") },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF991B1B)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("open_youtube_button")
                        ) {
                            Text(
                                text = "🎥 OPEN YOUTUBE VIDEO TOURS",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // --- REBOOT THE ADVENTURE ---
            item {
                Button(
                    onClick = onRestart,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFB74D)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("restart_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Restart Icon",
                        tint = Color(0xFF0F172A),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "PLAY AGAIN! 😸🎮",
                        color = Color(0xFF0F172A),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }

            // --- LOCAL LEADERBOARD SQLITE ROOM HIGH-SCORES ---
            item {
                Text(
                    text = "🏆 US HOSTEL SAMUI LEADERBOARD",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }

            if (leaderboardEntries.isEmpty()) {
                item {
                    Text(
                        text = "No leaderboard records yet. Start dropping cats!",
                        fontSize = 12.sp,
                        color = Color(0xFF64748B),
                        modifier = Modifier.padding(bottom = 24.dp)
                    )
                }
            } else {
                itemsIndexed(leaderboardEntries) { index, entry ->
                    val isCurrentUser = entry.email == userEmail
                    val cardBg = if (isCurrentUser) Color(0x36FFB74D) else Color(0x1F334155)
                    val cardBorder = if (isCurrentUser) Color(0xFFFFB74D) else Color.Transparent

                    Card(
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = cardBg),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .then(
                                if (isCurrentUser) Modifier.border(1.dp, cardBorder, RoundedCornerShape(10.dp))
                                else Modifier
                            )
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "#${index + 1}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFFB74D),
                                modifier = Modifier.width(36.dp)
                            )

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = entry.username,
                                    fontSize = 13.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date(entry.timestamp)),
                                    fontSize = 10.sp,
                                    color = Color(0xFF94A3B8)
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${entry.score} pts",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                                if (entry.rewardUnlocked) {
                                    Text(
                                        text = "🎟️ Voucher",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF81C784)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Margin bottom
            item {
                Spacer(modifier = Modifier.height(40.dp))

                Button(
                    onClick = { viewModel.clearScores() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    modifier = Modifier.padding(bottom = 30.dp)
                ) {
                    Text(
                        text = "Reset Scores Leaderboard 🗑️",
                        color = Color(0xFF64748B),
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}
