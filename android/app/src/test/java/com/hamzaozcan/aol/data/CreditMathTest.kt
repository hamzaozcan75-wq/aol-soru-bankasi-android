package com.hamzaozcan.aol.data

import org.junit.Assert.assertEquals
import org.junit.Test

class CreditMathTest {

    @Test
    fun `sıfır kredi ile tüm şartlar açık`() {
        val result = CreditMath.compute(credit = 0, term = 0)

        assertEquals(192, result.remaining)
        assertEquals(0, result.progress)
        // 192 / 35 -> tavan 6 dönem
        assertEquals(6, result.creditTerms)
        assertEquals(8, result.termGap)
        assertEquals(8, result.neededTerms)
    }

    @Test
    fun `tüm krediler ve dönemler tamamlanmışsa mezuniyet hazır`() {
        val result = CreditMath.compute(credit = 192, term = 8)

        assertEquals(0, result.remaining)
        assertEquals(100, result.progress)
        assertEquals(0, result.creditTerms)
        assertEquals(0, result.termGap)
        assertEquals(0, result.neededTerms)
    }

    @Test
    fun `kredi tamam ama dönem şartı eksik`() {
        val result = CreditMath.compute(credit = 192, term = 5)

        assertEquals(0, result.remaining)
        assertEquals(100, result.progress)
        assertEquals(0, result.creditTerms)
        assertEquals(3, result.termGap)
        assertEquals(3, result.neededTerms)
    }

    @Test
    fun `tavan hesabı kalan krediyi yukarı yuvarlar`() {
        // 1 kredi bile kalsa 1 dönem gerekir; 36 kredi 2 dönem sürer.
        assertEquals(1, CreditMath.compute(191, 8).creditTerms)
        assertEquals(2, CreditMath.compute(156, 8).creditTerms)
        // Dönem şartı baskın olduğunda neededTerms dönem tarafından gelir.
        assertEquals(5, CreditMath.compute(156, 3).neededTerms)
    }

    @Test
    fun `girişler güvenli aralığa sıkıştırılır`() {
        // Negatif ve aşırı değerler taşmaya yol açmamalı.
        val low = CreditMath.compute(credit = -50, term = -3)
        assertEquals(192, low.remaining)
        assertEquals(0, low.progress)
        assertEquals(8, low.neededTerms)

        val high = CreditMath.compute(credit = 500, term = 99)
        assertEquals(0, high.remaining)
        assertEquals(100, high.progress)
        assertEquals(0, high.neededTerms)
    }
}
