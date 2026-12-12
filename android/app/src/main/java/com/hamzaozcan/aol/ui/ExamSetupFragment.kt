package com.hamzaozcan.aol.ui

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import com.hamzaozcan.aol.data.Course
import com.hamzaozcan.aol.data.Repo
import com.hamzaozcan.aol.databinding.FragmentExamSetupBinding

class ExamSetupFragment : BaseFragment<FragmentExamSetupBinding>(FragmentExamSetupBinding::inflate) {

    private var courses: List<Course> = emptyList()
    private var term: String? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        header("Sınav Simülasyonu", "Gerçek sınav koşullarında dene", showBack = true)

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

        binding.btnStart.setOnClickListener {
            val course = courses.getOrNull(binding.spinnerCourse.selectedItemPosition)
                ?: return@setOnClickListener
            val available = Repo.usableQuestions(course.id)
                .count { term == null || it.term == term }
            if (available == 0) {
                Toast.makeText(requireContext(), "Bu derste kullanılabilir soru yok.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            open(QuestionFragment.newExam(course.id, term))
        }
    }

    private fun renderTerms() {
        TermChips.render(binding.termRow, term) { selected ->
            term = selected
            renderTerms()
        }
    }
}
