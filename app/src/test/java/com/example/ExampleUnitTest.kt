package com.example

import com.example.model.ConversionDirection
import com.example.util.CalculatorEngine
import org.junit.Assert.assertEquals
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun testCashDenominationMultiplication() {
        val d005 = 0.05 * 1
        val d010 = 0.10 * 1
        val d50 = 50.0 * 2

        assertEquals(0.05, d005, 0.001)
        assertEquals(0.10, d010, 0.001)
        assertEquals(100.0, d50, 0.001)

        val grandTotal = d005 + d010 + d50
        assertEquals(100.15, grandTotal, 0.001)
    }

    @Test
    fun testConversionCalculation() {
        val rate = 392.50
        val jodAmount = 100.0
        val converted = CalculatorEngine.calculateConversion(jodAmount, ConversionDirection.JOD_TO_PKR, rate)
        assertEquals(39250.0, converted, 0.01)

        val inverseConverted = CalculatorEngine.calculateConversion(39250.0, ConversionDirection.PKR_TO_JOD, rate)
        assertEquals(100.0, inverseConverted, 0.01)
    }

    @Test
    fun testExpressionEvaluation() {
        assertEquals(150.0, CalculatorEngine.evaluateExpression("100+50"), 0.01)
        assertEquals(200.0, CalculatorEngine.evaluateExpression("50×4"), 0.01)
        assertEquals(25.0, CalculatorEngine.evaluateExpression("100÷4"), 0.01)
    }
}
