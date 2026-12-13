package com.wakgoxo7.sezhuh.domain.model

enum class Pose { BOW, LEAP, TWIRL, KNEEL }

enum class Prop { BELLS, TORCH, SCEPTRE, BARE }

enum class StageMark { LEFT, CENTRE, RIGHT }

enum class Attribute { POSE, PROP, MARK }

data class ClipState(
    val pose: Pose,
    val prop: Prop,
    val mark: StageMark
)
