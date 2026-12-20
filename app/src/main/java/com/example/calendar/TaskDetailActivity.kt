package com.example.calendar
// Этап 4. Реализован просмотр подробной информации о задаче.

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

class TaskDetailActivity : AppCompatActivity() {
    private val viewModel: TaskViewModel by lazy {
        val repository = TaskRepository(AppDatabase.getInstance(applicationContext).taskDao())
        ViewModelProvider(this, TaskViewModelFactory(application, repository)).get(TaskViewModel::class.java)
    }

    private var currentTask: Task? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_task_detail)
        SystemBarsHelper.apply(this, findViewById(R.id.rootDetail))
        val taskId = intent.getIntExtra(EXTRA_TASK_ID, -1)
        if (taskId <= 0) {
            finish()
            return
        }

        viewModel.allTasks.observe(this) { tasks ->
            val task = tasks.firstOrNull { it.id == taskId }
            if (task == null) {
                if (currentTask != null) finish()
                return@observe
            }
            currentTask = task
            render(task)
        }

        findViewById<MaterialButton>(R.id.buttonEditTask).setOnClickListener {
            startActivity(Intent(this, AddEditTaskActivity::class.java).putExtra(AddEditTaskActivity.EXTRA_TASK_ID, taskId))
            finish()
        }
        findViewById<MaterialButton>(R.id.buttonDeleteTask).setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle(R.string.confirm_delete_title)
                .setMessage(R.string.confirm_delete_message)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete) { _, _ ->
                    currentTask?.let { task -> viewModel.deleteTask(task) { finish() } } ?: finish()
                }
                .show()
        }
    }

    private fun render(task: Task) {
        findViewById<TextView>(R.id.textDetailTitle).text = task.title
        findViewById<TextView>(R.id.textDetailDescription).text = task.description.ifBlank { "Без описания" }
        val date = runCatching { LocalDate.parse(task.date).format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale("ru"))) }
            .getOrDefault(task.date)
        findViewById<TextView>(R.id.textDetailDateTime).text = "$date, ${task.time}"
        findViewById<TextView>(R.id.textDetailStatus).text =
            getString(if (task.isDone) R.string.task_completed else R.string.task_not_completed)
        findViewById<TextView>(R.id.textDetailReminder).text =
            if (task.reminderEnabled) "Напоминание включено" else "Напоминание выключено"
    }

    companion object {
        const val EXTRA_TASK_ID = "extra_task_id"
    }
}
