package com.example.calendar
// Этап 4. Реализовано создание и редактирование задач.

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.time.LocalDate
import java.time.LocalTime
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

open class AddEditTaskActivity : AppCompatActivity() {
    private val viewModel: TaskViewModel by lazy {
        val repository = TaskRepository(AppDatabase.getInstance(applicationContext).taskDao())
        ViewModelProvider(this, TaskViewModelFactory(application, repository)).get(TaskViewModel::class.java)
    }

    private lateinit var titleLayout: TextInputLayout
    private lateinit var titleInput: TextInputEditText
    private lateinit var descriptionInput: TextInputEditText
    private lateinit var dateButton: MaterialButton
    private lateinit var timeButton: MaterialButton
    private lateinit var reminderSwitch: SwitchMaterial
    private lateinit var reminderHint: TextView

    private var taskId: Int? = null
    private var selectedDate: LocalDate = LocalDate.now()
    private var selectedTime: LocalTime = LocalTime.of(9, 0)
    private var existingTask: Task? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit_task)
        SystemBarsHelper.apply(this, findViewById(R.id.rootForm))

        titleLayout = findViewById(R.id.layoutTitle)
        titleInput = findViewById(R.id.inputTitle)
        descriptionInput = findViewById(R.id.inputDescription)
        dateButton = findViewById(R.id.buttonChooseDate)
        timeButton = findViewById(R.id.buttonChooseTime)
        reminderSwitch = findViewById(R.id.switchReminder)
        reminderHint = findViewById(R.id.textReminderHint)

        taskId = intent.takeIf { it.hasExtra(EXTRA_TASK_ID) }?.getIntExtra(EXTRA_TASK_ID, -1)?.takeIf { it > 0 }
        intent.getStringExtra(EXTRA_DATE)?.let { incoming ->
            runCatching { LocalDate.parse(incoming) }.getOrNull()?.let { selectedDate = it }
        }

        findViewById<TextView>(R.id.textFormTitle).setText(
            if (taskId == null) R.string.new_task else R.string.edit_task
        )
        updateDateButton()
        updateTimeButton()

        dateButton.setOnClickListener { showDatePicker() }
        timeButton.setOnClickListener { showTimePicker() }
        reminderSwitch.setOnCheckedChangeListener { _, checked -> updateReminderHint(checked) }
        reminderHint.setOnClickListener {
            val settingsIntent = TaskAlarmManager.exactAlarmSettingsIntent(this)
            if (settingsIntent != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                runCatching { startActivity(settingsIntent) }
                    .onFailure { Toast.makeText(this, R.string.reminder_approximate, Toast.LENGTH_LONG).show() }
            }
        }

        findViewById<MaterialButton>(R.id.buttonSaveTask).setOnClickListener { saveTask() }
        findViewById<MaterialButton>(R.id.buttonCancelTask).setOnClickListener { finish() }

        taskId?.let { id ->
            viewModel.allTasks.observe(this) { tasks ->
                val found = tasks.firstOrNull { it.id == id }
                if (found != null && existingTask == null) {
                    existingTask = found
                    fillForm(found)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (::reminderSwitch.isInitialized) updateReminderHint(reminderSwitch.isChecked)
    }

    private fun fillForm(task: Task) {
        titleInput.setText(task.title)
        descriptionInput.setText(task.description)
        selectedDate = runCatching { LocalDate.parse(task.date) }.getOrDefault(LocalDate.now())
        selectedTime = runCatching { LocalTime.parse(task.time) }.getOrDefault(LocalTime.of(9, 0))
        reminderSwitch.isChecked = task.reminderEnabled
        updateDateButton()
        updateTimeButton()
        updateReminderHint(task.reminderEnabled)
    }

    private fun showDatePicker() {
        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                selectedDate = LocalDate.of(year, month + 1, dayOfMonth)
                updateDateButton()
            },
            selectedDate.year,
            selectedDate.monthValue - 1,
            selectedDate.dayOfMonth
        ).show()
    }

    private fun showTimePicker() {
        TimePickerDialog(
            this,
            { _, hour, minute ->
                selectedTime = LocalTime.of(hour, minute)
                updateTimeButton()
            },
            selectedTime.hour,
            selectedTime.minute,
            true
        ).show()
    }

    private fun updateDateButton() {
        val display = selectedDate.format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale("ru")))
        dateButton.text = "${getString(R.string.task_date)}: $display"
    }

    private fun updateTimeButton() {
        timeButton.text = "${getString(R.string.task_time)}: ${selectedTime.format(DateTimeFormatter.ofPattern("HH:mm"))}"
    }

    private fun updateReminderHint(checked: Boolean) {
        reminderHint.visibility = if (checked && !TaskAlarmManager.hasExactAlarmPermission(this)) android.view.View.VISIBLE else android.view.View.GONE
    }

    private fun saveTask() {
        val title = titleInput.text?.toString()?.trim().orEmpty()
        val description = descriptionInput.text?.toString()?.trim().orEmpty()
        titleLayout.error = null
        if (title.isBlank()) {
            titleLayout.error = getString(R.string.title_required)
            titleInput.requestFocus()
            return
        }

        if (runCatching { LocalDate.parse(selectedDate.toString()) }.isFailure) {
            Toast.makeText(this, R.string.date_invalid, Toast.LENGTH_SHORT).show()
            return
        }
        if (runCatching { LocalTime.parse(selectedTime.toString()) }.isFailure) {
            Toast.makeText(this, R.string.time_invalid, Toast.LENGTH_SHORT).show()
            return
        }

        val reminderEnabled = reminderSwitch.isChecked
        if (reminderEnabled && !LocalDateTime.of(selectedDate, selectedTime).isAfter(LocalDateTime.now())) {
            Toast.makeText(this, R.string.reminder_future_error, Toast.LENGTH_LONG).show()
            return
        }
        if (reminderEnabled && !TaskAlarmManager.hasExactAlarmPermission(this)) {
            MaterialAlertDialogBuilder(this)
                .setTitle(R.string.remind_me)
                .setMessage(R.string.reminder_approximate)
                .setPositiveButton(R.string.save) { _, _ -> persistTask(title, description, reminderEnabled) }
                .setNegativeButton(R.string.cancel, null)
                .setNeutralButton(R.string.exact_alarm_settings) { _, _ ->
                    TaskAlarmManager.exactAlarmSettingsIntent(this)?.let { runCatching { startActivity(it) } }
                }
                .show()
        } else {
            persistTask(title, description, reminderEnabled)
        }
    }

    private fun persistTask(title: String, description: String, reminderEnabled: Boolean) {
        val task = Task(
            id = existingTask?.id ?: taskId ?: 0,
            title = title,
            description = description,
            date = selectedDate.toString(),
            time = selectedTime.format(DateTimeFormatter.ofPattern("HH:mm")),
            isDone = existingTask?.isDone ?: false,
            reminderEnabled = reminderEnabled
        )
        setResult(RESULT_OK, Intent().putExtra(EXTRA_DATE, selectedDate.toString()))
        if (taskId == null) {
            viewModel.addTask(task) { finish() }
        } else {
            viewModel.updateTask(task) { finish() }
        }
    }

    companion object {
        const val EXTRA_TASK_ID = "extra_task_id"
        const val EXTRA_DATE = "extra_date"
    }
}
