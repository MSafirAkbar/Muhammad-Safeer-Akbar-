package com.example.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.CurrencyRate
import com.example.ui.theme.*

@Composable
fun CustomRateDialog(
    currentRate: CurrencyRate,
    onDismiss: () -> Unit,
    onApply: (customRate: Double?, isEnabled: Boolean) -> Unit
) {
    var isEnabled by remember { mutableStateOf(currentRate.isCustom) }
    var rateInput by remember { mutableStateOf(currentRate.rate.toString()) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ElegantDarkSurface,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = "Custom Exchange Rate",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = ElegantDarkOnSurface
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Override live rates with your bank or money dealer's specific rate (e.g. Al-Alami, Western Union, Meezan Bank, etc.).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ElegantDarkOnSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Enable Custom Rate",
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = ElegantDarkOnSurface
                    )
                    Switch(
                        checked = isEnabled,
                        onCheckedChange = { isEnabled = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = LavenderOnPrimary,
                            checkedTrackColor = LavenderPrimary
                        ),
                        modifier = Modifier.testTag("custom_rate_switch")
                    )
                }

                if (isEnabled) {
                    OutlinedTextField(
                        value = rateInput,
                        onValueChange = {
                            rateInput = it
                            errorMessage = null
                        },
                        label = { Text("1 JOD in PKR") },
                        placeholder = { Text("e.g. 392.50") },
                        singleLine = true,
                        isError = errorMessage != null,
                        supportingText = errorMessage?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_rate_text_field"),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(390.0, 392.5, 395.0, 398.0).forEach { preset ->
                            SuggestionChip(
                                onClick = { rateInput = preset.toString() },
                                label = { Text("${preset.toInt()} ₨", color = ElegantDarkOnSurface) },
                                shape = RoundedCornerShape(8.dp),
                                colors = SuggestionChipDefaults.suggestionChipColors(
                                    containerColor = ElegantDarkSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (isEnabled) {
                        val parsed = rateInput.toDoubleOrNull()
                        if (parsed == null || parsed <= 0.0) {
                            errorMessage = "Please enter a valid rate greater than 0"
                            return@Button
                        }
                        onApply(parsed, true)
                    } else {
                        onApply(null, false)
                    }
                    onDismiss()
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = LavenderPrimary,
                    contentColor = LavenderOnPrimary
                ),
                modifier = Modifier.testTag("apply_custom_rate_button")
            ) {
                Text("Save Rate", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = ElegantDarkOnSurfaceVariant)
            }
        }
    )
}
