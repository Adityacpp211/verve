package com.example.ui.screens.blocks

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BlockMode
import com.example.data.model.BlockedAppRule
import com.example.data.model.ContentCatalog
import com.example.ui.components.AddBlockBottomSheet
import com.example.ui.components.AntiImpulseChallengeDialog
import com.example.ui.components.AppRuleCard
import com.example.ui.components.DeleteRuleDialog
import com.example.ui.components.EmptyState
import com.example.ui.components.GlassSurface
import com.example.ui.components.GlassToggle
import com.example.ui.components.GlassTone
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.SegmentedSelector
import com.example.ui.components.StatusBadge
import com.example.ui.components.StrictSecurityDialog
import com.example.ui.components.VerveScaffold
import com.example.ui.theme.FocusBorderHairline
import com.example.ui.theme.FocusMuted
import com.example.ui.theme.FocusOnSurface
import com.example.ui.theme.FocusOnSurfaceVariant
import com.example.ui.theme.FocusSurfaceContainer
import com.example.ui.theme.FocusSurfaceContainerHigh
import com.example.ui.theme.FocusWarning
import com.example.ui.theme.VerveLavender
import com.example.ui.theme.VerveViolet
import com.example.viewmodel.FocusGuardViewModel

@Composable
fun BlocksScreen(
    viewModel: FocusGuardViewModel,
    onNavigateToChamber: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNotificationsClick: () -> Unit,
    onMinimise: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val rules by viewModel.rules.collectAsState()
    val masterShield by viewModel.shortsAndReelsMasterShield.collectAsState()
    val isAddSheetOpen by viewModel.isAddBlockSheetOpen.collectAsState()
    val isSecurityDialogOpen by viewModel.isSecurityDialogOpen.collectAsState()
    val ruleBeingEdited by viewModel.ruleBeingEdited.collectAsState()
    val installedApps by viewModel.installedApps.collectAsState()
    val isLoadingApps by viewModel.isLoadingInstalledApps.collectAsState()
    val rulePendingDelete by viewModel.rulePendingDelete.collectAsState()
    val isStrictModeEnabled by viewModel.isStrictModeEnabled.collectAsState()
    val activeSession by viewModel.activeSession.collectAsState()

    val ruleChangesLocked = viewModel.areRuleChangesLocked()
    val contentRules = rules.filter { it.blockMode == BlockMode.CONTENT_LEVEL }

    var rulePendingAntiImpulseToggle by remember { mutableStateOf<String?>(null) }

    if (isAddSheetOpen) {
        AddBlockBottomSheet(
            onDismiss = { viewModel.setAddBlockSheetOpen(false) },
            onSaveBlock = { appName, packageName, mode, filterLabel, schedule,
                            allowanceMinutes, contentIds, contentBudget ->
                viewModel.saveRule(
                    appName, packageName, mode, filterLabel, schedule,
                    allowanceMinutes, contentIds, contentBudget
                )
            },
            installedApps = installedApps,
            isLoadingApps = isLoadingApps,
            alreadyBlockedPackages = rules.map { it.packageName }.toSet(),
            onTeachScreen = { appName, packageName, mode, filterLabel, schedule, contentIds, contentBudget ->
                viewModel.teachScreen(
                    appName, packageName, mode, filterLabel, schedule, contentIds, contentBudget
                )
                onMinimise()
            },
            existingRule = ruleBeingEdited
        )
    }

    rulePendingDelete?.let { pending ->
        DeleteRuleDialog(
            appName = pending.appName,
            onDismiss = { viewModel.cancelDeleteRule() },
            onConfirm = { viewModel.confirmDeleteRule() }
        )
    }

    if (isSecurityDialogOpen) {
        StrictSecurityDialog(
            onDismiss = { viewModel.setSecurityDialogOpen(false) }
        )
    }

    rulePendingAntiImpulseToggle?.let { ruleId ->
        AntiImpulseChallengeDialog(
            actionName = "Disable Block",
            onDismiss = { rulePendingAntiImpulseToggle = null },
            onSuccess = {
                viewModel.toggleRule(ruleId)
                rulePendingAntiImpulseToggle = null
            }
        )
    }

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
                        text = "App & Content Shields",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp,
                        color = FocusOnSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Choose what gets friction, and what stays open.",
                        fontSize = 13.sp,
                        color = FocusOnSurfaceVariant
                    )
                }
            }

            item {
                GlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    tone = if (masterShield) GlassTone.Accent else GlassTone.Neutral
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(
                                    if (masterShield) VerveViolet.copy(alpha = 0.18f)
                                    else FocusSurfaceContainerHigh
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                tint = if (masterShield) VerveLavender else FocusMuted,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(13.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Focus Shield",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = FocusOnSurface
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                StatusBadge(
                                    text = if (masterShield) "Active" else "Paused",
                                    color = if (masterShield) VerveLavender else FocusMuted
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (masterShield) {
                                    "Short-form feeds are interrupted across every app."
                                } else {
                                    "Content interception is paused. Whole-app rules still apply."
                                },
                                fontSize = 11.sp,
                                lineHeight = 15.sp,
                                color = FocusOnSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        GlassToggle(
                            checked = masterShield,
                            onCheckedChange = { viewModel.toggleShortsAndReelsMasterShield() }
                        )
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    SectionHeader(
                        title = "Shield intensity",
                        subtitle = if (isStrictModeEnabled) {
                            "Rules lock while a focus session runs"
                        } else {
                            "Rules stay editable during a session"
                        },
                        actionLabel = "How it works",
                        onActionClick = { viewModel.setSecurityDialogOpen(true) }
                    )
                    SegmentedSelector(
                        options = listOf("Balanced", "Strict"),
                        selectedIndex = if (isStrictModeEnabled) 1 else 0,
                        onSelect = { index -> viewModel.setStrictMode(index == 1) }
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ModeCaption(
                            icon = Icons.Default.Layers,
                            title = "Balanced",
                            body = "Edit rules whenever you need to.",
                            selected = !isStrictModeEnabled,
                            modifier = Modifier.weight(1f)
                        )
                        ModeCaption(
                            icon = Icons.Default.Lock,
                            title = "Strict",
                            body = "Locks rules while focus is running.",
                            selected = isStrictModeEnabled,
                            modifier = Modifier.weight(1f),
                            tint = FocusWarning
                        )
                    }
                }
            }

            item {
                SectionHeader(
                    title = "Configured shields",
                    subtitle = "${rules.count { it.isEnabled }} active of ${rules.size}",
                    trailing = {
                        Text(
                            text = "${rules.size} apps",
                            fontSize = 11.sp,
                            color = FocusOnSurfaceVariant
                        )
                    }
                )
            }

            if (rules.isEmpty()) {
                item {
                    GlassSurface(modifier = Modifier.fillMaxWidth()) {
                        EmptyState(
                            icon = Icons.Default.Shield,
                            title = "No shields configured",
                            message = "Add an app or website to give distraction a pause."
                        )
                    }
                }
            } else {
                items(rules, key = { it.id }) { rule ->
                    AppRuleCard(
                        rule = rule,
                        icon = installedApps
                            .firstOrNull { it.packageName == rule.packageName }
                            ?.icon,
                        onToggle = {
                            if (!ruleChangesLocked) {
                                if (rule.isEnabled) {
                                    rulePendingAntiImpulseToggle = rule.id
                                } else {
                                    viewModel.toggleRule(rule.id)
                                }
                            }
                        },
                        onEditClick = { viewModel.startEditingRule(rule.id) },
                        onDeleteClick = { viewModel.requestDeleteRule(rule.id) },
                        isLocked = ruleChangesLocked
                    )
                }
            }

            if (contentRules.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "Content restrictions",
                        subtitle = "What Verve looks for inside an app"
                    )
                }
                item {
                    GlassSurface(modifier = Modifier.fillMaxWidth()) {
                        Column {
                            contentRules.forEachIndexed { index, rule ->
                                ContentRestrictionRow(
                                    rule = rule,
                                    icon = installedApps
                                        .firstOrNull { it.packageName == rule.packageName }
                                        ?.icon
                                )
                                if (index < contentRules.lastIndex) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp)
                                            .height(1.dp)
                                            .background(FocusBorderHairline)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                PrimaryActionButton(
                    text = if (ruleChangesLocked) {
                        "Rules locked during focus"
                    } else {
                        "Add an app or website"
                    },
                    onClick = { viewModel.startCreatingRule() },
                    icon = Icons.Default.Add,
                    enabled = !ruleChangesLocked
                )
            }
        }
    }
}

