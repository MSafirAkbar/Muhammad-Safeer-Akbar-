package com.example.util

import com.example.model.ConversionDirection
import com.example.model.DenominationRow
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

object CalculatorEngine {

    val JOD_DENOMINATIONS = listOf(
        DenominationRow(0.05, 0, "0.05 JD", "5 Piastres / 50 Fils (Coin)", isCoin = true),
        DenominationRow(0.10, 0, "0.10 JD", "10 Piastres / 100 Fils (Coin)", isCoin = true),
        DenominationRow(0.25, 0, "0.25 JD", "¼ Dinar Coin (250 Fils)", isCoin = true),
        DenominationRow(0.50, 0, "0.50 JD", "½ Dinar Coin (500 Fils)", isCoin = true),
        DenominationRow(1.00, 0, "1.00 JD", "1 Dinar Banknote", isCoin = false),
        DenominationRow(5.00, 0, "5.00 JD", "5 Dinars Banknote", isCoin = false),
        DenominationRow(10.00, 0, "10.00 JD", "10 Dinars Banknote", isCoin = false),
        DenominationRow(20.00, 0, "20.00 JD", "20 Dinars Banknote", isCoin = false),
        DenominationRow(50.00, 0, "50.00 JD", "50 Dinars Banknote", isCoin = false)
    )

    val PKR_DENOMINATIONS = listOf(
        DenominationRow(10.0, 0, "₨ 10", "10 Rupees Note", isCoin = false),
        DenominationRow(20.0, 0, "₨ 20", "20 Rupees Note", isCoin = false),
        DenominationRow(50.0, 0, "₨ 50", "50 Rupees Note", isCoin = false),
        DenominationRow(75.0, 0, "₨ 75", "75 Commemorative Note", isCoin = false),
        DenominationRow(100.0, 0, "₨ 100", "100 Rupees Note", isCoin = false),
        DenominationRow(500.0, 0, "₨ 500", "500 Rupees Note", isCoin = false),
        DenominationRow(1000.0, 0, "₨ 1,000", "1,000 Rupees Note", isCoin = false),
        DenominationRow(5000.0, 0, "₨ 5,000", "5,000 Rupees Note", isCoin = false)
    )

    val SAR_DENOMINATIONS = listOf(
        DenominationRow(1.0, 0, "1 SAR", "1 Riyal Coin / Note", isCoin = true),
        DenominationRow(5.0, 0, "5 SAR", "5 Riyals Banknote", isCoin = false),
        DenominationRow(10.0, 0, "10 SAR", "10 Riyals Banknote", isCoin = false),
        DenominationRow(20.0, 0, "20 SAR", "20 Riyals Banknote", isCoin = false),
        DenominationRow(50.0, 0, "50 SAR", "50 Riyals Banknote", isCoin = false),
        DenominationRow(100.0, 0, "100 SAR", "100 Riyals Banknote", isCoin = false),
        DenominationRow(200.0, 0, "200 SAR", "200 Riyals Banknote", isCoin = false),
        DenominationRow(500.0, 0, "500 SAR", "500 Riyals Banknote", isCoin = false)
    )

    val AED_DENOMINATIONS = listOf(
        DenominationRow(5.0, 0, "5 AED", "5 Dirhams Banknote", isCoin = false),
        DenominationRow(10.0, 0, "10 AED", "10 Dirhams Banknote", isCoin = false),
        DenominationRow(20.0, 0, "20 AED", "20 Dirhams Banknote", isCoin = false),
        DenominationRow(50.0, 0, "50 AED", "50 Dirhams Banknote", isCoin = false),
        DenominationRow(100.0, 0, "100 AED", "100 Dirhams Banknote", isCoin = false),
        DenominationRow(200.0, 0, "200 AED", "200 Dirhams Banknote", isCoin = false),
        DenominationRow(500.0, 0, "500 AED", "500 Dirhams Banknote", isCoin = false),
        DenominationRow(1000.0, 0, "1000 AED", "1,000 Dirhams Banknote", isCoin = false)
    )

