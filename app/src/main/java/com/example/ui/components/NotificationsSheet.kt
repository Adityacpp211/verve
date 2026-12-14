package com.example.ui.components

import android.text.format.DateUtils
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DailyStats
import com.example.data.model.DistractionAttempt
import com.example.data.model.FocusSession
import com.example.ui.theme.FocusOnSurface
import com.example.ui.theme.FocusOnSurfaceVariant
import com.example.ui.theme.FocusSurfaceContainer
import com.example.ui.theme.FocusTertiary
import com.example.ui.theme.FocusWarning
import com.example.ui.theme.VerveViolet

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsSheet(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    activeSession: FocusSession?,
    recentAttempts: List<DistractionAttempt>,
    dailyStats: DailyStats,
    isStrictModeEnabled: Boolean,
    onOpenChamber: () -> Unit
) {
    if (!visible) return
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = FocusSurfaceContainer,
        contentColor = FocusOnSurface,
        scrimColor = Color.Black.copy(alpha = 0.62f),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 4.dp)
                    .width(38.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFDCD5E9))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Signals",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = FocusOnSurface
                    )
                    Text(
                        text = "Live focus and shield updates",
                        fontSize = 12.sp,
                        color = FocusOnSurfaceVariant
                    )
                }
                IconButton(onClick = onDismissRequest) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Close notifications",
                        tint = FocusOnSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            activeSession?.let { session ->
                SignalCard(
                    icon = Icons.Outlined.SelfImprovement,
                    iconColor = FocusTertiary,
                    title = "Deep focus is running",
                    body = "${session.remainingSeconds / 60} min remaining of " +
                        "${session.totalDurationSeconds / 60} min. ${session.title}.",
                    actionLabel = "Open focus chamber",
                    onAction = {
                        onDismissRequest()
                        onOpenChamber()
                    }
                )
                Spacer(modifier = Modifier.height(9.dp))
            }

            if (isStrictModeEnabled) {
                SignalCard(
                    icon = Icons.Outlined.Shield,
                    iconColor = VerveViolet,
                    title = "Strict Mode is armed",
                    body = "Rules stay locked while a focus session is running."
                )
                Spacer(modifier = Modifier.height(9.dp))
            }

            val latest = recentAttempts.firstOrNull()
            if (latest != null) {
                SignalCard(
                    icon = Icons.Outlined.Block,
                    iconColor = FocusWarning,
                    title = "${latest.appName} was interrupted",
                    body = latest.ruleLabel + " • " + relativeTime(latest.timestampEpochMillis)
                )
                Spacer(modifier = Modifier.height(9.dp))
            }

            if (dailyStats.blockedAttemptsToday > 0) {
                SignalCard(
                    icon = Icons.Outlined.NotificationsNone,
                    iconColor = FocusTertiary,
                    title = "Today's shield report",
                    body = "${dailyStats.blockedAttemptsToday} distractions intercepted, " +
                        "roughly ${dailyStats.recoveredMinutesToday} min reclaimed."
                )
            }

            if (activeSession == null &&
                recentAttempts.isEmpty() &&
                dailyStats.blockedAttemptsToday == 0 &&
                !isStrictModeEnabled
            ) {
                GlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    padding = PaddingValues(0.dp)
                ) {
                    EmptyState(
                        icon = Icons.Outlined.NotificationsNone,
                        title = "All quiet",
                        message = "Session and shield updates will appear here as they happen."
                    )
                }
            }
        }
    }
}

@Composable
private fun SignalCard(
    icon: ImageVector,
    iconColor: Color,
    title: String,
    body: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    val clickableModifier = if (onAction != null) {
        Modifier.clickable(role = Role.Button, onClick = onAction)
    } else {
        Modifier
    }
    GlassSurface(
        modifier = Modifier
            .fillMaxWidth()
            .then(clickableModifier),
        padding = PaddingValues(0.dp)
    ) {
        Row(
            modifier = Modifier.padding(13.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(19.dp)
                )
            }
            Spacer(modifier = Modifier.width(11.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = FocusOnSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = body,
                    fontSize = 11.sp,
                    color = FocusOnSurfaceVariant,
                    lineHeight = 16.sp
                )
                if (actionLabel != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = actionLabel,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = VerveViolet
                    )
                }
            }
        }
    }
}

private fun relativeTime(epochMillis: Long): String =
    DateUtils.getRelativeTimeSpanString(
        epochMillis,
        System.currentTimeMillis(),
        DateUtils.MINUTE_IN_MILLIS,
        DateUtils.FORMAT_ABBREV_RELATIVE
    ).toString()
