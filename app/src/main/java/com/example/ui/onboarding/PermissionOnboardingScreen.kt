package com.example.ui.onboarding

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatterySaver
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.service.AccessibilityPermission
import com.example.ui.theme.FocusBorderHairline
import com.example.ui.theme.FocusError
import com.example.ui.theme.FocusOnPrimary
import com.example.ui.theme.FocusOnSurface
import com.example.ui.theme.FocusOnSurfaceVariant
import com.example.ui.theme.FocusOutlineVariant
import com.example.ui.theme.FocusPrimary
import com.example.ui.theme.FocusSecondary
import com.example.ui.theme.FocusSurface
import com.example.ui.theme.FocusSurfaceContainer
import com.example.ui.theme.FocusSurfaceContainerHigh
import com.example.ui.theme.FocusTertiary

/**
 * Modern Apple-styled permission setup screen with full Android 13/14/15 Restricted Settings
 * resolution and background battery optimization handling.
 */
@Composable
fun PermissionOnboardingScreen(
    isAccessibilityGranted: Boolean,
    isUsageAccessGranted: Boolean,
    onGrantAccessibility: () -> Unit,
    onGrantUsageAccess: () -> Unit,
    onContinueAnyway: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showRestrictedHelp by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(FocusSurface)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(36.dp))

        // Apple-style Frosted Glowing Hero Icon
        Box(
            modifier = Modifier
                .size(84.dp)
                .shadow(
                    elevation = 20.dp,
                    shape = CircleShape,
                    spotColor = FocusPrimary.copy(alpha = 0.35f)
                )
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            FocusPrimary.copy(alpha = 0.22f),
                            FocusPrimary.copy(alpha = 0.05f)
                        )
                    )
                )
                .border(1.dp, FocusPrimary.copy(alpha = 0.35f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Shield,
                contentDescription = null,
                tint = FocusPrimary,
                modifier = Modifier.size(42.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Welcome to Verve",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.5).sp,
            color = FocusOnSurface
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "To selectively block Reels & Shorts without interfering with your personal messages, grant access once below.",
            fontSize = 14.sp,
            lineHeight = 20.sp,
            color = FocusOnSurfaceVariant,
            modifier = Modifier.padding(horizontal = 12.dp)
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Main Accessibility Card (Required)
        FrostedPermissionCard(
            title = "Screen Interception Service",
            badgeText = if (isAccessibilityGranted) "Active" else "Required",
            badgeColor = if (isAccessibilityGranted) FocusPrimary else FocusError,
            description = "Enables real-time detection of short-form feeds (Reels, Shorts). Completely private — runs on-device only without storing screen text.",
            isGranted = isAccessibilityGranted,
            buttonText = if (isAccessibilityGranted) "Active & Running" else "Enable Accessibility",
            onAction = onGrantAccessibility,
            testTag = "onboarding_accessibility"
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Android 13/14/15 Restricted Settings Solution Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(FocusSurfaceContainerHigh.copy(alpha = 0.6f))
                .border(1.dp, FocusBorderHairline, RoundedCornerShape(20.dp))
                .clickable { showRestrictedHelp = !showRestrictedHelp }
                .padding(16.dp)
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(FocusTertiary.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.HelpOutline,
                            contentDescription = null,
                            tint = FocusTertiary,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Toggle greyed out or won't turn on?",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = FocusOnSurface
                        )
                        Text(
                            text = "Tap here for Android 13/14/15 fix",
                            fontSize = 11.sp,
                            color = FocusTertiary
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = FocusOnSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }

                AnimatedVisibility(
                    visible = showRestrictedHelp,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(modifier = Modifier.padding(top = 12.dp)) {
                        Text(
                            text = "If your phone shows 'Restricted setting' or greys out the switch:",
                            fontSize = 12.sp,
                            color = FocusOnSurfaceVariant,
                            lineHeight = 17.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "1. Tap the button below to open App Info.\n" +
                                   "2. Tap the 3 dots (⋮) in the top-right corner.\n" +
                                   "3. Select 'Allow restricted settings'.\n" +
                                   "4. Return here and enable Accessibility.",
                            fontSize = 12.sp,
                            color = FocusOnSurface,
                            lineHeight = 18.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = { AccessibilityPermission.openAppInfoSettings(context) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.LockOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Open App Info for Restricted Settings", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Background Optimization Exemption Card (for Xiaomi/Vivo/Samsung/etc.)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(FocusSurfaceContainer.copy(alpha = 0.7f))
                .border(1.dp, FocusBorderHairline, RoundedCornerShape(20.dp))
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(FocusSecondary.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.BatterySaver,
                        contentDescription = null,
                        tint = FocusSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Prevent background sleep",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = FocusOnSurface
                    )
                    Text(
                        text = "Stops MIUI / Samsung from killing the blocker",
                        fontSize = 11.sp,
                        color = FocusOnSurfaceVariant
                    )
                }

                TextButton(
                    onClick = { AccessibilityPermission.openBatteryOptimizationSettings(context) }
                ) {
                    Text("Optimize", fontSize = 12.sp, color = FocusSecondary, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        if (isAccessibilityGranted) {
            Button(
                onClick = onContinueAnyway,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FocusPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .shadow(12.dp, RoundedCornerShape(16.dp), spotColor = FocusPrimary.copy(alpha = 0.4f))
            ) {
                Text(
                    text = "Enter Verve",
                    color = FocusOnPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        } else {
            TextButton(
                onClick = onContinueAnyway,
                modifier = Modifier.testTag("onboarding_skip")
            ) {
                Text(
                    text = "Explore app first (Preview Mode)",
                    fontSize = 13.sp,
                    color = FocusOnSurfaceVariant,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun FrostedPermissionCard(
    title: String,
    badgeText: String,
    badgeColor: Color,
    description: String,
    isGranted: Boolean,
    buttonText: String,
    onAction: () -> Unit,
    testTag: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 12.dp,
                shape = RoundedCornerShape(24.dp),
                spotColor = Color.Black.copy(alpha = 0.12f)
            )
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        FocusSurfaceContainer.copy(alpha = 0.95f),
                        FocusSurfaceContainerHigh.copy(alpha = 0.75f)
                    )
                )
            )
            .border(1.dp, FocusBorderHairline, RoundedCornerShape(24.dp))
            .padding(20.dp)
            .testTag(testTag)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = if (isGranted) Icons.Default.CheckCircle else Icons.Default.ErrorOutline,
                    contentDescription = null,
                    tint = if (isGranted) FocusPrimary else FocusError,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = FocusOnSurface,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(badgeColor.copy(alpha = 0.15f))
                        .padding(horizontal = 9.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = badgeText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = badgeColor
                    )
                }
            }

            Text(
                text = description,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = FocusOnSurfaceVariant
            )

            if (!isGranted) {
                Button(
                    onClick = onAction,
                    colors = ButtonDefaults.buttonColors(containerColor = FocusPrimary),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .testTag(testTag + "_button")
                ) {
                    Text(
                        text = buttonText,
                        color = FocusOnPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}
