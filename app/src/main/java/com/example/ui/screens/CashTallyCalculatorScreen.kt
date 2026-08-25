package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CurrencyInfo
import com.example.model.DenominationRow
import com.example.model.SupportedCurrencies
import com.example.ui.theme.*
import com.example.ui.viewmodel.CalculatorUiState
import com.example.util.CalculatorEngine

@Composable
fun CashTallyCalculatorScreen(
    state: CalculatorUiState,
    onCountChanged: (denomination: Double, count: Int) -> Unit,
    onIncrement: (denomination: Double, delta: Int) -> Unit,
    onReset: () -> Unit,
    onLoadSample: () -> Unit,
    onSaveTally: (note: String) -> Unit,
    onCurrencyTabChanged: (currency: String) -> Unit,
    onSelectCurrencyClicked: () -> Unit,
    onTransferToConverter: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activeCurrencyCode = state.cashCounterCurrency
    val activeCurrencyInfo = SupportedCurrencies.getByCode(activeCurrencyCode)

    val grandTotal = state.totalCashAmount
    val totalPieces = state.totalCashPiecesCount
    val convertedTotal = state.totalCashConvertedInTarget

    var showSaveDialog by remember { mutableStateOf(false) }
    var saveNoteText by remember { mutableStateOf("") }

    val denominations = remember(activeCurrencyCode) {
        CalculatorEngine.getDenominationsForCurrency(activeCurrencyCode)
    }

    val quickCurrencies = listOf("JOD", "PKR", "SAR", "AED", "USD", "EUR", "GBP")

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            // Currency Toggle Header Card
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = ElegantDarkSurface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ElegantDarkOutline, RoundedCornerShape(24.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Cash Denomination Counter",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = ElegantDarkOnSurface
                            )
                            Text(
                                text = "Multiply notes & coins directly for any country",
                                style = MaterialTheme.typography.bodySmall,
                                color = ElegantDarkOnSurfaceVariant
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(
                                onClick = onLoadSample,
                                modifier = Modifier.testTag("sample_bundle_btn")
                            ) {
                                Text("Sample", color = LavenderPrimary, style = MaterialTheme.typography.labelSmall)
                            }

                            IconButton(
                                onClick = onReset,
                                modifier = Modifier.testTag("reset_tally_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.RestartAlt,
                                    contentDescription = "Reset Counts",
                                    tint = LavenderPrimary
                                )
                            }
                        }
                    }

                    // Quick Currency Selection Row
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(quickCurrencies) { code ->
                            val isSelected = code.equals(activeCurrencyCode, ignoreCase = true)
                            val info = SupportedCurrencies.getByCode(code)
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) LavenderPrimary else ElegantDarkBackground,
                                modifier = Modifier
                                    .clickable { onCurrencyTabChanged(code) }
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) LavenderPrimary else ElegantDarkOutline,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .testTag("tally_quick_$code")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(text = info.flag, fontSize = 14.sp)
                                    Text(
                                        text = code,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (isSelected) LavenderOnPrimary else ElegantDarkOnSurfaceVariant
                                    )
                                }
                            }
                        }

                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = ElegantDarkSurfaceElevated,
                                modifier = Modifier
                                    .clickable { onSelectCurrencyClicked() }
                                    .border(1.dp, LavenderPrimary.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                                    .testTag("tally_all_currencies_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Public,
                                        contentDescription = null,
                                        tint = LavenderPrimary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "More (24+)",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = LavenderPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            // Grand Total Hero Card (Elegant Dark Design)
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = ElegantDarkSurfaceElevated),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, LavenderPrimary.copy(alpha = 0.5f), RoundedCornerShape(28.dp))
                    .testTag("tally_grand_total_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = LavenderContainer
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Calculate,
                                    contentDescription = null,
                                    tint = LavenderOnContainer,
                                    modifier = Modifier
                                        .padding(6.dp)
                                        .size(18.dp)
                                )
                            }
                            Text(
                                text = "GRAND TOTAL (${activeCurrencyInfo.name})",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.1.sp
                                ),
                                color = LavenderPrimary
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = PurpleContainer
                        ) {
                            Text(
                                text = "$totalPieces Pieces",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = PurpleOnContainer
                            )
                        }
                    }

                    // Grand Total Amount Display
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            text = CalculatorEngine.formatNumber(grandTotal, activeCurrencyInfo.defaultDecimals),
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 32.sp
                            ),
                            color = ElegantDarkOnSurface
                        )

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = LavenderPrimary.copy(alpha = 0.2f),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSelectCurrencyClicked() }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "${activeCurrencyInfo.flag} $activeCurrencyCode",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = LavenderPrimary
                                )
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = "Change",
                                    tint = LavenderPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = ElegantDarkOutline.copy(alpha = 0.4f))

                    // Converted Grand Total (Live Rate equivalent)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Converted to ${state.toCurrency.name} (${state.toCurrency.code})",
                                style = MaterialTheme.typography.bodySmall,
                                color = ElegantDarkOnSurfaceVariant
                            )
                            Text(
                                text = CalculatorEngine.formatCurrency(convertedTotal, state.toCurrency.code),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = LavenderPrimary
                            )
                        }

                        Text(
                            text = "1 $activeCurrencyCode = ${CalculatorEngine.formatNumber(state.rate.rate, 2)} ${state.toCurrency.code}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ElegantDarkOnSurfaceVariant
                        )
                    }

                    if (state.toCurrency.code in listOf("PKR", "INR") && convertedTotal > 0.0) {
                        Text(
                            text = "In Words: ${CalculatorEngine.amountInWordsUrduStyle(convertedTotal)} Rupees",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = ElegantDarkOnSurfaceVariant.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }

        // Quick Actions Row (Share, Copy, Save, Transfer)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        val counts = state.currentCashCounts
                        val text = buildString {
                            appendLine("═══════════════════════════")
                            appendLine("  Cash Tally & Denomination Slip")
                            appendLine("  ${activeCurrencyInfo.name} ($activeCurrencyCode)")
                            appendLine("═══════════════════════════")
                            counts.entries.filter { it.value > 0 }.forEach { entry ->
                                val denom = entry.key
                                val count = entry.value
                                val subtotal = denom * count
                                appendLine("${CalculatorEngine.formatNumber(denom, activeCurrencyInfo.defaultDecimals)} $activeCurrencyCode × $count = ${CalculatorEngine.formatNumber(subtotal, activeCurrencyInfo.defaultDecimals)} $activeCurrencyCode")
                            }
                            appendLine("───────────────────────────")
                            appendLine("Grand Total: ${CalculatorEngine.formatCurrency(grandTotal, activeCurrencyCode)} ($totalPieces pieces)")
                            appendLine("Equivalent: ${CalculatorEngine.formatCurrency(convertedTotal, state.toCurrency.code)}")
                            appendLine("═══════════════════════════")
                            appendLine("Calculated via M. Safeer Akbar Multi-Currency Calculator")
                        }

                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("Cash Tally Breakdown", text))
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("copy_tally_btn"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ElegantDarkOnSurface)
                ) {
                    Icon(imageVector = Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Copy Slip", fontSize = 12.sp)
                }

                OutlinedButton(
                    onClick = {
                        val counts = state.currentCashCounts
                        val text = buildString {
                            appendLine("═══════════════════════════")
                            appendLine("  Cash Tally & Denomination Slip")
                            appendLine("  ${activeCurrencyInfo.name} ($activeCurrencyCode)")
                            appendLine("═══════════════════════════")
                            counts.entries.filter { it.value > 0 }.forEach { entry ->
                                val denom = entry.key
                                val count = entry.value
                                val subtotal = denom * count
                                appendLine("${CalculatorEngine.formatNumber(denom, activeCurrencyInfo.defaultDecimals)} $activeCurrencyCode × $count = ${CalculatorEngine.formatNumber(subtotal, activeCurrencyInfo.defaultDecimals)} $activeCurrencyCode")
                            }
                            appendLine("───────────────────────────")
                            appendLine("Grand Total: ${CalculatorEngine.formatCurrency(grandTotal, activeCurrencyCode)} ($totalPieces pieces)")
                            appendLine("Equivalent: ${CalculatorEngine.formatCurrency(convertedTotal, state.toCurrency.code)}")
                            appendLine("═══════════════════════════")
                        }

                        val sendIntent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, text)
                            type = "text/plain"
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Share Cash Tally"))
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("share_tally_btn"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ElegantDarkOnSurface)
                ) {
                    Icon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share", fontSize = 12.sp)
                }

                Button(
                    onClick = { showSaveDialog = true },
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("save_tally_btn"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LavenderPrimary,
                        contentColor = LavenderOnPrimary
                    )
                ) {
                    Icon(imageVector = Icons.Default.BookmarkBorder, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Save", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Section Title: Denomination Multiplier Table
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${activeCurrencyInfo.name} Denominations",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = ElegantDarkOnSurface
                )

                TextButton(
                    onClick = onTransferToConverter,
                    modifier = Modifier.testTag("transfer_to_converter_btn")
                ) {
                    Text(
                        text = "Use in Converter ➔",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = LavenderPrimary
                    )
                }
            }
        }

        // Multiplier Rows for each denomination of active currency
        items(denominations) { item ->
            val count = state.currentCashCounts[item.denomination] ?: 0
            val rowSubtotal = item.denomination * count

            TallyMultiplierRow(
                row = item,
                count = count,
                subtotal = rowSubtotal,
                currencyCode = activeCurrencyCode,
                defaultDecimals = activeCurrencyInfo.defaultDecimals,
                onCountChange = { newCount ->
                    onCountChanged(item.denomination, newCount)
                },
                onIncrement = { delta -> onIncrement(item.denomination, delta) }
            )
        }

        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ElegantDarkOutline, RoundedCornerShape(14.dp)),
                shape = RoundedCornerShape(14.dp),
                color = ElegantDarkSurfaceElevated.copy(alpha = 0.6f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Code,
                        contentDescription = null,
                        tint = LavenderPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Developed by M. Safeer Akbar",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = LavenderPrimary
                    )
                }
            }
        }
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = {
                Text("Save $activeCurrencyCode Cash Tally", fontWeight = FontWeight.Bold, color = ElegantDarkOnSurface)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Total: ${CalculatorEngine.formatCurrency(grandTotal, activeCurrencyCode)} ($totalPieces pieces)",
                        color = LavenderPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedTextField(
                        value = saveNoteText,
                        onValueChange = { saveNoteText = it },
                        label = { Text("Note (e.g. Shop Cash, Hawala, Remittance Bundle)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LavenderPrimary,
                            unfocusedBorderColor = ElegantDarkOutline,
                            focusedTextColor = ElegantDarkOnSurface,
                            unfocusedTextColor = ElegantDarkOnSurface
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveTally(saveNoteText)
                        showSaveDialog = false
                        saveNoteText = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LavenderPrimary, contentColor = LavenderOnPrimary)
                ) {
                    Text("Save Record")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text("Cancel", color = ElegantDarkOnSurfaceVariant)
                }
            },
            containerColor = ElegantDarkSurface
        )
    }
}

