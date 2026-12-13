package com.wakgoxo7.sezhuh.domain.repository

import com.wakgoxo7.sezhuh.domain.model.PerformanceRecord

interface PerformanceRepository {
    fun record(): PerformanceRecord
    fun saveRun(score: Int, chain: Int): Boolean
}
