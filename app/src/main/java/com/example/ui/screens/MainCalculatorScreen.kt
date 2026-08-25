package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.CalculatorUiState

@Composable
fun MainCalculatorScreen(
    state: CalculatorUiState,
    onKeyPress: (String) -> Unit,
    onPresetClicked: (Double) -> Unit,
    onSwapClicked: () -> Unit,
    onRefreshClicked: () -> Unit,
    onCustomRateClicked: () -> Unit,
    onDenominationClicked: () -> Unit,
    onSaveClicked: () -> Unit,
    onReceiptClicked: () -> Unit,
    onFromCurrencyClicked: () -> Unit = {},
    onToCurrencyClicked: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Live Exchange Rate Status Bar
        RateStatusBar(
            rate = state.rate,
            isRefreshing = state.isRefreshing,
            onRefreshClicked = onRefreshClicked,
            onCustomRateClicked = onCustomRateClicked,
            onDenominationClicked = onDenominationClicked,
            onSaveClicked = onSaveClicked
        )

        // Dual Direction Currency Input / Output Section
        CurrencyConverterSection(
            direction = state.direction,
            fromCurrency = state.fromCurrency,
            toCurrency = state.toCurrency,
            inputExpression = state.inputExpression,
            parsedInputAmount = state.parsedInputAmount,
            convertedAmount = state.convertedAmount,
            exchangeRate = state.rate.rate,
            onSwapClicked = onSwapClicked,
            onFromCurrencyClicked = onFromCurrencyClicked,
            onToCurrencyClicked = onToCurrencyClicked,
            onPresetClicked = onPresetClicked
        )

        // Action Buttons Row (Receipt / Share, Cash breakdown)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onReceiptClicked,
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .testTag("open_receipt_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = ElegantDarkOnSurface)
            ) {
                Icon(imageVector = Icons.Default.ReceiptLong, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Receipt", fontWeight = FontWeight.SemiBold)
            }

            Button(
                onClick = onSaveClicked,
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .testTag("quick_save_btn"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = LavenderPrimary,
                    contentColor = LavenderOnPrimary
                )
            ) {
                Text("Save to History", fontWeight = FontWeight.Bold)
            }
        }

        // Full Interactive Keypad
        CalculatorKeypad(
            onKeyPress = onKeyPress,
            modifier = Modifier.fillMaxWidth()
        )

        // Developer Credit Card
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
