package com.example.ui.screens.settings

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.BuildConfig
import com.example.data.analytics.FocusAnalytics
import com.example.service.AccessibilityPermission
import com.example.service.UsageAccessPermission
import com.example.ui.components.EditProfileNameDialog
import com.example.ui.components.GlassSurface
import com.example.ui.components.GlassToggle
import com.example.ui.components.SectionHeader
import com.example.ui.components.SettingsRow
import com.example.ui.components.StatusBadge
import com.example.ui.components.StrictSecurityDialog
import com.example.ui.components.VerveDivider
import com.example.ui.components.VerveLogo
import com.example.ui.components.VerveScaffold
import com.example.ui.theme.FocusMuted
import com.example.ui.theme.FocusOnSurface
import com.example.ui.theme.FocusOnSurfaceVariant
import com.example.ui.theme.FocusSurfaceContainer
import com.example.ui.theme.FocusSurfaceContainerHigh
import com.example.ui.theme.FocusTertiary
import com.example.ui.theme.FocusWarning
import com.example.ui.theme.VerveIndigo
import com.example.ui.theme.VerveLavender
import com.example.ui.theme.VerveViolet
import com.example.viewmodel.FocusGuardViewModel

@Composable
fun SettingsScreen(
    viewModel: FocusGuardViewModel,
    onNavigateToChamber: () -> Unit,
    onNavigateToEditor: () -> Unit,
    onNotificationsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dailyStats by viewModel.dailyStats.collectAsState()
    val isStrictModeEnabled by viewModel.isStrictModeEnabled.collectAsState()
    val profileName by viewModel.profileName.collectAsState()
    val isProfileNameDialogOpen by viewModel.isProfileNameDialogOpen.collectAsState()
    val isSecurityDialogOpen by viewModel.isSecurityDialogOpen.collectAsState()
    val interventionConfig by viewModel.interventionConfig.collectAsState()

    val context = LocalContext.current
    var isAccessibilityEnabled by remember {
        mutableStateOf(AccessibilityPermission.isServiceEnabled(context))
    }
    var isUsageAccessGranted by remember {
        mutableStateOf(UsageAccessPermission.isGranted(context))
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                isAccessibilityEnabled = AccessibilityPermission.isServiceEnabled(context)
                isUsageAccessGranted = UsageAccessPermission.isGranted(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    if (isProfileNameDialogOpen) {
        EditProfileNameDialog(
            initialName = profileName,
            onDismiss = { viewModel.setProfileNameDialogOpen(false) },
            onSave = { viewModel.setProfileName(it) }
        )
    }

    if (isSecurityDialogOpen) {
        StrictSecurityDialog(
            onDismiss = { viewModel.setSecurityDialogOpen(false) }
        )
    }

    val tier = FocusAnalytics.guardianTier(dailyStats.streakDays)

    VerveScaffold(
        onNotificationsClick = onNotificationsClick,
        onProfileClick = { viewModel.setProfileNameDialogOpen(true) },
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
                GlassSurface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(role = Role.Button) {
                            viewModel.setProfileNameDialogOpen(true)
                        },
                    tone = com.example.ui.components.GlassTone.Accent
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(listOf(VerveLavender, VerveIndigo))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = androidx.compose.ui.graphics.Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(13.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = profileName.ifBlank { "Guardian" },
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = FocusOnSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = when {
                                    dailyStats.streakDays <= 0 -> "No streak yet • tap to personalise"
                                    dailyStats.streakDays == 1 -> "1-day streak • ${tier.label}"
                                    else -> "${dailyStats.streakDays}-day streak • ${tier.label}"
                                },
                                fontSize = 11.sp,
                                color = FocusOnSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Focus score ${dailyStats.focusScorePercent}% • " +
                                    "${dailyStats.focusedTodayMinutes}m focused today",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = VerveLavender
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = FocusOnSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            item {
                SectionHeader(title = "Security & anti-tamper")
                Spacer(modifier = Modifier.height(9.dp))
                GlassSurface(modifier = Modifier.fillMaxWidth()) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(VerveViolet.copy(alpha = 0.13f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = VerveViolet,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Strict Mode",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = FocusOnSurface
                                )
                                Text(
                                    text = "Lock rules while a focus session runs.",
                                    fontSize = 11.sp,
                                    color = FocusOnSurfaceVariant
                                )
                            }
                            GlassToggle(
                                checked = isStrictModeEnabled,
                                onCheckedChange = { viewModel.setStrictMode(it) }
                            )
                        }
                        VerveDivider(modifier = Modifier.padding(horizontal = 14.dp))
                        SettingsRow(
                            icon = Icons.Default.Shield,
                            title = "How Strict Mode protects you",
                            subtitle = "${if (isStrictModeEnabled) "Armed" else "Off"} • tap for details",
                            iconTint = FocusWarning,
                            onClick = { viewModel.setSecurityDialogOpen(true) }
                        )
                    }
                }
            }

            item {
                SectionHeader(title = "Intervention chamber")
                Spacer(modifier = Modifier.height(9.dp))
                GlassSurface(modifier = Modifier.fillMaxWidth()) {
                    Column {
                        SettingsRow(
                            icon = Icons.Default.TrackChanges,
                            title = "Personal anchor",
                            subtitle = "${interventionConfig.activeTargetName} • " +
                                "${interventionConfig.countdownSeconds}s pause",
                            onClick = onNavigateToEditor
                        )
                        VerveDivider(modifier = Modifier.padding(horizontal = 14.dp))
                        SettingsRow(
                            icon = Icons.Default.Visibility,
                            title = "Intervention screen",
                            subtitle = "Preview the mindful block screen.",
                            onClick = onNavigateToChamber
                        )
                    }
                }
            }

            item {
                SectionHeader(title = "System permissions")
                Spacer(modifier = Modifier.height(9.dp))
                GlassSurface(modifier = Modifier.fillMaxWidth()) {
                    Column {
                        SettingsRow(
                            icon = Icons.Default.Shield,
                            title = "Accessibility service",
                            subtitle = "Required to intercept and block apps.",
                            iconTint = if (isAccessibilityEnabled) FocusTertiary else FocusWarning,
                            onClick = {
                                AccessibilityPermission.openAccessibilitySettings(context)
                            },
                            trailing = {
                                StatusBadge(
                                    text = if (isAccessibilityEnabled) "Enabled" else "Required",
                                    color = if (isAccessibilityEnabled) FocusTertiary
                                    else FocusWarning
                                )
                            }
                        )
                        VerveDivider(modifier = Modifier.padding(horizontal = 14.dp))
                        SettingsRow(
                            icon = Icons.Default.BarChart,
                            title = "Usage access",
                            subtitle = "Tracks screen time and allowance budgets.",
                            iconTint = if (isUsageAccessGranted) FocusTertiary else FocusOnSurfaceVariant,
                            onClick = {
                                UsageAccessPermission.openUsageAccessSettings(context)
                            },
                            trailing = {
                                StatusBadge(
                                    text = if (isUsageAccessGranted) "Granted" else "Optional",
                                    color = if (isUsageAccessGranted) FocusTertiary
                                    else FocusOnSurfaceVariant
                                )
                            }
                        )
                    }
                }
            }

            item {
                AboutCard()
            }
        }
    }
}

@Composable
private fun AboutCard() {
    GlassSurface(
        modifier = Modifier.fillMaxWidth(),
        tone = com.example.ui.components.GlassTone.Elevated
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 22.dp, horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            VerveLogo(size = 52.dp, showGlow = true)
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Verve ${BuildConfig.VERSION_NAME}",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = FocusOnSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Your focus companion",
                fontSize = 11.sp,
                color = FocusOnSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    tint = FocusMuted,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "All figures are computed on your device.",
                    fontSize = 10.sp,
                    color = FocusMuted
                )
            }
        }
    }
}
