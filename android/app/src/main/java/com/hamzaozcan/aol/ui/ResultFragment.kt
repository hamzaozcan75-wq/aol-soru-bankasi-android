package com.hamzaozcan.aol.ui

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.hamzaozcan.aol.R
import com.hamzaozcan.aol.data.Repo
import com.hamzaozcan.aol.databinding.FragmentResultBinding
import kotlin.math.roundToInt

class ResultFragment : BaseFragment<FragmentResultBinding>(FragmentResultBinding::inflate) {

    companion object {
        const val ARG_MODE = "mode"
        const val ARG_COURSE = "course"
        const val ARG_TITLE = "title"
        const val ARG_IDS = "ids"
        const val ARG_ANSWERS = "answers"
        const val ARG_TIMEOUT = "timeout"
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val args = requireArguments()
        val mode = args.getString(ARG_MODE) ?: QuestionFragment.MODE_PRACTICE
        val courseId = args.getString(ARG_COURSE)
        val title = args.getString(ARG_TITLE)
        val ids = args.getStringArrayList(ARG_IDS).orEmpty()
        val answers = args.getIntArray(ARG_ANSWERS) ?: IntArray(ids.size) { -1 }
        val timeout = args.getBoolean(ARG_TIMEOUT, false)

        val questions = ids.mapNotNull { Repo.question(it) }
        if (questions.isEmpty()) {
            goHome()
            return
        }

        var correct = 0
        var wrong = 0
        var empty = 0
        val review = ArrayList<ReviewItem>(questions.size)
        questions.forEachIndexed { i, question ->
            val chosen = answers.getOrElse(i) { -1 }
            when {
                chosen < 0 -> empty++
                chosen == question.answer -> correct++
                else -> wrong++
            }
            review.add(ReviewItem(i + 1, question, chosen))
        }

        val total = questions.size
        val score = (correct * 100.0 / total).roundToInt()
        val passed = score >= 45
        val course = Repo.course(courseId)

        binding.txtScore.text = score.toString()
        binding.txtCorrect.text = correct.toString()
        binding.txtWrong.text = wrong.toString()
        binding.txtEmpty.text = empty.toString()

        val tag = binding.txtResultTag
        if (timeout) {
            tag.text = "SÜRE BİTTİ"
            tag.setBackgroundResource(R.drawable.bg_tag_amber)
            tag.setTextColor(ContextCompat.getColor(requireContext(), R.color.amber))
        } else if (passed) {
            tag.text = "GEÇTİ"
            tag.setBackgroundResource(R.drawable.bg_tag_green)
            tag.setTextColor(ContextCompat.getColor(requireContext(), R.color.green))
        } else {
            tag.text = "KALDI"
            tag.setBackgroundResource(R.drawable.bg_tag_red)
            tag.setTextColor(ContextCompat.getColor(requireContext(), R.color.red))
        }

        binding.txtResultMessage.text = when {
            timeout && passed -> "Süre doldu ama barajı geçtin!"
            timeout -> "Süre doldu. Tekrar deneyebilirsin."
            passed -> "Tebrikler, dersi geçtin!"
            else -> "Barajın altında kaldın. Tekrar dene."
        }

        val description = when {
            mode == QuestionFragment.MODE_COLLECTION -> title ?: "Tekrar testi"
            course != null -> "${course.name} · " + if (mode == QuestionFragment.MODE_EXAM) "Sınav simülasyonu" else "Alıştırma"
            else -> "Test sonucu"
        }
        binding.txtResultCourse.text = description

        binding.recycler.layoutManager = LinearLayoutManager(requireContext())
        binding.recycler.adapter = ReviewAdapter(review) { item -> showDetail(item) }

        val secondary = binding.btnSecondary
        val needsPractice = total - correct
        if (needsPractice > 0) {
            secondary.visibility = View.VISIBLE
            secondary.text = "Yanlışları Çöz ($needsPractice)"
            secondary.setOnClickListener {
                val practiceIds = questions.filterIndexed { i, q ->
                    answers.getOrElse(i) { -1 } != q.answer
                }.map { it.id }
                open(QuestionFragment.newCollection(practiceIds, 0, "Yanlışların"))
            }
        } else {
            secondary.visibility = View.GONE
        }

        binding.btnHome.setOnClickListener { goHome() }
    }

    private fun showDetail(item: ReviewItem) {
        val question = item.question
        val text = StringBuilder()
        question.options.forEachIndexed { index, option ->
            val letter = 'A' + index
            val mark = when {
                index == question.answer -> "  ✓"
                index == item.chosen -> "  ✗"
                else -> ""
            }
            text.append("$letter) $option$mark\n")
        }
        text.append("\nDoğru cevap: ${'A' + question.answer}\n")
        text.append(
            if (item.chosen < 0) "Senin cevabın: Boş"
            else "Senin cevabın: ${'A' + item.chosen}"
        )

        AlertDialog.Builder(requireContext())
            .setTitle("Soru ${item.number}")
            .setMessage(question.stem + "\n\n" + text)
            .setPositiveButton("Kapat", null)
            .show()
    }
}
