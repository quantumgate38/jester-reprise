package com.wakgoxo7.sezhuh.domain.model

enum class Outcome { CURTAIN_CALL, HECKLED_OFF }

data class BrokenSeam(
    val from: ClipState,
    val to: ClipState,
    val missed: Set<Attribute>
)

data class RoundResult(
    val outcome: Outcome,
    val score: Int,
    val cutsJoined: Int,
    val bestApplause: Float,
    val actBonus: Int,
    val newRecord: Boolean,
    val bestScore: Int,
    val brokenSeam: BrokenSeam?
)