@Composable
private fun TallyMultiplierRow(
    row: DenominationRow,
    count: Int,
    subtotal: Double,
    currencyCode: String,
    defaultDecimals: Int,
    onCountChange: (Int) -> Unit,
    onIncrement: (Int) -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = ElegantDarkSurface),
        modifier = Modifier
            .fillMaxWidth()
            .border(0.5.dp, ElegantDarkOutline, RoundedCornerShape(18.dp))
            .testTag("tally_row_${row.label.replace(" ", "_")}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Denomination Badge
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (row.isCoin) Color(0xFF332B1E) else LavenderPrimary.copy(alpha = 0.15f),
                modifier = Modifier.size(width = 72.dp, height = 44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = row.label,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp
                        ),
                        color = if (row.isCoin) JodGoldAccent else LavenderPrimary,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Multiplication Sign
            Text(
                text = "×",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = ElegantDarkOnSurfaceVariant
            )

            // Direct Number Input & Stepper
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.weight(1f)
            ) {
                IconButton(
                    onClick = { if (count > 0) onIncrement(-1) },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Remove,
                        contentDescription = "Decrease",
                        tint = if (count > 0) LavenderPrimary else ElegantDarkOutline,
                        modifier = Modifier.size(16.dp)
                    )
                }

                OutlinedTextField(
                    value = if (count == 0) "" else count.toString(),
                    onValueChange = { str ->
                        val parsed = str.filter { it.isDigit() }.toIntOrNull() ?: 0
                        onCountChange(parsed)
                    },
                    modifier = Modifier
                        .width(60.dp)
                        .height(44.dp),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = ElegantDarkOnSurface
                    ),
                    placeholder = {
                        Text(
                            text = "0",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                textAlign = TextAlign.Center,
                                color = ElegantDarkOnSurfaceVariant.copy(alpha = 0.5f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LavenderPrimary,
                        unfocusedBorderColor = ElegantDarkOutline,
                        focusedContainerColor = ElegantDarkSurfaceElevated,
                        unfocusedContainerColor = ElegantDarkSurfaceElevated
                    )
                )

                IconButton(
                    onClick = { onIncrement(1) },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Increase",
                        tint = LavenderPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Subtotal
            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier.width(90.dp)
            ) {
                Text(
                    text = "= ${CalculatorEngine.formatNumber(subtotal, defaultDecimals)}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (subtotal > 0) LavenderPrimary else ElegantDarkOnSurfaceVariant,
                    maxLines = 1
                )
                Text(
                    text = currencyCode,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                    color = ElegantDarkOnSurfaceVariant
                )
            }
        }
    }
}
