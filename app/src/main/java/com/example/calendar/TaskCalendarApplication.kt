package com.example.calendar

import android.app.Application

class TaskCalendarApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        ThemePreferences.apply(this)
        NotificationHelper.createChannel(this)
    }
}
