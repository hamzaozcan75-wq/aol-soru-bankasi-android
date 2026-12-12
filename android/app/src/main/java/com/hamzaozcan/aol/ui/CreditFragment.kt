package com.hamzaozcan.aol.ui

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import com.hamzaozcan.aol.data.CreditMath
import com.hamzaozcan.aol.databinding.FragmentCreditBinding

class CreditFragment : BaseFragment<FragmentCreditBinding>(FragmentCreditBinding::inflate) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        header("Kredi Hesaplayıcı", "Mezuniyete ne kadar kaldı?", showBack = true)

        binding.edtCredit.setText("")
        binding.edtTerm.setText("")

        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) = update()
        }
        binding.edtCredit.addTextChangedListener(watcher)
        binding.edtTerm.addTextChangedListener(watcher)

        update()
    }

    private fun update() {
        val credit = binding.edtCredit.text.toString().toIntOrNull() ?: 0
        val term = binding.edtTerm.text.toString().toIntOrNull() ?: 0
        val result = CreditMath.compute(credit, term)

        binding.txtRemaining.text = result.remaining.toString()
        binding.progressCredit.progress = result.progress

        val badge = binding.txtTermsNeeded
        val status = binding.txtStatus

        when {
            result.remaining == 0 && term >= CreditMath.MIN_TERMS -> {
                badge.text = "MEZUNİYET HAZIR"
                status.text = "192 kredi ve 8 dönem şartını tamamladın. Tebrikler!"
            }

            result.remaining == 0 -> {
                badge.text = "Tahmini ${result.termGap} dönem"
                status.text = "Kredi şartın tamam. Mezuniyet için en az ${result.termGap} dönem daha gerekiyor."
            }

            result.neededTerms == 0 -> {
                badge.text = "MEZUNİYET HAZIR"
                status.text = "Tüm şartları tamamladın."
            }

            else -> {
                badge.text = "Tahmini ${result.neededTerms} dönem"
                val creditPart = "Kalan ${result.remaining} krediyi dönem başına en fazla ${CreditMath.MAX_PER_TERM} krediyle en erken ${result.creditTerms} dönemde tamamlayabilirsin."
                val termPart = if (result.termGap > 0) " Ayrıca en az ${result.termGap} dönem daha okuman gerekiyor." else ""
                status.text = creditPart + termPart
            }
        }

        if (result.progress == 0) {
            status.text = "Kredi ve dönem bilgini gir; kalan kredini ve tahmini süreyi hesaplayalım."
            badge.text = "Tahmini ${result.neededTerms.coerceAtLeast(1)} dönem"
        }
    }
}
