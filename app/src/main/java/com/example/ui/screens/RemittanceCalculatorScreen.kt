package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.RemittanceQuote
import com.example.ui.theme.*
import com.example.ui.viewmodel.CalculatorUiState
import com.example.util.CalculatorEngine

@Composable
fun RemittanceCalculatorScreen(
    state: CalculatorUiState,
    onAmountChanged: (Double) -> Unit,
    modifier: Modifier = Modifier
) {
    var amountInput by remember(state.parsedInputAmount) {
        val initial = if (state.parsedInputAmount > 0) {
            if (state.parsedInputAmount % 1.0 == 0.0) state.parsedInputAmount.toLong().toString()
            else state.parsedInputAmount.toString()
        } else "250"
        mutableStateOf(initial)
    }

    val bestQuote = state.remittanceQuotes.maxByOrNull { it.recipientGetsPkr }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            // Header Card
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = ElegantDarkSurface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ElegantDarkOutline, RoundedCornerShape(24.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(LavenderContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Payments,
                            contentDescription = null,
                            tint = LavenderOnContainer,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Jordan to Pakistan Remittance",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = ElegantDarkOnSurface
                        )
                        Text(
                            text = "Compare exchange dealers, bank fees, and net PKR payout.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ElegantDarkOnSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            // Amount Input Card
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
                    Text(
                        text = "Transfer Amount in Jordanian Dinars (JOD)",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = LavenderPrimary
                    )

                    OutlinedTextField(
                        value = amountInput,
                        onValueChange = {
                            amountInput = it
                            it.toDoubleOrNull()?.let { amt -> onAmountChanged(amt) }
                        },
                        leadingIcon = { Text("🇯🇴 د.أ", modifier = Modifier.padding(start = 12.dp), style = MaterialTheme.typography.titleMedium) },
                        trailingIcon = { Text("JOD", modifier = Modifier.padding(end = 12.dp), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = LavenderPrimary) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("remittance_amount_input"),
                        shape = RoundedCornerShape(14.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(50.0, 100.0, 250.0, 500.0, 1000.0).forEach { amt ->
                            SuggestionChip(
                                onClick = {
                                    amountInput = amt.toInt().toString()
                                    onAmountChanged(amt)
                                },
                                label = { Text("${amt.toInt()} JD", color = ElegantDarkOnSurface) },
                                shape = RoundedCornerShape(10.dp),
                                colors = SuggestionChipDefaults.suggestionChipColors(
                                    containerColor = ElegantDarkSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }
        }

        item {
            // Market Benchmark Rate Banner
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ElegantDarkSurfaceElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ElegantDarkOutline, RoundedCornerShape(16.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Live Mid-Market Base Rate:",
                        style = MaterialTheme.typography.bodySmall,
                        color = ElegantDarkOnSurfaceVariant
                    )
                    Text(
                        text = "1 JOD = ${CalculatorEngine.formatNumber(state.rate.rate)} PKR",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = LavenderPrimary
                    )
                }
            }
        }

        item {
            Text(
                text = "Provider Comparison & Fees",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = ElegantDarkOnSurface
            )
        }

        items(state.remittanceQuotes) { quote ->
            QuoteCard(quote = quote, baseRate = state.rate.rate, isBest = quote == bestQuote)
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun QuoteCard(
    quote: RemittanceQuote,
    baseRate: Double,
    isBest: Boolean
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isBest) ElegantDarkSurfaceElevated else ElegantDarkSurface
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("quote_card_${quote.providerName.replace(" ", "_")}")
            .border(
                width = if (isBest) 1.5.dp else 1.dp,
                color = if (isBest) LavenderPrimary else ElegantDarkOutline,
                shape = RoundedCornerShape(20.dp)
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = quote.providerName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = ElegantDarkOnSurface
                    )
                    Text(
                        text = "${quote.providerType} • ${quote.speed}",
                        style = MaterialTheme.typography.bodySmall,
                        color = ElegantDarkOnSurfaceVariant
                    )
                }

                if (quote.badge != null) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isBest) LavenderPrimary else PurpleContainer
                    ) {
                        Text(
                            text = quote.badge,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (isBest) LavenderOnPrimary else PurpleOnContainer
                        )
                    }
                }
            }

            HorizontalDivider(color = ElegantDarkOutline.copy(alpha = 0.4f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Transfer Fee: ${CalculatorEngine.formatNumber(quote.fixedFeeJod, 2)} JOD",
                        style = MaterialTheme.typography.bodySmall,
                        color = ElegantDarkOnSurfaceVariant
                    )
                    Text(
                        text = "Rate: 1 JOD = ${CalculatorEngine.formatNumber(quote.exchangeRate)} ₨",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = ElegantDarkOnSurface
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Recipient Gets",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElegantDarkOnSurfaceVariant
                    )
                    Text(
                        text = "PKR ${CalculatorEngine.formatNumber(quote.recipientGetsPkr, 2)}",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = if (isBest) LavenderPrimary else ElegantDarkOnSurface
                    )
                }
            }
        }
    }
}
