package com.example.studyhub.ui.tasks

import android.graphics.Paint
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.studyhub.R
import com.example.studyhub.data.local.entity.TaskEntity
import java.text.SimpleDateFormat
import java.time.Instant
import java.util.Date
import java.util.Locale

class TaskAdapter(
    private val onToggleComplete: (TaskEntity) -> Unit,
    private val onTaskClick: (TaskEntity) -> Unit
) : ListAdapter<TaskEntity, TaskAdapter.TaskViewHolder>(DIFF_CALLBACK) {

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<TaskEntity>() {
            override fun areItemsTheSame(a: TaskEntity, b: TaskEntity) = a.taskId == b.taskId
            override fun areContentsTheSame(a: TaskEntity, b: TaskEntity) = a == b
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val cbCompleted: CheckBox = itemView.findViewById(R.id.cbCompleted)
        private val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        private val tvSubtitle: TextView = itemView.findViewById(R.id.tvSubtitle)
        private val tvPriority: TextView = itemView.findViewById(R.id.tvPriority)

        fun bind(task: TaskEntity) {
            cbCompleted.setOnCheckedChangeListener(null)
            cbCompleted.isChecked = task.completed
            cbCompleted.setOnCheckedChangeListener { _, _ ->
                onToggleComplete(task)
            }

            tvTitle.text = task.title
            tvTitle.paintFlags = if (task.completed) {
                tvTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            } else {
                tvTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            }

            val dueText = formatDueDate(task.dueDate)
            val subjectText = task.subjectId?.take(8)?.let { itemView.context.getString(R.string.subject_short, it) } ?: itemView.context.getString(R.string.no_subject)
            tvSubtitle.text = "$subjectText · $dueText"

            // Priority chip
            val (label, color) = when (task.priority) {
                "Urgent" -> itemView.context.getString(R.string.priority_urgent) to 0xFFE53935.toInt()
                "DueSoon" -> itemView.context.getString(R.string.priority_due_soon) to 0xFFFF9800.toInt()
                "Normal" -> itemView.context.getString(R.string.priority_normal) to 0xFF673AB7.toInt()
                else -> "—" to 0xFF9E9E9E.toInt()
            }
            tvPriority.text = label
            (tvPriority.background as? GradientDrawable)?.setColor(color)

            itemView.setOnClickListener { onTaskClick(task) }
        }

        private fun formatDueDate(iso: String?): String {
            return try {
                val instant = Instant.parse(iso)
                val date = Date.from(instant)
                SimpleDateFormat("dd MMM", Locale.getDefault()).format(date)
            } catch (e: Exception) {
                itemView.context.getString(R.string.no_due_date)
            }
        }
    }
}