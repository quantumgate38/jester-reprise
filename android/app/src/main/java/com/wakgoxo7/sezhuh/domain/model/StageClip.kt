package com.wakgoxo7.sezhuh.domain.model

data class StageClip(
    val id: Int,
    val cueLine: String,
    val open: ClipState,
    val close: ClipState,
    val reversible: Boolean = false,
    val flipped: Boolean = false
) {
    val effectiveOpen: ClipState
        get() = if (flipped) close else open

    val effectiveClose: ClipState
        get() = if (flipped) open else close
}
