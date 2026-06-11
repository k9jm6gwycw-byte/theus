package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.GameData

@Composable
fun InstructionsScreen(
    username: String,
    onStartGame: () -> Unit
) {
    val bgGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF0F2C3F),
            Color(0xFF14354D),
            Color(0xFF0C2233)
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgGradient)
            .padding(20.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "WELCOME, $username!",
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFFFFB74D),
                fontFamily = FontFamily.SansSerif
            )

            Text(
                text = "THE STORY OF US HOSTEL SAMUI 🇹🇭",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF81D4FA),
                letterSpacing = 1.sp,
                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
            )

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0x2B1D394E)),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    item {
                        Text(
                            text = "Oh no! The beautiful hostel cats of Koh Samui are taking flying leaps from the bunk beds, pool bridges, and bar DJ decks! You must use the US Hostel Laundry Basket to catch them. Go go go!",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Normal,
                            color = Color(0xFFE0E0E0),
                            lineHeight = 20.sp,
                            textAlign = TextAlign.Justify,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        Text(
                            text = "HOW TO PLAY",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFFB74D),
                            modifier = Modifier.padding(vertical = 6.dp)
                        )

                        Text(
                            text = "• Touch and drag left/right anywhere on the screen, or use the Left/Right arrow tap buttons.\n" +
                                   "• Catch falling hostel cats (😸, 🐈, etc.) for scoring points!\n" +
                                   "• Grab superfood avocados (🥑) for a massive +75 bonus!\n" +
                                   "• Avoid junk items (Broken Bottles 🍾, Fish bones 🐟) — catching them subtracts points AND loses 1 of your 3 lives!\n" +
                                   "• Game ends when your 3 lives run out or the 60-second game timer hits 0.",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Normal,
                            color = Color(0xFFCFD8DC),
                            lineHeight = 18.sp,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )

                        HorizontalDivider(color = Color(0xFF1E3F56), thickness = 1.dp)

                        Text(
                            text = "MEET THE HOSTEL FELINE CREW",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF81D4FA),
                            modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                        )
                    }

                    items(GameData.HOSTEL_CATS) { cat ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 8.dp)
                        ) {
                            Text(
                                text = cat.emoji,
                                fontSize = 32.sp,
                                modifier = Modifier.padding(end = 12.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = cat.name,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "+${cat.score} PTS",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFFFFB74D),
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                                Text(
                                    text = cat.description,
                                    fontSize = 12.sp,
                                    color = Color(0xFFB0BEC5),
                                    lineHeight = 15.sp
                                )
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                        HorizontalDivider(color = Color(0xFF1E3F56), thickness = 1.dp)

                        Text(
                            text = "AVOID THESE DEBRIS",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFEF9A9A),
                            modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                        )
                    }

                    items(GameData.JUNK_ITEMS) { junk ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 8.dp)
                        ) {
                            Text(
                                text = junk.emoji,
                                fontSize = 32.sp,
                                modifier = Modifier.padding(end = 12.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = junk.name,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "${junk.penalty} PTS / -1 LIFE",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFFEF5350),
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                                Text(
                                    text = junk.description,
                                    fontSize = 12.sp,
                                    color = Color(0xFFB0BEC5),
                                    lineHeight = 15.sp
                                )
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                        HorizontalDivider(color = Color(0xFF1E3F56), thickness = 1.dp)

                        Text(
                            text = "👑 REWARD VOUCHER",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF81C784),
                            modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                        )
                        Text(
                            text = "Reach a high Score target of ${GameData.TARGET_SCORE} (95% Performance or 285 points) to unlock a 25% DISCOUNT ticket at the US Hostel Samui beachfront Restaurant & Bar!",
                            fontSize = 12.sp,
                            color = Color(0xFFCFD8DC),
                            lineHeight = 16.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onStartGame,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF81C784)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("start_adventure_button")
            ) {
                Text(
                    text = "I'M READY, START DROP GAME! 🎮",
                    color = Color(0xFF0F2C3F),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}
