package com.example.game

import androidx.compose.ui.graphics.Color

enum class ItemType {
    CAT,
    AVOCADO,
    JUNK
}

data class CatType(
    val id: Int,
    val name: String,
    val emoji: String,
    val score: Int,
    val description: String,
    val tint: Color = Color.Unspecified
)

data class JunkType(
    val id: Int,
    val name: String,
    val emoji: String,
    val penalty: Int,
    val description: String
)

object GameData {
    val HOSTEL_CATS = listOf(
        CatType(1, "Sleepy Lounge Bag", "😸", 10, "Loves nap times on the US Hostel lobby beanbags."),
        CatType(2, "Lobby Concierge", "🐈", 15, "Greeting guests and demanding head scratches at check-in."),
        CatType(3, "DJ Purr-fect", "🦁", 20, "Spins the absolute coolest beats at US Samui Pool Bar."),
        CatType(4, "Poolside Sunbather", "😹", 25, "Enjoys sipping catnip by the beautiful Samui pool."),
        CatType(5, "Pad Thai Chef", "🐯", 30, "Monitors pad thai wok tossing in the hostel restaurant."),
        CatType(6, "Bunk Bed Hopper", "😻", 35, "Jumps from bunk to bunk seeking cozy midnight cuddles."),
        CatType(7, "US Hostel Manager", "🐈‍⬛", 40, "Official feline boss of the hostel, very distinguished!"),
        CatType(8, "Sunset Beach Rover", "🙀", 45, "Likes sandy paws and chasing beach crabs during orange sunsets."),
        CatType(9, "Samui King Emperor", "👑", 50, "The supreme feline king resting on a pile of hostel towels.")
    )

    val JUNK_ITEMS = listOf(
        JunkType(1, "Smashed Beer Bottle", "🍾", -25, "Ouch! Watch out for broken glass by the pool!"),
        JunkType(2, "Rotten Sunken Fish", "🐟", -15, "Super smelly beach debris. Do not catch!"),
        JunkType(3, "Single Lost Flip-flop", "🩴", -20, "Smelly discarded sandal from a night out.")
    )

    const val AVOCADO_EMOJI = "🥑"
    const val AVOCADO_SCORE = 75
    const val TARGET_SCORE = 300 // Standard target score to earn the 25% reward
}

data class FallingItem(
    val id: Long,
    val x: Float, // Virtual coordinate in [0..1000]
    val y: Float, // Virtual coordinate in [0..1600]
    val type: ItemType,
    val emoji: String,
    val pointValue: Int, // Positive for score, negative for junk penalty
    val name: String,
    val size: Float = 95f, // Collision radius/bounding radius
    val rotation: Float = 0f,
    val rotationSpeed: Float = 0f
)

data class FloatingPoint(
    val id: Long,
    val x: Float,
    val y: Float,
    val text: String,
    val color: Color,
    val age: Int,
    val maxAge: Int = 24 // Number of ticks (approx 0.8 seconds at 30fps)
)

data class CatchParticle(
    val id: Long,
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val color: Color,
    val size: Float,
    val age: Int,
    val maxAge: Int = 15
)
