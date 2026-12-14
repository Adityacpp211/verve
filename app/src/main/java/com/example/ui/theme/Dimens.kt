package com.example.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.ui.unit.dp

object VerveSpacing {
    val xxs = 4.dp
    val xs = 8.dp
    val sm = 12.dp
    val md = 16.dp
    val lg = 20.dp
    val xl = 24.dp
    val xxl = 32.dp
    val xxxl = 40.dp
}

object VerveRadius {
    val small = 12.dp
    val medium = 18.dp
    val large = 22.dp
    val card = 24.dp
    val hero = 30.dp
    val pill = 999.dp
}

object VerveElevation {
    val none = 0.dp
    val low = 6.dp
    val medium = 12.dp
    val high = 20.dp
}

object VerveMotion {
    const val quick = 160
    const val standard = 240
    const val emphasized = 420
    const val progress = 1100

    val standardEasing: Easing = FastOutSlowInEasing
    val emphasizedEasing: Easing = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)
}
