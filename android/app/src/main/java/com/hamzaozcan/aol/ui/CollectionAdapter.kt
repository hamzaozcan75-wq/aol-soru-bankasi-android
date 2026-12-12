package com.hamzaozcan.aol.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.hamzaozcan.aol.data.Question
import com.hamzaozcan.aol.data.Repo
import com.hamzaozcan.aol.databinding.ItemCollectionBinding

class CollectionAdapter(
    private val items: List<Question>,
    private val onClick: (Int) -> Unit
) : RecyclerView.Adapter<CollectionAdapter.Holder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val binding = ItemCollectionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return Holder(binding)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class Holder(private val binding: ItemCollectionBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(question: Question) {
            binding.txtCourse.text = Repo.course(question.courseId)?.name ?: "Ders"
            binding.txtTerm.text = Repo.termName(question.term)
            binding.txtStem.text = question.stem
            binding.root.setOnClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) onClick(position)
            }
        }
    }
}
