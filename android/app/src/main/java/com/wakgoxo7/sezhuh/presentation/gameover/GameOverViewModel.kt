package com.wakgoxo7.sezhuh.presentation.gameover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wakgoxo7.sezhuh.domain.repository.PerformanceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GameOverUiState(
    val bestScore: Int = 0,
    val longestChain: Int = 0,
    val performances: Int = 0
)

class GameOverViewModel(
    private val performanceRepository: PerformanceRepository
) : ViewModel() {

    private val _state = MutableStateFlow(GameOverUiState())
    val state: StateFlow<GameOverUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            val record = performanceRepository.record()
            _state.update {
                it.copy(
                    bestScore = record.bestScore,
                    longestChain = record.longestChain,
                    performances = record.performances
                )
            }
        }
    }
}
