package com.hamzaozcan.aol.ui

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.hamzaozcan.aol.R
import com.hamzaozcan.aol.data.Question
import com.hamzaozcan.aol.data.Repo

class CollectionFragment : BaseFragment(R.layout.fragment_collection) {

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
    private lateinit var recycler: RecyclerView
    private lateinit var emptyView: View
    private lateinit var txtEmptyTitle: TextView
    private lateinit var txtEmptyText: TextView
    private lateinit var btnClear: Button
    private lateinit var chipWrong: TextView
    private lateinit var chipFav: TextView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        tab = requireArguments().getString(ARG_TAB) ?: TAB_WRONG

        recycler = view.findViewById(R.id.recycler)
        emptyView = view.findViewById(R.id.emptyView)
        txtEmptyTitle = view.findViewById(R.id.txtEmptyTitle)
        txtEmptyText = view.findViewById(R.id.txtEmptyText)
        btnClear = view.findViewById(R.id.btnClear)
        chipWrong = view.findViewById(R.id.chipWrong)
        chipFav = view.findViewById(R.id.chipFav)

        recycler.layoutManager = LinearLayoutManager(requireContext())

        chipWrong.setOnClickListener { switchTab(TAB_WRONG) }
        chipFav.setOnClickListener { switchTab(TAB_FAVORITES) }
        btnClear.setOnClickListener { confirmClear() }
    }

    override fun onResume() {
        super.onResume()
        if (view == null) return
        chipWrong.text = "Yanlışlarım (${store.wrong.size})"
        chipFav.text = "Favorilerim (${store.favorites.size})"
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
            txtEmptyTitle.text = "Henüz yanlışın yok"
            txtEmptyText.text = "Yanlış yaptığın sorular burada birikir; tekrar çözerek pekiştirebilirsin."
        } else {
            header("Favorilerim", "${current.size} soru", showBack = true)
            txtEmptyTitle.text = "Henüz favorin yok"
            txtEmptyText.text = "Soru ekranındaki yıldıza dokunarak soruları buraya kaydedebilirsin."
        }

        recycler.adapter = CollectionAdapter(current) { position ->
            val idsInOrder = current.map { it.id }
            open(QuestionFragment.newCollection(idsInOrder, position, if (tab == TAB_WRONG) "Yanlışlarım" else "Favorilerim"))
        }

        val hasItems = current.isNotEmpty()
        recycler.visibility = if (hasItems) View.VISIBLE else View.GONE
        emptyView.visibility = if (hasItems) View.GONE else View.VISIBLE
        btnClear.visibility = if (hasItems) View.VISIBLE else View.GONE
    }

    private fun styleTab() {
        val wrongActive = tab == TAB_WRONG
        chipWrong.setBackgroundResource(if (wrongActive) R.drawable.bg_chip_on else R.drawable.bg_chip)
        chipWrong.setTextColor(ContextCompat.getColor(requireContext(), if (wrongActive) R.color.white else R.color.text_soft))
        chipFav.setBackgroundResource(if (wrongActive) R.drawable.bg_chip else R.drawable.bg_chip_on)
        chipFav.setTextColor(ContextCompat.getColor(requireContext(), if (wrongActive) R.color.text_soft else R.color.white))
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
