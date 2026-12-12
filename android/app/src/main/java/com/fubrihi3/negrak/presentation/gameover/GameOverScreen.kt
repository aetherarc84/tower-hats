package com.fubrihi3.negrak.presentation.gameover

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fubrihi3.negrak.R
import com.fubrihi3.negrak.core.di.AppViewModelFactory
import com.fubrihi3.negrak.core.theme.CandyBackground
import com.fubrihi3.negrak.core.theme.CandyPrimary
import com.fubrihi3.negrak.core.theme.CandySecondary
import com.fubrihi3.negrak.core.theme.CandySurface
import com.fubrihi3.negrak.core.theme.SunnyTrim
import com.fubrihi3.negrak.core.theme.TextPrimary
import com.fubrihi3.negrak.core.theme.TextSecondary
import com.fubrihi3.negrak.core.ui.ClayCard
import com.fubrihi3.negrak.core.ui.ConfettiBurst
import com.fubrihi3.negrak.core.ui.HatSprite
import com.fubrihi3.negrak.core.ui.PrimaryButton
import com.fubrihi3.negrak.core.ui.SecondaryButton
import com.fubrihi3.negrak.core.ui.StatCard
import com.fubrihi3.negrak.data.sample.SampleData
import com.fubrihi3.negrak.domain.model.TowerResult
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun GameOverScreen(
    result: TowerResult,
    onPlayAgain: () -> Unit,
    onMenu: () -> Unit
) {
    val gameOverViewModel: GameOverViewModel = viewModel(factory = AppViewModelFactory)
    val state by gameOverViewModel.state.collectAsStateWithLifecycle()
    GameOverContent(
        result = result,
        state = state,
        onPlayAgain = onPlayAgain,
        onMenu = onMenu
    )
}

@Composable
private fun GameOverContent(
    result: TowerResult,
    state: GameOverUiState,
    onPlayAgain: () -> Unit,
    onMenu: () -> Unit
) {
    val transition = rememberInfiniteTransition()
    val parade by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = LinearEasing)
        )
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
                        0f to CandySecondary.copy(alpha = 0.32f),
                        0.45f to CandyPrimary.copy(alpha = 0.20f),
                        1f to CandyBackground.copy(alpha = 0.95f)
                    )
                )
        )
        ConfettiBurst(
            seed = result.towerIndex * 101 + result.floors,
            count = 24,
            durationMs = 3200,
            downward = true,
            modifier = Modifier.fillMaxSize()
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = stringResource(R.string.result_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.result_subtitle),
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(20.dp))
                WaveParadeCard(result = result, parade = parade)
                Spacer(modifier = Modifier.height(20.dp))
                StatRow(result = result, state = state)
                Spacer(modifier = Modifier.height(18.dp))
                NextTowerTeaser(result = result)
            }
            PrimaryButton(
                text = stringResource(R.string.play_again),
                onClick = onPlayAgain,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
            SecondaryButton(
                text = stringResource(R.string.menu),
                onClick = onMenu,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun WaveParadeCard(result: TowerResult, parade: Float) {
    ClayCard(
        modifier = Modifier.widthIn(max = 340.dp).fillMaxWidth(),
        accent = CandyPrimary,
        containerColor = CandySurface.copy(alpha = 0.9f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.Bottom
        ) {
            result.shapes.forEachIndexed { index, shape ->
                val phase = (parade * 2600f - index * 140f).coerceAtLeast(0f) / 700f
                val angle = if (phase in 0f..1f) {
                    sin(phase * PI).toFloat() * 14f
                } else {
                    0f
                }
                val friend = SampleData.friendAt(result.figureIds.getOrElse(index) { index })
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .graphicsLayer { rotationZ = angle }
                ) {
                    HatSprite(shape = shape, sizeDp = 40.dp, decorative = true)
                    Image(
                        painter = painterResource(R.drawable.sprite_4),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        colorFilter = ColorFilter.tint(Color(friend.tint), BlendMode.Modulate),
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun StatRow(result: TowerResult, state: GameOverUiState) {
    val showHelps = result.helpsUsed > 0
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StatCard(
            iconRes = R.drawable.ic_star,
            value = result.floors,
            label = stringResource(R.string.stat_floors),
            accent = CandyPrimary,
            modifier = Modifier.weight(1f)
        )
        StatCard(
            iconRes = R.drawable.ic_heart,
            value = state.friendsWaved,
            label = stringResource(R.string.stat_friends),
            accent = CandySecondary,
            modifier = Modifier.weight(1f)
        )
        if (showHelps) {
            StatCard(
                iconRes = R.drawable.ic_sparkle,
                value = result.helpsUsed,
                label = stringResource(R.string.stat_helps),
                accent = SunnyTrim,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun NextTowerTeaser(result: TowerResult) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.next_tower, result.nextFloors),
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            result.nextShapes.forEach { shape ->
                HatSprite(shape = shape, sizeDp = 28.dp, alpha = 0.8f, decorative = true)
            }
        }
    }
}
