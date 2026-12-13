package com.wakgoxo7.sezhuh.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wakgoxo7.sezhuh.core.config.GameConfig
import com.wakgoxo7.sezhuh.domain.model.ActScript
import com.wakgoxo7.sezhuh.domain.model.Attribute
import com.wakgoxo7.sezhuh.domain.model.BrokenSeam
import com.wakgoxo7.sezhuh.domain.model.Outcome
import com.wakgoxo7.sezhuh.domain.model.RoundResult
import com.wakgoxo7.sezhuh.domain.model.StageClip
import com.wakgoxo7.sezhuh.domain.repository.PerformanceRepository
import com.wakgoxo7.sezhuh.domain.usecase.EvaluateJoinUseCase
import com.wakgoxo7.sezhuh.domain.usecase.GenerateActUseCase
import com.wakgoxo7.sezhuh.domain.usecase.ScoreJoinUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.min

class GameViewModel(
    private val performanceRepository: PerformanceRepository,
    private val generateAct: GenerateActUseCase,
    private val evaluateJoin: EvaluateJoinUseCase,
    private val scoreJoin: ScoreJoinUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(GameUiState())
    val state: StateFlow<GameUiState> = _state.asStateFlow()

    private val _results = Channel<RoundResult>(Channel.BUFFERED)
    val results: Flow<RoundResult> = _results.receiveAsFlow()

    private var currentRun = 0
    private var timedJob: Job? = null
    private var hintJob: Job? = null

    fun beginPerformance(runId: Int) {
        if (currentRun == runId && _state.value.ready) return
        currentRun = runId
        timedJob?.cancel()
        hintJob?.cancel()
        val act = generateAct(1, runId)
        _state.value = freshAct(GameUiState(ready = true), act)
    }

    fun selectClip(clipId: Int) {
        val current = _state.value
        if (current.isBusy || current.finished) return
        _state.value = recomputed(current.copy(selectedId = clipId))
    }

    fun flipSelected() {
        val current = _state.value
        val clip = current.selectedClip ?: return
        if (current.isBusy || current.finished || !clip.reversible) return
        val tray = current.tray.map {
            if (it.id == clip.id) it.copy(flipped = !it.flipped) else it
        }
        _state.value = recomputed(current.copy(tray = tray))
    }

    fun useHint() {
        val current = _state.value
        if (!current.canHint) return
        val fitting = current.tray.firstOrNull {
            evaluateJoin(current.seamState, it.effectiveOpen).isEmpty()
        } ?: current.tray.firstOrNull {
            it.reversible && evaluateJoin(current.seamState, it.effectiveClose).isEmpty()
        }
        _state.value = current.copy(
            hintsLeft = current.hintsLeft - 1,
            score = max(0, current.score - GameConfig.HINT_COST),
            applause = GameConfig.APPLAUSE_MIN,
            hintedId = fitting?.id
        )
        hintJob?.cancel()
        hintJob = viewModelScope.launch {
            delay(GameConfig.HINT_PULSE_MS)
            _state.value = _state.value.copy(hintedId = null)
        }
    }

    fun recallLast() {
        val current = _state.value
        if (!current.canRecall) return
        val last = current.placed.last()
        val placed = current.placed.dropLast(1)
        val seam = placed.lastOrNull()?.effectiveClose ?: current.openingCue
        _state.value = recomputed(
            current.copy(
                placed = placed,
                tray = current.tray + last,
                selectedId = last.id,
                seamState = seam,
                score = max(0, current.score - GameConfig.RECALL_COST),
                applause = GameConfig.APPLAUSE_MIN,
                cutsJoined = max(0, current.cutsJoined - 1),
                hintedId = null
            )
        )
    }

    fun dropClip() {
        val current = _state.value
        if (current.isBusy || current.finished || !current.ready) return
        val clip = current.selectedClip ?: current.tray.firstOrNull() ?: return
        val missed = evaluateJoin(current.seamState, clip.effectiveOpen)
        if (missed.isEmpty()) joinClip(current, clip) else fumbleClip(current, clip, missed)
    }

    fun pauseRound() {
        timedJob?.cancel()
        hintJob?.cancel()
        if (_state.value.isBusy) {
            _state.value = _state.value.copy(isBusy = false)
        }
    }

    override fun onCleared() {
        timedJob?.cancel()
        hintJob?.cancel()
        super.onCleared()
    }

    private fun joinClip(current: GameUiState, clip: StageClip) {
        val gained = scoreJoin(current.applause)
        val applause = min(current.applause + GameConfig.APPLAUSE_STEP, GameConfig.APPLAUSE_MAX)
        _state.value = current.copy(
            placed = current.placed + clip,
            tray = current.tray.filterNot { it.id == clip.id },
            selectedId = null,
            hintedId = null,
            mismatches = emptySet(),
            seamState = clip.effectiveClose,
            score = current.score + gained,
            applause = applause,
            bestApplause = max(current.bestApplause, applause),
            cutsJoined = current.cutsJoined + 1,
            isBusy = true,
            joinTick = current.joinTick + 1
        )
        timedJob?.cancel()
        timedJob = viewModelScope.launch {
            delay(GameConfig.JOIN_ANIMATION_MS)
            val after = _state.value
            if (after.placed.size >= after.slots) {
                completeAct(after)
            } else {
                _state.value = after.copy(isBusy = false)
            }
        }
    }

    private fun fumbleClip(current: GameUiState, clip: StageClip, missed: Set<Attribute>) {
        _state.value = current.copy(
            selectedId = clip.id,
            mismatches = missed,
            fumbles = current.fumbles + 1,
            applause = GameConfig.APPLAUSE_MIN,
            hintedId = null,
            isBusy = true,
            shakeTick = current.shakeTick + 1
        )
        timedJob?.cancel()
        timedJob = viewModelScope.launch {
            delay(GameConfig.FUMBLE_SHAKE_MS)
            val after = _state.value
            if (after.fumbles >= GameConfig.MAX_FUMBLES) {
                finishRound(
                    after.copy(isBusy = false),
                    Outcome.HECKLED_OFF,
                    BrokenSeam(after.seamState, clip.effectiveOpen, missed)
                )
            } else {
                _state.value = after.copy(isBusy = false)
            }
        }
    }

    private fun completeAct(current: GameUiState) {
        val bonus = GameConfig.ACT_BONUS_PER_ACT * current.actNumber
        val scored = current.copy(
            score = current.score + bonus,
            actBonusTotal = current.actBonusTotal + bonus,
            actTick = current.actTick + 1
        )
        if (current.actNumber >= GameConfig.TOTAL_ACTS) {
            finishRound(scored.copy(isBusy = false), Outcome.CURTAIN_CALL, null)
            return
        }
        _state.value = scored.copy(isBusy = true)
        timedJob?.cancel()
        timedJob = viewModelScope.launch {
            delay(GameConfig.ACT_SWEEP_MS)
            val nextNumber = current.actNumber + 1
            val act = generateAct(nextNumber, currentRun)
            _state.value = freshAct(_state.value, act)
        }
    }

    private fun finishRound(current: GameUiState, outcome: Outcome, broken: BrokenSeam?) {
        val beaten = performanceRepository.saveRun(current.score, current.cutsJoined)
        val record = performanceRepository.record()
        _state.value = current.copy(finished = true, isBusy = true)
        viewModelScope.launch {
            _results.send(
                RoundResult(
                    outcome = outcome,
                    score = current.score,
                    cutsJoined = current.cutsJoined,
                    bestApplause = current.bestApplause,
                    actBonus = current.actBonusTotal,
                    newRecord = beaten,
                    bestScore = record.bestScore,
                    brokenSeam = broken
                )
            )
        }
    }

    private fun freshAct(base: GameUiState, act: ActScript): GameUiState = base.copy(
        ready = true,
        actNumber = act.actNumber,
        slots = act.slots,
        openingCue = act.openingCue,
        finaleState = act.finaleState,
        seamState = act.openingCue,
        placed = emptyList(),
        tray = act.tray,
        selectedId = null,
        hintedId = null,
        mismatches = emptySet(),
        isBusy = false,
        seed = act.seed
    )

    private fun recomputed(current: GameUiState): GameUiState {
        val clip = current.tray.firstOrNull { it.id == current.selectedId }
        val missed = if (clip == null) {
            emptySet()
        } else {
            evaluateJoin(current.seamState, clip.effectiveOpen)
        }
        return current.copy(mismatches = missed)
    }
}
