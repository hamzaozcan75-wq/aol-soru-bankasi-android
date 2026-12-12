package com.hamzaozcan.aol.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.hamzaozcan.aol.R
import com.hamzaozcan.aol.data.Question
import com.hamzaozcan.aol.databinding.ItemReviewBinding

data class ReviewItem(
    val number: Int,
    val question: Question,
    val chosen: Int
) {
    val correct: Boolean get() = chosen == question.answer
}

class ReviewAdapter(
    private val items: List<ReviewItem>,
    private val onClick: ((ReviewItem) -> Unit)? = null
) : RecyclerView.Adapter<ReviewAdapter.Holder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val binding = ItemReviewBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return Holder(binding)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class Holder(private val binding: ItemReviewBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: ReviewItem) {
            binding.txtNumber.text = item.number.toString()
            binding.txtReviewStem.text = item.question.stem

            val correctLetter = ('A' + item.question.answer).toString()
            binding.txtReviewAnswers.text = if (item.chosen < 0) {
                "Boş · Doğru: $correctLetter"
            } else {
                val chosenLetter = ('A' + item.chosen).toString()
                "Sen: $chosenLetter · Doğru: $correctLetter"
            }

            when {
                item.chosen < 0 -> {
                    binding.imgStatus.setImageResource(R.drawable.ic_info)
                    binding.imgStatus.setColorFilter(ContextCompat.getColor(binding.root.context, R.color.muted))
                }

                item.correct -> {
                    binding.imgStatus.setImageResource(R.drawable.ic_check)
                    binding.imgStatus.setColorFilter(ContextCompat.getColor(binding.root.context, R.color.green))
                }

                else -> {
                    binding.imgStatus.setImageResource(R.drawable.ic_wrong)
                    binding.imgStatus.setColorFilter(ContextCompat.getColor(binding.root.context, R.color.red))
                }
            }

            onClick?.let { callback ->
                binding.root.setOnClickListener { callback(item) }
            }
        }
    }
}
