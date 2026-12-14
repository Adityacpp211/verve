package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BlockedAppRule
import com.example.ui.theme.FocusBorderHairline
import com.example.ui.theme.FocusOnSurface
import com.example.ui.theme.FocusOnSurfaceVariant
import com.example.ui.theme.FocusOutlineVariant
import com.example.ui.theme.FocusPrimary
import com.example.ui.theme.FocusSurface
import com.example.ui.theme.FocusSurfaceContainer
import com.example.ui.theme.FocusSurfaceContainerHigh
import com.example.ui.theme.InstagramOrange
import com.example.ui.theme.InstagramPurple
import com.example.ui.theme.InstagramRed
import com.example.ui.theme.YouTubeRed

@Composable
fun AppBrandLogo(
    appName: String,
    size: Int = 40,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size.dp)
            .clip(RoundedCornerShape(12.dp))
            .then(
                when {
                    appName.contains("Instagram", ignoreCase = true) -> {
                        Modifier.background(
                            Brush.linearGradient(
                                listOf(InstagramOrange, InstagramRed, InstagramPurple)
                            )
                        )
                    }
                    appName.contains("YouTube", ignoreCase = true) -> {
                        Modifier.background(YouTubeRed)
                    }
                    appName.contains("TikTok", ignoreCase = true) -> {
                        Modifier.background(Color.Black)
                    }
                    appName.contains("Twitter", ignoreCase = true) || appName.contains("X", ignoreCase = true) -> {
                        Modifier.background(Color.Black)
                    }
                    else -> Modifier.background(FocusSurfaceContainerHigh)
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        when {
            appName.contains("Instagram", ignoreCase = true) -> {
                Icon(
                    imageVector = Icons.Default.PhotoCamera,
                    contentDescription = "Instagram",
                    tint = Color.White,
                    modifier = Modifier.size((size * 0.55f).dp)
                )
            }
            appName.contains("YouTube", ignoreCase = true) -> {
                Icon(
                    imageVector = Icons.Default.SmartDisplay,
                    contentDescription = "YouTube",
                    tint = Color.White,
                    modifier = Modifier.size((size * 0.55f).dp)
                )
            }
            appName.contains("TikTok", ignoreCase = true) -> {
                Icon(
                    imageVector = Icons.Default.MusicNote,
                    contentDescription = "TikTok",
                    tint = Color.White,
                    modifier = Modifier.size((size * 0.55f).dp)
                )
            }
            appName.contains("Twitter", ignoreCase = true) || appName.contains("X", ignoreCase = true) -> {
                Text(
                    text = "𝕏",
                    color = Color.White,
                    fontSize = (size * 0.5f).sp,
                    fontWeight = FontWeight.Bold
                )
            }
            else -> {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = appName,
                    tint = FocusPrimary,
                    modifier = Modifier.size((size * 0.55f).dp)
                )
            }
        }
    }
}

/**
 * AppBlockCard matching reference "Configured Apps" item:
 * App Icon, Title (e.g. "Instagram"), Category Subtitle (e.g. "Social & messaging"), and Smooth Violet Switch.
 */
@Composable
fun AppBlockCard(
    rule: BlockedAppRule,
    onToggle: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val subtitle = when {
        rule.appName.contains("Instagram", ignoreCase = true) -> "Social & messaging"
        rule.appName.contains("YouTube", ignoreCase = true) -> "Videos & entertainment"
        rule.appName.contains("TikTok", ignoreCase = true) -> "Short videos"
        rule.appName.contains("Twitter", ignoreCase = true) || rule.appName.contains("X", ignoreCase = true) -> "News & social"
        else -> rule.filterLabel
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(FocusSurfaceContainer.copy(alpha = 0.65f))
            .border(1.dp, FocusBorderHairline, RoundedCornerShape(18.dp))
            .clickable { onEditClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("app_block_card_${rule.appName}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            AppBrandLogo(appName = rule.appName, size = 42)
            Spacer(modifier = Modifier.width(14.dp))

            Column {
                Text(
                    text = rule.appName,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = FocusOnSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = FocusOnSurfaceVariant
                )
            }
        }

        Switch(
            checked = rule.isEnabled,
            onCheckedChange = { onToggle() },
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = FocusPrimary,
                uncheckedThumbColor = FocusOnSurfaceVariant,
                uncheckedTrackColor = FocusSurfaceContainerHigh
            )
        )
    }
}
