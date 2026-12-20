package com.example.calendar
// Этап 5. Обработка событий срабатывания напоминаний.

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class TaskReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val safeIntent = intent ?: return
        when (safeIntent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            "android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED" -> {
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val tasks = AppDatabase.getInstance(context).taskDao().getAllTasksSnapshot()
                        tasks.filter { it.reminderEnabled }.forEach { TaskAlarmManager.schedule(context, it) }
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
            else -> {
                val taskId = safeIntent.getIntExtra(EXTRA_TASK_ID, 0)
                val title = safeIntent.getStringExtra(EXTRA_TASK_TITLE).orEmpty()
                NotificationHelper.showTaskReminder(context, taskId, title)
            }
        }
    }

    companion object {
        const val EXTRA_TASK_ID = "extra_task_id"
        const val EXTRA_TASK_TITLE = "extra_task_title"
    }
}
