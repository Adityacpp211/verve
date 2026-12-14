package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.FocusBorderHairline
import com.example.ui.theme.FocusError
import com.example.ui.theme.FocusOnPrimary
import com.example.ui.theme.FocusOnSurface
import com.example.ui.theme.FocusOnSurfaceVariant
import com.example.ui.theme.FocusOutline
import com.example.ui.theme.FocusPrimary
import com.example.ui.theme.FocusSurface
import com.example.ui.theme.FocusSurfaceContainerHigh
import com.example.ui.theme.FocusSurfaceContainerHighest
import com.example.ui.theme.FocusTertiary
import kotlinx.coroutines.delay

/**
 * Anti-Impulse Protection Dialog:
 * Forces a 10-second deliberate cooldown or an intentional typing pledge
 * before letting someone turn off a block rule.
 */
@Composable
fun AntiImpulseChallengeDialog(
    actionName: String = "Disable Block",
    onDismiss: () -> Unit,
    onSuccess: () -> Unit
) {
    val pledgeTarget = "I choose my long-term goals"
    var typedText by remember { mutableStateOf("") }
    var cooldownSeconds by remember { mutableIntStateOf(10) }

    LaunchedEffect(Unit) {
        while (cooldownSeconds > 0) {
            delay(1000)
            cooldownSeconds--
        }
    }

    val isPledgeMatched = typedText.trim().equals(pledgeTarget, ignoreCase = true)
    val canProceed = cooldownSeconds == 0 && isPledgeMatched

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = FocusSurfaceContainerHigh,
        shape = RoundedCornerShape(24.dp),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(FocusTertiary.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = FocusTertiary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column {
                    Text(
                        text = "Anti-Impulse Check",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = FocusOnSurface
                    )
                    Text(
                        text = "Take a breath before unshielding",
                        fontSize = 12.sp,
                        color = FocusOnSurfaceVariant
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Cooldown countdown banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(FocusSurface.copy(alpha = 0.6f))
                        .border(1.dp, FocusBorderHairline, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.HourglassBottom,
                            contentDescription = null,
                            tint = if (cooldownSeconds > 0) FocusTertiary else FocusPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = if (cooldownSeconds > 0)
                                "Reflective cooldown: ${cooldownSeconds}s remaining"
                            else
                                "Reflective cooldown complete",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (cooldownSeconds > 0) FocusTertiary else FocusPrimary
                        )
                    }
                }

                Text(
                    text = "To confirm unshielding, type the intentional pledge below:",
                    fontSize = 12.sp,
                    color = FocusOnSurfaceVariant
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(FocusSurfaceContainerHighest)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "\"$pledgeTarget\"",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = FocusPrimary
                    )
                }

                OutlinedTextField(
                    value = typedText,
                    onValueChange = { typedText = it },
                    placeholder = { Text("Type quote here…", fontSize = 13.sp, color = FocusOutline) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = FocusOnSurface,
                        unfocusedTextColor = FocusOnSurface,
                        focusedBorderColor = FocusPrimary,
                        unfocusedBorderColor = FocusOutline
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onSuccess,
                enabled = canProceed,
                colors = ButtonDefaults.buttonColors(
                    containerColor = FocusError,
                    disabledContainerColor = FocusSurfaceContainerHighest
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = if (cooldownSeconds > 0) "Wait (${cooldownSeconds}s)" else actionName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Keep Shield On", color = FocusPrimary, fontWeight = FontWeight.SemiBold)
            }
        }
    )
}

