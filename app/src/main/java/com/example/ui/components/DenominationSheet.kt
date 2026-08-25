package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ConversionDirection
import com.example.ui.theme.*
import com.example.util.CalculatorEngine

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DenominationSheet(
    direction: ConversionDirection,
    inputAmount: Double,
    convertedAmount: Double,
    onDismiss: () -> Unit,
    onCopySuccess: () -> Unit
) {
    val context = LocalContext.current
    val isJodToPkr = direction == ConversionDirection.JOD_TO_PKR

    val targetCurrencyCode = if (isJodToPkr) "PKR (Pakistani Rupee)" else "JOD (Jordanian Dinar)"
    val targetDenominations = if (isJodToPkr) {
        CalculatorEngine.getPkrDenominations(convertedAmount)
    } else {
        CalculatorEngine.getJodDenominations(convertedAmount)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = ElegantDarkSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Cash Denomination Breakdown",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = ElegantDarkOnSurface
                    )
                    Text(
                        text = "Optimal bank note count for $targetCurrencyCode",
                        style = MaterialTheme.typography.bodySmall,
                        color = ElegantDarkOnSurfaceVariant
                    )
                }

                FilledTonalIconButton(
                    onClick = {
                        val text = buildString {
                            appendLine("--- Cash Denomination Breakdown ---")
                            appendLine("Total: ${if (isJodToPkr) CalculatorEngine.formatPkr(convertedAmount) else CalculatorEngine.formatJod(convertedAmount)}")
                            targetDenominations.forEach {
                                appendLine("${it.label} x ${it.count} = ${CalculatorEngine.formatNumber(it.total)}")
                            }
                        }
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("Denomination Breakdown", text))
                        onCopySuccess()
                    },
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = PurpleContainer,
                        contentColor = PurpleOnContainer
                    ),
                    modifier = Modifier.testTag("copy_denominations_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy Breakdown"
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ElegantDarkSurfaceElevated,
                modifier = Modifier.border(1.dp, ElegantDarkOutline, RoundedCornerShape(16.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Total Converted Amount",
                            style = MaterialTheme.typography.labelSmall,
                            color = ElegantDarkOnSurfaceVariant
                        )
                        Text(
                            text = if (isJodToPkr) CalculatorEngine.formatPkr(convertedAmount) else CalculatorEngine.formatJod(convertedAmount),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = LavenderPrimary
                        )
                    }

                    Text(
                        text = "${targetDenominations.sumOf { it.count }} Notes Total",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = JodGoldAccent
                    )
                }
            }

            if (targetDenominations.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Amount is too low to form currency bank notes.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ElegantDarkOnSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(targetDenominations) { item ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ElegantDarkSurfaceVariant,
                            modifier = Modifier.border(0.5.dp, ElegantDarkOutline, RoundedCornerShape(12.dp))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(LavenderContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${item.count}×",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = LavenderOnContainer
                                        )
                                    }

                                    Column {
                                        Text(
                                            text = item.label,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = ElegantDarkOnSurface
                                        )
                                        Text(
                                            text = "${item.count} pieces",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ElegantDarkOnSurfaceVariant
                                        )
                                    }
                                }

                                Text(
                                    text = if (isJodToPkr) "₨ ${CalculatorEngine.formatNumber(item.total)}" else "${CalculatorEngine.formatNumber(item.total, 3)} JD",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = ElegantDarkOnSurface
                                )
                            }
                        }
                    }
                }
            }

            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = LavenderPrimary,
                    contentColor = LavenderOnPrimary
                )
            ) {
                Text("Done", fontWeight = FontWeight.Bold)
            }
        }
    }
}
