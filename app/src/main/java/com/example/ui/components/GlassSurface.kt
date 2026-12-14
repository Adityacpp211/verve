package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.example.ui.theme.FocusOutlineVariant
import com.example.ui.theme.FocusSurfaceContainerHigh
import com.example.ui.theme.VerveLavender
import com.example.ui.theme.VerveRadius
import com.example.ui.theme.VerveViolet

enum class GlassTone { Neutral, Elevated, Accent }

/** Light, softly elevated surface. Retains the existing API and click behaviour. */
@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(VerveRadius.card),
    tone: GlassTone = GlassTone.Neutral,
    padding: PaddingValues = PaddingValues(0.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val bodyColors = when (tone) {
        GlassTone.Neutral -> listOf(Color.White, Color(0xFFFEFCFF), Color(0xFFFAF7FF))
        GlassTone.Elevated -> listOf(Color.White, FocusSurfaceContainerHigh, Color(0xFFFAF7FF))
        GlassTone.Accent -> listOf(Color(0xFFF7F0FF), Color(0xFFFCFAFF), Color(0xFFF4ECFF))
    }
    val borderColors = when (tone) {
        GlassTone.Accent -> listOf(VerveLavender.copy(alpha = 0.58f), Color.White.copy(alpha = 0.92f), VerveViolet.copy(alpha = 0.16f))
        GlassTone.Elevated -> listOf(Color.White, VerveLavender.copy(alpha = 0.14f), FocusOutlineVariant)
        GlassTone.Neutral -> listOf(Color.White, VerveLavender.copy(alpha = 0.10f), FocusOutlineVariant)
    }
    val glossStrength = when (tone) {
        GlassTone.Accent -> 0.24f
        GlassTone.Elevated -> 0.16f
        GlassTone.Neutral -> 0.10f
    }
    val refractionColor = if (tone == GlassTone.Accent) VerveLavender.copy(alpha = 0.20f) else VerveViolet.copy(alpha = 0.07f)

    Box(
        modifier = modifier
            .shadow(
                elevation = if (tone == GlassTone.Accent) 10.dp else 6.dp,
                shape = shape,
                ambientColor = Color(0x1A6C3BB5),
                spotColor = Color(0x146C3BB5)
            )
            .clip(shape)
            .background(Brush.verticalGradient(bodyColors))
            .drawWithCache {
                val gloss = Brush.linearGradient(
                    colorStops = arrayOf(
                        0f to Color.White.copy(alpha = glossStrength),
                        0.32f to Color.White.copy(alpha = glossStrength * 0.25f),
                        0.60f to Color.Transparent,
                        1f to Color.Transparent
                    ),
                    start = Offset(size.width * 0.04f, 0f),
                    end = Offset(size.width * 0.9f, size.height * 1.05f)
                )
                val refraction = Brush.radialGradient(
                    colors = listOf(refractionColor, Color.Transparent),
                    center = Offset(size.width * 0.90f, size.height * 0.98f),
                    radius = size.maxDimension * 0.72f
                )
                onDrawBehind {
                    drawRect(gloss)
                    drawRect(refraction)
                }
            }
            .border(1.dp, Brush.verticalGradient(borderColors), shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        Box(modifier = Modifier.padding(padding), content = content)
    }
}
