package com.example.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Timelapse
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.analytics.FocusAnalytics
import com.example.data.model.DailyStats
import com.example.data.model.FocusSession
import com.example.ui.components.CustomDurationDialog
import com.example.ui.components.EditGoalDialog
import com.example.ui.components.EmptyState
import com.example.ui.components.FocusRing
import com.example.ui.components.GlassSurface
import com.example.ui.components.GlassTone
import com.example.ui.components.MetricCard
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.VerveScaffold
import com.example.ui.components.VerveDivider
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
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    viewModel: FocusGuardViewModel,
    onNavigateToChamber: () -> Unit,
    onNavigateToBlocks: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNotificationsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isSessionRunning by remember(viewModel) {
        viewModel.activeSession.map { it?.isRunning == true }
    }.collectAsState(initial = false)
    val dailyStats by viewModel.dailyStats.collectAsState()
    val appInterventions by viewModel.appInterventions.collectAsState()
    val selectedDuration by viewModel.selectedDurationMinutes.collectAsState()
    val isEditGoalOpen by viewModel.isEditGoalDialogOpen.collectAsState()
    val profileName by viewModel.profileName.collectAsState()
    val installedApps by viewModel.installedApps.collectAsState()

    var showCustomDuration by remember { mutableStateOf(false) }

    if (isEditGoalOpen) {
        EditGoalDialog(
            initialGoal = dailyStats.todayGoalText,
            onDismiss = { viewModel.setEditGoalDialogOpen(false) },
            onSave = { viewModel.updateGoal(it) }
        )
    }

    CustomDurationDialog(
        visible = showCustomDuration,
        initialMinutes = selectedDuration,
        onDismissRequest = { showCustomDuration = false },
        onConfirm = { minutes ->
            viewModel.selectDuration(minutes)
            showCustomDuration = false
        }
    )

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
                        text = remember { todayLabel() },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = FocusOnSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = greetingForNow(profileName),
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp,
                        color = FocusOnSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (dailyStats.focusedTodayMinutes > 0) {
                            "Your attention is compounding. Keep going."
                        } else {
                            "Protect your attention today."
                        },
                        fontSize = 13.sp,
                        color = FocusOnSurfaceVariant
                    )
                }
            }

            item {
                GlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    tone = GlassTone.Accent,
                    shape = RoundedCornerShape(30.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        FocusRing(
                            progress = dailyStats.focusScorePercent / 100f,
                            scoreLabel = "FOCUS SCORE ${dailyStats.focusScorePercent}%",
                            timeText = FocusAnalytics.formatMinutes(dailyStats.focusedTodayMinutes),
                            subLabel = "focused today",
                            size = 210.dp
                        )
                    }
                }
            }

            item {
                ComparisonRow(dailyStats)
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricCard(
                        icon = Icons.Default.Timelapse,
                        label = "Reclaimed today",
                        value = FocusAnalytics.formatMinutes(dailyStats.recoveredMinutesToday),
                        tint = VerveViolet,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        icon = Icons.Default.Shield,
                        label = "Interceptions",
                        value = dailyStats.blockedAttemptsToday.toString(),
                        tint = FocusTertiary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "Quick Focus",
                        subtitle = "A block is a promise to yourself",
                        trailing = {
                            Text(
                                text = "${selectedDuration}m",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = VerveLavender
                            )
                        }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(25, 60, 120).forEach { minutes ->
                            DurationChip(
                                label = if (minutes < 60) "${minutes}m" else "${minutes / 60}h",
                                selected = selectedDuration == minutes,
                                onClick = { viewModel.selectDuration(minutes) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        DurationChip(
                            label = if (selectedDuration !in listOf(25, 60, 120)) {
                                "${selectedDuration}m"
                            } else {
                                "Custom"
                            },
                            selected = selectedDuration !in listOf(25, 60, 120),
                            onClick = { showCustomDuration = true },
                            modifier = Modifier.weight(1.15f)
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    PrimaryActionButton(
                        text = "Start Deep Focus",
                        onClick = {
                            viewModel.startDeepFocus()
                            onNavigateToChamber()
                        },
                        icon = Icons.Default.PlayArrow,
                        modifier = Modifier.testTag("start_deep_focus_button")
                    )
                }
            }

            item {
                ActiveSessionSection(
                    viewModel = viewModel,
                    onManage = onNavigateToBlocks,
                    onEnd = { viewModel.endSession() }
                )
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("blocked_attempts_section")
                ) {
                    SectionHeader(
                        title = "Recent Interceptions",
                        subtitle = "Moments your shield held",
                        trailing = {
                            Text(
                                text = "${dailyStats.totalBlockedAllTime} all time",
                                fontSize = 11.sp,
                                color = FocusOnSurfaceVariant
                            )
                        }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    GlassSurface(
                        modifier = Modifier.fillMaxWidth(),
                        padding = PaddingValues(0.dp)
                    ) {
                        if (appInterventions.isEmpty()) {
                            EmptyState(
                                icon = Icons.Default.Shield,
                                title = "No interceptions yet",
                                message = "Open a shielded app and Verve will step in."
                            )
                        } else {
                            Column {
                                appInterventions.take(3).forEachIndexed { index, stat ->
                                    val icon = installedApps
                                        .firstOrNull { it.packageName == stat.packageName }
                                        ?.icon
                                    InterceptionRow(
                                        stat = stat,
                                        icon = icon
                                    )
                                    if (index < minOf(appInterventions.size, 3) - 1) {
                                        VerveDivider(modifier = Modifier.padding(horizontal = 14.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                ReclaimedEnergyCard(dailyStats)
            }

            item {
                GoalCard(
                    goal = dailyStats.todayGoalText,
                    isSessionLocked = isSessionRunning,
                    onEdit = { viewModel.setEditGoalDialogOpen(true) }
                )
            }

            item {
                MindfulShiftCard(appInterventions)
            }
        }
    }
}

@Composable
private fun ComparisonRow(stats: DailyStats) {
    val (label, tint, icon) = when {
        !stats.hasYesterdayFocus -> Triple(
            "No focus logged yesterday — today is a fresh start",
            FocusOnSurfaceVariant,
            Icons.Default.Remove
        )
        stats.focusChangePercent > 0 -> Triple(
            "+${stats.focusChangePercent}% focus vs yesterday",
            FocusTertiary,
            Icons.Default.TrendingUp
        )
        stats.focusChangePercent < 0 -> Triple(
            "${stats.focusChangePercent}% focus vs yesterday",
            FocusError,
            Icons.Default.TrendingDown
        )
        else -> Triple(
            "Same focus as yesterday",
            FocusOnSurfaceVariant,
            Icons.Default.Remove
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(FocusSurfaceContainer.copy(alpha = 0.72f))
            .border(1.dp, FocusBorderHairline, RoundedCornerShape(18.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = tint,
            modifier = Modifier.weight(1f)
        )
        if (stats.hasYesterdayFocus) {
            Text(
                text = "yesterday ${FocusAnalytics.formatMinutes(stats.yesterdayFocusedMinutes)}",
                fontSize = 10.sp,
                color = FocusOnSurfaceVariant
            )
        }
    }
}

@Composable
private fun DurationChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(15.dp))
            .background(
                if (selected) VerveViolet.copy(alpha = 0.24f)
                else FocusSurfaceContainer.copy(alpha = 0.72f)
            )
            .border(
                1.dp,
                if (selected) VerveViolet.copy(alpha = 0.8f) else FocusBorderHairline,
                RoundedCornerShape(15.dp)
            )
            .clickable(role = Role.RadioButton, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) VerveLavender else FocusOnSurface,
            maxLines = 1
        )
    }
}

/**
 * The session ticker updates every second. Keeping that subscription here means the
 * countdown recomposes this card alone instead of the whole Home list.
 */
@Composable
private fun ActiveSessionSection(
    viewModel: FocusGuardViewModel,
    onManage: () -> Unit,
    onEnd: () -> Unit
) {
    val session by viewModel.activeSession.collectAsState()
    val active = session
    if (active != null && active.isRunning) {
        ActiveSessionCard(
            session = active,
            onManage = onManage,
            onEnd = onEnd
        )
    }
}

@Composable
private fun ActiveSessionCard(
    session: FocusSession,
    onManage: () -> Unit,
    onEnd: () -> Unit
) {
    GlassSurface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("active_session_card"),
        tone = GlassTone.Elevated
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(FocusTertiary)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Focus session active",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = FocusOnSurface
                    )
                }
                Text(
                    text = session.title,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = VerveLavender,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(VerveViolet.copy(alpha = 0.16f))
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = session.formattedRemainingTime,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Bold,
                        color = FocusOnSurface,
                        letterSpacing = (-1).sp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "remaining",
                        fontSize = 13.sp,
                        color = FocusOnSurfaceVariant,
                        modifier = Modifier.padding(bottom = 5.dp)
                    )
                }
                Text(
                    text = "Ends ${session.endTimeText}",
                    fontSize = 11.sp,
                    color = FocusOnSurfaceVariant,
                    modifier = Modifier.padding(bottom = 5.dp)
                )
            }

            if (session.blockedApps.isNotEmpty()) {
                Spacer(modifier = Modifier.height(9.dp))
                Text(
                    text = session.blockedApps.take(3).joinToString("  •  ") +
                        if (session.blockedApps.size > 3) "  +${session.blockedApps.size - 3}" else "",
                    fontSize = 10.sp,
                    color = FocusOnSurfaceVariant,
                    maxLines = 2
                )
            }

            contextDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SessionActionButton(
                    label = "Manage",
                    icon = Icons.Default.Tune,
                    tint = FocusOnSurface,
                    background = FocusSurfaceContainerHigh,
                    onClick = onManage,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("manage_active_session_button")
                )
                SessionActionButton(
                    label = "End session",
                    icon = Icons.Default.LockReset,
                    tint = FocusError,
                    background = FocusError.copy(alpha = 0.12f),
                    onClick = onEnd,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("end_session_button")
                )
            }
        }
    }
}

