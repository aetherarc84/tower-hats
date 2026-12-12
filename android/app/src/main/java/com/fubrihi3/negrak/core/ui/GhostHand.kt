package com.fubrihi3.negrak.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import com.fubrihi3.negrak.core.theme.CandySecondary
import com.fubrihi3.negrak.core.theme.TextInverse

@Composable
fun GhostHand(
    squash: Float,
    alpha: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val palmRadius = width * 0.3f * (1f - squash * 0.12f)
        val palmCenter = Offset(width * 0.5f, height * 0.62f)
        drawCircle(
            color = TextInverse.copy(alpha = alpha * 0.55f),
            radius = palmRadius * 1.18f,
            center = palmCenter
        )
        drawCircle(
            color = CandySecondary.copy(alpha = alpha * 0.5f),
            radius = palmRadius,
            center = palmCenter
        )
        drawCircle(
            color = CandySecondary.copy(alpha = alpha * 0.75f),
            radius = palmRadius,
            center = palmCenter,
            style = Stroke(width = width * 0.05f)
        )
        drawRoundRect(
            color = CandySecondary.copy(alpha = alpha * 0.6f),
            topLeft = Offset(width * 0.42f, height * 0.1f),
            size = Size(width * 0.16f, height * 0.4f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(width * 0.08f, width * 0.08f)
        )
    }
}
