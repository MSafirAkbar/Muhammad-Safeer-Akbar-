package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Share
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
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReceiptShareDialog(
    direction: ConversionDirection,
    inputAmount: Double,
    convertedAmount: Double,
    rate: Double,
    onDismiss: () -> Unit,
    onCopied: () -> Unit
) {
    val context = LocalContext.current
    val isJodToPkr = direction == ConversionDirection.JOD_TO_PKR

    val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())

    val fromText = if (isJodToPkr) "${CalculatorEngine.formatNumber(inputAmount, 3)} JOD" else "PKR ${CalculatorEngine.formatNumber(inputAmount, 2)}"
    val toText = if (isJodToPkr) "PKR ${CalculatorEngine.formatNumber(convertedAmount, 2)}" else "${CalculatorEngine.formatNumber(convertedAmount, 3)} JOD"
    val rateText = "1 JOD = ${CalculatorEngine.formatNumber(rate)} PKR"

    val shareSummary = buildString {
        appendLine("═══════════════════════════")
        appendLine("  JOD to PKR Currency Conversion")
        appendLine("═══════════════════════════")
        appendLine("Date: $dateStr")
        appendLine("Send Amount: $fromText")
        appendLine("Received Amount: $toText")
        appendLine("Exchange Rate: $rateText")
        if (isJodToPkr) {
            appendLine("In Words: ${CalculatorEngine.amountInWordsUrduStyle(convertedAmount)} Rupees")
        }
        appendLine("═══════════════════════════")
        appendLine("Developer: M. Safeer Akbar")
        appendLine("JOD to PKR Currency & Cash Calculator")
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
            Text(
                text = "Conversion Receipt",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = ElegantDarkOnSurface
            )

            // Receipt Paper Container
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, ElegantDarkOutline, RoundedCornerShape(16.dp)),
                color = ElegantDarkSurfaceElevated
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "OFFICIAL SUMMARY",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                            color = LavenderPrimary
                        )
                        Text(
                            text = dateStr,
                            style = MaterialTheme.typography.labelSmall,
                            color = ElegantDarkOnSurfaceVariant
                        )
                    }

                    HorizontalDivider(color = ElegantDarkOutline.copy(alpha = 0.4f))

                    ReceiptRow(label = "From Currency", value = if (isJodToPkr) "🇯🇴 Jordanian Dinar (JOD)" else "🇵🇰 Pakistani Rupee (PKR)")
                    ReceiptRow(label = "Sent Amount", value = fromText, isBold = true)
                    ReceiptRow(label = "To Currency", value = if (isJodToPkr) "🇵🇰 Pakistani Rupee (PKR)" else "🇯🇴 Jordanian Dinar (JOD)")
                    ReceiptRow(label = "Converted Total", value = toText, isBold = true, isHighlight = true)
                    ReceiptRow(label = "Exchange Rate", value = rateText)

                    if (isJodToPkr) {
                        ReceiptRow(label = "Approx. Amount", value = "${CalculatorEngine.amountInWordsUrduStyle(convertedAmount)} Rupees")
                    }

                    HorizontalDivider(color = ElegantDarkOutline.copy(alpha = 0.3f))

                    ReceiptRow(label = "Developer", value = "M. Safeer Akbar")
                }
            }

            // Actions: Share & Copy
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("Currency Conversion Receipt", shareSummary))
                        onCopied()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("copy_receipt_btn"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ElegantDarkOnSurface)
                ) {
                    Icon(imageVector = Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Copy")
                }

                Button(
                    onClick = {
                        val sendIntent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, shareSummary)
                            type = "text/plain"
                        }
                        val shareIntent = Intent.createChooser(sendIntent, "Share JOD to PKR Calculation")
                        context.startActivity(shareIntent)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("share_receipt_btn"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LavenderPrimary,
                        contentColor = LavenderOnPrimary
                    )
                ) {
                    Icon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Share", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ReceiptRow(
    label: String,
    value: String,
    isBold: Boolean = false,
    isHighlight: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = ElegantDarkOnSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = if (isBold || isHighlight) FontWeight.Bold else FontWeight.Normal
            ),
            color = if (isHighlight) LavenderPrimary else ElegantDarkOnSurface
        )
    }
}
