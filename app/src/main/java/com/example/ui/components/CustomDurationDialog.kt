package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.FocusError
import com.example.ui.theme.FocusOnSurface
import com.example.ui.theme.FocusOnSurfaceVariant
import com.example.ui.theme.FocusSurfaceContainer
import com.example.ui.theme.FocusSurfaceContainerHigh
import com.example.ui.theme.VerveLavender
import com.example.ui.theme.VerveViolet

@Composable
fun CustomDurationDialog(
    visible: Boolean,
    initialMinutes: Int,
    onDismissRequest: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    if (!visible) return
    var text by remember { mutableStateOf(initialMinutes.toString()) }
    val focusRequester = remember { FocusRequester() }
    val minutes = text.toIntOrNull()
    val isValid = minutes != null && minutes in MIN_MINUTES..MAX_MINUTES

    LaunchedEffect(visible) {
        if (visible) {
            text = initialMinutes.toString()
            focusRequester.requestFocus()
        }
    }

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        GlassSurface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp),
            padding = PaddingValues(0.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Custom focus block",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = FocusOnSurface
                )
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = "Choose between $MIN_MINUTES and $MAX_MINUTES minutes.",
                    fontSize = 12.sp,
                    color = FocusOnSurfaceVariant
                )
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = text,
                    onValueChange = { value ->
                        if (value.isEmpty() || value.all { it.isDigit() }) {
                            text = value.take(3)
                        }
                    },
                    singleLine = true,
                    isError = text.isNotEmpty() && !isValid,
                    trailingIcon = {
                        Text(
                            text = "min",
                            fontSize = 12.sp,
                            color = FocusOnSurfaceVariant,
                            modifier = Modifier.padding(end = 14.dp)
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    textStyle = androidx.compose.ui.text.TextStyle(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = FocusOnSurface
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = VerveViolet,
                        unfocusedBorderColor = FocusSurfaceContainerHigh,
                        errorBorderColor = FocusError,
                        cursorColor = VerveLavender
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                )

                if (text.isNotEmpty() && !isValid) {
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = "Enter a whole number from $MIN_MINUTES to $MAX_MINUTES.",
                        fontSize = 11.sp,
                        color = FocusError
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SecondaryActionButton(
                        text = "Cancel",
                        onClick = onDismissRequest,
                        modifier = Modifier.width(104.dp)
                    )
                    Spacer(modifier = Modifier.width(9.dp))
                    PrimaryActionButton(
                        text = "Start",
                        onClick = { minutes?.let(onConfirm) },
                        modifier = Modifier.width(112.dp),
                        enabled = isValid
                    )
                }
            }
        }
    }
}

private const val MIN_MINUTES = 1
private const val MAX_MINUTES = 240
