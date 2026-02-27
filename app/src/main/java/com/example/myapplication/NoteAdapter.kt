package com.example.myapplication.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.example.myapplication.model.Note

// Класс адаптера наследующийся от RecyclerView.Adapter
class NoteAdapter(
    private var notes: List<Note>,
    private val onItemClick: (Note) -> Unit,
    private val onItemLongClick: (Note) -> Boolean
) : RecyclerView.Adapter<NoteAdapter.NoteViewHolder>() {

    // Привязка к текстовым данным Note
    class NoteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        private val tvContent: TextView = itemView.findViewById(R.id.tvContent)
        private val tvDate: TextView = itemView.findViewById(R.id.tvDate)

        fun bind(note: Note, onItemClick: (Note) -> Unit, onItemLongClick: (Note) -> Boolean) {
            tvTitle.text = note.title
            tvContent.text = note.content
            tvDate.text = note.getFormattedDate()

            itemView.setOnClickListener { onItemClick(note) }
            itemView.setOnLongClickListener { onItemLongClick(note) }
        }
    }

    // Создание новой ячейки списка через загрузку layout карточки заметки и возврат ViewHolder
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_note, parent, false)
        return NoteViewHolder(view)
    }

    // Заполнение ViewHolder данными конкретной заметки и назначение обработчиков кликов
    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        holder.bind(notes[position], onItemClick, onItemLongClick)
    }

    // Возврат актуального количества заметок в списке для RecyclerView
    override fun getItemCount(): Int = notes.size

    // Обновление списка заметок в адаптере с принудительной перерисовкой RecyclerView
    fun updateNotes(newNotes: List<Note>) {
        notes = newNotes
        notifyDataSetChanged()
    }
}