@Composable
private fun contextDivider() {
    Spacer(modifier = Modifier.height(12.dp))
    VerveDivider()
    Spacer(modifier = Modifier.height(12.dp))
}

@Composable
private fun SessionActionButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    background: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(background)
            .clickable(role = Role.Button, onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = tint
        )
    }
}

@Composable
private fun InterceptionRow(
    stat: com.example.data.model.AppInterventionStat,
    icon: androidx.compose.ui.graphics.ImageBitmap?
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 11.dp)
            .testTag("intercept_row_${stat.appName}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(FocusSurfaceContainerHigh),
            contentAlignment = Alignment.Center
        ) {
            if (icon != null) {
                androidx.compose.foundation.Image(
                    bitmap = icon,
                    contentDescription = null,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(11.dp))
                )
            } else {
                Text(
                    text = stat.appName.take(1).uppercase(),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = VerveViolet
                )
            }
        }
        Spacer(modifier = Modifier.width(11.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stat.appName,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = FocusOnSurface
            )
            Text(
                text = "${stat.attemptsCount} intercepted" +
                    if (stat.timeFormatted.isNotBlank()) " • ${stat.timeFormatted} reclaimed" else "",
                fontSize = 10.sp,
                color = FocusOnSurfaceVariant
            )
        }
        Text(
            text = stat.attemptsCount.toString(),
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = VerveLavender
        )
    }
}

