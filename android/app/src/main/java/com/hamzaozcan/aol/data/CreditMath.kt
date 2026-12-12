package com.hamzaozcan.aol.data

/**
 * AÖL mezuniyet kredi hesaplarının saf matematiği.
 * UI'dan bağımsız olduğu için birim testlerle doğrulanır; CreditFragment metinleri buna dayanır.
 */
object CreditMath {

    const val TOTAL_CREDIT = 192
    const val MAX_PER_TERM = 35
    const val MIN_TERMS = 8

    data class Result(
        /** Kalan kredi (0 ise kredi şartı tamam). */
        val remaining: Int,
        /** Tamamlanan kredi yüzdesi (0-100). */
        val progress: Int,
        /** Kredi bitirmek için gereken minimum dönem sayısı. */
        val creditTerms: Int,
        /** 8 dönem şartına kalan dönem sayısı. */
        val termGap: Int,
        /** İkisinin büyüğü: tahmini mezuniyet dönem sayısı. */
        val neededTerms: Int
    )

    fun compute(credit: Int, term: Int): Result {
        val safeCredit = credit.coerceIn(0, TOTAL_CREDIT)
        val safeTerm = term.coerceIn(0, 20)

        val remaining = (TOTAL_CREDIT - safeCredit).coerceAtLeast(0)
        val progress = (safeCredit * 100) / TOTAL_CREDIT
        val creditTerms = if (remaining == 0) 0 else (remaining + MAX_PER_TERM - 1) / MAX_PER_TERM
        val termGap = (MIN_TERMS - safeTerm).coerceAtLeast(0)

        return Result(
            remaining = remaining,
            progress = progress,
            creditTerms = creditTerms,
            termGap = termGap,
            neededTerms = maxOf(creditTerms, termGap)
        )
    }
}
