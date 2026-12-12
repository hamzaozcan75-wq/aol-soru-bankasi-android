package com.hamzaozcan.aol.ui

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.hamzaozcan.aol.R
import com.hamzaozcan.aol.data.Question
import com.hamzaozcan.aol.data.Repo
import com.hamzaozcan.aol.databinding.FragmentCollectionBinding

class CollectionFragment : BaseFragment<FragmentCollectionBinding>(FragmentCollectionBinding::inflate) {

    companion object {
        const val TAB_WRONG = "wrong"
        const val TAB_FAVORITES = "favorites"
        private const val ARG_TAB = "tab"

        fun newInstance(tab: String) = CollectionFragment().apply {
            arguments = Bundle().apply { putString(ARG_TAB, tab) }
        }
    }

    private var tab = TAB_WRONG
    private var current: List<Question> = emptyList()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        tab = requireArguments().getString(ARG_TAB) ?: TAB_WRONG

        binding.recycler.layoutManager = LinearLayoutManager(requireContext())

        binding.chipWrong.setOnClickListener { switchTab(TAB_WRONG) }
        binding.chipFav.setOnClickListener { switchTab(TAB_FAVORITES) }
        binding.btnClear.setOnClickListener { confirmClear() }
    }

    override fun onResume() {
        super.onResume()
        if (view == null) return
        binding.chipWrong.text = "Yanlışlarım (${store.wrong.size})"
        binding.chipFav.text = "Favorilerim (${store.favorites.size})"
        render()
    }

    private fun switchTab(value: String) {
        tab = value
        render()
    }

    private fun render() {
        val ids = if (tab == TAB_WRONG) store.wrong else store.favorites
        current = ids.mapNotNull { Repo.question(it) }
            .sortedWith(compareBy({ Repo.course(it.courseId)?.name ?: "" }, { it.number }))

        styleTab()

        if (tab == TAB_WRONG) {
            header("Yanlışlarım", "${current.size} soru", showBack = true)
            binding.txtEmptyTitle.text = "Henüz yanlışın yok"
            binding.txtEmptyText.text = "Yanlış yaptığın sorular burada birikir; tekrar çözerek pekiştirebilirsin."
        } else {
            header("Favorilerim", "${current.size} soru", showBack = true)
            binding.txtEmptyTitle.text = "Henüz favorin yok"
            binding.txtEmptyText.text = "Soru ekranındaki yıldıza dokunarak soruları buraya kaydedebilirsin."
        }

        binding.recycler.adapter = CollectionAdapter(current) { position ->
            val idsInOrder = current.map { it.id }
            open(QuestionFragment.newCollection(idsInOrder, position, if (tab == TAB_WRONG) "Yanlışlarım" else "Favorilerim"))
        }

        val hasItems = current.isNotEmpty()
        binding.recycler.visibility = if (hasItems) View.VISIBLE else View.GONE
        binding.emptyView.visibility = if (hasItems) View.GONE else View.VISIBLE
        binding.btnClear.visibility = if (hasItems) View.VISIBLE else View.GONE
    }

    private fun styleTab() {
        val wrongActive = tab == TAB_WRONG
        styleChip(binding.chipWrong, wrongActive)
        styleChip(binding.chipFav, !wrongActive)
    }

    private fun styleChip(chip: TextView, active: Boolean) {
        chip.setBackgroundResource(if (active) R.drawable.bg_chip_on else R.drawable.bg_chip)
        chip.setTextColor(
            ContextCompat.getColor(requireContext(), if (active) R.color.white else R.color.text_soft)
        )
    }

    private fun confirmClear() {
        val label = if (tab == TAB_WRONG) "yanlış listesi" else "favori listesi"
        AlertDialog.Builder(requireContext())
            .setTitle("Listeyi temizle")
            .setMessage("$label tamamen silinsin mi?")
            .setNegativeButton("Vazgeç", null)
            .setPositiveButton("Temizle") { _, _ ->
                if (tab == TAB_WRONG) store.clearWrong() else store.clearFavorites()
                render()
            }
            .show()
    }
}
