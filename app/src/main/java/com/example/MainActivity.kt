package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.ConversionDirection
import com.example.model.SupportedCurrencies
import com.example.ui.components.*
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.CurrencyViewModel
import com.example.util.CalculatorEngine
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: CurrencyViewModel by viewModels()

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                val historyRecords by viewModel.historyRecords.collectAsStateWithLifecycle()
                val snackbarHostState = remember { SnackbarHostState() }
                val scope = rememberCoroutineScope()
                var showAboutDialog by remember { mutableStateOf(false) }

                LaunchedEffect(state.snackbarMessage) {
                    state.snackbarMessage?.let { msg ->
                        snackbarHostState.showSnackbar(msg)
                        viewModel.clearSnackbar()
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = ElegantDarkBackground,
                    topBar = {
                        TopAppBar(
                            title = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = LavenderContainer,
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable {
                                                if (state.activeTab == 0) {
                                                    viewModel.setCashCurrencyPickerVisible(true)
                                                } else {
                                                    viewModel.setFromCurrencyPickerVisible(true)
                                                }
                                            }
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = if (state.activeTab == 0) SupportedCurrencies.getByCode(state.cashCounterCurrency).flag else state.fromCurrency.flag,
                                                fontSize = 20.sp
                                            )
                                        }
                                    }

                                    Column {
                                        Text(
                                            text = when (state.activeTab) {
                                                0 -> "${state.cashCounterCurrency} Cash Tally Counter"
                                                1 -> "${state.fromCurrency.code} ⇄ ${state.toCurrency.code} Live Converter"
                                                2 -> "Global Remittance & Rates"
                                                3 -> "Market Trends & Alerts"
                                                else -> "Saved Calculations"
                                            },
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = ElegantDarkOnSurface
                                        )
                                        Text(
                                            text = "1 ${state.fromCurrency.code} = ${CalculatorEngine.formatNumber(state.rate.rate, if (state.rate.rate < 1) 4 else 2)} ${state.toCurrency.code}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = LavenderPrimary
                                        )
                                    }
                                }
                            },
                            actions = {
                                IconButton(
                                    onClick = { showAboutDialog = true },
                                    modifier = Modifier.testTag("topbar_info_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Info,
                                        contentDescription = "About Developer",
                                        tint = LavenderPrimary
                                    )
                                }
                                IconButton(
                                    onClick = { viewModel.refreshRate() },
                                    modifier = Modifier.testTag("topbar_refresh_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Sync,
                                        contentDescription = "Sync Rates",
                                        tint = LavenderPrimary
                                    )
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = ElegantDarkSurface,
                                titleContentColor = ElegantDarkOnSurface,
                                actionIconContentColor = LavenderPrimary
                            )
                        )
                    },
                    bottomBar = {
                        NavigationBar(
                            modifier = Modifier
                                .testTag("main_navigation_bar")
                                .border(0.5.dp, ElegantDarkOutline, RoundedCornerShape(0.dp)),
                            containerColor = ElegantDarkSurface,
                            contentColor = ElegantDarkOnSurface
                        ) {
                            val items = listOf(
                                Triple(0, "Cash Tally", Icons.Default.PointOfSale),
                                Triple(1, "Converter", Icons.Default.Calculate),
                                Triple(2, "Remittance", Icons.Default.Payments),
                                Triple(3, "Trends", Icons.Default.TrendingUp),
                                Triple(4, "History", Icons.Default.History)
                            )

                            items.forEach { (index, label, icon) ->
                                val isSelected = state.activeTab == index
                                NavigationBarItem(
                                    selected = isSelected,
                                    onClick = { viewModel.setActiveTab(index) },
                                    icon = { Icon(imageVector = icon, contentDescription = label) },
                                    label = { Text(label, maxLines = 1, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = LavenderOnPrimary,
                                        selectedTextColor = LavenderPrimary,
                                        indicatorColor = LavenderPrimary,
                                        unselectedIconColor = ElegantDarkOnSurfaceVariant,
                                        unselectedTextColor = ElegantDarkOnSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("nav_item_${label.lowercase().replace(" ", "_")}")
                                )
                            }
                        }
                    },
                    snackbarHost = { SnackbarHost(snackbarHostState) }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .background(ElegantDarkBackground)
                    ) {
                        when (state.activeTab) {
                            0 -> CashTallyCalculatorScreen(
                                state = state,
                                onCountChanged = { denom: Double, count: Int ->
                                    viewModel.updateDenominationCount(state.cashCounterCurrency, denom, count)
                                },
                                onIncrement = { denom: Double, delta: Int ->
                                    viewModel.incrementDenominationForCurrency(state.cashCounterCurrency, denom, delta)
                                },
                                onReset = {
                                    viewModel.resetCashCountsForCurrency(state.cashCounterCurrency)
                                },
                                onLoadSample = { viewModel.loadSampleCashBundle(state.cashCounterCurrency) },
                                onSaveTally = { note: String -> viewModel.saveCashTallyToHistory(note) },
                                onCurrencyTabChanged = { curr: String -> viewModel.setCashCounterCurrency(curr) },
                                onSelectCurrencyClicked = { viewModel.setCashCurrencyPickerVisible(true) },
                                onTransferToConverter = {
                                    viewModel.selectFromCurrency(SupportedCurrencies.getByCode(state.cashCounterCurrency))
                                    viewModel.setDirectAmount(state.totalCashAmount)
                                    viewModel.setActiveTab(1)
                                }
                            )
                            1 -> MainCalculatorScreen(
                                state = state,
                                onKeyPress = { viewModel.onKeypadPress(it) },
                                onPresetClicked = { viewModel.setDirectAmount(it) },
                                onSwapClicked = { viewModel.swapCurrencies() },
                                onRefreshClicked = { viewModel.refreshRate() },
                                onCustomRateClicked = { viewModel.setCustomRateDialogVisible(true) },
                                onDenominationClicked = { viewModel.setDenominationSheetVisible(true) },
                                onSaveClicked = { viewModel.setSaveNoteDialogVisible(true) },
                                onReceiptClicked = { viewModel.setReceiptSheetVisible(true) },
                                onFromCurrencyClicked = { viewModel.setFromCurrencyPickerVisible(true) },
                                onToCurrencyClicked = { viewModel.setToCurrencyPickerVisible(true) }
                            )
                            2 -> RemittanceCalculatorScreen(
                                state = state,
                                onAmountChanged = { viewModel.setDirectAmount(it) }
                            )
                            3 -> RatesAndTrendsScreen(
                                state = state,
                                onTimeframeSelected = { viewModel.selectTimeframe(it) },
                                onSaveAlert = { target, enabled -> viewModel.saveTargetAlert(target, enabled) }
                            )
                            4 -> HistoryAndSavedScreen(
                                records = historyRecords,
                                searchQuery = state.searchQuery,
                                onSearchQueryChange = { viewModel.setSearchQuery(it) },
                                onToggleFavorite = { viewModel.toggleFavorite(it) },
                                onDeleteRecord = { viewModel.deleteRecord(it) },
                                onClearHistory = { viewModel.clearHistory(it) },
                                onApplyRecord = { record ->
                                    if (record.direction.startsWith("CASH_TALLY_")) {
                                        val code = record.fromCode ?: "JOD"
                                        viewModel.setCashCounterCurrency(code)
                                        viewModel.setActiveTab(0)
                                    } else {
                                        val from = SupportedCurrencies.getByCode(record.fromCode ?: "JOD")
                                        val to = SupportedCurrencies.getByCode(record.toCode ?: "PKR")
                                        viewModel.selectFromCurrency(from)
                                        viewModel.selectToCurrency(to)
                                        viewModel.setDirectAmount(record.inputAmount)
                                        viewModel.setActiveTab(1)
                                    }
                                }
                            )
                        }

                        // Currency Picker Bottom Sheets
                        if (state.showFromCurrencyPicker) {
                            CurrencyPickerBottomSheet(
                                selectedCurrencyCode = state.fromCurrency.code,
                                title = "Select Sending Currency (From)",
                                onCurrencySelected = { currency ->
                                    viewModel.selectFromCurrency(currency)
                                },
                                onDismiss = { viewModel.setFromCurrencyPickerVisible(false) }
                            )
                        }

                        if (state.showToCurrencyPicker) {
                            CurrencyPickerBottomSheet(
                                selectedCurrencyCode = state.toCurrency.code,
                                title = "Select Receiving Currency (To)",
                                onCurrencySelected = { currency ->
                                    viewModel.selectToCurrency(currency)
                                },
                                onDismiss = { viewModel.setToCurrencyPickerVisible(false) }
                            )
                        }

                        if (state.showCashCurrencyPicker) {
                            CurrencyPickerBottomSheet(
                                selectedCurrencyCode = state.cashCounterCurrency,
                                title = "Select Cash Tally Currency",
                                onCurrencySelected = { currency ->
                                    viewModel.setCashCounterCurrency(currency.code)
                                },
                                onDismiss = { viewModel.setCashCurrencyPickerVisible(false) }
                            )
                        }

                        // Dialogs and Sheets
                        if (state.showCustomRateDialog) {
                            CustomRateDialog(
                                currentRate = state.rate,
                                onDismiss = { viewModel.setCustomRateDialogVisible(false) },
                                onApply = { rate, isEnabled ->
                                    viewModel.applyCustomRate(rate, isEnabled)
                                    viewModel.setCustomRateDialogVisible(false)
                                }
                            )
                        }

                        if (state.showDenominationSheet) {
                            DenominationSheet(
                                direction = state.direction,
                                inputAmount = state.parsedInputAmount,
                                convertedAmount = state.convertedAmount,
                                onDismiss = { viewModel.setDenominationSheetVisible(false) },
                                onCopySuccess = {
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Breakdown copied to clipboard!")
                                    }
                                }
                            )
                        }

                        if (state.showReceiptSheet) {
                            ReceiptShareDialog(
                                direction = state.direction,
                                inputAmount = state.parsedInputAmount,
                                convertedAmount = state.convertedAmount,
                                rate = state.rate.rate,
                                onDismiss = { viewModel.setReceiptSheetVisible(false) },
                                onCopied = {
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Receipt copied to clipboard!")
                                    }
                                }
                            )
                        }

                        if (state.showSaveNoteDialog) {
                            SaveNoteDialog(
                                onDismiss = { viewModel.setSaveNoteDialogVisible(false) },
                                onSave = { note ->
                                    viewModel.saveCurrentCalculation(note)
                                }
                            )
                        }

                        if (showAboutDialog) {
                            AboutDialog(
                                onDismiss = { showAboutDialog = false }
                            )
                        }
                    }
                }
            }
        }
    }
}
