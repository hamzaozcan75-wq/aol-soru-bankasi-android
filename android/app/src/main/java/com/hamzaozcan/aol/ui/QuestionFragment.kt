package com.hamzaozcan.aol.ui

import android.os.Bundle
import android.os.CountDownTimer
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.hamzaozcan.aol.R
import com.hamzaozcan.aol.data.Question
import com.hamzaozcan.aol.data.Repo
import com.hamzaozcan.aol.databinding.FragmentQuestionBinding
import com.hamzaozcan.aol.databinding.ItemOptionBinding

class QuestionFragment : BaseFragment<FragmentQuestionBinding>(FragmentQuestionBinding::inflate) {

    companion object {
        const val MODE_PRACTICE = "practice"
        const val MODE_EXAM = "exam"
        const val MODE_COLLECTION = "collection"

        private const val ARG_MODE = "mode"
        private const val ARG_COURSE = "course"
        private const val ARG_IDS = "ids"
        private const val ARG_START = "start"
        private const val ARG_COUNT = "count"
        private const val ARG_TITLE = "title"
        private const val ARG_TERM = "term"

        fun newPractice(courseId: String, count: Int, term: String? = null) = QuestionFragment().apply {
            arguments = Bundle().apply {
                putString(ARG_MODE, MODE_PRACTICE)
                putString(ARG_COURSE, courseId)
                putInt(ARG_COUNT, count)
                putString(ARG_TERM, term)
            }
        }

        fun newExam(courseId: String, term: String? = null) = QuestionFragment().apply {
            arguments = Bundle().apply {
                putString(ARG_MODE, MODE_EXAM)
                putString(ARG_COURSE, courseId)
                putInt(ARG_COUNT, 20)
                putString(ARG_TERM, term)
            }
        }

        fun newCollection(ids: List<String>, start: Int = 0, title: String? = null) = QuestionFragment().apply {
            arguments = Bundle().apply {
                putString(ARG_MODE, MODE_COLLECTION)
                putStringArrayList(ARG_IDS, ArrayList(ids))
                putInt(ARG_START, start)
                putString(ARG_TITLE, title)
            }
        }
    }

    private var mode = MODE_PRACTICE
    private var courseId: String? = null
    private var sessionTitle: String? = null
    private var term: String? = null
    private var questions: List<Question> = emptyList()
    private lateinit var answers: IntArray
    private var index = 0
    private var finished = false
    private var timer: CountDownTimer? = null

    private val immediate: Boolean get() = mode != MODE_EXAM

    // Header içindeki favori ve sayaç; view_header ortak olduğu için kök üzerinden alınır.
    private val headerAction: ImageButton get() = binding.root.findViewById(R.id.btnAction)
    private val headerTimer: TextView get() = binding.root.findViewById(R.id.txtTimer)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val args = requireArguments()
        mode = args.getString(ARG_MODE) ?: MODE_PRACTICE
        courseId = args.getString(ARG_COURSE)
        sessionTitle = args.getString(ARG_TITLE)
        term = args.getString(ARG_TERM)

        questions = buildQuestions(args)
        if (questions.isEmpty()) {
            Toast.makeText(requireContext(), "Soru bulunamadı.", Toast.LENGTH_SHORT).show()
            back()
            return
        }
        answers = IntArray(questions.size) { -1 }
        index = args.getInt(ARG_START, 0).coerceIn(0, questions.size - 1)

        val course = Repo.course(courseId)
        val title = when {
            mode == MODE_COLLECTION -> sessionTitle ?: "Tekrar"
            course != null -> course.name
            else -> "Soru"
        }
        val termLabel = term?.let { Repo.termName(it) }
        val subtitle = when (mode) {
            MODE_EXAM -> buildString {
                append("${questions.size} soru · 25 dakika · 45 baraj")
                if (termLabel != null) append(" · $termLabel")
            }

            MODE_COLLECTION -> "${questions.size} soru"
            else -> buildString {
                append("Alıştırma · ${questions.size} soru")
                if (termLabel != null) append(" · $termLabel")
            }
        }
        header(title, subtitle, showBack = true, timer = mode == MODE_EXAM, favorite = true)

