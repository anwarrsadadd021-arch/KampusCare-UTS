package com.kampuscare.app.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.kampuscare.app.R
import com.kampuscare.app.data.Note
import com.kampuscare.app.databinding.ItemNoteBinding

/** Adapter RecyclerView untuk daftar catatan (DiffUtil agar pembaruan efisien). */
class NoteAdapter(
    private val onItemClick: (Note) -> Unit
) : ListAdapter<Note, NoteAdapter.NoteViewHolder>(NoteDiff) {

    class NoteViewHolder(val binding: ItemNoteBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val binding = ItemNoteBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return NoteViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        val note = getItem(position)
        val context = holder.binding.root.context
        with(holder.binding) {
            CategoryStyle.apply(textCategory, note.kategori)
            textTitle.text = note.judul
            textLocation.text = context.getString(R.string.item_location, note.lokasi)
            textCreated.text = context.getString(R.string.item_created, TimeFormat.format(note.waktuDibuat))
            root.setOnClickListener { onItemClick(note) }
        }
    }

    companion object {
        val NoteDiff = object : DiffUtil.ItemCallback<Note>() {
            override fun areItemsTheSame(oldItem: Note, newItem: Note): Boolean =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: Note, newItem: Note): Boolean =
                oldItem == newItem
        }
    }
}
