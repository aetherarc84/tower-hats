package com.fubrihi3.negrak.presentation.game

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.fubrihi3.negrak.R
import com.fubrihi3.negrak.core.theme.CandyPrimary
import com.fubrihi3.negrak.core.theme.CandySecondary
import com.fubrihi3.negrak.core.theme.CandySurface
import com.fubrihi3.negrak.core.theme.CandySurfaceAlt
import com.fubrihi3.negrak.core.theme.CandySurfaceTint
import com.fubrihi3.negrak.core.theme.TextInverse
import com.fubrihi3.negrak.core.ui.HatSprite
import com.fubrihi3.negrak.domain.model.TrayHat

@Composable
fun HatTray(
    tray: List<TrayHat>,
    selectedHatId: Int,
    hiddenHatId: Int,
    enabled: Boolean,
    onHatSelected: (Int) -> Unit,
    onDragStart: (Int, Offset) -> Unit,
    onDragDelta: (Offset) -> Unit,
    onDragFinished: () -> Unit,
    onHelp: () -> Unit,
    onTileBounds: (Int, Rect) -> Unit,
    modifier: Modifier = Modifier
) {
    val trayShape = RoundedCornerShape(32.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .shadow(elevation = 20.dp, shape = trayShape, ambientColor = CandySecondary)
            .background(CandySurface.copy(alpha = 0.94f), trayShape)
            .border(2.dp, CandySurfaceTint, trayShape)
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        tray.forEach { hat ->
            HatTile(
                hat = hat,
                selected = hat.id == selectedHatId,
                hidden = hat.id == hiddenHatId,
                enabled = enabled,
                onSelected = { onHatSelected(hat.id) },
                onDragStart = { offset -> onDragStart(hat.id, offset) },
                onDragDelta = onDragDelta,
                onDragFinished = onDragFinished,
                onBounds = { rect -> onTileBounds(hat.id, rect) },
                modifier = Modifier.weight(1f)
            )
        }
        repeat(3 - tray.size) {
            Spacer(modifier = Modifier.weight(1f))
        }
        Button(
            onClick = onHelp,
            enabled = enabled,
            shape = RoundedCornerShape(20.dp),
            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = CandySecondary,
                contentColor = TextInverse,
                disabledContainerColor = CandySurfaceAlt,
                disabledContentColor = CandySecondary.copy(alpha = 0.45f)
            ),
            modifier = Modifier
                .width(76.dp)
                .height(60.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    painter = painterResource(R.drawable.ic_sparkle),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = stringResource(R.string.help),
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}

@Composable
private fun HatTile(
    hat: TrayHat,
    selected: Boolean,
    hidden: Boolean,
    enabled: Boolean,
    onSelected: () -> Unit,
    onDragStart: (Offset) -> Unit,
    onDragDelta: (Offset) -> Unit,
    onDragFinished: () -> Unit,
    onBounds: (Rect) -> Unit,
    modifier: Modifier = Modifier
) {
    val tileShape = RoundedCornerShape(26.dp)
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .shadow(
                elevation = if (selected) 10.dp else 0.dp,
                shape = tileShape,
                ambientColor = CandyPrimary
            )
            .background(if (selected) CandySurface else CandySurfaceTint, tileShape)
            .border(
                width = if (selected) 3.dp else 2.dp,
                color = if (selected) CandyPrimary else CandySurfaceAlt,
                shape = tileShape
            )
            .onGloballyPositioned { coordinates -> onBounds(coordinates.boundsInRoot()) }
            .clickable(enabled = enabled, onClick = onSelected)
            .pointerInput(hat.id, enabled) {
                if (enabled) {
                    detectDragGestures(
                        onDragStart = { offset -> onDragStart(offset) },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            onDragDelta(dragAmount)
                        },
                        onDragEnd = { onDragFinished() },
                        onDragCancel = { onDragFinished() }
                    )
                }
            },
        contentAlignment = Alignment.Center
    ) {
        HatSprite(
            shape = hat.shape,
            sizeDp = 68.dp,
            alpha = if (hidden) 0.35f else 1f
        )
    }
}
