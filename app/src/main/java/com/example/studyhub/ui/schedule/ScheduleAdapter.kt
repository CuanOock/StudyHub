package com.example.studyhub.ui.schedule

import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.studyhub.R
import com.example.studyhub.data.local.entity.CalendarEventEntity
import com.example.studyhub.util.eventTypeLabel
import java.text.SimpleDateFormat
import java.time.Instant
import java.util.Date
import java.util.Locale

class ScheduleAdapter(
    private val onEventClick: (CalendarEventEntity) -> Unit
) : ListAdapter<CalendarEventEntity, ScheduleAdapter.EventViewHolder>(DIFF_CALLBACK) {

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<CalendarEventEntity>() {
            override fun areItemsTheSame(a: CalendarEventEntity, b: CalendarEventEntity) =
                a.eventId == b.eventId
            override fun areContentsTheSame(a: CalendarEventEntity, b: CalendarEventEntity) =
                a == b
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_schedule_event, parent, false)
        return EventViewHolder(view)
    }

    override fun onBindViewHolder(holder: EventViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class EventViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val indicatorBar: View = itemView.findViewById(R.id.indicatorBar)
        private val tvEventTime: TextView = itemView.findViewById(R.id.tvEventTime)
        private val tvEventType: TextView = itemView.findViewById(R.id.tvEventType)
        private val tvEventTitle: TextView = itemView.findViewById(R.id.tvEventTitle)
        private val tvEventSubtitle: TextView = itemView.findViewById(R.id.tvEventSubtitle)

        fun bind(event: CalendarEventEntity) {
            tvEventTime.text = formatTime(event.date)
            tvEventTitle.text = event.title
            tvEventSubtitle.text = event.description ?: itemView.context.getString(R.string.no_description)
            tvEventType.text = event.type?.let { eventTypeLabel(itemView.context, it) } ?: "—"

            // Indicator bar color by event type
            val typeColor = when (event.type) {
                "Assignment" -> 0xFFE53935.toInt()
                "Exam" -> 0xFFFF9800.toInt()
                "Class" -> 0xFF2196F3.toInt()
                "TaskActivity" -> 0xFF673AB7.toInt()
                else -> 0xFF9E9E9E.toInt()
            }
            (indicatorBar.background as? GradientDrawable)?.setColor(typeColor)
            (tvEventType.background as? GradientDrawable)?.setColor(typeColor)

            itemView.setOnClickListener { onEventClick(event) }
        }

        private fun formatTime(iso: String?): String {
            return try {
                val instant = Instant.parse(iso)
                val date = Date.from(instant)
                SimpleDateFormat("HH:mm", Locale.getDefault()).format(date)
            } catch (e: Exception) {
                "—"
            }
        }
    }
}