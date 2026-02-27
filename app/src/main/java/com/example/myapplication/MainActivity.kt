package com.example.myapplication

import android.app.AlertDialog
import android.os.Bundle
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.appcompat.widget.SearchView
import com.example.myapplication.adapter.NoteAdapter
import com.example.myapplication.data.DatabaseHelper
import com.example.myapplication.model.Note
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    private lateinit var databaseHelper: DatabaseHelper
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: NoteAdapter
    private lateinit var fab: FloatingActionButton
    private lateinit var searchView: SearchView

    // Установка макета экрана активности и загрузка заметок
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        databaseHelper = DatabaseHelper(this)

        initViews()
        setupRecyclerView()
        setupSearchView()
        loadNotes()

        fab.setOnClickListener {
            showNoteDialog(null)
        }
    }

    private fun initViews() {
        recyclerView = findViewById(R.id.recyclerView)
        fab = findViewById(R.id.fab)
        searchView = findViewById(R.id.searchView)
    }
    // Создание адаптера для списка заметок
    private fun setupRecyclerView() {
        adapter = NoteAdapter(
            notes = emptyList(),
            onItemClick = { note -> showNoteDialog(note) },
            onItemLongClick = { note ->
                showDeleteDialog(note)
                true
            }
        )
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }
    // Использование поиска через вызов searchNotes, текст вводится как newText
    private fun setupSearchView() {
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                if (newText.isNullOrEmpty()) {
                    loadNotes()
                } else {
                    val searchResults = databaseHelper.searchNotes(newText)
                    adapter.updateNotes(searchResults)
                }
                return true
            }
        })
    }

    // Загрузка всех заметок из БД с обновлением через адаптер
    private fun loadNotes() {
        val notes = databaseHelper.getAllNotes()
        adapter.updateNotes(notes)
    }

    // Вызов AlertDialog который проверяет создается или редактируется ли заметка
    // после чего показывает соответсвующее окно (создание/редактирование)
    private fun showNoteDialog(note: Note?) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_note, null)
        val etTitle = dialogView.findViewById<EditText>(R.id.etTitle)
        val etContent = dialogView.findViewById<EditText>(R.id.etContent)

        note?.let {
            etTitle.setText(it.title)
            etContent.setText(it.content)
        }

        AlertDialog.Builder(this)
            .setTitle(if (note == null) "Новая заметка" else "Редактировать заметку")
            .setView(dialogView)
            .setPositiveButton("Сохранить") { _, _ ->
                val title = etTitle.text.toString()
                val content = etContent.text.toString()

                if (title.isNotEmpty() && content.isNotEmpty()) {
                    if (note == null) {
                        val newNote = Note(title = title, content = content)
                        databaseHelper.insertNote(newNote)
                    } else {
                        val updatedNote = note.copy(title = title, content = content)
                        databaseHelper.updateNote(updatedNote)
                    }
                    loadNotes()
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    // Вызов AlertDialog для удаления заметки
    private fun showDeleteDialog(note: Note) {
        AlertDialog.Builder(this)
            .setTitle("Удаление заметки")
            .setMessage("Вы уверены, что хотите удалить эту заметку?")
            .setPositiveButton("Удалить") { _, _ ->
                databaseHelper.deleteNote(note.id)
                loadNotes()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }
}