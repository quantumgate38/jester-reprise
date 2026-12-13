package com.wakgoxo7.sezhuh.presentation.game

import com.wakgoxo7.sezhuh.core.config.GameConfig
import com.wakgoxo7.sezhuh.domain.model.Attribute
import com.wakgoxo7.sezhuh.domain.model.ClipState
import com.wakgoxo7.sezhuh.domain.model.Pose
import com.wakgoxo7.sezhuh.domain.model.Prop
import com.wakgoxo7.sezhuh.domain.model.StageClip
import com.wakgoxo7.sezhuh.domain.model.StageMark

private val OPENING_PLACEHOLDER = ClipState(Pose.BOW, Prop.SCEPTRE, StageMark.CENTRE)

data class GameUiState(
    val ready: Boolean = false,
    val actNumber: Int = 1,
    val slots: Int = 3,
    val openingCue: ClipState = OPENING_PLACEHOLDER,
    val finaleState: ClipState = OPENING_PLACEHOLDER,
    val seamState: ClipState = OPENING_PLACEHOLDER,
    val placed: List<StageClip> = emptyList(),
    val tray: List<StageClip> = emptyList(),
    val selectedId: Int? = null,
    val hintedId: Int? = null,
    val mismatches: Set<Attribute> = emptySet(),
    val score: Int = 0,
    val applause: Float = GameConfig.APPLAUSE_MIN,
    val bestApplause: Float = GameConfig.APPLAUSE_MIN,
    val cutsJoined: Int = 0,
    val actBonusTotal: Int = 0,
    val fumbles: Int = 0,
    val hintsLeft: Int = GameConfig.HINTS_PER_RUN,
    val isBusy: Boolean = false,
    val finished: Boolean = false,
    val shakeTick: Int = 0,
    val joinTick: Int = 0,
    val actTick: Int = 0,
    val seed: Long = 0L
) {
    val selectedClip: StageClip?
        get() = tray.firstOrNull { it.id == selectedId }

    val canFlip: Boolean
        get() = selectedClip?.reversible == true && !isBusy && !finished

    val canRecall: Boolean
        get() = placed.isNotEmpty() && !isBusy && !finished

    val canHint: Boolean
        get() = hintsLeft > 0 && !isBusy && !finished && tray.isNotEmpty()
}
