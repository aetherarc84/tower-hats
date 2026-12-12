package com.fubrihi3.negrak.presentation.dialog

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.fubrihi3.negrak.R
import com.fubrihi3.negrak.core.theme.CandyPrimary
import com.fubrihi3.negrak.core.theme.CandySecondary
import com.fubrihi3.negrak.core.theme.CandySurface
import com.fubrihi3.negrak.core.theme.CandySurfaceAlt
import com.fubrihi3.negrak.core.theme.TextPrimary
import com.fubrihi3.negrak.core.ui.HatSprite
import com.fubrihi3.negrak.core.ui.SecondaryButton
import com.fubrihi3.negrak.domain.model.HatShape

@Composable
fun HowToPlayDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(32.dp),
        containerColor = CandySurface,
        title = {
            Text(
                text = stringResource(R.string.how_to_play),
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        text = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Panel {
                    HatSprite(shape = HatShape.CONE, sizeDp = 64.dp, decorative = true)
                }
                Panel {
                    DottedArrow()
                }
                Panel {
                    Image(
                        painter = painterResource(R.drawable.sprite_4),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        colorFilter = ColorFilter.tint(Color(0xFFFFB3C6), BlendMode.Modulate),
                        modifier = Modifier.size(64.dp)
                    )
                }
            }
        },
        confirmButton = {
            SecondaryButton(
                text = stringResource(R.string.close),
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            )
        }
    )
}

@Composable
private fun Panel(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .size(84.dp)
            .background(CandySurfaceAlt, RoundedCornerShape(24.dp)),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun DottedArrow() {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
    ) {
        val centerY = size.height / 2f
        val step = size.width / 7f
        repeat(5) { index ->
            drawCircle(
                color = if (index == 4) CandyPrimary else CandySecondary.copy(alpha = 0.55f),
                radius = if (index == 4) 9f else 6f,
                center = Offset(step * (index + 1), centerY)
            )
        }
    }
}
