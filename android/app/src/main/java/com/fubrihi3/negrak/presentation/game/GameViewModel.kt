package com.fubrihi3.negrak.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fubrihi3.negrak.core.config.GameConfig
import com.fubrihi3.negrak.domain.model.HatShape
import com.fubrihi3.negrak.domain.model.PlacementOutcome
import com.fubrihi3.negrak.domain.model.TowerResult
import com.fubrihi3.negrak.domain.model.TrayHat
import com.fubrihi3.negrak.domain.repository.ProgressRepository
import com.fubrihi3.negrak.domain.usecase.GenerateTowerUseCase
import com.fubrihi3.negrak.domain.usecase.ResolvePlacementUseCase
import com.fubrihi3.negrak.domain.usecase.SaveTowerResultUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class GameViewModel(
    private val progressRepository: ProgressRepository,
    private val generateTower: GenerateTowerUseCase,
    private val resolvePlacement: ResolvePlacementUseCase,
    private val saveTowerResult: SaveTowerResultUseCase
) : ViewModel() {

    private val mutableState = MutableStateFlow(GameUiState())

    val state: StateFlow<GameUiState> = mutableState.asStateFlow()

    private val eventChannel = Channel<GameEvent>(Channel.BUFFERED)

    val events: Flow<GameEvent> = eventChannel.receiveAsFlow()

    private var idleJob: Job? = null

    private var queue: MutableList<TrayHat> = mutableListOf()

    private val missCounts: MutableMap<Int, Int> = mutableMapOf()

    private var attempt = 0

    init {
        startTower()
    }

    private fun startTower() {
        val progress = progressRepository.progress.value
        attempt += 1
        val layout = generateTower(progress.towersBuilt, attempt)
        val floors = layout.floors.map { spec ->
            FloorState(
                floorIndex = spec.floorIndex,
                requiredShape = spec.requiredShape,
                figureId = spec.figureId
            )
        }
        queue = layout.trayPool.drop(GameConfig.TRAY_SLOTS).toMutableList()
        missCounts.clear()
        mutableState.value = GameUiState(
            towerIndex = layout.towerIndex,
            seed = layout.seed,
            floors = floors,
            tray = layout.trayPool.take(GameConfig.TRAY_SLOTS),
            queued = queue.size,
            bigHelper = progress.bigHelper,
            showHint = true
        )
        armIdleHelper(GameConfig.IDLE_HELP_FIRST_MS)
    }

    private fun armIdleHelper(firstDelay: Long) {
        idleJob?.cancel()
        idleJob = viewModelScope.launch {
            delay(firstDelay)
            while (isActive) {
                autoPlace()
                delay(GameConfig.IDLE_HELP_REPEAT_MS)
            }
        }
    }

    fun onHatSelected(hatId: Int) {
        val current = mutableState.value
        if (current.busy || current.paused) {
            return
        }
        mutableState.update { previous ->
            val next = if (previous.selectedHatId == hatId) -1 else hatId
            previous.copy(
                selectedHatId = next,
                phase = if (next >= 0) GamePhase.HOLDING else GamePhase.IDLE,
                floors = previous.floors.map { floor ->
                    floor.copy(hinted = shouldHint(previous, floor, next))
                }
            )
        }
    }

    fun onFloorTapped(floorIndex: Int) {
        val current = mutableState.value
        if (current.busy || current.paused) {
            return
        }
        val hatId = current.selectedHatId
        if (hatId < 0) {
            return
        }
        attemptPlacement(hatId, floorIndex)
    }

    fun onHatDropped(hatId: Int, floorIndex: Int) {
        val current = mutableState.value
        if (current.busy || current.paused) {
            return
        }
        if (floorIndex < 0) {
            returnHat(hatId, null)
            return
        }
        attemptPlacement(hatId, floorIndex)
    }

    fun onHelp() {
        val current = mutableState.value
        if (current.busy || current.paused) {
            return
        }
        mutableState.update { it.copy(helpsUsed = it.helpsUsed + 1) }
        viewModelScope.launch { autoPlace() }
    }

    fun onPauseRequested() {
        if (mutableState.value.paused) {
            return
        }
        idleJob?.cancel()
        mutableState.update { it.copy(paused = true) }
    }

    fun onResumeRequested() {
        if (!mutableState.value.paused) {
            return
        }
        mutableState.update { it.copy(paused = false) }
        armIdleHelper(GameConfig.IDLE_HELP_REPEAT_MS)
    }

    fun pause() {
        idleJob?.cancel()
    }

    override fun onCleared() {
        idleJob?.cancel()
        super.onCleared()
    }

    private fun shouldHint(current: GameUiState, floor: FloorState, selectedHatId: Int): Boolean {
        if (floor.placedShape != null || selectedHatId < 0) {
            return false
        }
        val hat = current.tray.firstOrNull { it.id == selectedHatId } ?: return false
        if (hat.shape != floor.requiredShape) {
            return false
        }
        val misses = missCounts[selectedHatId] ?: 0
        return current.bigHelper || misses >= GameConfig.MISS_GUIDE_THRESHOLD
    }

    private fun attemptPlacement(hatId: Int, floorIndex: Int) {
        val current = mutableState.value
        val hat = current.tray.firstOrNull { it.id == hatId } ?: return
        val floor = current.floors.firstOrNull { it.floorIndex == floorIndex } ?: return
        val outcome = resolvePlacement(hat.shape, floor.requiredShape, floor.placedShape != null)
        when (outcome) {
            PlacementOutcome.CORRECT -> placeHat(hat, floorIndex)
            PlacementOutcome.MISMATCH -> returnHat(hatId, hat.shape)
            PlacementOutcome.NO_TARGET -> returnHat(hatId, hat.shape)
        }
    }

    private fun placeHat(hat: TrayHat, floorIndex: Int) {
        mutableState.update {
            it.copy(
                phase = GamePhase.SNAPPING,
                busyHatId = hat.id,
                selectedHatId = -1,
                ghostHatId = -1,
                ghostFloorIndex = -1
            )
        }
        viewModelScope.launch {
            delay(GameConfig.SNAP_FLIGHT_MS)
            val refill = queue.removeFirstOrNull()
            mutableState.update { previous ->
                val floors = previous.floors.map { floor ->
                    if (floor.floorIndex == floorIndex) {
                        floor.copy(placedShape = hat.shape, waving = true, hinted = false)
                    } else {
                        floor.copy(hinted = false)
                    }
                }
                val tray = previous.tray.filterNot { it.id == hat.id }
                previous.copy(
                    floors = floors,
                    tray = if (refill != null) tray + refill else tray,
                    queued = queue.size,
                    phase = GamePhase.WAVING,
                    busyHatId = -1,
                    showHint = false
                )
            }
            delay(GameConfig.WAVE_MS)
            mutableState.update { previous ->
                previous.copy(
                    floors = previous.floors.map { it.copy(waving = false) },
                    phase = GamePhase.IDLE
                )
            }
            if (mutableState.value.floors.all { it.placedShape != null }) {
                finishTower()
            }
        }
    }

    private fun returnHat(hatId: Int, shape: HatShape?) {
        val misses = (missCounts[hatId] ?: 0) + 1
        missCounts[hatId] = misses
        mutableState.update { previous ->
            previous.copy(
                phase = GamePhase.RETURNING,
                busyHatId = hatId,
                selectedHatId = -1,
                floors = previous.floors.map { floor ->
                    val guide = shape != null &&
                        floor.placedShape == null &&
                        floor.requiredShape == shape
                    floor.copy(hinted = guide)
                }
            )
        }
        viewModelScope.launch {
            delay(GameConfig.RETURN_MS)
            mutableState.update { previous ->
                previous.copy(phase = GamePhase.IDLE, busyHatId = -1)
            }
            delay(GameConfig.HINT_PULSE_MS)
            if (misses < GameConfig.MISS_GUIDE_THRESHOLD) {
                mutableState.update { previous ->
                    previous.copy(floors = previous.floors.map { it.copy(hinted = false) })
                }
            }
        }
    }

    private suspend fun autoPlace() {
        val current = mutableState.value
        if (current.busy || current.paused) {
            return
        }
        val target = current.floors.firstOrNull { floor ->
            floor.placedShape == null && current.tray.any { it.shape == floor.requiredShape }
        } ?: return
        val hat = current.tray.first { it.shape == target.requiredShape }
        mutableState.update {
            it.copy(
                ghostHatId = hat.id,
                ghostFloorIndex = target.floorIndex,
                selectedHatId = -1,
                floors = it.floors.map { floor ->
                    floor.copy(hinted = floor.floorIndex == target.floorIndex && floor.placedShape == null)
                }
            )
        }
        delay(GameConfig.GHOST_TRAVEL_MS)
        mutableState.update { it.copy(ghostHatId = -1, ghostFloorIndex = -1) }
        placeHat(hat, target.floorIndex)
    }

    private fun finishTower() {
        idleJob?.cancel()
        mutableState.update { it.copy(phase = GamePhase.PARADE) }
        viewModelScope.launch {
            delay(GameConfig.PARADE_MS)
            val current = mutableState.value
            val floorCount = current.floors.size
            saveTowerResult(floorCount, floorCount)
            val progress = progressRepository.progress.value
            val result = TowerResult(
                towerIndex = current.towerIndex,
                floors = floorCount,
                helpsUsed = current.helpsUsed,
                friendsWaved = progress.friendsWaved,
                towersBuilt = progress.towersBuilt,
                shapes = current.floors.map { it.requiredShape },
                figureIds = current.floors.map { it.figureId },
                nextFloors = generateTower.floorsFor(progress.towersBuilt),
                nextShapes = generateTower.shapesFor(progress.towersBuilt)
            )
            eventChannel.send(GameEvent.Finished(result))
        }
    }
}
