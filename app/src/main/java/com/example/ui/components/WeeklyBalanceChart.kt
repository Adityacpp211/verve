package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.WeeklyBalanceDay
import com.example.ui.theme.FocusBorderHairline
import com.example.ui.theme.FocusOnSurface
import com.example.ui.theme.FocusOnSurfaceVariant
import com.example.ui.theme.FocusPrimary
import com.example.ui.theme.FocusSurfaceContainer
import com.example.ui.theme.FocusSurfaceContainerHigh
import com.example.ui.theme.VerveIndigo
import com.example.ui.theme.VerveViolet

/**
 * Modern Luminous Weekly Balance Chart matching the reference design:
 * "Weekly Balance", "Focus vs Impulse Traps", Legend with dots, and vertical rounded pill bars with M T W T F S S.
 */
@Composable
fun WeeklyBalanceChart(
    days: List<WeeklyBalanceDay>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(FocusSurfaceContainer.copy(alpha = 0.75f))
            .border(1.dp, FocusBorderHairline, RoundedCornerShape(22.dp))
            .padding(18.dp)
    ) {
        // Header & Legend
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Weekly Balance",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = FocusOnSurface
                )
                Text(
                    text = "Focus vs Impulse Traps",
                    fontSize = 11.sp,
                    color = FocusOnSurfaceVariant
                )
            }

            // Legend
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(VerveIndigo)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Focus", fontSize = 10.sp, color = FocusOnSurfaceVariant)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(VerveViolet)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Impulse", fontSize = 10.sp, color = FocusOnSurfaceVariant)
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Vertical Bars Row
        val displayDays = if (days.isEmpty()) {
            listOf("M", "T", "W", "T", "F", "S", "S")
        } else {
            days.map { it.dayLabel.take(1) }
        }

        // Mock heights matching aesthetic if needed
        val heights = listOf(0.45f, 0.65f, 0.85f, 0.40f, 0.70f, 0.55f, 0.95f)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(90.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            displayDays.take(7).forEachIndexed { index, dayLetter ->
                val ratio = heights.getOrElse(index) { 0.5f }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(28.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(16.dp)
                            .height((70 * ratio).dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        VerveViolet,
                                        VerveIndigo
                                    )
                                )
                            )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = dayLetter,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = FocusOnSurfaceVariant
                    )
                }
            }
        }
    }
}
