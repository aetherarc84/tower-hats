package com.fubrihi3.negrak.presentation.game

import com.fubrihi3.negrak.domain.model.HatShape
import com.fubrihi3.negrak.domain.model.TowerResult
import com.fubrihi3.negrak.domain.model.TrayHat

enum class GamePhase {
    IDLE,
    HOLDING,
    SNAPPING,
    WAVING,
    RETURNING,
    PARADE
}

data class FloorState(
    val floorIndex: Int,
    val requiredShape: HatShape,
    val figureId: Int,
    val placedShape: HatShape? = null,
    val hinted: Boolean = false,
    val waving: Boolean = false
)

data class GameUiState(
    val towerIndex: Int = 0,
    val seed: Int = 0,
    val floors: List<FloorState> = emptyList(),
    val tray: List<TrayHat> = emptyList(),
    val queued: Int = 0,
    val selectedHatId: Int = -1,
    val busyHatId: Int = -1,
    val ghostHatId: Int = -1,
    val ghostFloorIndex: Int = -1,
    val phase: GamePhase = GamePhase.IDLE,
    val helpsUsed: Int = 0,
    val bigHelper: Boolean = true,
    val showHint: Boolean = true,
    val paused: Boolean = false
) {
    val totalFloors: Int get() = floors.size
    val filledFloors: Int get() = floors.count { it.placedShape != null }
    val busy: Boolean
        get() = phase == GamePhase.SNAPPING ||
            phase == GamePhase.WAVING ||
            phase == GamePhase.RETURNING ||
            phase == GamePhase.PARADE
}

sealed interface GameEvent {
    data class Finished(val result: TowerResult) : GameEvent
}
