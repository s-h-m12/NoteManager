package com.example.myapplication.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.myapplication.model.Note

// Основной класс БД, наследование от SQLiteOpenHelper в который передается название БД и её версия с контекстом
class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    // Задаются параметры такие как название столбцов, название таблицы, версия и название БД
    companion object {
        private const val DATABASE_NAME = "notes.db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_NAME = "notes"
        private const val COLUMN_ID = "id"
        private const val COLUMN_TITLE = "title"
        private const val COLUMN_CONTENT = "content"
        private const val COLUMN_DATE = "date"
    }

    // Создание таблицы по SQL-запросу, применяются заданные ранее константы
    override fun onCreate(db: SQLiteDatabase) {
        val createTable = "CREATE TABLE $TABLE_NAME ($COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT, $COLUMN_TITLE TEXT, $COLUMN_CONTENT TEXT, $COLUMN_DATE INTEGER)"
        db.execSQL(createTable)

        insertTestData(db)
    }

    // Вставка тестовых данных для таблицы
    private fun insertTestData(db: SQLiteDatabase) {
        val testNotes = listOf(
            Note(title = "Первая заметка", content = "Это пример текста первой заметки", date = System.currentTimeMillis()),
            Note(title = "Вторая заметка", content = "Это пример текста второй заметки", date = System.currentTimeMillis() - 3600000),
            Note(title = "Третья заметка", content = "Это пример текста третьей заметки", date = System.currentTimeMillis() - 86400000)
        )

        // Передача данных в колонки через forEach
        testNotes.forEach { note ->
            val values = ContentValues().apply {
                put(COLUMN_TITLE, note.title)
                put(COLUMN_CONTENT, note.content)
                put(COLUMN_DATE, note.date)
            }
            db.insert(TABLE_NAME, null, values)
        }
    }

    // При изменении версии БД удаляются данные
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }

    // Вставка данных в таблицу
    fun insertNote(note: Note): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_TITLE, note.title)
            put(COLUMN_CONTENT, note.content)
            put(COLUMN_DATE, note.date)
        }
        return db.insert(TABLE_NAME, null, values)
    }

    // Получение всех заметок через cursor
    fun getAllNotes(): List<Note> {
        val notes = mutableListOf<Note>()
        val db = readableDatabase
        val cursor = db.query(TABLE_NAME, null, null, null, null, null, "$COLUMN_DATE DESC")

        cursor.use {
            while (it.moveToNext()) {
                val note = Note(
                    id = it.getInt(it.getColumnIndexOrThrow(COLUMN_ID)),
                    title = it.getString(it.getColumnIndexOrThrow(COLUMN_TITLE)),
                    content = it.getString(it.getColumnIndexOrThrow(COLUMN_CONTENT)),
                    date = it.getLong(it.getColumnIndexOrThrow(COLUMN_DATE))
                )
                notes.add(note)
            }
        }
        return notes
    }

    // Получение конкретной заметки через Id
    fun getNoteById(id: Int): Note? {
        val db = readableDatabase
        val cursor = db.query(TABLE_NAME, null, "$COLUMN_ID = ?", arrayOf(id.toString()), null, null, null)

        return cursor.use {
            if (it.moveToFirst()) {
                Note(
                    id = it.getInt(it.getColumnIndexOrThrow(COLUMN_ID)),
                    title = it.getString(it.getColumnIndexOrThrow(COLUMN_TITLE)),
                    content = it.getString(it.getColumnIndexOrThrow(COLUMN_CONTENT)),
                    date = it.getLong(it.getColumnIndexOrThrow(COLUMN_DATE))
                )
            } else null
        }
    }
    // Редактирование заметки
    fun updateNote(note: Note): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_TITLE, note.title)
            put(COLUMN_CONTENT, note.content)
            put(COLUMN_DATE, note.date)
        }
        return db.update(TABLE_NAME, values, "$COLUMN_ID = ?", arrayOf(note.id.toString()))
    }
    // Удаление заметки
    fun deleteNote(id: Int): Int {
        val db = writableDatabase
        return db.delete(TABLE_NAME, "$COLUMN_ID = ?", arrayOf(id.toString()))
    }
    // Реализация поиска через SQL-запрос cursor
    fun searchNotes(query: String): List<Note> {
        val notes = mutableListOf<Note>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_NAME,
            null,
            "$COLUMN_TITLE LIKE ? OR $COLUMN_CONTENT LIKE ?",
            arrayOf("%$query%", "%$query%"),
            null,
            null,
            "$COLUMN_DATE DESC"
        )

        cursor.use {
            while (it.moveToNext()) {
                val note = Note(
                    id = it.getInt(it.getColumnIndexOrThrow(COLUMN_ID)),
                    title = it.getString(it.getColumnIndexOrThrow(COLUMN_TITLE)),
                    content = it.getString(it.getColumnIndexOrThrow(COLUMN_CONTENT)),
                    date = it.getLong(it.getColumnIndexOrThrow(COLUMN_DATE))
                )
                notes.add(note)
            }
        }
        return notes
    }
}