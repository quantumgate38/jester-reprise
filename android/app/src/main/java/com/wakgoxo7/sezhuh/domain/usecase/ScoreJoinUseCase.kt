package com.wakgoxo7.sezhuh.domain.usecase

import kotlin.math.roundToInt

class ScoreJoinUseCase(private val baseValue: Int) {

    operator fun invoke(applause: Float): Int = (baseValue * applause).roundToInt()
}
