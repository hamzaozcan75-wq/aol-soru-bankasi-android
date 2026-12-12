package com.hamzaozcan.aol.ui

import android.graphics.Typeface
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.hamzaozcan.aol.R
import com.hamzaozcan.aol.data.Course
import com.hamzaozcan.aol.data.Repo
import com.hamzaozcan.aol.databinding.FragmentCoursesBinding
import java.util.Locale

class CoursesFragment : BaseFragment<FragmentCoursesBinding>(FragmentCoursesBinding::inflate) {

    private lateinit var adapter: CourseAdapter
    private val selectedIds = LinkedHashSet<String>()
    private var query = ""
    private var category: String? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        header("Derslerim", "Çalışacağın dersleri seç", showBack = true)

        selectedIds.addAll(store.selected)

        adapter = CourseAdapter(emptyList(), selectedIds) { course ->
            if (!selectedIds.add(course.id)) selectedIds.remove(course.id)
            refresh()
        }

        binding.recycler.layoutManager = LinearLayoutManager(requireContext())
        binding.recycler.adapter = adapter

        binding.edtSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                query = s?.toString().orEmpty()
                refresh()
            }

            override fun afterTextChanged(s: Editable?) = Unit
        })

        buildChips()
        binding.btnDone.setOnClickListener {
            store.setSelected(selectedIds)
            back()
        }

        refresh()
    }

    private fun buildChips() {
        val categories = Repo.courses.values.map { it.category }.distinct().sorted()
        addChip("Tümü", null)
        categories.forEach { addChip(it, it) }
    }

    private fun addChip(label: String, value: String?) {
        val chip = TextView(requireContext())
        chip.text = label
        chip.textSize = 13f
        chip.gravity = Gravity.CENTER
        chip.setPadding(dp(14), dp(9), dp(14), dp(9))
        chip.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        params.marginEnd = dp(8)
        chip.layoutParams = params
        chip.setOnClickListener {
            category = value
            styleChips()
            refresh()
        }
        binding.chipRow.addView(chip)
    }

    private fun styleChips() {
        val categories = Repo.courses.values.map { it.category }.distinct().sorted()
        val labels = mutableListOf<String?>(null).apply { addAll(categories) }
        for (i in 0 until binding.chipRow.childCount) {
            val chip = binding.chipRow.getChildAt(i) as TextView
            val value = labels.getOrNull(i)
            val active = value == category
            chip.setBackgroundResource(if (active) R.drawable.bg_chip_on else R.drawable.bg_chip)
            chip.setTextColor(
                ContextCompat.getColor(
                    requireContext(),
                    if (active) R.color.white else R.color.text_soft
                )
            )
        }
    }

    private fun refresh() {
        val needle = query.lowercase(Locale("tr", "TR")).trim()
        val list = Repo.courses.values
            .filter { course ->
                (category == null || course.category == category) &&
                    (needle.isEmpty() || course.name.lowercase(Locale("tr", "TR")).contains(needle))
            }
            .sortedWith(compareBy({ it.category }, { it.level }, { it.name }))

        adapter.submit(list)
        binding.txtCount.text = "${list.size} ders gösteriliyor"

        val selectedCourses = Repo.selectedCourses(selectedIds)
        val questionTotal = selectedCourses.sumOf { it.usableCount }
        binding.txtSelectedSummary.text =
            if (selectedCourses.isEmpty()) "0 ders"
            else "${selectedCourses.size} ders · ${formatNumber(questionTotal)} soru"
    }
}
