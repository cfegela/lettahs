package com.lettahs.data

import android.content.Context

data class GameStats(
    val played: Int = 0,
    val wins: Int = 0,
    val currentStreak: Int = 0,
    val maxStreak: Int = 0,
    /** Index i holds the number of wins solved in i + 1 guesses. */
    val guessDistribution: List<Int> = List(MAX_GUESSES) { 0 }
) {
    val winPercent: Int
        get() = if (played == 0) 0 else (wins * 100) / played

    fun recordWin(guessCount: Int): GameStats {
        val streak = currentStreak + 1
        return copy(
            played = played + 1,
            wins = wins + 1,
            currentStreak = streak,
            maxStreak = maxOf(maxStreak, streak),
            guessDistribution = guessDistribution.mapIndexed { i, n ->
                if (i == guessCount - 1) n + 1 else n
            }
        )
    }

    fun recordLoss(): GameStats = copy(played = played + 1, currentStreak = 0)

    companion object {
        const val MAX_GUESSES = 6
    }
}

interface StatsStore {
    fun load(): GameStats
    fun save(stats: GameStats)
}

class InMemoryStatsStore(initial: GameStats = GameStats()) : StatsStore {
    private var current = initial
    override fun load(): GameStats = current
    override fun save(stats: GameStats) {
        current = stats
    }
}

class SharedPrefsStatsStore(context: Context) : StatsStore {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun load(): GameStats {
        val distribution = prefs.getString(KEY_DISTRIBUTION, null)
            ?.split(',')
            ?.mapNotNull { it.toIntOrNull() }
            ?.takeIf { it.size == GameStats.MAX_GUESSES }
            ?: List(GameStats.MAX_GUESSES) { 0 }
        return GameStats(
            played = prefs.getInt(KEY_PLAYED, 0),
            wins = prefs.getInt(KEY_WINS, 0),
            currentStreak = prefs.getInt(KEY_CURRENT_STREAK, 0),
            maxStreak = prefs.getInt(KEY_MAX_STREAK, 0),
            guessDistribution = distribution
        )
    }

    override fun save(stats: GameStats) {
        prefs.edit()
            .putInt(KEY_PLAYED, stats.played)
            .putInt(KEY_WINS, stats.wins)
            .putInt(KEY_CURRENT_STREAK, stats.currentStreak)
            .putInt(KEY_MAX_STREAK, stats.maxStreak)
            .putString(KEY_DISTRIBUTION, stats.guessDistribution.joinToString(","))
            .apply()
    }

    private companion object {
        const val PREFS_NAME = "lettahs_stats"
        const val KEY_PLAYED = "played"
        const val KEY_WINS = "wins"
        const val KEY_CURRENT_STREAK = "current_streak"
        const val KEY_MAX_STREAK = "max_streak"
        const val KEY_DISTRIBUTION = "guess_distribution"
    }
}
