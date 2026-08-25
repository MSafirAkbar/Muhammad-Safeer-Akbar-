package com.example.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class ConversionDirection {
    JOD_TO_PKR,
    PKR_TO_JOD
}

data class CurrencyInfo(
    val code: String,
    val name: String,
    val flag: String,
    val symbol: String,
    val country: String,
    val subUnitName: String = "",
    val defaultDecimals: Int = 2
)

object SupportedCurrencies {
    val ALL = listOf(
        CurrencyInfo("JOD", "Jordanian Dinar", "🇯🇴", "د.أ", "Jordan", "1 Dinar = 1,000 Fils", 3),
        CurrencyInfo("PKR", "Pakistani Rupee", "🇵🇰", "₨", "Pakistan", "1 Rupee = 100 Paisa", 2),
        CurrencyInfo("SAR", "Saudi Riyal", "🇸🇦", "﷼", "Saudi Arabia", "1 Riyal = 100 Halalas", 2),
        CurrencyInfo("AED", "UAE Dirham", "🇦🇪", "د.إ", "United Arab Emirates", "1 Dirham = 100 Fils", 2),
        CurrencyInfo("USD", "US Dollar", "🇺🇸", "$", "United States", "1 Dollar = 100 Cents", 2),
        CurrencyInfo("EUR", "Euro", "🇪🇺", "€", "European Union", "1 Euro = 100 Cents", 2),
        CurrencyInfo("GBP", "British Pound", "🇬🇧", "£", "United Kingdom", "1 Pound = 100 Pence", 2),
        CurrencyInfo("QAR", "Qatari Riyal", "🇶🇦", "ر.ق", "Qatar", "1 Riyal = 100 Dirhams", 2),
        CurrencyInfo("KWD", "Kuwaiti Dinar", "🇰🇼", "د.ك", "Kuwait", "1 Dinar = 1,000 Fils", 3),
        CurrencyInfo("OMR", "Omani Rial", "🇴🇲", "ر.ع.", "Oman", "1 Rial = 1,000 Baisa", 3),
        CurrencyInfo("BHD", "Bahraini Dinar", "🇧🇭", ".د.ب", "Bahrain", "1 Dinar = 1,000 Fils", 3),
        CurrencyInfo("CAD", "Canadian Dollar", "🇨🇦", "CA$", "Canada", "1 Dollar = 100 Cents", 2),
        CurrencyInfo("AUD", "Australian Dollar", "🇦🇺", "AU$", "Australia", "1 Dollar = 100 Cents", 2),
        CurrencyInfo("INR", "Indian Rupee", "🇮🇳", "₹", "India", "1 Rupee = 100 Paise", 2),
        CurrencyInfo("BDT", "Bangladeshi Taka", "🇧🇩", "৳", "Bangladesh", "1 Taka = 100 Poisha", 2),
        CurrencyInfo("TRY", "Turkish Lira", "🇹🇷", "₺", "Turkey", "1 Lira = 100 Kuruş", 2),
        CurrencyInfo("MYR", "Malaysian Ringgit", "🇲🇾", "RM", "Malaysia", "1 Ringgit = 100 Sen", 2),
        CurrencyInfo("CNY", "Chinese Yuan", "🇨🇳", "¥", "China", "1 Yuan = 10 Jiao", 2),
        CurrencyInfo("JPY", "Japanese Yen", "🇯🇵", "¥", "Japan", "1 Yen = 100 Sen", 0),
        CurrencyInfo("SGD", "Singapore Dollar", "🇸🇬", "S$", "Singapore", "1 Dollar = 100 Cents", 2),
        CurrencyInfo("CHF", "Swiss Franc", "🇨🇭", "CHF", "Switzerland", "1 Franc = 100 Rappen", 2),
        CurrencyInfo("EGP", "Egyptian Pound", "🇪🇬", "E£", "Egypt", "1 Pound = 100 Piastres", 2),
        CurrencyInfo("THB", "Thai Baht", "🇹🇭", "฿", "Thailand", "1 Baht = 100 Satang", 2),
        CurrencyInfo("ZAR", "South African Rand", "🇿🇦", "R", "South Africa", "1 Rand = 100 Cents", 2)
    )

    fun getByCode(code: String): CurrencyInfo {
        return ALL.find { it.code.equals(code, ignoreCase = true) }
            ?: CurrencyInfo(code, code, "🌐", code, code)
    }
}

data class CurrencyRate(
    val base: String = "JOD",
    val target: String = "PKR",
    val rate: Double = 392.50, // 1 base in target
    val inverseRate: Double = 0.002547, // 1 target in base
    val timestamp: Long = System.currentTimeMillis(),
    val source: String = "Live Market",
    val isCustom: Boolean = false,
    val change24hPercent: Double = 0.15,
    val high24h: Double = 394.20,
    val low24h: Double = 391.80,
    val allRates: Map<String, Double> = emptyMap() // Rates relative to base
)

data class DenominationRow(
    val denomination: Double,
    val count: Int,
    val label: String,
    val subtitle: String,
    val isCoin: Boolean = false
) {
    val total: Double get() = denomination * count
}

data class HistoricalPoint(
    val dateLabel: String,
    val timestamp: Long,
    val rate: Double
)

@Entity(tableName = "conversion_history")
data class ConversionRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val direction: String, // "JOD_TO_PKR", "PKR_TO_JOD", "CASH_TALLY_JOD", "CASH_TALLY_PKR", "CUSTOM_PAIR"
    val inputAmount: Double,
    val inputFormatted: String,
    val outputAmount: Double,
    val outputFormatted: String,
    val rateUsed: Double,
    val note: String = "",
    val isFavorite: Boolean = false,
    val feeAmount: Double = 0.0,
    val providerName: String = "",
    val breakdownSummary: String = "",
    val fromCode: String = "JOD",
    val toCode: String = "PKR"
)

data class RemittanceQuote(
    val providerName: String,
    val providerType: String,
    val fixedFeeJod: Double,
    val percentFee: Double,
    val exchangeRate: Double,
    val speed: String,
    val recipientGetsPkr: Double,
    val totalCostJod: Double,
    val badge: String? = null
)

data class TargetRateAlert(
    val id: String = "jod_pkr_alert",
    val targetRate: Double = 395.0,
    val isAbove: Boolean = true,
    val isEnabled: Boolean = true,
    val createdRate: Double = 392.5
)

