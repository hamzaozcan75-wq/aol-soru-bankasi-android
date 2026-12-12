package com.hamzaozcan.aol.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.hamzaozcan.aol.R
import com.hamzaozcan.aol.data.Course

class CourseAdapter(
    private var items: List<Course>,
    private val selected: MutableSet<String>,
    private val onToggle: (Course) -> Unit
) : RecyclerView.Adapter<CourseAdapter.Holder>() {

    fun submit(list: List<Course>) {
        items = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_course, parent, false)
        return Holder(view)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class Holder(view: View) : RecyclerView.ViewHolder(view) {
        private val name: TextView = view.findViewById(R.id.txtName)
        private val meta: TextView = view.findViewById(R.id.txtMeta)
        private val tag: TextView = view.findViewById(R.id.txtTag)
        private val checkFrame: View = view.findViewById(R.id.checkFrame)
        private val imgCheck: ImageView = view.findViewById(R.id.imgCheck)

        fun bind(course: Course) {
            name.text = course.name
            meta.text = "${course.usableCount} soru · ${course.terms.size} dönem"
            tag.text = course.category

            val isSelected = course.id in selected
            checkFrame.setBackgroundResource(
                if (isSelected) R.drawable.bg_check_on else R.drawable.bg_check_empty
            )
            imgCheck.visibility = if (isSelected) View.VISIBLE else View.INVISIBLE

            itemView.setOnClickListener { onToggle(course) }
        }
    }
}
