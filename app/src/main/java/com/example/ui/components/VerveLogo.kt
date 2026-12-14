package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.VerveViolet

/** Uses the supplied folded-ribbon V artwork instead of the former hand-drawn mark. */
@Composable
fun VerveLogo(
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    showGlow: Boolean = false
) {
    Box(modifier = modifier.size(size).semantics { contentDescription = "Verve" }) {
        if (showGlow) {
            Canvas(modifier = Modifier.size(size)) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(VerveViolet.copy(alpha = 0.18f), Color.Transparent),
                        center = center,
                        radius = this.size.minDimension * 0.72f
                    )
                )
            }
        }
        Image(
            painter = painterResource(id = R.drawable.verve_logo),
            contentDescription = null,
            modifier = Modifier.size(size),
            contentScale = ContentScale.Fit
        )
    }
}
