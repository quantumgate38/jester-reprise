package com.wakgoxo7.sezhuh.data.sample

import com.wakgoxo7.sezhuh.domain.model.Pose
import com.wakgoxo7.sezhuh.domain.model.RuleStep

object SampleData {

    val cueLines: List<String> = listOf(
        "A BOW TO THE THRONE",
        "THE BELLS ANSWER TWICE",
        "A TORCH PASSED LEFT",
        "THE SCEPTRE CHANGES HANDS",
        "A TURN FOR THE QUEEN",
        "KNEELING FOR THE ENCORE",
        "THE CAP BELLS CHIME",
        "A LEAP OVER THE FOOTLIGHTS",
        "THE COURT HOLDS ITS BREATH",
        "A WHISPER TO THE FRONT ROW",
        "THE TORCH DIPS LOW",
        "A SLOW WALK TO CENTRE",
        "THE KING LIFTS A HAND",
        "THE CURTAIN BREATHES",
        "A RIBBON FALLS FREE",
        "THE FOOL FINDS HIS LIGHT",
        "A NOD TO THE GALLERY",
        "THE SCEPTRE RESTS",
        "BELLS ON THE LEFT MARK",
        "A KNEEL BEFORE THE DAIS"
    )

    val ruleSteps: List<RuleStep> = listOf(
        RuleStep(1, Pose.BOW),
        RuleStep(2, Pose.LEAP),
        RuleStep(3, Pose.KNEEL),
        RuleStep(4, Pose.TWIRL)
    )

    val cleanSeam: List<Boolean> = listOf(true, true, true)

    val brokenSeam: List<Boolean> = listOf(true, false, true)
}
