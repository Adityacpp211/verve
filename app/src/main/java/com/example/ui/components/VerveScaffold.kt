package com.example.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.FocusSurface
import com.example.ui.theme.VerveGlowIndigo
import com.example.ui.theme.VerveGlowViolet
import com.example.ui.theme.VerveLavender

@Composable
fun VerveScaffold(
    onNotificationsClick: () -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (PaddingValues) -> Unit
) {
    Box(modifier = modifier.fillMaxSize()) {
        VerveAmbientBackground()
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                VerveHeader(
                    onNotificationClick = onNotificationsClick,
                    onProfileClick = onProfileClick
                )
            },
            content = content
        )
    }
}

/** Soft white-to-lavender canvas used consistently by the app's main destinations. */
@Composable
fun VerveAmbientBackground(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .drawWithCache {
                val base = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFCFAFF),
                        FocusSurface,
                        Color(0xFFF8F5FD)
                    )
                )
                val topCenter = Offset(size.width * 0.92f, size.height * 0.02f)
                val topRadius = size.width * 0.90f
                val topGlow = Brush.radialGradient(
                    colors = listOf(VerveGlowViolet, Color.Transparent),
                    center = topCenter,
                    radius = topRadius
                )
                val bottomCenter = Offset(size.width * 0.12f, size.height * 0.96f)
                val bottomRadius = size.width * 0.82f
                val bottomGlow = Brush.radialGradient(
                    colors = listOf(VerveGlowIndigo, Color.Transparent),
                    center = bottomCenter,
                    radius = bottomRadius
                )
                val center = Offset(size.width * 0.50f, size.height * 0.46f)
                val centerRadius = size.width * 0.72f
                val centerGlow = Brush.radialGradient(
                    colors = listOf(VerveLavender.copy(alpha = 0.045f), Color.Transparent),
                    center = center,
                    radius = centerRadius
                )
                onDrawBehind {
                    drawRect(base)
                    drawCircle(topGlow, radius = topRadius, center = topCenter)
                    drawCircle(bottomGlow, radius = bottomRadius, center = bottomCenter)
                    drawCircle(centerGlow, radius = centerRadius, center = center)
                }
            }
    )
}