@Composable
private fun ModeCaption(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    body: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    tint: Color = VerveViolet
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (selected) tint.copy(alpha = 0.12f)
                else FocusSurfaceContainer.copy(alpha = 0.6f)
            )
            .padding(11.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) tint else FocusOnSurfaceVariant,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(7.dp))
        Column {
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (selected) FocusOnSurface else FocusOnSurfaceVariant
            )
            Text(
                text = body,
                fontSize = 9.sp,
                lineHeight = 13.sp,
                color = FocusOnSurfaceVariant
            )
        }
    }
}

@Composable
private fun ContentRestrictionRow(
    rule: BlockedAppRule,
    icon: androidx.compose.ui.graphics.ImageBitmap?
) {
    val labels = rule.blockedContentIds
        .mapNotNull { ContentCatalog.byId(it)?.label }
        .ifEmpty {
            ContentCatalog.targetsFor(rule.packageName)
                .filter { it.isShortForm }
                .map { it.label }
                .ifEmpty { listOf("Short-form feeds") }
        }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(FocusSurfaceContainerHigh),
            contentAlignment = Alignment.Center
        ) {
            if (icon != null) {
                Image(
                    bitmap = icon,
                    contentDescription = null,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
            } else {
                Text(
                    text = rule.appName.take(1).uppercase(),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = VerveViolet
                )
            }
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = rule.appName,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = FocusOnSurface
            )
            Text(
                text = labels.joinToString(" • ") +
                    if (rule.contentAllowanceMinutes > 0) {
                        " • ${rule.contentAllowanceMinutes}m/day"
                    } else {
                        " • blocked on sight"
                    },
                fontSize = 10.sp,
                color = FocusOnSurfaceVariant,
                maxLines = 2
            )
        }
        Text(
            text = if (rule.isEnabled) "On" else "Off",
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (rule.isEnabled) VerveLavender else FocusMuted
        )
    }
}
