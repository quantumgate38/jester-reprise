package com.wakgoxo7.sezhuh.domain.usecase

import com.wakgoxo7.sezhuh.domain.model.ActScript

class VerifyActUseCase {

    operator fun invoke(act: ActScript): Boolean {
        var state = act.openingCue
        for (id in act.solutionIds) {
            val clip = act.tray.firstOrNull { it.id == id } ?: return false
            if (clip.open != state) return false
            state = clip.close
        }
        return state == act.finaleState
    }
}
