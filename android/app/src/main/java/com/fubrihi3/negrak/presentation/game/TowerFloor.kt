package com.fubrihi3.negrak.presentation.game

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.fubrihi3.negrak.R
import com.fubrihi3.negrak.core.theme.CandySurfaceAlt
import com.fubrihi3.negrak.core.theme.CandySurfaceTint
import com.fubrihi3.negrak.core.theme.TextInverse
import com.fubrihi3.negrak.core.ui.HatOutline
import com.fubrihi3.negrak.data.sample.SampleData
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun TowerFloor(
    floor: FloorState,
    floorHeight: Dp,
    windowWidth: Dp,
    stateLabel: String,
    onTap: () -> Unit,
    onBounds: (Rect) -> Unit,
    modifier: Modifier = Modifier
) {
    val windowHeight = floorHeight - 16.dp
    val figureHeight = minOf(windowHeight * 0.58f, 92.dp)
    val outlineHeight = minOf(windowHeight * 0.36f, 58.dp)
    val outlineWidth = minOf(windowWidth * 0.42f, 128.dp)
    val friend = SampleData.friendAt(floor.figureId)
    val wave by animateFloatAsState(
        targetValue = if (floor.waving) 1f else 0f,
        animationSpec = tween(durationMillis = 720, easing = FastOutSlowInEasing)
    )
    val angle = sin(wave * PI * 3.0).toFloat() * 14f
    val plateShape = RoundedCornerShape(22.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(floorHeight)
            .semantics {
                stateDescription = stateLabel
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(windowWidth)
                .height(windowHeight)
                .background(CandySurfaceAlt, plateShape)
                .border(2.dp, CandySurfaceTint, plateShape)
                .clickable(onClick = onTap)
                .onGloballyPositioned { coordinates -> onBounds(coordinates.boundsInRoot()) }
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth(0.7f)
                    .height(2.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color.Transparent,
                                TextInverse.copy(alpha = 0.55f),
                                Color.Transparent
                            )
                        )
                    )
            )
            Image(
                painter = painterResource(R.drawable.sprite_4),
                contentDescription = stringResource(
                    R.string.cd_friend,
                    stringResource(friend.nameRes)
                ),
                contentScale = ContentScale.Fit,
                colorFilter = ColorFilter.tint(Color(friend.tint), BlendMode.Modulate),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 4.dp)
                    .size(figureHeight)
                    .graphicsLayer { rotationZ = angle }
            )
            HatOutline(
                shape = floor.requiredShape,
                hinted = floor.hinted,
                filledWith = floor.placedShape,
                outlineWidth = outlineWidth,
                outlineHeight = outlineHeight,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 6.dp)
                    .width(outlineWidth)
                    .height(outlineHeight)
            )
        }
    }
}
