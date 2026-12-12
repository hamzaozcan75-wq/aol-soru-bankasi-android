package com.hamzaozcan.aol.ui

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import com.hamzaozcan.aol.R

class CreditFragment : BaseFragment(R.layout.fragment_credit) {

    private companion object {
        const val TOTAL_CREDIT = 192
        const val MAX_PER_TERM = 35
        const val MIN_TERMS = 8
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        header("Kredi Hesaplayıcı", "Mezuniyete ne kadar kaldı?", showBack = true)

        val edtCredit = view.findViewById<EditText>(R.id.edtCredit)
        val edtTerm = view.findViewById<EditText>(R.id.edtTerm)
        edtCredit.setText("")
        edtTerm.setText("")

        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) = update(view, edtCredit, edtTerm)
        }
        edtCredit.addTextChangedListener(watcher)
        edtTerm.addTextChangedListener(watcher)

        update(view, edtCredit, edtTerm)
    }

    private fun update(view: View, edtCredit: EditText, edtTerm: EditText) {
        val credit = edtCredit.text.toString().toIntOrNull()?.coerceIn(0, TOTAL_CREDIT) ?: 0
        val term = edtTerm.text.toString().toIntOrNull()?.coerceIn(0, 20) ?: 0

        val remaining = (TOTAL_CREDIT - credit).coerceAtLeast(0)
        val progress = (credit * 100) / TOTAL_CREDIT

        view.findViewById<TextView>(R.id.txtRemaining).text = remaining.toString()
        view.findViewById<ProgressBar>(R.id.progressCredit).progress = credit

        val creditTerms = if (remaining == 0) 0 else (remaining + MAX_PER_TERM - 1) / MAX_PER_TERM
        val termGap = (MIN_TERMS - term).coerceAtLeast(0)
        val neededTerms = maxOf(creditTerms, termGap)

        val badge = view.findViewById<TextView>(R.id.txtTermsNeeded)
        val status = view.findViewById<TextView>(R.id.txtStatus)

        when {
            remaining == 0 && term >= MIN_TERMS -> {
                badge.text = "MEZUNİYET HAZIR"
                status.text = "192 kredi ve 8 dönem şartını tamamladın. Tebrikler!"
            }

            remaining == 0 -> {
                badge.text = "Tahmini $termGap dönem"
                status.text = "Kredi şartın tamam. Mezuniyet için en az $termGap dönem daha gerekiyor."
            }

            neededTerms == 0 -> {
                badge.text = "MEZUNİYET HAZIR"
                status.text = "Tüm şartları tamamladın."
            }

            else -> {
                badge.text = "Tahmini $neededTerms dönem"
                val creditPart = "Kalan $remaining krediyi dönem başına en fazla $MAX_PER_TERM krediyle en erken $creditTerms dönemde tamamlayabilirsin."
                val termPart = if (termGap > 0) " Ayrıca en az $termGap dönem daha okuman gerekiyor." else ""
                status.text = creditPart + termPart
            }
        }

        if (progress == 0) {
            status.text = "Kredi ve dönem bilgini gir; kalan kredini ve tahmini süreyi hesaplayalım."
            badge.text = "Tahmini ${neededTerms.coerceAtLeast(1)} dönem"
        }
    }
}
