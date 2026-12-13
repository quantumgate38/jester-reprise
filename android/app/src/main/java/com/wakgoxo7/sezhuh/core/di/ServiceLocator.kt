package com.wakgoxo7.sezhuh.core.di

import android.content.Context
import androidx.lifecycle.ViewModelProvider
import com.wakgoxo7.sezhuh.core.config.GameConfig
import com.wakgoxo7.sezhuh.data.local.PerformancePreferences
import com.wakgoxo7.sezhuh.data.repository.PerformanceRepositoryImpl
import com.wakgoxo7.sezhuh.data.sample.SampleData
import com.wakgoxo7.sezhuh.domain.usecase.EvaluateJoinUseCase
import com.wakgoxo7.sezhuh.domain.usecase.GenerateActUseCase
import com.wakgoxo7.sezhuh.domain.usecase.ScoreJoinUseCase
import com.wakgoxo7.sezhuh.domain.usecase.VerifyActUseCase

object ServiceLocator {

    private var viewModelFactory: AppViewModelFactory? = null

    fun init(context: Context) {
        if (viewModelFactory != null) return
        val preferences = PerformancePreferences(context)
        val repository = PerformanceRepositoryImpl(preferences)
        val generateAct = GenerateActUseCase(SampleData.cueLines, VerifyActUseCase())
        viewModelFactory = AppViewModelFactory(
            performanceRepository = repository,
            generateAct = generateAct,
            evaluateJoin = EvaluateJoinUseCase(),
            scoreJoin = ScoreJoinUseCase(GameConfig.JOIN_BASE_SCORE)
        )
    }

    fun factory(): ViewModelProvider.Factory = requireNotNull(viewModelFactory)
}
