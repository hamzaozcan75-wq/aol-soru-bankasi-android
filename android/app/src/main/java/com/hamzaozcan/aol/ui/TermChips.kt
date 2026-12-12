package com.hamzaozcan.aol.ui

import android.graphics.Typeface
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.hamzaozcan.aol.R
import com.hamzaozcan.aol.data.Repo

/** Dönem filtresi çipleri: "Tümü" + veri bankasındaki dönemler. */
object TermChips {

    fun render(row: LinearLayout, selected: String?, onSelect: (String?) -> Unit) {
        row.removeAllViews()

        val items = ArrayList<Pair<String?, String>>()
        items.add(null to "Tümü")
        Repo.meta.terms.forEach { items.add(it.id to it.short) }

        items.forEach { (id, label) ->
            val chip = TextView(row.context)
            chip.text = label
            chip.textSize = 13f
            chip.gravity = Gravity.CENTER
            chip.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            chip.setPadding(dp(row, 14), dp(row, 9), dp(row, 14), dp(row, 9))

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.marginEnd = dp(row, 8)
            chip.layoutParams = params

            val active = id == selected
            chip.setBackgroundResource(if (active) R.drawable.bg_chip_on else R.drawable.bg_chip)
            chip.setTextColor(
                ContextCompat.getColor(
                    row.context,
                    if (active) R.color.white else R.color.text_soft
                )
            )
            chip.setOnClickListener { onSelect(id) }
            row.addView(chip)
        }
    }

    private fun dp(view: LinearLayout, value: Int): Int =
        (value * view.resources.displayMetrics.density).toInt()
}
