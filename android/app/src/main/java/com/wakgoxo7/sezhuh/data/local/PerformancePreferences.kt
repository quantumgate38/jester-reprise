package com.wakgoxo7.sezhuh.data.local

import android.content.Context
import android.content.SharedPreferences

class PerformancePreferences(context: Context) {

    private val preferences: SharedPreferences =
        context.getSharedPreferences(STORE_NAME, Context.MODE_PRIVATE)

    fun bestScore(): Int = preferences.getInt(KEY_BEST_SCORE, 0)

    fun longestChain(): Int = preferences.getInt(KEY_LONGEST_CHAIN, 0)

    fun performances(): Int = preferences.getInt(KEY_PERFORMANCES, 0)

    fun store(bestScore: Int, longestChain: Int, performances: Int) {
        preferences.edit()
            .putInt(KEY_BEST_SCORE, bestScore)
            .putInt(KEY_LONGEST_CHAIN, longestChain)
            .putInt(KEY_PERFORMANCES, performances)
            .apply()
    }

    private companion object {
        const val STORE_NAME = "jester_reprise_store"
        const val KEY_BEST_SCORE = "best_score"
        const val KEY_LONGEST_CHAIN = "longest_chain"
        const val KEY_PERFORMANCES = "performances_completed"
    }
}
