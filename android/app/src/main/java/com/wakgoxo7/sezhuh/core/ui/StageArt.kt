package com.wakgoxo7.sezhuh.core.ui

import com.wakgoxo7.sezhuh.R
import com.wakgoxo7.sezhuh.domain.model.Attribute
import com.wakgoxo7.sezhuh.domain.model.Pose
import com.wakgoxo7.sezhuh.domain.model.Prop
import com.wakgoxo7.sezhuh.domain.model.StageMark

object StageArt {

    fun poseArt(pose: Pose): Int = when (pose) {
        Pose.BOW -> R.drawable.sprite_1
        Pose.LEAP -> R.drawable.sprite_2
        Pose.TWIRL -> R.drawable.sprite_3
        Pose.KNEEL -> R.drawable.sprite_4
    }

    fun poseLabel(pose: Pose): Int = when (pose) {
        Pose.BOW -> R.string.pose_bow
        Pose.LEAP -> R.string.pose_leap
        Pose.TWIRL -> R.string.pose_twirl
        Pose.KNEEL -> R.string.pose_kneel
    }

    fun propLabel(prop: Prop): Int = when (prop) {
        Prop.BELLS -> R.string.prop_bells
        Prop.TORCH -> R.string.prop_torch
        Prop.SCEPTRE -> R.string.prop_sceptre
        Prop.BARE -> R.string.prop_bare
    }

    fun markLabel(mark: StageMark): Int = when (mark) {
        StageMark.LEFT -> R.string.mark_left
        StageMark.CENTRE -> R.string.mark_centre
        StageMark.RIGHT -> R.string.mark_right
    }

    fun attributeLabel(attribute: Attribute): Int = when (attribute) {
        Attribute.POSE -> R.string.chip_pose
        Attribute.PROP -> R.string.chip_prop
        Attribute.MARK -> R.string.chip_mark
    }
}
