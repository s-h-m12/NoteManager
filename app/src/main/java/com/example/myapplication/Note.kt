package com.example.myapplication.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Описание класса/модели заметки с id, названием, содержимым и датой создания
data class Note(
    var id: Int = 0,
    var title: String,
    var content: String,
    var date: Long = System.currentTimeMillis()
) {
    // Метод для получения текущей даты для заметки используя SimpleDateFormat
    fun getFormattedDate(): String {
        val format = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
        return format.format(Date(date))
    }
}