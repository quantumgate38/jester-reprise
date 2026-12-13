package com.wakgoxo7.sezhuh.domain.usecase

import com.wakgoxo7.sezhuh.domain.model.ActScript
import com.wakgoxo7.sezhuh.domain.model.Attribute
import com.wakgoxo7.sezhuh.domain.model.ClipState
import com.wakgoxo7.sezhuh.domain.model.Pose
import com.wakgoxo7.sezhuh.domain.model.Prop
import com.wakgoxo7.sezhuh.domain.model.StageClip
import com.wakgoxo7.sezhuh.domain.model.StageMark
import kotlin.random.Random

class GenerateActUseCase(
    private val cueLines: List<String>,
    private val verifyAct: VerifyActUseCase
) {

    operator fun invoke(actNumber: Int, attempt: Int): ActScript {
        var tries = 0
        while (tries < MAX_TRIES) {
            val seed = actNumber.toLong() * 7919L xor (attempt + tries + 1).toLong() * 104729L
            val candidate = build(actNumber, seed)
            if (candidate != null && verifyAct(candidate)) return candidate
            tries += 1
        }
        return fallback(actNumber)
    }

    fun slotsFor(actNumber: Int): Int = when {
        actNumber <= 1 -> 3
        actNumber == 2 -> 4
        else -> 5
    }

    private fun build(actNumber: Int, seed: Long): ActScript? {
        val random = Random(seed)
        val slots = slotsFor(actNumber)

        var opening = randomState(random)
        var guard = 0
        while (opening == FINALE && guard < 24) {
            opening = randomState(random)
            guard += 1
        }
        if (opening == FINALE) return null

        val chain = ArrayList<ClipState>()
        chain.add(opening)
        for (index in 1 until slots) {
            var next = mutate(chain[index - 1], random)
            var inner = 0
            while (index == slots - 1 && next == FINALE && inner < 24) {
                next = mutate(chain[index - 1], random)
                inner += 1
            }
            if (index == slots - 1 && next == FINALE) return null
            chain.add(next)
        }
        chain.add(FINALE)

        val lines = cueLines.shuffled(random)
        var lineCursor = 0

        val solution = ArrayList<StageClip>()
        for (index in 0 until slots) {
            solution.add(
                StageClip(
                    id = index,
                    cueLine = lines[lineCursor++ % lines.size],
                    open = chain[index],
                    close = chain[index + 1]
                )
            )
        }

        val reachable = chain.toSet()
        val decoys = ArrayList<StageClip>()
        var decoyId = slots
        var attempts = 0
        while (decoys.size < slots && attempts < 600) {
            attempts += 1
            val open = randomState(random)
            if (reachable.contains(open)) continue
            val close = mutate(open, random)
            decoys.add(
                StageClip(
                    id = decoyId,
                    cueLine = lines[lineCursor++ % lines.size],
                    open = open,
                    close = close
                )
            )
            decoyId += 1
        }
        if (decoys.size < slots) return null

        var clips: List<StageClip> = solution + decoys
        if (actNumber >= REVERSIBLE_ACT) {
            val reversedSolution = solution.take(2).map { it.id }.toSet()
            val reversibleDecoys = decoys
                .filter { !reachable.contains(it.close) }
                .take(2)
                .map { it.id }
                .toSet()
            clips = clips.map { clip ->
                when {
                    reversedSolution.contains(clip.id) -> clip.copy(reversible = true, flipped = true)
                    reversibleDecoys.contains(clip.id) -> clip.copy(reversible = true)
                    else -> clip
                }
            }
        }

        return ActScript(
            actNumber = actNumber,
            slots = slots,
            openingCue = opening,
            finaleState = FINALE,
            tray = clips.shuffled(random),
            solutionIds = solution.map { it.id },
            seed = seed
        )
    }

    private fun fallback(actNumber: Int): ActScript {
        val opening = ClipState(Pose.LEAP, Prop.BELLS, StageMark.LEFT)
        val second = ClipState(Pose.TWIRL, Prop.TORCH, StageMark.CENTRE)
        val third = ClipState(Pose.KNEEL, Prop.TORCH, StageMark.RIGHT)
        val chain = listOf(opening, second, third, FINALE)
        val clips = ArrayList<StageClip>()
        for (index in 0 until 3) {
            clips.add(StageClip(index, line(index), chain[index], chain[index + 1]))
        }
        clips.add(
            StageClip(
                3,
                line(3),
                ClipState(Pose.BOW, Prop.BARE, StageMark.LEFT),
                ClipState(Pose.LEAP, Prop.SCEPTRE, StageMark.RIGHT)
            )
        )
        clips.add(
            StageClip(
                4,
                line(4),
                ClipState(Pose.TWIRL, Prop.BELLS, StageMark.RIGHT),
                ClipState(Pose.KNEEL, Prop.BARE, StageMark.CENTRE)
            )
        )
        clips.add(
            StageClip(
                5,
                line(5),
                ClipState(Pose.KNEEL, Prop.SCEPTRE, StageMark.LEFT),
                ClipState(Pose.BOW, Prop.BELLS, StageMark.CENTRE)
            )
        )
        return ActScript(actNumber, 3, opening, FINALE, clips, listOf(0, 1, 2), 0L)
    }

    private fun line(index: Int): String = cueLines[index % cueLines.size]

    private fun randomState(random: Random): ClipState = ClipState(
        pose = POSES[random.nextInt(POSES.size)],
        prop = PROPS[random.nextInt(PROPS.size)],
        mark = MARKS[random.nextInt(MARKS.size)]
    )

    private fun mutate(state: ClipState, random: Random): ClipState {
        val changes = if (random.nextInt(100) < 55) 1 else 2
        val order = listOf(Attribute.POSE, Attribute.PROP, Attribute.MARK).shuffled(random)
        var result = state
        for (index in 0 until changes) {
            result = when (order[index]) {
                Attribute.POSE -> result.copy(pose = other(POSES, result.pose, random))
                Attribute.PROP -> result.copy(prop = other(PROPS, result.prop, random))
                Attribute.MARK -> result.copy(mark = other(MARKS, result.mark, random))
            }
        }
        return result
    }

    private fun <T> other(pool: List<T>, current: T, random: Random): T {
        val options = pool.filter { it != current }
        return options[random.nextInt(options.size)]
    }

    private companion object {
        const val MAX_TRIES = 20
        const val REVERSIBLE_ACT = 3
        val FINALE = ClipState(Pose.BOW, Prop.SCEPTRE, StageMark.CENTRE)
        val POSES = listOf(Pose.BOW, Pose.LEAP, Pose.TWIRL, Pose.KNEEL)
        val PROPS = listOf(Prop.BELLS, Prop.TORCH, Prop.SCEPTRE, Prop.BARE)
        val MARKS = listOf(StageMark.LEFT, StageMark.CENTRE, StageMark.RIGHT)
    }
}
