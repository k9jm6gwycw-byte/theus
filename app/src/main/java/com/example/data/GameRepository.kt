package com.example.data

import kotlinx.coroutines.flow.Flow

class GameRepository(private val leaderboardDao: LeaderboardDao) {
    val topScores: Flow<List<LeaderboardEntry>> = leaderboardDao.getTopScores()

    suspend fun insertScore(entry: LeaderboardEntry) {
        leaderboardDao.insertEntry(entry)
    }

    suspend fun getUserHighScore(email: String): Int {
        return leaderboardDao.getUserHighScore(email) ?: 0
    }

    suspend fun clearLeaderboard() {
        leaderboardDao.clearLeaderboard()
    }
}
