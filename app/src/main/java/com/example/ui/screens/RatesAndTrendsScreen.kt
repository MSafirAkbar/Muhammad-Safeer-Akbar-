package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.example.ui.components.HistoricalChartCard
import com.example.ui.theme.*
import com.example.ui.viewmodel.CalculatorUiState
import com.example.util.CalculatorEngine

@Composable
fun RatesAndTrendsScreen(
    state: CalculatorUiState,
    onTimeframeSelected: (Int) -> Unit,
    onSaveAlert: (targetRate: Double, enabled: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var targetInput by remember(state.targetAlert.targetRate) {
        mutableStateOf(state.targetAlert.targetRate.toString())
    }
    var isAlertActive by remember(state.targetAlert.isEnabled) {
        mutableStateOf(state.targetAlert.isEnabled)
    }

    val currentRate = state.rate.rate
    val targetVal = targetInput.toDoubleOrNull() ?: 395.0
    val diff = targetVal - currentRate
    val diffPercent = if (currentRate > 0) (diff / currentRate) * 100.0 else 0.0

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            // Interactive Chart Card
            HistoricalChartCard(
                points = state.historicalPoints,
                selectedDays = state.selectedTimeframeDays,
                onTimeframeSelected = onTimeframeSelected
            )
        }

        item {
            // Target Rate Alert Watcher Card
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = ElegantDarkSurface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ElegantDarkOutline, RoundedCornerShape(24.dp))
                    .testTag("target_rate_alert_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(PurpleContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.NotificationsActive,
                                    contentDescription = null,
                                    tint = PurpleOnContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Column {
                                Text(
                                    text = "Target Rate Watcher",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = ElegantDarkOnSurface
                                )
                                Text(
                                    text = "Track your desired exchange rate goal",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ElegantDarkOnSurfaceVariant
                                )
                            }
                        }

                        Switch(
                            checked = isAlertActive,
                            onCheckedChange = {
                                isAlertActive = it
                                onSaveAlert(targetVal, it)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = LavenderOnPrimary,
                                checkedTrackColor = LavenderPrimary
                            ),
                            modifier = Modifier.testTag("target_alert_switch")
                        )
                    }

                    HorizontalDivider(color = ElegantDarkOutline.copy(alpha = 0.4f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = targetInput,
                            onValueChange = {
                                targetInput = it
                                it.toDoubleOrNull()?.let { v -> onSaveAlert(v, isAlertActive) }
                            },
                            label = { Text("Target Rate (1 JOD in PKR)") },
                            trailingIcon = { Text("PKR", modifier = Modifier.padding(end = 12.dp), style = MaterialTheme.typography.labelMedium, color = LavenderPrimary) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("target_rate_input")
                        )
                    }

                    // Progress / Gap analysis
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ElegantDarkSurfaceElevated,
                        modifier = Modifier.border(0.5.dp, ElegantDarkOutline, RoundedCornerShape(14.dp))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Distance to Target",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ElegantDarkOnSurfaceVariant
                                )
                                Text(
                                    text = if (diff >= 0) "${CalculatorEngine.formatNumber(diff)} PKR to reach target"
                                    else "${CalculatorEngine.formatNumber(-diff)} PKR above target",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (diff >= 0) LavenderPrimary else TrendGreen
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = LavenderContainer
                            ) {
                                Text(
                                    text = "${if (diffPercent >= 0) "+" else ""}${CalculatorEngine.formatNumber(diffPercent)}%",
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = LavenderOnContainer
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            // Regional / Cross-Currency Benchmark Comparison Card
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
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Middle East Currencies vs PKR",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = ElegantDarkOnSurface
                    )
                    Text(
                        text = "Real-time comparison across regional currencies against Pakistani Rupee",
                        style = MaterialTheme.typography.bodySmall,
                        color = ElegantDarkOnSurfaceVariant
                    )

                    HorizontalDivider(color = ElegantDarkOutline.copy(alpha = 0.4f))

                    val benchmarks = listOf(
                        BenchmarkItem("🇯🇴 JOD (Jordan Dinar)", currentRate, "Highest regional value / Pegged to USD"),
                        BenchmarkItem("🇰🇼 KWD (Kuwaiti Dinar)", currentRate * 2.30, "1 KWD ≈ 902.50 PKR"),
                        BenchmarkItem("🇦🇪 AED (UAE Dirham)", currentRate / 3.75, "1 AED ≈ 75.80 PKR"),
                        BenchmarkItem("🇸🇦 SAR (Saudi Riyal)", currentRate / 3.75, "1 SAR ≈ 74.20 PKR"),
                        BenchmarkItem("🇶🇦 QAR (Qatari Riyal)", currentRate / 3.70, "1 QAR ≈ 76.50 PKR"),
                        BenchmarkItem("🇺🇸 USD (US Dollar)", currentRate / 0.709, "1 USD ≈ 278.50 PKR")
                    )

                    benchmarks.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = item.name,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = ElegantDarkOnSurface
                                )
                                Text(
                                    text = item.note,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ElegantDarkOnSurfaceVariant
                                )
                            }

                            Text(
                                text = "₨ ${CalculatorEngine.formatNumber(item.rateInPkr)}",
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                color = LavenderPrimary
                            )
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

private data class BenchmarkItem(
    val name: String,
    val rateInPkr: Double,
    val note: String
)
