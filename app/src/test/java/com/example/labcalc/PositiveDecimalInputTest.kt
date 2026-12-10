package com.example.labcalc

import java.math.BigDecimal
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class PositiveDecimalInputTest {
    @Test
    fun rejectsNumbersWithAmbiguousThousandsSeparators() {
        for ((input, locale) in listOf("1,000" to Locale.US, "1.000" to Locale.GERMANY)) {
            val result = parsePositiveDecimal(input, locale)
            assertNull(result.value)
            assertNotNull(result.error)
        }
    }

    @Test
    fun acceptsDecimalZerosAndUngroupedNumbers() {
        assertEquals(BigDecimal("1.000"), parsePositiveDecimal("1.000", Locale.US).value)
        assertEquals(BigDecimal("1.000"), parsePositiveDecimal("1,000", Locale.GERMANY).value)
        assertEquals(BigDecimal("0.001"), parsePositiveDecimal("0,001", Locale.US).value)
        assertEquals(BigDecimal("1000"), parsePositiveDecimal("1000", Locale.US).value)
    }
}
