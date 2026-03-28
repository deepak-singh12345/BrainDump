package com.example.braindump.presentation.fragments

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.braindump.R
import com.example.braindump.domain.Note
import com.example.braindump.presentation.NoteFilter
import com.google.android.material.card.MaterialCardView

class NoteAdapter(
    private val onNoteClick: (Note) -> Unit,
    private val onNoteLongClick: (Note) -> Unit
) : ListAdapter<Note, NoteAdapter.NoteViewHolder>(DiffCallback()) {

    private var currentFilter = NoteFilter.ALL

    fun updateFilter(filter: NoteFilter){
        currentFilter = filter
        notifyDataSetChanged()
    }

    class NoteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cardView: MaterialCardView = itemView as MaterialCardView
        val titleTextView: TextView = itemView.findViewById(R.id.note_title)
        val contentTextView: TextView = itemView.findViewById(R.id.note_content)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_note, parent, false)

        return NoteViewHolder(view)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        val currentItem = getItem(position)
        val context = holder.itemView.context

        val bgColor = when (currentFilter) {
            NoteFilter.ALL -> R.color.all_card
            NoteFilter.FAVOURITES -> R.color.favourite_card
            NoteFilter.HIDDEN -> R.color.hidden_card
            NoteFilter.TRASH -> R.color.trash_card
        }

        holder.cardView.setBackgroundColor(ContextCompat.getColor(holder.itemView.context, bgColor))

        holder.titleTextView.text = currentItem.title
        holder.contentTextView.text = currentItem.content

        holder.itemView.setOnClickListener {
            onNoteClick(currentItem)
        }

        holder.itemView.setOnLongClickListener {
            onNoteLongClick(currentItem)
            true
        }
    }


    class DiffCallback : DiffUtil.ItemCallback<Note>() {
        override fun areItemsTheSame(oldItem: Note, newItem: Note): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Note, newItem: Note): Boolean {
            return oldItem == newItem
        }
    }

}