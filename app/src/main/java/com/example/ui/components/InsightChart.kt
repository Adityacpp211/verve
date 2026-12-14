package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.WeeklyBalanceDay
import com.example.ui.theme.FocusOnSurface
import com.example.ui.theme.FocusOnSurfaceVariant
import com.example.ui.theme.FocusSurfaceContainerHigh
import com.example.ui.theme.FocusWarning
import com.example.ui.theme.VerveLavender
import com.example.ui.theme.VerveViolet

@Composable
fun InsightChart(
    days: List<WeeklyBalanceDay>,
    modifier: Modifier = Modifier
) {
    GlassSurface(
        modifier = modifier.fillMaxWidth(),
        padding = PaddingValues(0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Weekly Balance",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = FocusOnSurface
                    )
                    Text(
                        text = "Focus against impulse",
                        fontSize = 11.sp,
                        color = FocusOnSurfaceVariant
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LegendDot("Focus", VerveViolet)
                    LegendDot("Impulse", FocusWarning)
                }
            }

            val hasActivity = days.any {
                it.focusFraction > 0f || it.impulseFraction > 0f
            }
            if (days.isEmpty() || !hasActivity) {
                EmptyState(
                    icon = Icons.Outlined.Insights,
                    title = "No balance data yet",
                    message = "Focus sessions and blocked attempts will build your week here."
                )
            } else {
                Spacer(modifier = Modifier.height(16.dp))
                BarChart(days)
            }
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = label, fontSize = 10.sp, color = FocusOnSurfaceVariant)
    }
}

@Composable
private fun BarChart(days: List<WeeklyBalanceDay>) {
    var visible by remember(days) { mutableStateOf(false) }
    LaunchedEffect(days) { visible = true }

    val focusValues = ArrayList<Float>(days.size)
    val impulseValues = ArrayList<Float>(days.size)
    for (index in days.indices) {
        val day = days[index]
        val focus by animateFloatAsState(
            targetValue = if (visible) day.focusFraction.coerceIn(0f, 1f) else 0f,
            animationSpec = tween(720, delayMillis = index * 55),
            label = "focus_bar_$index"
        )
        val impulse by animateFloatAsState(
            targetValue = if (visible) day.impulseFraction.coerceIn(0f, 1f) else 0f,
            animationSpec = tween(720, delayMillis = index * 55 + 30),
            label = "impulse_bar_$index"
        )
        focusValues.add(focus)
        impulseValues.add(impulse)
    }

    val summary = "Weekly focus and impulse chart, " + days.joinToString { it.dayLabel }
    val focusBrush = remember { Brush.verticalGradient(listOf(VerveLavender, VerveViolet)) }
    val impulseBrush = remember {
        Brush.verticalGradient(
            listOf(FocusWarning.copy(alpha = 0.9f), FocusWarning.copy(alpha = 0.3f))
        )
    }

    Column(modifier = Modifier.semantics { contentDescription = summary }) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(118.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxWidth().height(118.dp)) {
                val count = days.size.coerceAtLeast(1)
                val groupWidth = size.width / count
                val barWidth = (groupWidth * 0.22f).coerceAtLeast(4.dp.toPx())
                val gap = (groupWidth * 0.06f).coerceAtLeast(1.dp.toPx())
                val radius = CornerRadius(barWidth / 2f, barWidth / 2f)

                listOf(0.25f, 0.5f, 0.75f).forEach { line ->
                    val y = size.height * line
                    drawLine(
                        color = Color(0xFFE7E1EF),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                days.forEachIndexed { index, _ ->
                    val groupCenter = groupWidth * index + groupWidth / 2f
                    val focusHeight = size.height * focusValues[index]
                    val impulseHeight = size.height * impulseValues[index]

                    if (focusHeight > 0f) {
                        drawRoundRect(
                            brush = focusBrush,
                            topLeft = Offset(
                                groupCenter - barWidth - gap / 2f,
                                size.height - focusHeight
                            ),
                            size = Size(barWidth, focusHeight),
                            cornerRadius = radius
                        )
                    }
                    if (impulseHeight > 0f) {
                        drawRoundRect(
                            brush = impulseBrush,
                            topLeft = Offset(
                                groupCenter + gap / 2f,
                                size.height - impulseHeight
                            ),
                            size = Size(barWidth, impulseHeight),
                            cornerRadius = radius
                        )
                    }
                }

                drawLine(
                    color = FocusSurfaceContainerHigh,
                    start = Offset(0f, size.height),
                    end = Offset(size.width, size.height),
                    strokeWidth = 1.dp.toPx()
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            days.forEach { day ->
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = day.dayLabel,
                        fontSize = 11.sp,
                        fontWeight = if (day.isHighlighted) FontWeight.Bold else FontWeight.Medium,
                        color = if (day.isHighlighted) VerveLavender else FocusOnSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun MiniTrendChart(
    days: List<WeeklyBalanceDay>,
    modifier: Modifier = Modifier
) {
    var visible by remember(days) { mutableStateOf(false) }
    LaunchedEffect(days) { visible = true }
    val progress by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(850),
        label = "mini_trend"
    )
    val areaBrush = remember {
        Brush.verticalGradient(listOf(VerveViolet.copy(alpha = 0.35f), Color.Transparent))
    }
    val lineBrush = remember { Brush.horizontalGradient(listOf(VerveLavender, VerveViolet)) }

    Canvas(
        modifier = modifier
            .width(132.dp)
            .height(58.dp)
            .semantics { contentDescription = "Focus trend over the last seven days" }
    ) {
        if (days.isEmpty()) return@Canvas
        val count = days.size
        val stepX = size.width / (count - 1).coerceAtLeast(1)
        val points = days.mapIndexed { index, day ->
            val fraction = day.focusFraction.coerceIn(0f, 1f)
            Offset(
                x = stepX * index,
                y = size.height - (size.height * fraction * progress)
            )
        }

        val line = Path().apply {
            moveTo(points.first().x, points.first().y)
            for (index in 1 until points.size) {
                val previous = points[index - 1]
                val current = points[index]
                val midX = (previous.x + current.x) / 2f
                cubicTo(midX, previous.y, midX, current.y, current.x, current.y)
            }
        }

        val area = Path().apply {
            addPath(line)
            lineTo(size.width, size.height)
            lineTo(0f, size.height)
            close()
        }

        drawPath(
            path = area,
            brush = areaBrush,
            style = Fill
        )
        drawPath(
            path = line,
            brush = lineBrush,
            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}
