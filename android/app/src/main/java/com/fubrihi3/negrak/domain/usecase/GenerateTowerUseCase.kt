package com.fubrihi3.negrak.domain.usecase

import com.fubrihi3.negrak.domain.model.HatShape
import com.fubrihi3.negrak.domain.model.TowerFloorSpec
import com.fubrihi3.negrak.domain.model.TowerLayout
import com.fubrihi3.negrak.domain.model.TrayHat
import kotlin.random.Random

class GenerateTowerUseCase(private val friendCount: Int) {

    operator fun invoke(towerIndex: Int, attempt: Int): TowerLayout {
        val seed = towerIndex * 7919 xor (attempt * 104729)
        val floorCount = floorsFor(towerIndex)
        val palette = paletteFor(towerIndex)
        val decoys = decoysFor(towerIndex)
        var candidate: List<TowerFloorSpec>? = null
        var guard = 0
        while (candidate == null && guard < MAX_ATTEMPTS) {
            val random = Random(seed + guard)
            val draft = buildFloors(floorCount, palette, decoys, random)
            if (isSolvable(draft, palette, decoys)) {
                candidate = draft
            }
            guard += 1
        }
        val floors = candidate ?: fallbackFloors(floorCount, palette)
        val random = Random(seed + guard)
        val pool = buildPool(floors, palette, decoys, random)
        return TowerLayout(towerIndex = towerIndex, seed = seed, floors = floors, trayPool = pool)
    }

    fun floorsFor(towerIndex: Int): Int = when (towerIndex) {
        0 -> 3
        1 -> 4
        else -> 5
    }

    fun shapesFor(towerIndex: Int): List<HatShape> = paletteFor(towerIndex)

    private fun paletteFor(towerIndex: Int): List<HatShape> = when (towerIndex) {
        0 -> listOf(HatShape.CONE, HatShape.DOME)
        else -> listOf(HatShape.CONE, HatShape.DOME, HatShape.BRIM)
    }

    private fun decoysFor(towerIndex: Int): Int = if (towerIndex >= 2) 1 else 0

    private fun buildFloors(
        floorCount: Int,
        palette: List<HatShape>,
        decoys: Int,
        random: Random
    ): List<TowerFloorSpec> {
        val usable = if (decoys > 0 && palette.size > 2) {
            palette.shuffled(random).take(palette.size - decoys)
        } else {
            palette
        }
        val figures = (0 until friendCount).shuffled(random)
        return (0 until floorCount).map { index ->
            TowerFloorSpec(
                floorIndex = index,
                requiredShape = usable[random.nextInt(usable.size)],
                figureId = figures[index % figures.size]
            )
        }
    }

    private fun isSolvable(
        floors: List<TowerFloorSpec>,
        palette: List<HatShape>,
        decoys: Int
    ): Boolean {
        val distinct = floors.map { it.requiredShape }.distinct()
        if (distinct.size < 2) {
            return false
        }
        if (decoys > 0 && distinct.size > palette.size - decoys) {
            return false
        }
        if (palette.size == 2 && distinct.size != 2) {
            return false
        }
        return floors.groupBy { it.requiredShape }.all { entry -> entry.value.size <= floors.size }
    }

    private fun fallbackFloors(floorCount: Int, palette: List<HatShape>): List<TowerFloorSpec> =
        (0 until floorCount).map { index ->
            TowerFloorSpec(
                floorIndex = index,
                requiredShape = palette[index % palette.size],
                figureId = index % friendCount
            )
        }

    private fun buildPool(
        floors: List<TowerFloorSpec>,
        palette: List<HatShape>,
        decoys: Int,
        random: Random
    ): List<TrayHat> {
        val needed = floors.map { it.requiredShape }
        val unused = palette.filterNot { shape -> needed.contains(shape) }
        val extras = (0 until decoys).map { index ->
            if (unused.isEmpty()) palette[random.nextInt(palette.size)] else unused[index % unused.size]
        }
        val all = (needed + extras).shuffled(random)
        return all.mapIndexed { index, shape -> TrayHat(id = index, shape = shape) }
    }

    private companion object {
        const val MAX_ATTEMPTS = 20
    }
}