    val USD_DENOMINATIONS = listOf(
        DenominationRow(1.0, 0, "$1", "1 Dollar Bill", isCoin = false),
        DenominationRow(2.0, 0, "$2", "2 Dollars Bill", isCoin = false),
        DenominationRow(5.0, 0, "$5", "5 Dollars Bill", isCoin = false),
        DenominationRow(10.0, 0, "$10", "10 Dollars Bill", isCoin = false),
        DenominationRow(20.0, 0, "$20", "20 Dollars Bill", isCoin = false),
        DenominationRow(50.0, 0, "$50", "50 Dollars Bill", isCoin = false),
        DenominationRow(100.0, 0, "$100", "100 Dollars Bill", isCoin = false)
    )

    val EUR_DENOMINATIONS = listOf(
        DenominationRow(5.0, 0, "€5", "5 Euros Note", isCoin = false),
        DenominationRow(10.0, 0, "€10", "10 Euros Note", isCoin = false),
        DenominationRow(20.0, 0, "€20", "20 Euros Note", isCoin = false),
        DenominationRow(50.0, 0, "€50", "50 Euros Note", isCoin = false),
        DenominationRow(100.0, 0, "€100", "100 Euros Note", isCoin = false),
        DenominationRow(200.0, 0, "€200", "200 Euros Note", isCoin = false),
        DenominationRow(500.0, 0, "€500", "500 Euros Note", isCoin = false)
    )

    val GBP_DENOMINATIONS = listOf(
        DenominationRow(5.0, 0, "£5", "5 Pounds Note", isCoin = false),
        DenominationRow(10.0, 0, "£10", "10 Pounds Note", isCoin = false),
        DenominationRow(20.0, 0, "£20", "20 Pounds Note", isCoin = false),
        DenominationRow(50.0, 0, "£50", "50 Pounds Note", isCoin = false)
    )

    val QAR_DENOMINATIONS = listOf(
        DenominationRow(1.0, 0, "1 QAR", "1 Qatari Riyal Note", isCoin = false),
        DenominationRow(5.0, 0, "5 QAR", "5 Qatari Riyals Note", isCoin = false),
        DenominationRow(10.0, 0, "10 QAR", "10 Qatari Riyals Note", isCoin = false),
        DenominationRow(50.0, 0, "50 QAR", "50 Qatari Riyals Note", isCoin = false),
        DenominationRow(100.0, 0, "100 QAR", "100 Qatari Riyals Note", isCoin = false),
        DenominationRow(200.0, 0, "200 QAR", "200 Qatari Riyals Note", isCoin = false),
        DenominationRow(500.0, 0, "500 QAR", "500 Qatari Riyals Note", isCoin = false)
    )

    val KWD_DENOMINATIONS = listOf(
        DenominationRow(0.25, 0, "¼ KWD", "¼ Kuwaiti Dinar Note", isCoin = false),
        DenominationRow(0.50, 0, "½ KWD", "½ Kuwaiti Dinar Note", isCoin = false),
        DenominationRow(1.00, 0, "1 KWD", "1 Kuwaiti Dinar Note", isCoin = false),
        DenominationRow(5.00, 0, "5 KWD", "5 Kuwaiti Dinars Note", isCoin = false),
        DenominationRow(10.00, 0, "10 KWD", "10 Kuwaiti Dinars Note", isCoin = false),
        DenominationRow(20.00, 0, "20 KWD", "20 Kuwaiti Dinars Note", isCoin = false)
    )

    val OMR_DENOMINATIONS = listOf(
        DenominationRow(0.10, 0, "100 Baisa", "100 Baisa Note", isCoin = false),
        DenominationRow(0.50, 0, "½ OMR", "½ Omani Rial Note", isCoin = false),
        DenominationRow(1.00, 0, "1 OMR", "1 Omani Rial Note", isCoin = false),
        DenominationRow(5.00, 0, "5 OMR", "5 Omani Rials Note", isCoin = false),
        DenominationRow(10.00, 0, "10 OMR", "10 Omani Rials Note", isCoin = false),
        DenominationRow(20.00, 0, "20 OMR", "20 Omani Rials Note", isCoin = false),
        DenominationRow(50.00, 0, "50 OMR", "50 Omani Rials Note", isCoin = false)
    )

