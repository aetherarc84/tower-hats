package com.fubrihi3.negrak.core.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.fubrihi3.negrak.core.theme.CandyPrimary
import com.fubrihi3.negrak.core.theme.CandySurfaceAlt
import com.fubrihi3.negrak.core.theme.CandySurfaceTint

@Composable
fun ProgressDots(
    total: Int,
    filled: Int,
    description: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.semantics {
            liveRegion = LiveRegionMode.Polite
            stateDescription = description
        },
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(total) { index ->
            val active = index < filled
            val color by animateColorAsState(
                targetValue = if (active) CandyPrimary else CandySurfaceTint,
                animationSpec = tween(durationMillis = 260)
            )
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .background(color, CircleShape)
                    .border(2.dp, CandySurfaceAlt, CircleShape)
            )
        }
    }
}
