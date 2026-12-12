package com.fubrihi3.negrak.core.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.fubrihi3.negrak.R
import com.fubrihi3.negrak.core.theme.CandyPrimary
import com.fubrihi3.negrak.domain.model.HatShape

fun hatDrawable(shape: HatShape): Int = when (shape) {
    HatShape.CONE -> R.drawable.sprite_1
    HatShape.DOME -> R.drawable.sprite_2
    HatShape.BRIM -> R.drawable.sprite_3
}

fun hatDescription(shape: HatShape): Int = when (shape) {
    HatShape.CONE -> R.string.cd_hat_cone
    HatShape.DOME -> R.string.cd_hat_dome
    HatShape.BRIM -> R.string.cd_hat_brim
}

@Composable
fun HatSprite(
    shape: HatShape,
    sizeDp: Dp,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    alpha: Float = 1f,
    decorative: Boolean = false
) {
    val shapeOutline = RoundedCornerShape(sizeDp / 4)
    Box(
        modifier = modifier
            .size(sizeDp)
            .then(
                if (selected) {
                    Modifier
                        .background(Color.White.copy(alpha = 0.55f), shapeOutline)
                        .border(3.dp, CandyPrimary, shapeOutline)
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(hatDrawable(shape)),
            contentDescription = if (decorative) null else stringResource(hatDescription(shape)),
            contentScale = ContentScale.Fit,
            alpha = alpha,
            modifier = Modifier
                .size(sizeDp)
                .padding(if (selected) 6.dp else 0.dp)
        )
    }
}