    fun getDenominationsForCurrency(currencyCode: String): List<DenominationRow> {
        return when (currencyCode.uppercase()) {
            "JOD" -> JOD_DENOMINATIONS
            "PKR" -> PKR_DENOMINATIONS
            "SAR" -> SAR_DENOMINATIONS
            "AED" -> AED_DENOMINATIONS
            "USD" -> USD_DENOMINATIONS
            "EUR" -> EUR_DENOMINATIONS
            "GBP" -> GBP_DENOMINATIONS
            "QAR" -> QAR_DENOMINATIONS
            "KWD" -> KWD_DENOMINATIONS
            "OMR" -> OMR_DENOMINATIONS
            else -> JOD_DENOMINATIONS
        }
    }

    val JOD_TALLY_DENOMINATIONS get() = JOD_DENOMINATIONS
    val PKR_TALLY_DENOMINATIONS get() = PKR_DENOMINATIONS

    fun formatCurrency(value: Double, code: String): String {
        return when (code.uppercase()) {
            "JOD", "KWD", "OMR", "BHD" -> "${formatNumber(value, 3)} $code"
            "PKR" -> "PKR ${formatNumber(value, 2)}"
            "INR" -> "₹ ${formatNumber(value, 2)}"
            "USD" -> "$${formatNumber(value, 2)}"
            "EUR" -> "€${formatNumber(value, 2)}"
            "GBP" -> "£${formatNumber(value, 2)}"
            "SAR" -> "${formatNumber(value, 2)} SAR"
            "AED" -> "${formatNumber(value, 2)} AED"
            "JPY" -> "¥${formatNumber(value, 0)}"
            else -> "${formatNumber(value, 2)} $code"
        }
    }

    fun formatNumber(value: Double, decimals: Int = 2): String {
        val symbols = DecimalFormatSymbols(Locale.US)
        val pattern = when (decimals) {
            0 -> "#,##0"
            3 -> "#,##0.000"
            else -> "#,##0.00"
        }
        val formatter = DecimalFormat(pattern, symbols)
        return formatter.format(value)
    }

    fun formatJod(value: Double): String {
        return "${formatNumber(value, 3)} JOD"
    }

    fun formatPkr(value: Double): String {
        return "PKR ${formatNumber(value, 2)}"
    }

    fun convert(amount: Double, exchangeRate: Double, direction: ConversionDirection): Double {
        return calculateConversion(amount, direction, exchangeRate)
    }

    fun calculateConversion(
        amount: Double,
        direction: ConversionDirection,
        exchangeRate: Double
    ): Double {
        if (exchangeRate <= 0.0) return 0.0
        return when (direction) {
            ConversionDirection.JOD_TO_PKR -> amount * exchangeRate
            ConversionDirection.PKR_TO_JOD -> amount / exchangeRate
        }
    }

