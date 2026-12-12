package com.hamzaozcan.aol.ui

import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import com.hamzaozcan.aol.R
import com.hamzaozcan.aol.data.Repo

class HomeFragment : BaseFragment(R.layout.fragment_home) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<TextView>(R.id.txtHeroQuestions).text =
            formatNumber(Repo.meta.totalQuestions)
        view.findViewById<TextView>(R.id.txtHeroCourses).text =
            Repo.meta.totalCourses.toString()

        view.findViewById<View>(R.id.cardPractice).setOnClickListener {
            open(PracticeSetupFragment())
        }
        view.findViewById<View>(R.id.cardExam).setOnClickListener {
            open(ExamSetupFragment())
        }
        view.findViewById<View>(R.id.cardCourses).setOnClickListener {
            open(CoursesFragment())
        }
        view.findViewById<View>(R.id.cardWrong).setOnClickListener {
            open(CollectionFragment.newInstance(CollectionFragment.TAB_WRONG))
        }
        view.findViewById<View>(R.id.cardFavorites).setOnClickListener {
            open(CollectionFragment.newInstance(CollectionFragment.TAB_FAVORITES))
        }
        view.findViewById<View>(R.id.cardCredit).setOnClickListener {
            open(CreditFragment())
        }
        view.findViewById<View>(R.id.cardAbout).setOnClickListener {
            open(AboutFragment())
        }
    }

    override fun onResume() {
        super.onResume()
        val view = view ?: return

        val selectedCount = store.selected.size
        view.findViewById<TextView>(R.id.txtSelectedCourses).text =
            if (selectedCount == 0) "Ders seç" else "$selectedCount ders seçili"

        view.findViewById<TextView>(R.id.txtWrongCard).text =
            "${store.wrong.size} soru"
        view.findViewById<TextView>(R.id.txtFavCard).text =
            "${store.favorites.size} soru"

        view.findViewById<TextView>(R.id.txtSolvedStat).text =
            formatNumber(store.answered)
        view.findViewById<TextView>(R.id.txtAccuracyStat).text =
            "%${store.accuracy()}"
        view.findViewById<TextView>(R.id.txtWrongStat).text =
            store.wrong.size.toString()
        view.findViewById<ProgressBar>(R.id.progressAccuracy).progress =
            store.accuracy()
    }
}
