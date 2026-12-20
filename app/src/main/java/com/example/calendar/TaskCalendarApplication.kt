package com.example.calendar
// Этап 1. Начальная настройка и запуск приложения.

import android.app.Application

class TaskCalendarApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        ThemePreferences.apply(this)
        NotificationHelper.createChannel(this)
    }
}
