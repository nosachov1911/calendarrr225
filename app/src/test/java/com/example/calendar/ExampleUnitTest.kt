package com.example.calendar
// Этап 7. Модульные тесты приложения.

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import java.time.LocalDate

/** Базовые unit-тесты модели и формата даты календаря. */
class ExampleUnitTest {
    @Test
    fun dateIsStoredInIsoFormat() {
        val date = LocalDate.of(2026, 12, 20)
        assertEquals("2026-12-20", date.toString())
    }

    @Test
    fun taskDefaultsToNotCompleted() {
        val task = Task(
            title = "Проверить календарь",
            description = "Тестовая задача",
            date = "2026-12-20",
            time = "10:30"
        )
        assertFalse(task.isDone)
        assertEquals("Проверить календарь", task.title)
    }
}
