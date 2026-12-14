package com.example.studyhub.ui.notes

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.studyhub.R
import com.example.studyhub.data.local.entity.NoteEntity
import java.text.SimpleDateFormat
import java.time.Instant
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

class NoteAdapter(
    private val onNoteClick: (NoteEntity) -> Unit,
    private val onNoteLongClick: (NoteEntity) -> Unit
) : ListAdapter<NoteEntity, NoteAdapter.NoteViewHolder>(DIFF_CALLBACK) {

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<NoteEntity>() {
            override fun areItemsTheSame(a: NoteEntity, b: NoteEntity) = a.noteId == b.noteId
            override fun areContentsTheSame(a: NoteEntity, b: NoteEntity) = a == b
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_note, parent, false)
        return NoteViewHolder(view)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class NoteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvTitle: TextView = itemView.findViewById(R.id.tvNoteTitle)
        private val tvContent: TextView = itemView.findViewById(R.id.tvNoteContent)
        private val tvUpdatedAt: TextView = itemView.findViewById(R.id.tvUpdatedAt)

        fun bind(note: NoteEntity) {
            tvTitle.text = note.title.ifBlank { itemView.context.getString(R.string.untitled_note) }
            tvContent.text = note.content.ifBlank { itemView.context.getString(R.string.no_content) }
            tvUpdatedAt.text = formatRelative(note.updatedAt)

            itemView.setOnClickListener { onNoteClick(note) }
            itemView.setOnLongClickListener {
                onNoteLongClick(note)
                true
            }
        }

        private fun formatRelative(iso: String?): String {
            return try {
                val instant = Instant.parse(iso)
                val now = Instant.now()
                val diff = now.toEpochMilli() - instant.toEpochMilli()

                when {
                    diff < TimeUnit.MINUTES.toMillis(1) -> itemView.context.getString(R.string.just_now)
                    diff < TimeUnit.HOURS.toMillis(1) ->
                        itemView.context.getString(R.string.minutes_ago, TimeUnit.MILLISECONDS.toMinutes(diff))
                    diff < TimeUnit.DAYS.toMillis(1) ->
                        itemView.context.getString(R.string.hours_ago, TimeUnit.MILLISECONDS.toHours(diff))
                    diff < TimeUnit.DAYS.toMillis(7) ->
                        itemView.context.getString(R.string.days_ago, TimeUnit.MILLISECONDS.toDays(diff))
                    else -> {
                        val date = Date.from(instant)
                        SimpleDateFormat("dd MMM", Locale.getDefault()).format(date)
                    }
                }
            } catch (e: Exception) {
                "—"
            }
        }
    }
}