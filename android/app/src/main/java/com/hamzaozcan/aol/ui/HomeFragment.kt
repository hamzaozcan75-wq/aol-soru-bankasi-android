package com.hamzaozcan.aol.ui

import android.os.Bundle
import android.view.View
import com.hamzaozcan.aol.data.Repo
import com.hamzaozcan.aol.databinding.FragmentHomeBinding

class HomeFragment : BaseFragment<FragmentHomeBinding>(FragmentHomeBinding::inflate) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.txtHeroQuestions.text = formatNumber(Repo.meta.totalQuestions)
        binding.txtHeroCourses.text = Repo.meta.totalCourses.toString()

        binding.cardPractice.setOnClickListener { open(PracticeSetupFragment()) }
        binding.cardExam.setOnClickListener { open(ExamSetupFragment()) }
        binding.cardCourses.setOnClickListener { open(CoursesFragment()) }
        binding.cardWrong.setOnClickListener {
            open(CollectionFragment.newInstance(CollectionFragment.TAB_WRONG))
        }
        binding.cardFavorites.setOnClickListener {
            open(CollectionFragment.newInstance(CollectionFragment.TAB_FAVORITES))
        }
        binding.cardCredit.setOnClickListener { open(CreditFragment()) }
        binding.cardAbout.setOnClickListener { open(AboutFragment()) }
    }

    override fun onResume() {
        super.onResume()
        if (view == null) return

        val selectedCount = store.selected.size
        binding.txtSelectedCourses.text =
            if (selectedCount == 0) "Ders seç" else "$selectedCount ders seçili"

        binding.txtWrongCard.text = "${store.wrong.size} soru"
        binding.txtFavCard.text = "${store.favorites.size} soru"

        binding.txtSolvedStat.text = formatNumber(store.answered)
        binding.txtAccuracyStat.text = "%${store.accuracy()}"
        binding.txtWrongStat.text = store.wrong.size.toString()
        binding.progressAccuracy.progress = store.accuracy()
    }
}
