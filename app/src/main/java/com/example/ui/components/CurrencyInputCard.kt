package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ConversionDirection
import com.example.model.CurrencyInfo
import com.example.ui.theme.*
import com.example.util.CalculatorEngine

@Composable
fun CurrencyConverterSection(
    direction: ConversionDirection,
    fromCurrency: CurrencyInfo,
    toCurrency: CurrencyInfo,
    inputExpression: String,
    parsedInputAmount: Double,
    convertedAmount: Double,
    exchangeRate: Double,
    onSwapClicked: () -> Unit,
    onFromCurrencyClicked: () -> Unit,
    onToCurrencyClicked: () -> Unit,
    onPresetClicked: (Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val presets = when (fromCurrency.code) {
        "JOD", "KWD", "OMR", "BHD" -> listOf(10.0, 50.0, 100.0, 250.0, 500.0, 1000.0)
        "PKR", "INR", "BDT" -> listOf(1000.0, 5000.0, 10000.0, 25000.0, 50000.0, 100000.0)
        "SAR", "AED", "QAR" -> listOf(50.0, 100.0, 200.0, 500.0, 1000.0, 2500.0)
        "JPY" -> listOf(1000.0, 5000.0, 10000.0, 30000.0, 50000.0, 100000.0)
        else -> listOf(10.0, 50.0, 100.0, 250.0, 500.0, 1000.0)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("currency_converter_section"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // TOP CARD: Send Currency
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, ElegantDarkOutline, RoundedCornerShape(24.dp))
                .testTag("input_currency_card"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = ElegantDarkSurface)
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
                    Text(
                        text = "From (${fromCurrency.country})",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = LavenderPrimary
                    )

                    if (fromCurrency.subUnitName.isNotBlank()) {
                        Text(
                            text = fromCurrency.subUnitName,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = ElegantDarkOnSurfaceVariant
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = inputExpression.ifEmpty { "0" },
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.Light,
                            fontSize = 30.sp
                        ),
                        color = ElegantDarkOnSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    // Clickable Currency Selector Pill
                    Surface(
                        shape = RoundedCornerShape(100.dp),
                        color = ElegantDarkSurfaceElevated,
                        modifier = Modifier
                            .clip(RoundedCornerShape(100.dp))
                            .clickable { onFromCurrencyClicked() }
                            .border(1.dp, LavenderPrimary.copy(alpha = 0.5f), RoundedCornerShape(100.dp))
                            .testTag("from_currency_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = fromCurrency.flag,
                                fontSize = 16.sp
                            )
                            Text(
                                text = fromCurrency.code,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                ),
                                color = ElegantDarkOnSurface
                            )
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = "Change Currency",
                                tint = LavenderPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // SWAP FLOATING BUTTON
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onSwapClicked() }
                    .testTag("swap_currency_button"),
                shape = RoundedCornerShape(16.dp),
                color = LavenderPrimary,
                shadowElevation = 6.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.SwapVert,
                        contentDescription = "Swap Currencies",
                        tint = LavenderOnPrimary,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }

        // BOTTOM CARD: Received Currency
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, ElegantDarkOutline, RoundedCornerShape(24.dp))
                .testTag("output_currency_card"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = ElegantDarkSurface)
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
                    Text(
                        text = "To (${toCurrency.country})",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = LavenderPrimary
                    )
                    Text(
                        text = "1 ${fromCurrency.code} = ${CalculatorEngine.formatNumber(exchangeRate, if (exchangeRate < 1) 4 else 2)} ${toCurrency.code}",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = ElegantDarkOnSurfaceVariant
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AnimatedContent(
                        targetState = convertedAmount,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "convertedValueAnim",
                        modifier = Modifier.weight(1f)
                    ) { target ->
                        Text(
                            text = CalculatorEngine.formatNumber(target, toCurrency.defaultDecimals),
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontWeight = FontWeight.Light,
                                fontSize = 30.sp
                            ),
                            color = ElegantDarkOnSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Clickable To Currency Selector Pill
                    Surface(
                        shape = RoundedCornerShape(100.dp),
                        color = ElegantDarkSurfaceElevated,
                        modifier = Modifier
                            .clip(RoundedCornerShape(100.dp))
                            .clickable { onToCurrencyClicked() }
                            .border(1.dp, LavenderPrimary.copy(alpha = 0.5f), RoundedCornerShape(100.dp))
                            .testTag("to_currency_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = toCurrency.flag,
                                fontSize = 16.sp
                            )
                            Text(
                                text = toCurrency.code,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                ),
                                color = ElegantDarkOnSurface
                            )
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = "Change Currency",
                                tint = LavenderPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                if (toCurrency.code in listOf("PKR", "INR") && convertedAmount > 0) {
                    Text(
                        text = "≈ ${CalculatorEngine.amountInWordsUrduStyle(convertedAmount)} Rupees",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                        color = LavenderPrimary
                    )
                }
            }
        }

        // Info Banner
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = ElegantDarkSurfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, ElegantDarkOutline.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = LavenderPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Tap on flag/currency badge anytime to choose from 24+ global currencies with live rates.",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = ElegantDarkOnSurfaceVariant
                )
            }
        }

        // Quick Preset Chips
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(presets) { preset ->
                val label = if (preset >= 1000) {
                    "${(preset / 1000).toInt()}k ${fromCurrency.code}"
                } else {
                    "${preset.toInt()} ${fromCurrency.code}"
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ElegantDarkSurface,
                    modifier = Modifier
                        .border(0.5.dp, ElegantDarkOutline, RoundedCornerShape(12.dp))
                        .clickable { onPresetClicked(preset) }
                        .testTag("preset_chip_${preset.toInt()}")
                ) {
                    Text(
                        text = label,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = ElegantDarkOnSurface
                    )
                }
            }
        }
    }
}
