package com.fubrihi3.negrak.core.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.fubrihi3.negrak.core.theme.CandyPrimary
import com.fubrihi3.negrak.core.theme.CandySecondary
import com.fubrihi3.negrak.core.theme.SuccessMint
import com.fubrihi3.negrak.domain.model.HatShape

fun hatSilhouette(shape: HatShape, width: Float, height: Float): Path {
    val path = Path()
    when (shape) {
        HatShape.CONE -> {
            path.moveTo(width * 0.5f, height * 0.06f)
            path.lineTo(width * 0.16f, height * 0.72f)
            path.cubicTo(
                width * 0.3f, height * 0.94f,
                width * 0.7f, height * 0.94f,
                width * 0.84f, height * 0.72f
            )
            path.close()
        }

        HatShape.DOME -> {
            path.moveTo(width * 0.16f, height * 0.74f)
            path.cubicTo(
                width * 0.14f, height * 0.12f,
                width * 0.86f, height * 0.12f,
                width * 0.84f, height * 0.74f
            )
            path.cubicTo(
                width * 0.7f, height * 0.92f,
                width * 0.3f, height * 0.92f,
                width * 0.16f, height * 0.74f
            )
            path.close()
        }

        HatShape.BRIM -> {
            path.moveTo(width * 0.04f, height * 0.7f)
            path.cubicTo(
                width * 0.2f, height * 0.44f,
                width * 0.8f, height * 0.44f,
                width * 0.96f, height * 0.7f
            )
            path.cubicTo(
                width * 0.8f, height * 0.92f,
                width * 0.2f, height * 0.92f,
                width * 0.04f, height * 0.7f
            )
            path.close()
            path.moveTo(width * 0.28f, height * 0.58f)
            path.cubicTo(
                width * 0.3f, height * 0.06f,
                width * 0.7f, height * 0.06f,
                width * 0.72f, height * 0.58f
            )
        }
    }
    return path
}

private fun DrawScope.drawSilhouette(
    shape: HatShape,
    strokeAlpha: Float,
    glowAlpha: Float,
    hinted: Boolean
) {
    val path = hatSilhouette(shape, size.width, size.height)
    if (glowAlpha > 0f) {
        drawPath(path = path, color = SuccessMint.copy(alpha = glowAlpha))
    }
    drawPath(
        path = path,
        color = if (hinted) CandyPrimary.copy(alpha = strokeAlpha) else CandySecondary.copy(alpha = strokeAlpha),
        style = Stroke(
            width = 3.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f)
        )
    )
}

@Composable
fun HatOutline(
    shape: HatShape,
    hinted: Boolean,
    filledWith: HatShape?,
    outlineWidth: Dp,
    outlineHeight: Dp,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        if (filledWith != null) {
            HatSprite(
                shape = filledWith,
                sizeDp = outlineHeight,
                decorative = false
            )
        } else {
            val transition = rememberInfiniteTransition()
            val pulse by transition.animateFloat(
                initialValue = 0.45f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                )
            )
            val alpha = if (hinted) pulse else 0.55f
            Canvas(
                modifier = Modifier
                    .width(outlineWidth)
                    .height(outlineHeight)
            ) {
                drawSilhouette(
                    shape = shape,
                    strokeAlpha = alpha,
                    glowAlpha = if (hinted) 0.18f else 0f,
                    hinted = hinted
                )
            }
        }
    }
}
