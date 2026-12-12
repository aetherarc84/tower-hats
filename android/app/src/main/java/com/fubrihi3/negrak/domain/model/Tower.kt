package com.fubrihi3.negrak.domain.model

data class Friend(
    val id: Int,
    val nameRes: Int,
    val tint: Long
)

data class TowerFloorSpec(
    val floorIndex: Int,
    val requiredShape: HatShape,
    val figureId: Int
)

data class TrayHat(
    val id: Int,
    val shape: HatShape
)

data class TowerLayout(
    val towerIndex: Int,
    val seed: Int,
    val floors: List<TowerFloorSpec>,
    val trayPool: List<TrayHat>
)

enum class PlacementOutcome {
    CORRECT,
    MISMATCH,
    NO_TARGET
}

data class TowerResult(
    val towerIndex: Int,
    val floors: Int,
    val helpsUsed: Int,
    val friendsWaved: Int,
    val towersBuilt: Int,
    val shapes: List<HatShape>,
    val figureIds: List<Int>,
    val nextFloors: Int,
    val nextShapes: List<HatShape>
)

data class PlayerProgress(
    val towersBuilt: Int = 0,
    val friendsWaved: Int = 0,
    val bestFloors: Int = 0,
    val bigHelper: Boolean = true
)
