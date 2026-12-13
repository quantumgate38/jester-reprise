package com.wakgoxo7.sezhuh.core.navigation

import com.wakgoxo7.sezhuh.domain.model.RoundResult

sealed interface Screen {
    data object Splash : Screen
    data object Menu : Screen
    data object Rules : Screen
    data class Game(val runId: Int) : Screen
    data class GameOver(val result: RoundResult) : Screen
}
