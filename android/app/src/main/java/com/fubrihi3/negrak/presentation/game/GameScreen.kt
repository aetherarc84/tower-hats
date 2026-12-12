package com.fubrihi3.negrak.presentation.game

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fubrihi3.negrak.R
import com.fubrihi3.negrak.core.config.GameConfig
import com.fubrihi3.negrak.core.di.AppViewModelFactory
import com.fubrihi3.negrak.core.theme.CandyBackground
import com.fubrihi3.negrak.core.theme.CandySecondary
import com.fubrihi3.negrak.core.theme.CandySurface
import com.fubrihi3.negrak.core.theme.CandySurfaceAlt
import com.fubrihi3.negrak.core.theme.CandySurfaceTint
import com.fubrihi3.negrak.core.theme.TextInverse
import com.fubrihi3.negrak.core.theme.TextSecondary
import com.fubrihi3.negrak.core.ui.ClayCard
import com.fubrihi3.negrak.core.ui.ConfettiBurst
import com.fubrihi3.negrak.core.ui.GhostHand
import com.fubrihi3.negrak.core.ui.HatSprite
import com.fubrihi3.negrak.core.ui.ProgressDots
import com.fubrihi3.negrak.domain.model.TowerResult
import com.fubrihi3.negrak.presentation.dialog.PauseDialog
import kotlin.math.roundToInt

@Composable
fun GameScreen(
    roundKey: Int,
    onMenu: () -> Unit,
    onGameOver: (TowerResult) -> Unit
) {
    val gameViewModel: GameViewModel = viewModel(
        key = "game-$roundKey",
        factory = AppViewModelFactory
    )
    val state by gameViewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        gameViewModel.events.collect { event ->
            when (event) {
                is GameEvent.Finished -> onGameOver(event.result)
            }
        }
    }
    DisposableEffect(Unit) {
        onDispose { gameViewModel.pause() }
    }
    GameContent(
        state = state,
        onMenu = onMenu,
        onPause = gameViewModel::onPauseRequested,
        onHatSelected = gameViewModel::onHatSelected,
        onFloorTapped = gameViewModel::onFloorTapped,
        onHatDropped = gameViewModel::onHatDropped,
        onHelp = gameViewModel::onHelp
    )
    if (state.paused) {
        PauseDialog(
            onResume = gameViewModel::onResumeRequested,
            onMenu = onMenu
        )
    }
}