@Composable
private fun ReclaimedEnergyCard(stats: DailyStats) {
    val recovered = stats.recoveredMinutesToday
    val pages = FocusAnalytics.pagesRead(recovered)
    val distance = FocusAnalytics.formatDistance(
        FocusAnalytics.distanceWalkedMeters(recovered)
    )

    GlassSurface(
        modifier = Modifier.fillMaxWidth(),
        tone = GlassTone.Elevated
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "RECLAIMED ENERGY",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = VerveLavender
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = recovered.toString(),
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = FocusOnSurface
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "minutes",
                        fontSize = 15.sp,
                        color = FocusOnSurfaceVariant,
                        modifier = Modifier.padding(bottom = 3.dp)
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = if (recovered > 0) {
                        "About $pages pages read, or a $distance walk."
                    } else {
                        "Interceptions convert into reclaimed time here."
                    },
                    fontSize = 12.sp,
                    color = FocusOnSurfaceVariant
                )
            }
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(17.dp))
                    .background(VerveViolet.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.SelfImprovement,
                    contentDescription = null,
                    tint = VerveLavender,
                    modifier = Modifier.size(30.dp)
                )
            }
        }
    }
}

@Composable
private fun GoalCard(
    goal: String,
    isSessionLocked: Boolean,
    onEdit: () -> Unit
) {
    GlassSurface(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Flag,
                        contentDescription = null,
                        tint = VerveLavender,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "TODAY'S GOAL",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        color = FocusOnSurface
                    )
                }
                if (isSessionLocked) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = FocusWarning,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Session in progress",
                            fontSize = 10.sp,
                            color = FocusWarning
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(9.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (goal.isBlank()) "Set an intention that makes today matter." else "\u201C$goal\u201D",
                    fontSize = 15.sp,
                    fontWeight = if (goal.isBlank()) FontWeight.Normal else FontWeight.Medium,
                    color = if (goal.isBlank()) FocusMuted else FocusOnSurface,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(FocusSurfaceContainerHigh)
                        .testTag("edit_goal_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit goal",
                        tint = FocusOnSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MindfulShiftCard(
    interventions: List<com.example.data.model.AppInterventionStat>
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(FocusSurfaceContainer.copy(alpha = 0.7f))
            .border(1.dp, FocusBorderHairline, RoundedCornerShape(20.dp))
            .padding(15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(VerveViolet.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Insights,
                contentDescription = null,
                tint = VerveLavender,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(11.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Mindful shift",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = FocusOnSurface
            )
            Text(
                text = mindfulShiftMessage(interventions),
                fontSize = 11.sp,
                color = FocusOnSurfaceVariant,
                lineHeight = 15.sp
            )
        }
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = FocusMuted,
            modifier = Modifier.size(16.dp)
        )
    }
}

/** Today's date, matching the dashboard's sentence-case styling. */
private fun todayLabel(): String =
    SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(Date())

/** Greeting chosen from the clock and the profile name. */
private fun greetingForNow(name: String): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val greeting = when {
        hour < 12 -> "Good morning"
        hour < 17 -> "Good afternoon"
        else -> "Good evening"
    }
    val safeName = name.trim()
    return if (safeName.isBlank()) greeting else "$greeting, $safeName"
}

/**
 * Message for the "Mindful shift" card.
 *
 * Built from the app with the most interceptions so it reports something real, and
 * falls back to an invitation rather than a fabricated percentage.
 */
private fun mindfulShiftMessage(
    interventions: List<com.example.data.model.AppInterventionStat>
): String {
    val top = interventions.maxByOrNull { it.attemptsCount }
        ?: return "Once Verve intercepts a blocked app, your progress shows up here."
    val saved = FocusAnalytics.formatMinutes(
        top.attemptsCount * FocusAnalytics.MINUTES_RECOVERED_PER_INTERCEPTION
    )
    return "Verve stopped ${top.appName} ${top.attemptsCount} times, saving about $saved."
}
