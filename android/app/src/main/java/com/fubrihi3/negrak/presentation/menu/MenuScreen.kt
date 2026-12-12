package com.fubrihi3.negrak.presentation.menu

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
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
import com.fubrihi3.negrak.core.theme.CandySurfaceTint
import com.fubrihi3.negrak.core.theme.TextPrimary
import com.fubrihi3.negrak.core.theme.TextSecondary
import com.fubrihi3.negrak.core.ui.PrimaryButton
import com.fubrihi3.negrak.core.ui.SecondaryButton
import com.fubrihi3.negrak.core.ui.StatCard
import com.fubrihi3.negrak.core.ui.ToggleChip
import com.fubrihi3.negrak.presentation.dialog.HowToPlayDialog

@Composable
fun MenuScreen(onPlay: () -> Unit) {
    val menuViewModel: MenuViewModel = viewModel(factory = AppViewModelFactory)
    val state by menuViewModel.state.collectAsStateWithLifecycle()
    var showHowToPlay by rememberSaveable { mutableStateOf(false) }
    MenuContent(
        state = state,
        onPlay = onPlay,
        onBigHelperChanged = menuViewModel::onBigHelperChanged,
        onHowToPlay = { showHowToPlay = true }
    )
    if (showHowToPlay) {
        HowToPlayDialog(onDismiss = { showHowToPlay = false })
    }
}

@Composable
private fun MenuContent(
    state: MenuUiState,
    onPlay: () -> Unit,
    onBigHelperChanged: (Boolean) -> Unit,
    onHowToPlay: () -> Unit
) {
    val transition = rememberInfiniteTransition()
    val bob by transition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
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
                        0f to CandyBackground.copy(alpha = 0.10f),
                        0.42f to CandyBackground.copy(alpha = 0.35f),
                        0.56f to CandyBackground.copy(alpha = 0.92f),
                        1f to CandyBackground
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.logo),
                    contentDescription = stringResource(R.string.cd_logo),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(120.dp)
                        .graphicsLayer { translationY = bob * density }
                )
            }
            MenuSheet(
                state = state,
                onPlay = onPlay,
                onBigHelperChanged = onBigHelperChanged,
                onHowToPlay = onHowToPlay
            )
        }
    }
}

@Composable
private fun MenuSheet(
    state: MenuUiState,
    onPlay: () -> Unit,
    onBigHelperChanged: (Boolean) -> Unit,
    onHowToPlay: () -> Unit
) {
    val sheetShape = RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = 22.dp, shape = sheetShape, ambientColor = CandySecondary)
            .clip(sheetShape)
            .background(CandySurface.copy(alpha = 0.94f))
            .border(width = 2.dp, color = CandySurfaceTint, shape = sheetShape)
            .padding(start = 24.dp, end = 24.dp, top = 28.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.title),
            style = MaterialTheme.typography.displaySmall,
            color = TextPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = stringResource(R.string.menu_tagline),
            style = MaterialTheme.typography.labelLarge,
            color = CandySecondary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(18.dp))
        if (state.towersBuilt > 0 && state.friendsWaved > 0) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                StatCard(
                    iconRes = R.drawable.ic_star,
                    value = state.towersBuilt,
                    label = stringResource(R.string.stat_towers),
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
            }
        } else {
            Text(
                text = stringResource(R.string.menu_empty),
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
        }
        Spacer(modifier = Modifier.height(18.dp))
        ToggleChip(
            label = stringResource(R.string.big_helper),
            checked = state.bigHelper,
            state = if (state.bigHelper) {
                stringResource(R.string.state_on)
            } else {
                stringResource(R.string.state_off)
            },
            onCheckedChange = onBigHelperChanged
        )
        Spacer(modifier = Modifier.height(20.dp))
        PrimaryButton(
            text = stringResource(R.string.play),
            onClick = onPlay,
            iconRes = R.drawable.ic_play,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        SecondaryButton(
            text = stringResource(R.string.how_to_play),
            onClick = onHowToPlay,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
