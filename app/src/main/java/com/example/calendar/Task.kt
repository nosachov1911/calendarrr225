package com.example.calendar
// Этап 2. Описание структуры данных задачи.

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Room entity. Dates are stored as ISO strings: yyyy-MM-dd; time uses HH:mm. */
@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String = "",
    val date: String,
    val time: String,
    val isDone: Boolean = false,
    val reminderEnabled: Boolean = false
)
