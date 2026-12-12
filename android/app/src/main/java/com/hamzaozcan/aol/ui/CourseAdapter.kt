package com.hamzaozcan.aol.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.hamzaozcan.aol.R
import com.hamzaozcan.aol.data.Course
import com.hamzaozcan.aol.databinding.ItemCourseBinding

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
        val binding = ItemCourseBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return Holder(binding)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class Holder(private val binding: ItemCourseBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(course: Course) {
            binding.txtName.text = course.name
            binding.txtMeta.text = "${course.usableCount} soru · ${course.terms.size} dönem"
            binding.txtTag.text = course.category

            val isSelected = course.id in selected
            binding.checkFrame.setBackgroundResource(
                if (isSelected) R.drawable.bg_check_on else R.drawable.bg_check_empty
            )
            binding.imgCheck.visibility = if (isSelected) View.VISIBLE else View.INVISIBLE

            binding.root.setOnClickListener { onToggle(course) }
        }
    }
}
