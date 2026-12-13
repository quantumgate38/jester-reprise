package com.wakgoxo7.sezhuh.presentation.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wakgoxo7.sezhuh.domain.repository.PerformanceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MenuViewModel(
    private val performanceRepository: PerformanceRepository
) : ViewModel() {

    private val _state = MutableStateFlow(MenuUiState())
    val state: StateFlow<MenuUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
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
