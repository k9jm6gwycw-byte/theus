package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "leaderboard")
data class LeaderboardEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val email: String,
    val score: Int,
    val performancePercentage: Float,
    val rewardUnlocked: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)
