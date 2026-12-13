package com.wakgoxo7.sezhuh.presentation.rules

import androidx.lifecycle.ViewModel
import com.wakgoxo7.sezhuh.data.sample.SampleData
import com.wakgoxo7.sezhuh.domain.model.RuleStep
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class RulesUiState(
    val steps: List<RuleStep> = emptyList(),
    val cleanSeam: List<Boolean> = emptyList(),
    val brokenSeam: List<Boolean> = emptyList()
)

class RulesViewModel : ViewModel() {

    private val _state = MutableStateFlow(
        RulesUiState(
            steps = SampleData.ruleSteps,
            cleanSeam = SampleData.cleanSeam,
            brokenSeam = SampleData.brokenSeam
        )
    )
    val state: StateFlow<RulesUiState> = _state.asStateFlow()
}
