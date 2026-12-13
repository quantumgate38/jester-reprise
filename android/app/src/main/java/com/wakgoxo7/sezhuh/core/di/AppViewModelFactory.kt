package com.wakgoxo7.sezhuh.core.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.wakgoxo7.sezhuh.domain.repository.PerformanceRepository
import com.wakgoxo7.sezhuh.domain.usecase.EvaluateJoinUseCase
import com.wakgoxo7.sezhuh.domain.usecase.GenerateActUseCase
import com.wakgoxo7.sezhuh.domain.usecase.ScoreJoinUseCase
import com.wakgoxo7.sezhuh.presentation.app.AppViewModel
import com.wakgoxo7.sezhuh.presentation.game.GameViewModel
import com.wakgoxo7.sezhuh.presentation.gameover.GameOverViewModel
import com.wakgoxo7.sezhuh.presentation.menu.MenuViewModel
import com.wakgoxo7.sezhuh.presentation.rules.RulesViewModel
import com.wakgoxo7.sezhuh.presentation.splash.SplashViewModel

class AppViewModelFactory(
    private val performanceRepository: PerformanceRepository,
    private val generateAct: GenerateActUseCase,
    private val evaluateJoin: EvaluateJoinUseCase,
    private val scoreJoin: ScoreJoinUseCase
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val created: ViewModel = when {
            modelClass.isAssignableFrom(AppViewModel::class.java) -> AppViewModel()
            modelClass.isAssignableFrom(SplashViewModel::class.java) -> SplashViewModel()
            modelClass.isAssignableFrom(MenuViewModel::class.java) ->
                MenuViewModel(performanceRepository)
            modelClass.isAssignableFrom(GameViewModel::class.java) ->
                GameViewModel(
                    performanceRepository = performanceRepository,
                    generateAct = generateAct,
                    evaluateJoin = evaluateJoin,
                    scoreJoin = scoreJoin
                )
            modelClass.isAssignableFrom(GameOverViewModel::class.java) ->
                GameOverViewModel(performanceRepository)
            modelClass.isAssignableFrom(RulesViewModel::class.java) -> RulesViewModel()
            else -> throw IllegalArgumentException(modelClass.name)
        }
        @Suppress("UNCHECKED_CAST")
        return created as T
    }
}
