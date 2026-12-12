package com.fubrihi3.negrak.domain.usecase

import com.fubrihi3.negrak.domain.model.HatShape
import com.fubrihi3.negrak.domain.model.PlacementOutcome

class ResolvePlacementUseCase {

    operator fun invoke(hatShape: HatShape, requiredShape: HatShape, alreadyFilled: Boolean): PlacementOutcome =
        when {
            alreadyFilled -> PlacementOutcome.NO_TARGET
            hatShape == requiredShape -> PlacementOutcome.CORRECT
            else -> PlacementOutcome.MISMATCH
        }
}
