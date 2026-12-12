package com.fubrihi3.negrak.presentation.splash

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shadow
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
import com.fubrihi3.negrak.core.theme.CandyPrimary
import com.fubrihi3.negrak.core.theme.SplashDeep
import com.fubrihi3.negrak.core.theme.SplashLight
import com.fubrihi3.negrak.core.theme.SplashMid
import com.fubrihi3.negrak.core.theme.ShadowPlum
import com.fubrihi3.negrak.core.theme.SunnyTrim
import com.fubrihi3.negrak.core.theme.TextInverse
import com.fubrihi3.negrak.core.ui.HatSprite
import com.fubrihi3.negrak.domain.model.HatShape
import kotlin.random.Random

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val splashViewModel: SplashViewModel = viewModel(factory = AppViewModelFactory)
    val finished by splashViewModel.finished.collectAsStateWithLifecycle()
    LaunchedEffect(finished) {
        if (finished) {
            onFinished()
        }
    }
    SplashContent()
}

@Composable
private fun SplashContent() {
    val transition = rememberInfiniteTransition()
    val breathe by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )
    val drift by transition.animateFloat(
        initialValue = -10f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )
    val bobA by transition.animateFloat(
        initialValue = -9f,
        targetValue = 9f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )
    val bobB by transition.animateFloat(
        initialValue = 9f,
        targetValue = -9f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )
    val bobC by transition.animateFloat(
        initialValue = -7f,
        targetValue = 11f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )
    val blobs = remember {
        val random = Random(20261212)
        List(14) {
            Triple(random.nextFloat(), random.nextFloat(), 18f + random.nextFloat() * 36f)
        }
    }
    val sparkles = remember {
        val random = Random(777)
        List(9) { Pair(random.nextFloat(), random.nextFloat()) }
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    0f to SplashDeep,
                    0.52f to SplashMid,
                    1f to SplashLight
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            blobs.forEach { blob ->
                drawCircle(
                    color = SplashLight.copy(alpha = 0.14f),
                    radius = blob.third * density,
                    center = Offset(
                        x = size.width * blob.first,
                        y = size.height * blob.second + drift * density
                    )
                )
            }
            sparkles.forEach { dot ->
                drawCircle(
                    color = TextInverse.copy(alpha = 0.5f),
                    radius = 3f * density,
                    center = Offset(
                        x = size.width * dot.first,
                        y = size.height * dot.second - drift * density
                    )
                )
            }
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(208.dp)
                    .graphicsLayer {
                        scaleX = breathe
                        scaleY = breathe
                    }
                    .shadow(
                        elevation = 18.dp,
                        shape = RoundedCornerShape(36.dp),
                        ambientColor = SplashDeep,
                        spotColor = SplashDeep
                    )
                    .clip(RoundedCornerShape(36.dp))
                    .background(TextInverse.copy(alpha = 0.10f))
                    .border(2.dp, TextInverse.copy(alpha = 0.22f), RoundedCornerShape(36.dp)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.logo),
                    contentDescription = stringResource(R.string.cd_logo),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(176.dp)
                )
            }
            Spacer(modifier = Modifier.height(28.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HatSprite(
                    shape = HatShape.CONE,
                    sizeDp = 56.dp,
                    alpha = 0.85f,
                    decorative = true,
                    modifier = Modifier.graphicsLayer { translationY = bobA * density }
                )
                HatSprite(
                    shape = HatShape.DOME,
                    sizeDp = 56.dp,
                    alpha = 0.85f,
                    decorative = true,
                    modifier = Modifier.graphicsLayer { translationY = bobB * density }
                )
                HatSprite(
                    shape = HatShape.BRIM,
                    sizeDp = 56.dp,
                    alpha = 0.85f,
                    decorative = true,
                    modifier = Modifier.graphicsLayer { translationY = bobC * density }
                )
            }
            Spacer(modifier = Modifier.height(30.dp))
            Text(
                text = stringResource(R.string.title),
                style = MaterialTheme.typography.displaySmall.copy(
                    shadow = Shadow(color = ShadowPlum, offset = Offset(0f, 4f), blurRadius = 10f)
                ),
                color = TextInverse,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.splash_subtitle),
                style = MaterialTheme.typography.labelLarge,
                color = SunnyTrim,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(40.dp))
            LinearProgressIndicator(
                modifier = Modifier
                    .width(184.dp)
                    .height(7.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = CandyPrimary,
                trackColor = TextInverse.copy(alpha = 0.18f)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.loading),
                style = MaterialTheme.typography.labelSmall,
                color = TextInverse.copy(alpha = 0.72f)
            )
        }
    }
}
