package com.hamzaozcan.aol.ui

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Spinner
import com.hamzaozcan.aol.R
import com.hamzaozcan.aol.data.Course
import com.hamzaozcan.aol.data.Repo

class ExamSetupFragment : BaseFragment(R.layout.fragment_exam_setup) {

    private var courses: List<Course> = emptyList()
    private var term: String? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        header("Sınav Simülasyonu", "Gerçek sınav koşullarında dene", showBack = true)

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

        start.setOnClickListener {
            val course = courses.getOrNull(spinner.selectedItemPosition) ?: return@setOnClickListener
            val available = Repo.usableQuestions(course.id)
                .count { term == null || it.term == term }
            if (available == 0) {
                android.widget.Toast.makeText(requireContext(), "Bu derste kullanılabilir soru yok.", android.widget.Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            open(QuestionFragment.newExam(course.id, term))
        }
    }

    private fun renderTerms(row: LinearLayout) {
        TermChips.render(row, term) { selected ->
            term = selected
            renderTerms(row)
        }
    }
}
