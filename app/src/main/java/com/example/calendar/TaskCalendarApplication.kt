package com.example.calendar
// Этап 1. Выполнена начальная настройка и инициализация приложения.

import android.app.Application

class TaskCalendarApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        ThemePreferences.apply(this)
        NotificationHelper.createChannel(this)
    }
}
