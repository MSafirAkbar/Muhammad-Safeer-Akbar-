package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.repository.CurrencyRepository
import com.example.model.*
import com.example.util.CalculatorEngine
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class CalculatorUiState(
    val fromCurrency: CurrencyInfo = SupportedCurrencies.getByCode("JOD"),
    val toCurrency: CurrencyInfo = SupportedCurrencies.getByCode("PKR"),
    val rate: CurrencyRate = CurrencyRate(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val direction: ConversionDirection = ConversionDirection.JOD_TO_PKR,
    val inputExpression: String = "100",
    val parsedInputAmount: Double = 100.0,
    val convertedAmount: Double = 39250.0,
    val historicalPoints: List<HistoricalPoint> = emptyList(),
    val selectedTimeframeDays: Int = 30,
    val remittanceQuotes: List<RemittanceQuote> = emptyList(),
    val targetAlert: TargetRateAlert = TargetRateAlert(),
    val activeTab: Int = 0, // 0 = Cash Counter, 1 = Converter, 2 = Remittance, 3 = Trends, 4 = History
    val searchQuery: String = "",
    val showCustomRateDialog: Boolean = false,
    val showDenominationSheet: Boolean = false,
    val showReceiptSheet: Boolean = false,
    val showSaveNoteDialog: Boolean = false,
    val showFromCurrencyPicker: Boolean = false,
    val showToCurrencyPicker: Boolean = false,
    val showCashCurrencyPicker: Boolean = false,
    val snackbarMessage: String? = null,

    // Cash Denomination Tally Counter State
    val cashCounterCurrency: String = "JOD", // JOD, PKR, SAR, AED, USD, EUR, GBP, QAR, KWD, OMR
    val customDenominationCounts: Map<String, Map<Double, Int>> = mapOf(
        "JOD" to mapOf(
            0.05 to 1,
            0.10 to 1,
            0.25 to 0,
            0.50 to 0,
            1.00 to 0,
            5.00 to 0,
            10.00 to 0,
            20.00 to 0,
            50.00 to 0
        ),
        "PKR" to mapOf(
            10.0 to 0,
            20.0 to 0,
            50.0 to 0,
            75.0 to 0,
            100.0 to 0,
            500.0 to 0,
            1000.0 to 0,
            5000.0 to 0
        ),
        "SAR" to mapOf(
            1.0 to 0,
            5.0 to 0,
            10.0 to 0,
            20.0 to 0,
            50.0 to 0,
            100.0 to 0,
            200.0 to 0,
            500.0 to 0
        ),
        "AED" to mapOf(
            5.0 to 0,
            10.0 to 0,
            20.0 to 0,
            50.0 to 0,
            100.0 to 0,
            200.0 to 0,
            500.0 to 0,
            1000.0 to 0
        ),
        "USD" to mapOf(
            1.0 to 0,
            2.0 to 0,
            5.0 to 0,
            10.0 to 0,
            20.0 to 0,
            50.0 to 0,
            100.0 to 0
        )
    )
) {
    // Current Active Cash Denomination Counts
    val currentCashCounts: Map<Double, Int>
        get() = customDenominationCounts[cashCounterCurrency] ?: emptyMap()

    val totalCashAmount: Double
        get() = currentCashCounts.entries.sumOf { it.key * it.value }

    val totalCashPiecesCount: Int
        get() = currentCashCounts.values.sum()

    val totalCashConvertedInTarget: Double
        get() {
            val targetRate = if (cashCounterCurrency == fromCurrency.code) rate.rate else (1.0 / rate.rate)
            return totalCashAmount * targetRate
        }

    val jodDenominationCounts: Map<Double, Int>
        get() = customDenominationCounts["JOD"] ?: emptyMap()

    val pkrDenominationCounts: Map<Double, Int>
        get() = customDenominationCounts["PKR"] ?: emptyMap()

    val totalJodCash: Double
        get() = jodDenominationCounts.entries.sumOf { it.key * it.value }

    val totalJodCashInPkr: Double
        get() = totalJodCash * rate.rate

    val totalPkrCash: Double
        get() = pkrDenominationCounts.entries.sumOf { it.key * it.value }

    val totalPkrCashInJod: Double
        get() = if (rate.rate > 0) totalPkrCash / rate.rate else 0.0

    val totalJodNotesCount: Int
        get() = jodDenominationCounts.values.sum()

    val totalPkrNotesCount: Int
        get() = pkrDenominationCounts.values.sum()
}

class CurrencyViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = CurrencyRepository(application)

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    val historyRecords: StateFlow<List<ConversionRecord>> = repository.historyFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteRecords: StateFlow<List<ConversionRecord>> = repository.favoritesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val state = _uiState.value
            val initialRate = repository.fetchRatesForPair(state.fromCurrency.code, state.toCurrency.code)
            val history = repository.getHistoricalRates(initialRate.rate, state.selectedTimeframeDays)
            val quotes = repository.calculateRemittanceQuotes(100.0, initialRate.rate)
            val alert = repository.getTargetRateAlert()

            val initialInput = 100.0
            val converted = initialInput * initialRate.rate

            _uiState.update {
                it.copy(
                    rate = initialRate,
                    isLoading = false,
                    historicalPoints = history,
                    remittanceQuotes = quotes,
                    targetAlert = alert,
                    parsedInputAmount = initialInput,
                    convertedAmount = converted
                )
            }
        }
    }

    fun selectFromCurrency(currency: CurrencyInfo) {
        if (currency.code == _uiState.value.toCurrency.code) {
            swapCurrencies()
            return
        }
        _uiState.update { it.copy(fromCurrency = currency, showFromCurrencyPicker = false) }
        refreshRatesForCurrentPair()
    }

    fun selectToCurrency(currency: CurrencyInfo) {
        if (currency.code == _uiState.value.fromCurrency.code) {
            swapCurrencies()
            return
        }
        _uiState.update { it.copy(toCurrency = currency, showToCurrencyPicker = false) }
        refreshRatesForCurrentPair()
    }

    fun swapCurrencies() {
        val oldFrom = _uiState.value.fromCurrency
        val oldTo = _uiState.value.toCurrency
        val newExpr = if (_uiState.value.convertedAmount > 0) {
            val amt = _uiState.value.convertedAmount
            if (amt % 1.0 == 0.0) amt.toLong().toString() else CalculatorEngine.formatNumber(amt, 2).replace(",", "")
        } else "100"

        _uiState.update {
            it.copy(
                fromCurrency = oldTo,
                toCurrency = oldFrom,
                inputExpression = newExpr
            )
        }
        refreshRatesForCurrentPair()
    }

    private fun refreshRatesForCurrentPair(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true, errorMessage = null) }
            val state = _uiState.value
            try {
                val updatedRate = repository.fetchRatesForPair(
                    fromCode = state.fromCurrency.code,
                    toCode = state.toCurrency.code,
                    forceRefresh = forceRefresh
                )
                val evaluated = CalculatorEngine.evaluateExpression(state.inputExpression)
                val converted = evaluated * updatedRate.rate
                val history = repository.getHistoricalRates(updatedRate.rate, state.selectedTimeframeDays)
                val quotes = repository.calculateRemittanceQuotes(evaluated, updatedRate.rate)

                _uiState.update {
                    it.copy(
                        rate = updatedRate,
                        isRefreshing = false,
                        parsedInputAmount = evaluated,
                        convertedAmount = converted,
                        historicalPoints = history,
                        remittanceQuotes = quotes,
                        snackbarMessage = "Rate: 1 ${state.fromCurrency.code} = ${CalculatorEngine.formatNumber(updatedRate.rate, 4)} ${state.toCurrency.code}"
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isRefreshing = false,
                        errorMessage = "Could not fetch online rate. Using cached."
                    )
                }
            }
        }
    }

    fun refreshRate() {
        refreshRatesForCurrentPair(forceRefresh = true)
    }

    // Cash Tally Operations
    fun setCashCounterCurrency(currency: String) {
        val state = _uiState.value
        val existing = state.customDenominationCounts[currency]
        val updatedCounts = if (existing == null) {
            val initial = CalculatorEngine.getDenominationsForCurrency(currency).associate { it.denomination to 0 }
            val mutable = state.customDenominationCounts.toMutableMap()
            mutable[currency] = initial
            mutable
        } else {
            state.customDenominationCounts
        }

        _uiState.update {
            it.copy(
                cashCounterCurrency = currency,
                customDenominationCounts = updatedCounts,
                showCashCurrencyPicker = false
            )
        }
    }

    fun updateDenominationCount(currencyCode: String, denomination: Double, count: Int) {
        val validCount = count.coerceAtLeast(0)
        val state = _uiState.value
        val currentMap = (state.customDenominationCounts[currencyCode] ?: CalculatorEngine.getDenominationsForCurrency(currencyCode).associate { it.denomination to 0 }).toMutableMap()
        currentMap[denomination] = validCount

        val allMaps = state.customDenominationCounts.toMutableMap()
        allMaps[currencyCode] = currentMap

        _uiState.update { it.copy(customDenominationCounts = allMaps) }
    }

    fun updateJodDenominationCount(denomination: Double, count: Int) {
        updateDenominationCount("JOD", denomination, count)
    }

    fun updatePkrDenominationCount(denomination: Double, count: Int) {
        updateDenominationCount("PKR", denomination, count)
    }

    fun incrementDenomination(denomination: Double, delta: Int, isJod: Boolean = true) {
        val curr = if (isJod) "JOD" else _uiState.value.cashCounterCurrency
        val currentCounts = _uiState.value.customDenominationCounts[curr] ?: emptyMap()
        val currentVal = currentCounts[denomination] ?: 0
        updateDenominationCount(curr, denomination, currentVal + delta)
    }

    fun incrementDenominationForCurrency(currencyCode: String, denomination: Double, delta: Int) {
        val currentCounts = _uiState.value.customDenominationCounts[currencyCode] ?: emptyMap()
        val currentVal = currentCounts[denomination] ?: 0
        updateDenominationCount(currencyCode, denomination, currentVal + delta)
    }

    fun resetCashCounts(isJod: Boolean = true) {
        val curr = if (isJod) "JOD" else _uiState.value.cashCounterCurrency
        resetCashCountsForCurrency(curr)
    }

    fun resetCashCountsForCurrency(currencyCode: String) {
        val state = _uiState.value
        val currentMap = (state.customDenominationCounts[currencyCode] ?: CalculatorEngine.getDenominationsForCurrency(currencyCode).associate { it.denomination to 0 })
        val cleared = currentMap.keys.associateWith { 0 }

        val allMaps = state.customDenominationCounts.toMutableMap()
        allMaps[currencyCode] = cleared

        _uiState.update { it.copy(customDenominationCounts = allMaps) }
    }

    fun loadSampleCashBundle(currencyCode: String = "JOD") {
        when (currencyCode) {
            "JOD" -> {
                val sample = mapOf(
                    0.05 to 2,
                    0.10 to 4,
                    0.25 to 2,
                    0.50 to 4,
                    1.00 to 10,
                    5.00 to 4,
                    10.00 to 3,
                    20.00 to 2,
                    50.00 to 2
                )
                val allMaps = _uiState.value.customDenominationCounts.toMutableMap()
                allMaps["JOD"] = sample
                _uiState.update { it.copy(customDenominationCounts = allMaps, snackbarMessage = "Sample JOD bundle loaded") }
            }
            "SAR" -> {
                val sample = mapOf(
                    1.0 to 10,
                    5.0 to 8,
                    10.0 to 5,
                    50.0 to 4,
                    100.0 to 5,
                    500.0 to 2
                )
                val allMaps = _uiState.value.customDenominationCounts.toMutableMap()
                allMaps["SAR"] = sample
                _uiState.update { it.copy(customDenominationCounts = allMaps, snackbarMessage = "Sample SAR bundle loaded") }
            }
            "AED" -> {
                val sample = mapOf(
                    5.0 to 10,
                    10.0 to 5,
                    20.0 to 5,
                    50.0 to 4,
                    100.0 to 4,
                    500.0 to 2
                )
                val allMaps = _uiState.value.customDenominationCounts.toMutableMap()
                allMaps["AED"] = sample
                _uiState.update { it.copy(customDenominationCounts = allMaps, snackbarMessage = "Sample AED bundle loaded") }
            }
            else -> {
                val sample = mapOf(
                    10.0 to 10,
                    20.0 to 10,
                    50.0 to 5,
                    100.0 to 20,
                    500.0 to 10,
                    1000.0 to 5,
                    5000.0 to 2
                )
                val allMaps = _uiState.value.customDenominationCounts.toMutableMap()
                allMaps[currencyCode] = sample
                _uiState.update { it.copy(customDenominationCounts = allMaps, snackbarMessage = "Sample $currencyCode bundle loaded") }
            }
        }
    }

    fun saveCashTallyToHistory(note: String = "") {
        viewModelScope.launch {
            val state = _uiState.value
            val currCode = state.cashCounterCurrency
            val currInfo = SupportedCurrencies.getByCode(currCode)
            val counts = state.customDenominationCounts[currCode] ?: emptyMap()
            val totalAmount = counts.entries.sumOf { it.key * it.value }
            val usdToPkr = CurrencyRepository.BASELINE_USD_RATES["PKR"] ?: 278.5
            val usdToCurr = CurrencyRepository.BASELINE_USD_RATES[currCode] ?: 1.0
            val rateAgainstPkr = if (currCode == "PKR") 1.0 else usdToPkr / usdToCurr
            val convertedAmount = totalAmount * rateAgainstPkr

            val breakdownText = buildString {
                counts.forEach { (denom, count) ->
                    if (count > 0) {
                        appendLine("${CalculatorEngine.formatNumber(denom, currInfo.defaultDecimals)} × $count = ${CalculatorEngine.formatNumber(denom * count, currInfo.defaultDecimals)} $currCode")
                    }
                }
                appendLine("Grand Total: ${CalculatorEngine.formatCurrency(totalAmount, currCode)}")
                appendLine("Equivalent in PKR: ${CalculatorEngine.formatCurrency(convertedAmount, "PKR")}")
            }

            val record = ConversionRecord(
                direction = "CASH_TALLY_$currCode",
                inputAmount = totalAmount,
                inputFormatted = CalculatorEngine.formatCurrency(totalAmount, currCode),
                outputAmount = convertedAmount,
                outputFormatted = CalculatorEngine.formatCurrency(convertedAmount, "PKR"),
                rateUsed = rateAgainstPkr,
                note = if (note.isNotBlank()) note else "$currCode Cash Tally (${counts.values.sum()} pieces)",
                breakdownSummary = breakdownText,
                isFavorite = false,
                fromCode = currCode,
                toCode = "PKR"
            )

            repository.saveConversion(record)
            _uiState.update {
                it.copy(snackbarMessage = "$currCode cash tally saved to history!")
            }
        }
    }

    // Keypad and Regular Calculator operations
    fun onKeypadPress(key: String) {
        val currentExpr = _uiState.value.inputExpression
        val newExpr = when (key) {
            "C" -> "0"
            "AC" -> "0"
            "DEL", "⌫" -> {
                if (currentExpr.length <= 1 || currentExpr == "0") "0"
                else currentExpr.dropLast(1)
            }
            "=" -> {
                val evaluated = CalculatorEngine.evaluateExpression(currentExpr)
                if (evaluated % 1.0 == 0.0) evaluated.toLong().toString()
                else CalculatorEngine.formatNumber(evaluated, 3).replace(",", "")
            }
            "+", "-", "×", "÷", "%" -> {
                if (currentExpr.endsWith("+") || currentExpr.endsWith("-") ||
                    currentExpr.endsWith("×") || currentExpr.endsWith("÷") || currentExpr.endsWith("%")
                ) {
                    currentExpr.dropLast(1) + key
                } else {
                    currentExpr + key
                }
            }
            "." -> {
                val lastToken = currentExpr.split("+", "-", "×", "÷", "*", "/").lastOrNull() ?: ""
                if (lastToken.contains(".")) currentExpr
                else if (currentExpr == "0") "0."
                else "$currentExpr."
            }
            "00" -> {
                if (currentExpr == "0") "0"
                else currentExpr + "00"
            }
            else -> { // Digits 0-9
                if (currentExpr == "0") key
                else currentExpr + key
            }
        }

        recalculate(newExpr)
    }

    fun setDirectAmount(amount: Double) {
        val expr = if (amount % 1.0 == 0.0) amount.toLong().toString() else amount.toString()
        recalculate(expr)
    }

    fun setInputExpressionDirectly(expr: String) {
        recalculate(expr)
    }

    private fun recalculate(expr: String) {
        val evaluated = CalculatorEngine.evaluateExpression(expr)
        val rateVal = _uiState.value.rate.rate
        val converted = evaluated * rateVal
        val quotes = repository.calculateRemittanceQuotes(evaluated, rateVal)

        _uiState.update {
            it.copy(
                inputExpression = expr,
                parsedInputAmount = evaluated,
                convertedAmount = converted,
                remittanceQuotes = quotes
            )
        }
    }

    fun toggleDirection() {
        swapCurrencies()
    }

    fun selectTimeframe(days: Int) {
        val points = repository.getHistoricalRates(_uiState.value.rate.rate, days)
        _uiState.update {
            it.copy(
                selectedTimeframeDays = days,
                historicalPoints = points
            )
        }
    }

    fun setActiveTab(index: Int) {
        _uiState.update { it.copy(activeTab = index) }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun setCustomRateDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showCustomRateDialog = visible) }
    }

    fun setDenominationSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showDenominationSheet = visible) }
    }

    fun setReceiptSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showReceiptSheet = visible) }
    }

    fun setSaveNoteDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showSaveNoteDialog = visible) }
    }

    fun setFromCurrencyPickerVisible(visible: Boolean) {
        _uiState.update { it.copy(showFromCurrencyPicker = visible) }
    }

    fun setToCurrencyPickerVisible(visible: Boolean) {
        _uiState.update { it.copy(showToCurrencyPicker = visible) }
    }

    fun setCashCurrencyPickerVisible(visible: Boolean) {
        _uiState.update { it.copy(showCashCurrencyPicker = visible) }
    }

    fun applyCustomRate(customRate: Double?, enabled: Boolean) {
        val state = _uiState.value
        repository.setCustomRateForPair(state.fromCurrency.code, state.toCurrency.code, customRate, enabled)
        refreshRatesForCurrentPair()
    }

    fun saveTargetAlert(targetRate: Double, enabled: Boolean) {
        val alert = TargetRateAlert(
            targetRate = targetRate,
            isEnabled = enabled,
            isAbove = targetRate >= _uiState.value.rate.rate
        )
        repository.saveTargetRateAlert(alert)
        _uiState.update {
            it.copy(
                targetAlert = alert,
                snackbarMessage = "Target Rate alert updated for ${CalculatorEngine.formatNumber(targetRate)} ${_uiState.value.toCurrency.code}"
            )
        }
    }

    fun saveCurrentCalculation(note: String = "") {
        viewModelScope.launch {
            val state = _uiState.value
            val inputFormatted = CalculatorEngine.formatCurrency(state.parsedInputAmount, state.fromCurrency.code)
            val outputFormatted = CalculatorEngine.formatCurrency(state.convertedAmount, state.toCurrency.code)

            val record = ConversionRecord(
                direction = "${state.fromCurrency.code}_TO_${state.toCurrency.code}",
                inputAmount = state.parsedInputAmount,
                inputFormatted = inputFormatted,
                outputAmount = state.convertedAmount,
                outputFormatted = outputFormatted,
                rateUsed = state.rate.rate,
                note = note.trim(),
                isFavorite = false,
                fromCode = state.fromCurrency.code,
                toCode = state.toCurrency.code
            )
            repository.saveConversion(record)
            _uiState.update {
                it.copy(
                    showSaveNoteDialog = false,
                    snackbarMessage = "Conversion calculation saved to history"
                )
            }
        }
    }

    fun toggleFavorite(record: ConversionRecord) {
        viewModelScope.launch {
            repository.toggleFavorite(record.id, !record.isFavorite)
        }
    }

    fun deleteRecord(record: ConversionRecord) {
        viewModelScope.launch {
            repository.deleteRecord(record)
            _uiState.update { it.copy(snackbarMessage = "Record deleted") }
        }
    }

    fun clearHistory(keepFavorites: Boolean) {
        viewModelScope.launch {
            repository.clearHistory(keepFavorites)
            _uiState.update {
                it.copy(snackbarMessage = if (keepFavorites) "Non-favorite history cleared" else "All history cleared")
            }
        }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }
}