        binding.progress.max = questions.size
        binding.btnPrev.setOnClickListener {
            if (index > 0) {
                index--
                render()
            }
        }
        binding.btnNext.setOnClickListener {
            if (index == questions.lastIndex) finishSession(false)
            else {
                index++
                render()
            }
        }
        headerAction.setOnClickListener {
            val question = questions[index]
            val added = store.toggleFavorite(question.id)
            styleFavorite(added)
            Toast.makeText(
                requireContext(),
                if (added) "Favorilere eklendi" else "Favorilerden çıkarıldı",
                Toast.LENGTH_SHORT
            ).show()
        }

        if (mode == MODE_EXAM) startTimer()
        render()
    }

    private fun buildQuestions(args: Bundle): List<Question> {
        return when (mode) {
            MODE_COLLECTION -> {
                val ids = args.getStringArrayList(ARG_IDS).orEmpty()
                ids.mapNotNull { Repo.question(it) }
            }

            else -> {
                val selectedTerm = args.getString(ARG_TERM)
                val pool = Repo.usableQuestions(courseId.orEmpty())
                    .filter { selectedTerm == null || it.term == selectedTerm }
                    .shuffled()
                val count = args.getInt(ARG_COUNT, 20)
                if (count <= 0) pool else pool.take(count)
            }
        }
    }

    private fun startTimer() {
        timer?.cancel()
        timer = object : CountDownTimer(25 * 60 * 1000L, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                val totalSeconds = millisUntilFinished / 1000
                headerTimer.text = String.format(
                    java.util.Locale.US, "%02d:%02d",
                    totalSeconds / 60, totalSeconds % 60
                )
                if (totalSeconds <= 60) {
                    headerTimer.setTextColor(ContextCompat.getColor(requireContext(), R.color.amber_bright))
                }
            }

            override fun onFinish() {
                headerTimer.text = "00:00"
                finishSession(true)
            }
        }.start()
    }

    private fun render() {
        val question = questions[index]
        val chosen = answers[index]

        binding.txtProgress.text = "Soru ${index + 1} / ${questions.size}"
        binding.progress.progress = index + 1
        binding.txtTermTag.text = Repo.termName(question.term)
        binding.txtStem.text = question.stem
        binding.btnPrev.visibility = if (index > 0) View.VISIBLE else View.GONE
        binding.btnNext.text = when {
            index != questions.lastIndex -> "Sonraki Soru"
            mode == MODE_EXAM -> "Sınavı Bitir"
            else -> "Sonuçları Gör"
        }
        styleFavorite(store.isFavorite(question.id))

        updateScore()

        // Seçenekler
        binding.optionsBox.removeAllViews()
        val letters = listOf("A", "B", "C", "D")
        val answered = chosen >= 0
        for (i in question.options.indices) {
            val option = ItemOptionBinding.inflate(layoutInflater, binding.optionsBox, false)
            option.optBadge.text = letters.getOrElse(i) { (i + 1).toString() }
            option.optText.text = question.options[i]

            when {
                immediate && answered -> {
                    when {
                        i == question.answer -> {
                            option.optionRow.setBackgroundResource(R.drawable.bg_option_correct)
                            option.optBadge.setBackgroundResource(R.drawable.bg_tag_green)
                            option.optBadge.setTextColor(ContextCompat.getColor(requireContext(), R.color.green))
                        }

                        i == chosen -> {
                            option.optionRow.setBackgroundResource(R.drawable.bg_option_wrong)
                            option.optBadge.setBackgroundResource(R.drawable.bg_tag_red)
                            option.optBadge.setTextColor(ContextCompat.getColor(requireContext(), R.color.red))
                        }

                        else -> {
                            option.optionRow.setBackgroundResource(R.drawable.bg_option_muted)
                            option.optBadge.setBackgroundResource(R.drawable.bg_icon_slate)
                            option.optBadge.setTextColor(ContextCompat.getColor(requireContext(), R.color.muted))
                        }
                    }
                }

                !immediate && i == chosen -> {
                    option.optionRow.setBackgroundResource(R.drawable.bg_option_selected)
                }

                else -> option.optionRow.setBackgroundResource(R.drawable.bg_option)
            }

            if (immediate && answered) option.optionRow.isClickable = false
            option.optionRow.setOnClickListener { select(i) }
            binding.optionsBox.addView(option.optionRow)
        }

        renderFeedback(question)
    }

    private fun select(option: Int) {
        if (finished) return
        val question = questions[index]
        if (immediate && answers[index] >= 0) return

        answers[index] = option

        if (immediate) {
            val correct = option == question.answer
            store.recordAnswer(question.id, correct)
        }
        render()
    }

    private fun renderFeedback(question: Question) {
        val chosen = answers[index]
        if (!immediate || chosen < 0) {
            binding.feedbackCard.visibility = View.GONE
            return
        }

        val correct = chosen == question.answer
        binding.feedbackCard.visibility = View.VISIBLE
        val letter = ('A' + question.answer)
        if (correct) {
            binding.imgFeedback.setImageResource(R.drawable.ic_check)
            binding.imgFeedback.setColorFilter(ContextCompat.getColor(requireContext(), R.color.green))
            binding.txtFeedbackTitle.text = "Doğru!"
            binding.txtFeedbackTitle.setTextColor(ContextCompat.getColor(requireContext(), R.color.green))
            binding.txtFeedbackText.text = "Doğru cevap: $letter) ${question.options[question.answer]}"
        } else {
            binding.imgFeedback.setImageResource(R.drawable.ic_wrong)
            binding.imgFeedback.setColorFilter(ContextCompat.getColor(requireContext(), R.color.red))
            binding.txtFeedbackTitle.text = "Yanlış"
            binding.txtFeedbackTitle.setTextColor(ContextCompat.getColor(requireContext(), R.color.red))
            binding.txtFeedbackText.text = "Doğru cevap: $letter) ${question.options[question.answer]}"
        }
    }

    private fun updateScore() {
        if (immediate) {
            var correct = 0
            questions.forEachIndexed { i, q -> if (answers[i] == q.answer) correct++ }
            binding.txtScore.text = "Doğru: $correct"
        } else {
            val marked = answers.count { it >= 0 }
            binding.txtScore.text = "İşaretli: $marked / ${questions.size}"
        }
    }

    private fun styleFavorite(isFavorite: Boolean) {
        headerAction.setColorFilter(
            ContextCompat.getColor(
                requireContext(),
                if (isFavorite) R.color.amber_bright else R.color.white
            )
        )
    }

    private fun finishSession(timeout: Boolean) {
        if (finished) return
        finished = true
        timer?.cancel()

        if (mode == MODE_EXAM) {
            questions.forEachIndexed { i, question ->
                val chosen = answers[i]
                if (chosen >= 0) store.recordAnswer(question.id, chosen == question.answer)
            }
        }

        val ids = ArrayList(questions.map { it.id })
        val args = Bundle().apply {
            putString(ResultFragment.ARG_MODE, mode)
            putString(ResultFragment.ARG_COURSE, courseId)
            putString(ResultFragment.ARG_TITLE, sessionTitle)
            putStringArrayList(ResultFragment.ARG_IDS, ids)
            putIntArray(ResultFragment.ARG_ANSWERS, answers)
            putBoolean(ResultFragment.ARG_TIMEOUT, timeout)
        }
        swap(ResultFragment().apply { arguments = args })
    }

    override fun onDestroyView() {
        timer?.cancel()
        timer = null
        super.onDestroyView()
    }
}
