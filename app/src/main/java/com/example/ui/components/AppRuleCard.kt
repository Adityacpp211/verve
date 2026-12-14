package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BlockMode
import com.example.data.model.BlockedAppRule
import com.example.data.model.ContentCatalog
import com.example.ui.theme.FocusMuted
import com.example.ui.theme.FocusOnSurface
import com.example.ui.theme.FocusOnSurfaceVariant
import com.example.ui.theme.FocusSurfaceContainerHigh
import com.example.ui.theme.FocusSurfaceContainerHighest
import com.example.ui.theme.FocusTertiary
import com.example.ui.theme.FocusWarning
import com.example.ui.theme.VerveViolet

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppRuleCard(
    rule: BlockedAppRule,
    icon: ImageBitmap?,
    onToggle: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
    isLocked: Boolean = false
) {
    val restriction = when (rule.blockMode) {
        BlockMode.CONTENT_LEVEL -> rule.filterLabel
        BlockMode.HARD_BLOCK -> "Entire app"
        BlockMode.DAILY_ALLOWANCE -> "Daily allowance"
    }
    val contentLabels = rule.blockedContentIds.mapNotNull { ContentCatalog.byId(it)?.label }

    GlassSurface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("app_rule_card_${rule.appName}"),
        padding = androidx.compose.foundation.layout.PaddingValues(0.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(FocusSurfaceContainerHighest),
                    contentAlignment = Alignment.Center
                ) {
                    if (icon != null) {
                        Image(
                            bitmap = icon,
                            contentDescription = rule.appName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(13.dp))
                        )
                    } else {
                        Text(
                            text = rule.appName.take(1).uppercase(),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = VerveViolet
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = rule.appName,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = FocusOnSurface,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        StatusBadge(
                            text = if (rule.isEnabled) "Protected" else "Paused",
                            color = if (rule.isEnabled) FocusTertiary else FocusMuted
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = restriction,
                        fontSize = 12.sp,
                        color = FocusOnSurfaceVariant,
                        maxLines = 1
                    )
                }

                GlassToggle(
                    checked = rule.isEnabled,
                    onCheckedChange = { onToggle() },
                    enabled = !isLocked,
                    modifier = Modifier.testTag("rule_toggle_${rule.id}")
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Outlined.Schedule,
                    contentDescription = null,
                    tint = FocusOnSurfaceVariant,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = rule.scheduleText,
                    fontSize = 11.sp,
                    color = FocusOnSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${rule.attemptsBlockedCount} blocked",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = VerveViolet
                )
            }

            if (rule.blockMode == BlockMode.DAILY_ALLOWANCE && rule.totalAllowedMinutes > 0) {
                Spacer(modifier = Modifier.height(9.dp))
                AllowanceBar(
                    usedMinutes = rule.usedMinutes,
                    totalMinutes = rule.totalAllowedMinutes
                )
            }

            if (contentLabels.isNotEmpty()) {
                Spacer(modifier = Modifier.height(9.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    contentLabels.forEach { label ->
                        ContentChip(label)
                    }
                    if (rule.contentAllowanceMinutes > 0) {
                        ContentChip("${rule.contentAllowanceMinutes}m / day", FocusWarning)
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                if (isLocked) {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = null,
                        tint = FocusWarning,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Locked during focus",
                        fontSize = 10.sp,
                        color = FocusWarning
                    )
                    Spacer(modifier = Modifier.weight(1f))
                }
                IconButton(
                    onClick = onEditClick,
                    enabled = !isLocked,
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("edit_rule_${rule.id}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "Edit ${rule.appName} rule",
                        tint = FocusOnSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(
                    onClick = onDeleteClick,
                    enabled = !isLocked,
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("delete_rule_${rule.id}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "Delete ${rule.appName} rule",
                        tint = FocusOnSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ContentChip(label: String, color: Color = VerveViolet) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(7.dp))
            .background(color.copy(alpha = 0.13f))
            .padding(horizontal = 7.dp, vertical = 3.dp)
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            color = color,
            maxLines = 1
        )
    }
}

@Composable
private fun AllowanceBar(usedMinutes: Int, totalMinutes: Int) {
    val fraction = (usedMinutes.toFloat() / totalMinutes).coerceIn(0f, 1f)
    val over = usedMinutes >= totalMinutes
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Used today",
                fontSize = 10.sp,
                color = FocusOnSurfaceVariant
            )
            Text(
                text = "$usedMinutes / ${totalMinutes}m",
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (over) FocusWarning else VerveViolet
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(CircleShape)
                .background(FocusSurfaceContainerHigh)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(if (over) FocusWarning else VerveViolet)
            )
        }
    }
}
