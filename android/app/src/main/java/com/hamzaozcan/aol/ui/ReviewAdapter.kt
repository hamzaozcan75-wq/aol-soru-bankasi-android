package com.hamzaozcan.aol.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.hamzaozcan.aol.R
import com.hamzaozcan.aol.data.Question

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
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_review, parent, false)
        return Holder(view)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class Holder(view: View) : RecyclerView.ViewHolder(view) {
        private val number: TextView = view.findViewById(R.id.txtNumber)
        private val stem: TextView = view.findViewById(R.id.txtReviewStem)
        private val answers: TextView = view.findViewById(R.id.txtReviewAnswers)
        private val status: ImageView = view.findViewById(R.id.imgStatus)

        fun bind(item: ReviewItem) {
            number.text = item.number.toString()
            stem.text = item.question.stem

            val correctLetter = ('A' + item.question.answer).toString()
            answers.text = if (item.chosen < 0) {
                "Boş · Doğru: $correctLetter"
            } else {
                val chosenLetter = ('A' + item.chosen).toString()
                "Sen: $chosenLetter · Doğru: $correctLetter"
            }

            when {
                item.chosen < 0 -> {
                    status.setImageResource(R.drawable.ic_info)
                    status.setColorFilter(ContextCompat.getColor(itemView.context, R.color.muted))
                }

                item.correct -> {
                    status.setImageResource(R.drawable.ic_check)
                    status.setColorFilter(ContextCompat.getColor(itemView.context, R.color.green))
                }

                else -> {
                    status.setImageResource(R.drawable.ic_wrong)
                    status.setColorFilter(ContextCompat.getColor(itemView.context, R.color.red))
                }
            }

            onClick?.let { callback ->
                itemView.setOnClickListener { callback(item) }
            }
        }
    }
}
