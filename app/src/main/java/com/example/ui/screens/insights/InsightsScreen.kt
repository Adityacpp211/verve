package com.example.ui.screens.insights

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.analytics.FocusAnalytics
import com.example.data.model.AppInterventionStat
import com.example.data.model.InsightsStats
import com.example.ui.components.EmptyState
import com.example.ui.components.GlassSurface
import com.example.ui.components.InsightChart
import com.example.ui.components.MetricCard
import com.example.ui.components.MiniTrendChart
import com.example.ui.components.SectionHeader
import com.example.ui.components.SegmentedSelector
import com.example.ui.components.VerveDivider
import com.example.ui.components.VerveScaffold
import com.example.ui.theme.FocusBorderHairline
import com.example.ui.theme.FocusError
import com.example.ui.theme.FocusMuted
import com.example.ui.theme.FocusOnSurface
import com.example.ui.theme.FocusOnSurfaceVariant
import com.example.ui.theme.FocusSurfaceContainer
import com.example.ui.theme.FocusSurfaceContainerHigh
import com.example.ui.theme.FocusTertiary
import com.example.ui.theme.FocusWarning
import com.example.ui.theme.VerveLavender
import com.example.ui.theme.VerveViolet
import com.example.viewmodel.FocusGuardViewModel

@Composable
fun InsightsScreen(
    viewModel: FocusGuardViewModel,
    onNavigateToSettings: () -> Unit,
    onNotificationsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val insights by viewModel.insightsStats.collectAsState()
    val selectedTimeframe by viewModel.selectedTimeframe.collectAsState()
    val installedApps by viewModel.installedApps.collectAsState()

    val timeframes = listOf("Today", "This Week", "This Month")
    val selectedIndex = timeframes.indexOf(selectedTimeframe).coerceAtLeast(0)

    VerveScaffold(
        onNotificationsClick = onNotificationsClick,
        onProfileClick = onNavigateToSettings,
        modifier = modifier
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(2.dp))
                Column {
                    Text(
                        text = "Insights",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp,
                        color = FocusOnSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "The shape of your attention, measured honestly.",
                        fontSize = 13.sp,
                        color = FocusOnSurfaceVariant
                    )
                }
            }

            item {
                SegmentedSelector(
                    options = timeframes,
                    selectedIndex = selectedIndex,
                    onSelect = { index -> viewModel.selectTimeframe(timeframes[index]) }
                )
            }

            item {
                ScreenTimeCard(insights)
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricCard(
                        icon = Icons.Default.Bolt,
                        label = "Deep focus",
                        value = insights.deepFocusText,
                        tint = VerveViolet,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        icon = Icons.Default.Spa,
                        label = "Recovered",
                        value = insights.recoveredText,
                        tint = FocusTertiary,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        icon = Icons.Default.Shield,
                        label = "Blocked",
                        value = insights.blockedCount.toString(),
                        tint = FocusWarning,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                InsightChart(days = insights.weeklyBalance)
            }

            item {
                ReclaimedPresenceCard(insights)
            }

            item {
                SectionHeader(
                    title = "Where the shield held",
                    subtitle = if (insights.appInterventions.isEmpty()) {
                        "No interceptions in this period"
                    } else {
                        "${insights.blockedCount} interceptions across ${insights.appInterventions.size} apps"
                    }
                )
            }

            item {
                GlassSurface(modifier = Modifier.fillMaxWidth()) {
                    if (insights.appInterventions.isEmpty()) {
                        EmptyState(
                            icon = Icons.Default.Shield,
                            title = "Nothing to intercept yet",
                            message = "Attempts to open a shielded surface will appear here."
                        )
                    } else {
                        Column {
                            insights.appInterventions.take(5).forEachIndexed { index, stat ->
                                InterventionRow(
                                    stat = stat,
                                    icon = installedApps
                                        .firstOrNull { it.packageName == stat.packageName }
                                        ?.icon
                                )
                                if (index < minOf(insights.appInterventions.size, 5) - 1) {
                                    VerveDivider(modifier = Modifier.padding(horizontal = 14.dp))
                                }
                            }
                        }
                    }
                }
            }

            item {
                StreakCard(insights)
            }

            item {
                QuoteCard()
            }
        }
    }
}

