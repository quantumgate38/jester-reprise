package com.wakgoxo7.sezhuh.domain.usecase

import com.wakgoxo7.sezhuh.domain.model.Attribute
import com.wakgoxo7.sezhuh.domain.model.ClipState

class EvaluateJoinUseCase {

    operator fun invoke(seam: ClipState, candidate: ClipState): Set<Attribute> {
        val missed = LinkedHashSet<Attribute>()
        if (seam.pose != candidate.pose) missed.add(Attribute.POSE)
        if (seam.prop != candidate.prop) missed.add(Attribute.PROP)
        if (seam.mark != candidate.mark) missed.add(Attribute.MARK)
        return missed
    }
}
