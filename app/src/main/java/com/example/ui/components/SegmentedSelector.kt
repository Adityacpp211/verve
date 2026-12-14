package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.FocusOnSurfaceVariant
import com.example.ui.theme.FocusSurfaceContainer
import com.example.ui.theme.VerveMotion
import com.example.ui.theme.VerveRadius
import com.example.ui.theme.VerveViolet
import com.example.ui.theme.VerveIndigo

@Composable
fun SegmentedSelector(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val safeOptions = if (options.isEmpty()) listOf("") else options
    val safeIndex = selectedIndex.coerceIn(0, safeOptions.lastIndex)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(46.dp)
            .clip(RoundedCornerShape(VerveRadius.medium))
            .background(
                Brush.verticalGradient(
                    listOf(
                        FocusSurfaceContainer.copy(alpha = 0.82f),
                        Color(0xFFFCFAFF)
                    )
                )
            )
            .drawWithCache {
                val gloss = Brush.linearGradient(
                    colorStops = arrayOf(
                        0f to Color(0xFF7B39D8).copy(alpha = 0.045f),
                        0.4f to Color.Transparent,
                        1f to Color.Transparent
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(size.width, size.height)
                )
                onDrawBehind { drawRect(gloss) }
            }
            .border(
                1.dp,
                Brush.verticalGradient(
                    listOf(
                        Color(0xFFD9CFE8),
                        Color(0xFFEFEAF6)
                    )
                ),
                RoundedCornerShape(VerveRadius.medium)
            )
            .padding(4.dp)
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val itemWidth = maxWidth / safeOptions.size
            val indicatorOffset by animateDpAsState(
                targetValue = itemWidth * safeIndex,
                animationSpec = tween(VerveMotion.standard, easing = VerveMotion.emphasizedEasing),
                label = "segmented_indicator_offset"
            )
            val indicatorWidth by animateDpAsState(
                targetValue = itemWidth,
                animationSpec = tween(VerveMotion.standard),
                label = "segmented_indicator_width"
            )

            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(indicatorWidth)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                VerveViolet.copy(alpha = 0.94f),
                                VerveIndigo.copy(alpha = 0.92f)
                            )
                        )
                    )
                    .border(
                        1.dp,
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.42f),
                                VerveViolet.copy(alpha = 0.34f)
                            )
                        ),
                        RoundedCornerShape(12.dp)
                    )
            )

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .selectableGroup()
            ) {
                safeOptions.forEachIndexed { index, option ->
                    val selected = index == safeIndex
                    val textColor by animateColorAsState(
                        targetValue = if (selected) Color.White else FocusOnSurfaceVariant,
                        animationSpec = tween(VerveMotion.quick),
                        label = "segmented_text_color"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(12.dp))
                            .selectable(
                                selected = selected,
                                role = Role.Tab,
                                onClick = { onSelect(index) }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = option,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            color = textColor,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
