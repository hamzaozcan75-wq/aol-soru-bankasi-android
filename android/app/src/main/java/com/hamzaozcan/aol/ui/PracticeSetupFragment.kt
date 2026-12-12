package com.hamzaozcan.aol.ui

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.hamzaozcan.aol.R
import com.hamzaozcan.aol.data.Course
import com.hamzaozcan.aol.data.Repo
import com.hamzaozcan.aol.databinding.FragmentPracticeSetupBinding

class PracticeSetupFragment :
    BaseFragment<FragmentPracticeSetupBinding>(FragmentPracticeSetupBinding::inflate) {

    private var courses: List<Course> = emptyList()
    private var count = 10
    private var term: String? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        header("Alıştırma", "Anında geri bildirimle çalış", showBack = true)

        courses = Repo.selectedCourses(store.selected)

        if (courses.isEmpty()) {
            binding.emptyCard.visibility = View.VISIBLE
            binding.formArea.visibility = View.GONE
            binding.btnStart.isEnabled = false
            binding.btnStart.alpha = 0.5f
            binding.btnGoCourses.setOnClickListener { open(CoursesFragment()) }
            return
        }

        binding.spinnerCourse.adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_dropdown_item,
            courses.map { it.name }
        )

        renderTerms()

        binding.chip10.setOnClickListener { count = 10; styleChips() }
        binding.chip20.setOnClickListener { count = 20; styleChips() }
        binding.chipAll.setOnClickListener { count = 0; styleChips() }
        styleChips()

        binding.btnStart.setOnClickListener {
            val course = courses.getOrNull(binding.spinnerCourse.selectedItemPosition)
                ?: return@setOnClickListener
            val available = Repo.usableQuestions(course.id)
                .count { term == null || it.term == term }
            val take = if (count == 0) available else minOf(count, available)
            if (take == 0) {
                Toast.makeText(requireContext(), "Bu derste kullanılabilir soru yok.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            open(QuestionFragment.newPractice(course.id, take, term))
        }
    }

    private fun renderTerms() {
        TermChips.render(binding.termRow, term) { selected ->
            term = selected
            renderTerms()
        }
    }

    private fun styleChips() {
        val views = listOf(binding.chip10, binding.chip20, binding.chipAll)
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