@Composable
private fun ScreenTimeCard(insights: InsightsStats) {
    val hasComparison = insights.screenTimeComparisonText.isNotBlank() &&
        !insights.screenTimeComparisonText.contains("Not enough")
    val change = insights.screenTimeChangePercent
    val tint = when {
        !hasComparison -> FocusOnSurfaceVariant
        change < 0 -> FocusTertiary
        change > 0 -> FocusWarning
        else -> FocusOnSurfaceVariant
    }
    val icon = when {
        !hasComparison -> Icons.Default.Remove
        change < 0 -> Icons.Default.TrendingDown
        change > 0 -> Icons.Default.TrendingUp
        else -> Icons.Default.Remove
    }

    GlassSurface(
        modifier = Modifier.fillMaxWidth(),
        tone = com.example.ui.components.GlassTone.Elevated
    ) {
        Column(modifier = Modifier.padding(17.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.PhoneAndroid,
                    contentDescription = null,
                    tint = FocusOnSurfaceVariant,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Active screen time",
                    fontSize = 12.sp,
                    color = FocusOnSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(5.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = insights.screenTimeText,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp,
                        color = FocusOnSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = tint,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (hasComparison) {
                                "${if (change > 0) "+" else ""}$change% vs previous period"
                            } else {
                                "Building a baseline"
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = tint
                        )
                    }
                }
                MiniTrendChart(
                    days = insights.weeklyBalance,
                    modifier = Modifier.padding(start = 12.dp)
                )
            }

            if (hasComparison) {
                Spacer(modifier = Modifier.height(9.dp))
                Text(
                    text = insights.screenTimeComparisonText,
                    fontSize = 11.sp,
                    color = FocusOnSurfaceVariant,
                    lineHeight = 15.sp
                )
            }
        }
    }
}

@Composable
private fun ReclaimedPresenceCard(insights: InsightsStats) {
    val recovered = insights.recoveredMinutes
    val pages = FocusAnalytics.pagesRead(recovered)
    val distance = FocusAnalytics.formatDistance(
        FocusAnalytics.distanceWalkedMeters(recovered)
    )

    GlassSurface(
        modifier = Modifier.fillMaxWidth(),
        tone = com.example.ui.components.GlassTone.Accent
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = VerveLavender,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "RECLAIMED PRESENCE",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = FocusOnSurface
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (recovered <= 0) {
                Text(
                    text = "Interceptions in this period will be converted into time you got back.",
                    fontSize = 12.sp,
                    color = FocusOnSurfaceVariant,
                    lineHeight = 16.sp
                )
            } else {
                Text(
                    text = insights.recoveredText,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = FocusOnSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "returned to you. That is roughly:",
                    fontSize = 11.sp,
                    color = FocusOnSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RealWorldStat("$pages", "pages read", Modifier.weight(1f))
                    RealWorldStat(distance, "walk", Modifier.weight(1f))
                    RealWorldStat(
                        FocusAnalytics.studyBlocks(recovered).toString(),
                        "focus blocks",
                        Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun RealWorldStat(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFF3EFF9))
            .padding(vertical = 8.dp, horizontal = 9.dp)
    ) {
        Text(
            text = value,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = VerveLavender,
            maxLines = 1
        )
        Text(
            text = label,
            fontSize = 9.sp,
            color = FocusOnSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
private fun InterventionRow(
    stat: AppInterventionStat,
    icon: androidx.compose.ui.graphics.ImageBitmap?
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(FocusSurfaceContainerHigh),
            contentAlignment = Alignment.Center
        ) {
            if (icon != null) {
                Image(
                    bitmap = icon,
                    contentDescription = null,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
            } else {
                Text(
                    text = stat.appName.take(1).uppercase(),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = VerveViolet
                )
            }
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stat.appName,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = FocusOnSurface
            )
            Text(
                text = "${stat.attemptsCount} intercepted" +
                    if (stat.timeFormatted.isNotBlank()) " • ${stat.timeFormatted} reclaimed" else "",
                fontSize = 10.sp,
                color = FocusOnSurfaceVariant
            )
            Spacer(modifier = Modifier.height(5.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(FocusSurfaceContainerHigh)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(stat.progressFraction.coerceIn(0f, 1f))
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(VerveViolet)
                )
            }
        }
    }
}

@Composable
private fun StreakCard(insights: InsightsStats) {
    val tier = FocusAnalytics.guardianTier(insights.streakDays)
    val streakLabel = when {
        insights.streakDays <= 0 -> "No streak yet"
        insights.streakDays == 1 -> "1-day focus streak"
        else -> "${insights.streakDays}-day focus streak"
    }

    GlassSurface(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(FocusWarning.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.LocalFireDepartment,
                    contentDescription = null,
                    tint = FocusWarning,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = streakLabel,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = FocusOnSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (tier.nextLabel != null) {
                        "${tier.label} • ${(tier.progress * 100).toInt()}% to ${tier.nextLabel}"
                    } else {
                        "${tier.label} • highest tier"
                    },
                    fontSize = 10.sp,
                    color = FocusOnSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(FocusSurfaceContainerHigh)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(tier.progress.coerceIn(0f, 1f))
                            .height(5.dp)
                            .clip(CircleShape)
                            .background(
                                androidx.compose.ui.graphics.Brush.horizontalGradient(
                                    listOf(VerveLavender, VerveViolet)
                                )
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun QuoteCard() {
    GlassSurface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, FocusBorderHairline, RoundedCornerShape(24.dp)),
        tone = com.example.ui.components.GlassTone.Neutral
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "\u201C",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = VerveLavender
            )
            Text(
                text = "Attention is the rarest and purest form of generosity.",
                fontSize = 13.sp,
                color = FocusOnSurface,
                lineHeight = 18.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "— Simone Weil",
                fontSize = 11.sp,
                color = FocusOnSurfaceVariant
            )
        }
    }
}
