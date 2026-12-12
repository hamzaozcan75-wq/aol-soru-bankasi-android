package com.hamzaozcan.aol.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.hamzaozcan.aol.R
import com.hamzaozcan.aol.data.Question
import com.hamzaozcan.aol.data.Repo

class CollectionAdapter(
    private val items: List<Question>,
    private val onClick: (Int) -> Unit
) : RecyclerView.Adapter<CollectionAdapter.Holder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_collection, parent, false)
        return Holder(view)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class Holder(view: View) : RecyclerView.ViewHolder(view) {
        private val course: TextView = view.findViewById(R.id.txtCourse)
        private val term: TextView = view.findViewById(R.id.txtTerm)
        private val stem: TextView = view.findViewById(R.id.txtStem)

        fun bind(question: Question) {
            course.text = Repo.course(question.courseId)?.name ?: "Ders"
            term.text = Repo.termName(question.term)
            stem.text = question.stem
            itemView.setOnClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) onClick(position)
            }
        }
    }
}
