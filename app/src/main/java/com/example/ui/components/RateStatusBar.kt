package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CurrencyRate
import com.example.ui.theme.*
import com.example.util.CalculatorEngine
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun RateStatusBar(
    rate: CurrencyRate,
    isRefreshing: Boolean,
    onRefreshClicked: () -> Unit,
    onCustomRateClicked: () -> Unit,
    onDenominationClicked: () -> Unit,
    onSaveClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "spin")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
    val formattedTime = timeFormat.format(Date(rate.timestamp))

    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, ElegantDarkOutline, RoundedCornerShape(20.dp))
            .testTag("rate_status_bar_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = ElegantDarkSurface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Row: Live rate headline & Refresh Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(if (rate.isCustom) JodGoldAccent else TrendGreen)
                    )

                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "1 JOD = ${CalculatorEngine.formatNumber(rate.rate)} PKR",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = ElegantDarkOnSurface
                            )

                            if (rate.isCustom) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = JodGoldAccent.copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        text = "CUSTOM",
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 9.sp
                                        ),
                                        color = JodGoldAccent
                                    )
                                }
                            }
                        }

                        Text(
                            text = "${rate.source} • Updated $formattedTime",
                            style = MaterialTheme.typography.bodySmall,
                            color = ElegantDarkOnSurfaceVariant
                        )
                    }
                }

                IconButton(
                    onClick = onRefreshClicked,
                    enabled = !isRefreshing,
                    modifier = Modifier
                        .size(38.dp)
                        .testTag("refresh_rates_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh live exchange rates",
                        tint = LavenderPrimary,
                        modifier = if (isRefreshing) Modifier.rotate(rotation) else Modifier
                    )
                }
            }

            // Middle Row: 24h stats & inverse rate
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = ElegantDarkSurfaceVariant
                ) {
                    Text(
                        text = "1 PKR = ${CalculatorEngine.formatNumber(rate.inverseRate, 5)} JOD",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = ElegantDarkOnSurfaceVariant
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = (if (rate.change24hPercent >= 0) TrendGreen else TrendRed).copy(alpha = 0.15f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (rate.change24hPercent >= 0) Icons.Default.TrendingUp else Icons.Default.TrendingDown,
                            contentDescription = null,
                            tint = if (rate.change24hPercent >= 0) TrendGreen else TrendRed,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "${if (rate.change24hPercent >= 0) "+" else ""}${CalculatorEngine.formatNumber(rate.change24hPercent)}% (24h)",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (rate.change24hPercent >= 0) TrendGreen else TrendRed
                        )
                    }
                }
            }

            HorizontalDivider(color = ElegantDarkOutline.copy(alpha = 0.4f))

            // Action Quick Tools Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AssistChip(
                    onClick = onCustomRateClicked,
                    label = {
                        Text(
                            text = if (rate.isCustom) "Edit Rate" else "Custom Rate",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold)
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "Custom Rate",
                            modifier = Modifier.size(16.dp),
                            tint = LavenderPrimary
                        )
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = ElegantDarkSurfaceVariant,
                        labelColor = ElegantDarkOnSurface
                    ),
                    modifier = Modifier.testTag("custom_rate_button")
                )

                AssistChip(
                    onClick = onDenominationClicked,
                    label = {
                        Text(
                            text = "Cash Breakdown",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold)
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.AccountBalanceWallet,
                            contentDescription = "Denominations",
                            modifier = Modifier.size(16.dp),
                            tint = PurpleSecondary
                        )
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = ElegantDarkSurfaceVariant,
                        labelColor = ElegantDarkOnSurface
                    ),
                    modifier = Modifier.testTag("cash_breakdown_button")
                )

                AssistChip(
                    onClick = onSaveClicked,
                    label = {
                        Text(
                            text = "Save",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold)
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.BookmarkBorder,
                            contentDescription = "Save Calculation",
                            modifier = Modifier.size(16.dp),
                            tint = JodGoldAccent
                        )
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = ElegantDarkSurfaceVariant,
                        labelColor = ElegantDarkOnSurface
                    ),
                    modifier = Modifier.testTag("save_calculation_button")
                )
            }
        }
    }
}
