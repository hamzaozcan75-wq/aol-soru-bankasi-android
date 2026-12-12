package com.hamzaozcan.aol.ui

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.hamzaozcan.aol.R
import com.hamzaozcan.aol.data.Course
import com.hamzaozcan.aol.data.Repo

class PracticeSetupFragment : BaseFragment(R.layout.fragment_practice_setup) {

    private var courses: List<Course> = emptyList()
    private var count = 10
    private var term: String? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        header("Alıştırma", "Anında geri bildirimle çalış", showBack = true)

        courses = Repo.selectedCourses(store.selected)
        val emptyCard = view.findViewById<View>(R.id.emptyCard)
        val formArea = view.findViewById<View>(R.id.formArea)
        val start = view.findViewById<Button>(R.id.btnStart)
        val spinner = view.findViewById<Spinner>(R.id.spinnerCourse)

        if (courses.isEmpty()) {
            emptyCard.visibility = View.VISIBLE
            formArea.visibility = View.GONE
            start.isEnabled = false
            start.alpha = 0.5f
            view.findViewById<Button>(R.id.btnGoCourses).setOnClickListener {
                open(CoursesFragment())
            }
            return
        }

        spinner.adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            courses.map { it.name }
        )

        renderTerms(view.findViewById(R.id.termRow))

        val chip10 = view.findViewById<TextView>(R.id.chip10)
        val chip20 = view.findViewById<TextView>(R.id.chip20)
        val chipAll = view.findViewById<TextView>(R.id.chipAll)

        chip10.setOnClickListener { count = 10; styleChips(chip10, chip20, chipAll) }
        chip20.setOnClickListener { count = 20; styleChips(chip10, chip20, chipAll) }
        chipAll.setOnClickListener { count = 0; styleChips(chip10, chip20, chipAll) }
        styleChips(chip10, chip20, chipAll)

        start.setOnClickListener {
            val course = courses.getOrNull(spinner.selectedItemPosition) ?: return@setOnClickListener
            val available = Repo.usableQuestions(course.id)
                .count { term == null || it.term == term }
            val take = if (count == 0) available else minOf(count, available)
            if (take == 0) {
                android.widget.Toast.makeText(requireContext(), "Bu derste kullanılabilir soru yok.", android.widget.Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            open(QuestionFragment.newPractice(course.id, take, term))
        }
    }

    private fun renderTerms(row: LinearLayout) {
        TermChips.render(row, term) { selected ->
            term = selected
            renderTerms(row)
        }
    }

    private fun styleChips(chip10: TextView, chip20: TextView, chipAll: TextView) {
        val views = listOf(chip10, chip20, chipAll)
        val actives = listOf(count == 10, count == 20, count == 0)
        views.forEachIndexed { index, chip ->
            val active = actives[index]
            chip.setBackgroundResource(if (active) R.drawable.bg_chip_on else R.drawable.bg_chip)
            chip.setTextColor(
                ContextCompat.getColor(
                    requireContext(),
                    if (active) R.color.white else R.color.text_soft
                )
            )
        }
    }
}
