package com.fubrihi3.negrak.core.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.fubrihi3.negrak.R
import kotlin.math.abs
import kotlin.random.Random

private data class Shard(
    val xFraction: Float,
    val drift: Float,
    val sizeDp: Int,
    val rotation: Float,
    val phase: Float
)

@Composable
fun ConfettiBurst(
    seed: Int,
    count: Int,
    durationMs: Int,
    downward: Boolean,
    modifier: Modifier = Modifier
) {
    val shards = remember(seed, count) {
        val random = Random(seed * 31 + count)
        List(count) {
            Shard(
                xFraction = random.nextFloat(),
                drift = random.nextFloat() * 2f - 1f,
                sizeDp = 16 + random.nextInt(14),
                rotation = random.nextFloat() * 360f,
                phase = random.nextFloat()
            )
        }
    }
    val transition = rememberInfiniteTransition()
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMs, easing = LinearEasing)
        )
    )
    BoxWithConstraints(modifier = modifier) {
        val widthPx = maxWidth
        val heightPx = maxHeight
        shards.forEach { shard ->
            val local = (progress + shard.phase) % 1f
            val travel = if (downward) local else 1f - local
            val x = widthPx * shard.xFraction + (widthPx * 0.08f * shard.drift * local)
            val y = heightPx * travel
            val fade = 1f - abs(local * 2f - 1f) * 0.75f
            Image(
                painter = painterResource(R.drawable.sprite_5),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .offset(x = x - shard.sizeDp.dp / 2, y = y)
                    .size(shard.sizeDp.dp)
                    .graphicsLayer {
                        rotationZ = shard.rotation + local * 220f
                        alpha = fade.coerceIn(0f, 1f)
                    }
            )
        }
    }
}
