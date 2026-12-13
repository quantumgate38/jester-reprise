package com.wakgoxo7.sezhuh.domain.model

data class ActScript(
    val actNumber: Int,
    val slots: Int,
    val openingCue: ClipState,
    val finaleState: ClipState,
    val tray: List<StageClip>,
    val solutionIds: List<Int>,
    val seed: Long
)