@Composable
private fun GameContent(
    state: GameUiState,
    onMenu: () -> Unit,
    onPause: () -> Unit,
    onHatSelected: (Int) -> Unit,
    onFloorTapped: (Int) -> Unit,
    onHatDropped: (Int, Int) -> Unit,
    onHelp: () -> Unit
) {
    val density = LocalDensity.current
    val floorBounds = remember { mutableStateMapOf<Int, Rect>() }
    val tileBounds = remember { mutableStateMapOf<Int, Rect>() }
    var dragHatId by remember { mutableStateOf(-1) }
    var dragPosition by remember { mutableStateOf(Offset.Zero) }
    val snapRadiusPx = with(density) {
        (if (state.bigHelper) GameConfig.SNAP_BIG_DP else GameConfig.SNAP_SMALL_DP).dp.toPx()
    }
    val floorLabelEmpty = stringResource(R.string.floor_empty)
    val floorLabelFilled = stringResource(R.string.floor_filled)
    val dotsDescription = stringResource(
        R.string.progress_state,
        state.filledFloors,
        state.totalFloors
    )
    Box(modifier = Modifier.fillMaxSize().background(CandyBackground)) {
        Image(
            painter = painterResource(R.drawable.bg_game),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to CandyBackground.copy(alpha = 0.72f),
                        0.5f to CandySurfaceAlt.copy(alpha = 0.58f),
                        1f to CandySurfaceTint.copy(alpha = 0.80f)
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(TextInverse.copy(alpha = 0.35f), Color.Transparent),
                        radius = 520f
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            GameHeader(
                filled = state.filledFloors,
                total = state.totalFloors,
                description = dotsDescription,
                onMenu = onMenu,
                onPause = onPause
            )
            AnimatedVisibility(
                visible = state.showHint,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Text(
                    text = stringResource(R.string.game_hint),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                )
            }
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                val frame = GameConfig.BOARD_FRAME_DP.dp
                val boardWidth = minOf(maxWidth - 32.dp, GameConfig.BOARD_MAX_W_DP.dp)
                    .coerceAtLeast(160.dp)
                val availableHeight = minOf(maxHeight - 8.dp, GameConfig.BOARD_MAX_H_DP.dp)
                val floorCount = state.floors.size.coerceAtLeast(1)
                val floorHeight = minOf(
                    GameConfig.FLOOR_MAX_H_DP.dp,
                    (availableHeight - frame * 2) / floorCount
                ).coerceAtLeast(48.dp)
                val boardHeight = minOf(floorHeight * floorCount + frame * 2, availableHeight)
                    .coerceAtLeast(96.dp)
                val windowWidth = (boardWidth - frame * 2 - 32.dp).coerceAtLeast(96.dp)
                ClayCard(
                    modifier = Modifier
                        .width(boardWidth)
                        .height(boardHeight),
                    accent = CandySecondary,
                    containerColor = CandySurface.copy(alpha = 0.88f),
                    borderColor = CandySurfaceTint,
                    cornerRadius = 32.dp,
                    borderWidth = 3.dp,
                    elevation = 16.dp,
                    contentPadding = PaddingValues(8.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        state.floors.sortedByDescending { it.floorIndex }.forEach { floor ->
                            TowerFloor(
                                floor = floor,
                                floorHeight = floorHeight,
                                windowWidth = windowWidth,
                                stateLabel = if (floor.placedShape != null) {
                                    floorLabelFilled
                                } else {
                                    floorLabelEmpty
                                },
                                onTap = { onFloorTapped(floor.floorIndex) },
                                onBounds = { rect -> floorBounds[floor.floorIndex] = rect }
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(140.dp))
        }
        HatTray(
            tray = state.tray,
            selectedHatId = state.selectedHatId,
            hiddenHatId = if (dragHatId >= 0) dragHatId else state.busyHatId,
            enabled = !state.busy && !state.paused,
            onHatSelected = onHatSelected,
            onDragStart = { hatId, offset ->
                dragHatId = hatId
                dragPosition = (tileBounds[hatId]?.topLeft ?: Offset.Zero) + offset
            },
            onDragDelta = { delta -> dragPosition += delta },
            onDragFinished = {
                val target = nearestFloor(state, floorBounds, dragPosition, snapRadiusPx)
                val hatId = dragHatId
                dragHatId = -1
                if (hatId >= 0) {
                    onHatDropped(hatId, target)
                }
            },
            onHelp = onHelp,
            onTileBounds = { hatId, rect -> tileBounds[hatId] = rect },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .safeDrawingPadding()
                .padding(bottom = 24.dp)
        )
        if (state.phase == GamePhase.WAVING || state.phase == GamePhase.PARADE) {
            ConfettiBurst(
                seed = state.seed,
                count = if (state.phase == GamePhase.PARADE) 28 else 10,
                durationMs = if (state.phase == GamePhase.PARADE) 1600 else 700,
                downward = false,
                modifier = Modifier.fillMaxSize()
            )
        }
        GhostLayer(
            state = state,
            floorBounds = floorBounds,
            tileBounds = tileBounds
        )
        if (dragHatId >= 0) {
            val draggedHat = state.tray.firstOrNull { it.id == dragHatId }
            if (draggedHat != null) {
                val halfPx = with(density) { 48.dp.toPx() }
                HatSprite(
                    shape = draggedHat.shape,
                    sizeDp = 96.dp,
                    decorative = true,
                    modifier = Modifier.offset {
                        IntOffset(
                            (dragPosition.x - halfPx).roundToInt(),
                            (dragPosition.y - halfPx).roundToInt()
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun GameHeader(
    filled: Int,
    total: Int,
    description: String,
    onMenu: () -> Unit,
    onPause: () -> Unit
) {
    val headerShape = RoundedCornerShape(24.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .height(64.dp)
            .background(CandySurface.copy(alpha = 0.72f), headerShape)
            .border(1.dp, CandySurfaceTint, headerShape)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(onClick = onMenu, modifier = Modifier.size(48.dp)) {
            Image(
                painter = painterResource(R.drawable.icon_home),
                contentDescription = stringResource(R.string.cd_menu),
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(28.dp)
            )
        }
        ProgressDots(
            total = total,
            filled = filled,
            description = description
        )
        IconButton(onClick = onPause, modifier = Modifier.size(48.dp)) {
            Image(
                painter = painterResource(R.drawable.icon_pause),
                contentDescription = stringResource(R.string.cd_pause),
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
private fun GhostLayer(
    state: GameUiState,
    floorBounds: Map<Int, Rect>,
    tileBounds: Map<Int, Rect>
) {
    val helperActive = state.ghostHatId >= 0
    val demoHat = state.tray.firstOrNull { hat ->
        state.floors.any { it.placedShape == null && it.requiredShape == hat.shape }
    }
    val demoFloor = demoHat?.let { hat ->
        state.floors.firstOrNull { it.placedShape == null && it.requiredShape == hat.shape }
    }
    val demoActive = state.showHint && !state.busy && !state.paused && !helperActive &&
        demoHat != null && demoFloor != null
    val fromRect = if (helperActive) tileBounds[state.ghostHatId] else tileBounds[demoHat?.id ?: -1]
    val toRect = if (helperActive) {
        floorBounds[state.ghostFloorIndex]
    } else {
        floorBounds[demoFloor?.floorIndex ?: -1]
    }
    if (!helperActive && !demoActive) {
        return
    }
    if (fromRect == null || toRect == null) {
        return
    }
    val transition = rememberInfiniteTransition()
    val loop by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing)
        )
    )
    val travel by animateFloatAsState(
        targetValue = if (helperActive) 1f else 0f,
        animationSpec = tween(durationMillis = GameConfig.GHOST_TRAVEL_MS.toInt())
    )
    val progress = if (helperActive) travel else (loop * 2.4f).coerceIn(0f, 1f)
    val alpha = if (helperActive) 1f else (1f - (loop - 0.6f).coerceAtLeast(0f) * 2.5f).coerceIn(0f, 1f)
    val squash = if (progress > 0.9f) 1f else 0f
    val x = fromRect.center.x + (toRect.center.x - fromRect.center.x) * progress
    val y = fromRect.center.y + (toRect.center.y - fromRect.center.y) * progress
    val density = LocalDensity.current
    val halfPx = with(density) { 22.dp.toPx() }
    GhostHand(
        squash = squash,
        alpha = alpha,
        modifier = Modifier
            .offset {
                IntOffset((x - halfPx).roundToInt(), (y - halfPx).roundToInt())
            }
            .size(44.dp)
    )
}

private fun nearestFloor(
    state: GameUiState,
    bounds: Map<Int, Rect>,
    position: Offset,
    snapRadiusPx: Float
): Int {
    var best = -1
    var bestDistance = Float.MAX_VALUE
    state.floors.forEach { floor ->
        if (floor.placedShape == null) {
            val rect = bounds[floor.floorIndex]
            if (rect != null) {
                val inflated = Rect(
                    left = rect.left - snapRadiusPx,
                    top = rect.top - snapRadiusPx,
                    right = rect.right + snapRadiusPx,
                    bottom = rect.bottom + snapRadiusPx
                )
                if (inflated.contains(position)) {
                    val distance = (rect.center - position).getDistance()
                    if (distance < bestDistance) {
                        bestDistance = distance
                        best = floor.floorIndex
                    }
                }
            }
        }
    }
    return best
}