    fun evaluateExpression(expr: String): Double {
        val cleaned = expr.replace(",", "").trim()
        if (cleaned.isEmpty()) return 0.0

        try {
            if (!cleaned.contains("+") && !cleaned.contains("-") && !cleaned.contains("×") && !cleaned.contains("*") && !cleaned.contains("÷") && !cleaned.contains("/") && !cleaned.contains("%")) {
                return cleaned.toDoubleOrNull() ?: 0.0
            }

            var current = ""
            val tokens = mutableListOf<String>()
            for (char in cleaned) {
                if (char == '+' || char == '-' || char == '×' || char == '*' || char == '÷' || char == '/' || char == '%') {
                    if (current.isNotEmpty()) {
                        tokens.add(current)
                        current = ""
                    }
                    tokens.add(char.toString())
                } else if (char.isDigit() || char == '.') {
                    current += char
                }
            }
            if (current.isNotEmpty()) {
                tokens.add(current)
            }

            if (tokens.isEmpty()) return 0.0

            // 1st pass: multiply, divide, percent
            val intermediate = mutableListOf<String>()
            var i = 0
            while (i < tokens.size) {
                val token = tokens[i]
                if (token == "×" || token == "*" || token == "÷" || token == "/" || token == "%") {
                    val prev = intermediate.removeAt(intermediate.size - 1).toDoubleOrNull() ?: 0.0
                    val next = if (i + 1 < tokens.size) tokens[i + 1].toDoubleOrNull() ?: 1.0 else 1.0
                    val result = when (token) {
                        "×", "*" -> prev * next
                        "÷", "/" -> if (next != 0.0) prev / next else 0.0
                        "%" -> (prev * next) / 100.0
                        else -> 0.0
                    }
                    intermediate.add(result.toString())
                    i += 2
                } else {
                    intermediate.add(token)
                    i++
                }
            }

            // 2nd pass: add and subtract
            var total = intermediate[0].toDoubleOrNull() ?: 0.0
            var j = 1
            while (j < intermediate.size) {
                val op = intermediate[j]
                val next = if (j + 1 < intermediate.size) intermediate[j + 1].toDoubleOrNull() ?: 0.0 else 0.0
                if (op == "+") {
                    total += next
                } else if (op == "-") {
                    total -= next
                }
                j += 2
            }

            return total
        } catch (e: Exception) {
            return 0.0
        }
    }

    fun getJodDenominations(amount: Double): List<DenominationBreakdownItem> {
        val notes = listOf(
            50.0 to "50 JD Banknote",
            20.0 to "20 JD Banknote",
            10.0 to "10 JD Banknote",
            5.0 to "5 JD Banknote",
            1.0 to "1 JD Banknote",
            0.50 to "½ Dinar Coin",
            0.25 to "¼ Dinar Coin",
            0.10 to "10 Piastres Coin",
            0.05 to "5 Piastres Coin"
        )

        var remaining = Math.round(amount * 1000.0) / 1000.0
        val result = mutableListOf<DenominationBreakdownItem>()

        for ((denom, label) in notes) {
            val denomScaled = Math.round(denom * 1000.0)
            val remainingScaled = Math.round(remaining * 1000.0)

            if (remainingScaled >= denomScaled) {
                val count = (remainingScaled / denomScaled).toInt()
                remaining = (remainingScaled % denomScaled) / 1000.0
                result.add(DenominationBreakdownItem(denom, count, label, denom * count))
            }
        }
        return result
    }

    fun getPkrDenominations(amount: Double): List<DenominationBreakdownItem> {
        val notes = listOf(
            5000.0 to "₨ 5,000 Note",
            1000.0 to "₨ 1,000 Note",
            500.0 to "₨ 500 Note",
            100.0 to "₨ 100 Note",
            50.0 to "₨ 50 Note",
            20.0 to "₨ 20 Note",
            10.0 to "₨ 10 Note"
        )

        var remaining = amount
        val result = mutableListOf<DenominationBreakdownItem>()

        for ((denom, label) in notes) {
            if (remaining >= denom) {
                val count = (remaining / denom).toInt()
                remaining %= denom
                result.add(DenominationBreakdownItem(denom, count, label, denom * count))
            }
        }
        return result
    }

    fun amountInWordsUrduStyle(amount: Double): String {
        val rounded = amount.toLong()
        if (rounded <= 0) return "Zero"

        val crore = rounded / 10_000_000
        val lakh = (rounded % 10_000_000) / 100_000
        val thousand = (rounded % 100_000) / 1_000
        val remainder = rounded % 1_000

        val parts = mutableListOf<String>()
        if (crore > 0) parts.add("$crore Crore")
        if (lakh > 0) parts.add("$lakh Lakh")
        if (thousand > 0) parts.add("$thousand Thousand")
        if (remainder > 0) parts.add("$remainder")

        return parts.joinToString(" ")
    }
}

data class DenominationBreakdownItem(
    val denomination: Double,
    val count: Int,
    val label: String,
    val total: Double
)
