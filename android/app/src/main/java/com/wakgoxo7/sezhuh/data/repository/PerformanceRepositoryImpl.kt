package com.wakgoxo7.sezhuh.data.repository

import com.wakgoxo7.sezhuh.data.local.PerformancePreferences
import com.wakgoxo7.sezhuh.domain.model.PerformanceRecord
import com.wakgoxo7.sezhuh.domain.repository.PerformanceRepository
import kotlin.math.max

class PerformanceRepositoryImpl(
    private val preferences: PerformancePreferences
) : PerformanceRepository {

    override fun record(): PerformanceRecord = PerformanceRecord(
        bestScore = preferences.bestScore(),
        longestChain = preferences.longestChain(),
        performances = preferences.performances()
    )

    override fun saveRun(score: Int, chain: Int): Boolean {
        val previousBest = preferences.bestScore()
        val beaten = score > previousBest
        preferences.store(
            bestScore = max(previousBest, score),
            longestChain = max(preferences.longestChain(), chain),
            performances = preferences.performances() + 1
        )
        return beaten
    }
}
