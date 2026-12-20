package com.example.calendar
// Этап 3. Главный экран и отображение календаря.

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private val viewModel: TaskViewModel by lazy {
        val repository = TaskRepository(AppDatabase.getInstance(applicationContext).taskDao())
        androidx.lifecycle.ViewModelProvider(
            this,
            TaskViewModelFactory(application, repository)
        ).get(TaskViewModel::class.java)
    }

    private lateinit var monthTitle: TextView
    private lateinit var selectedDateTitle: TextView
    private lateinit var emptyState: View
    private lateinit var emptyStateText: TextView
    private lateinit var calendarAdapter: CalendarAdapter
    private lateinit var taskAdapter: TaskAdapter
    private lateinit var taskRecycler: RecyclerView
    private lateinit var searchView: SearchView
    private lateinit var sortSpinner: Spinner

    private var currentMonth: YearMonth = YearMonth.now()
    private var selectedDate: LocalDate = LocalDate.now()
    private var currentQuery: String = ""

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        SystemBarsHelper.apply(this, findViewById(R.id.rootMain))

        monthTitle = findViewById(R.id.textMonthTitle)
        selectedDateTitle = findViewById(R.id.textSelectedDate)
        emptyState = findViewById(R.id.layoutEmptyState)
        emptyStateText = findViewById(R.id.textEmptyState)
        taskRecycler = findViewById(R.id.recyclerTasks)
        searchView = findViewById(R.id.searchTasks)
        sortSpinner = findViewById(R.id.spinnerSort)

        selectedDate = viewModel.selectedDateState.value
        currentMonth = YearMonth.from(selectedDate)
        currentQuery = viewModel.searchQueryState.value
        viewModel.setVisibleMonth(currentMonth)
        setupCalendar()
        setupTasks()
        setupControls()
        requestNotificationPermissionIfNeeded()
        renderMonthTitle()
        renderSelectedDateTitle()

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.datesWithTasks.collect { dates -> renderCalendar(dates) }
                }
                launch {
                    viewModel.tasksForSelectedDate.collect { tasks ->
                        taskAdapter.submitList(tasks)
                        emptyState.visibility = if (tasks.isEmpty()) View.VISIBLE else View.GONE
                        emptyStateText.setText(
                            if (currentQuery.isBlank()) R.string.empty_tasks else R.string.empty_search
                        )
                    }
                }
            }
        }
    }

    private fun setupCalendar() {
        val recycler = findViewById<RecyclerView>(R.id.recyclerCalendar)
        calendarAdapter = CalendarAdapter { date ->
            selectedDate = date
            currentMonth = YearMonth.from(date)
            viewModel.setSelectedDate(date)
            viewModel.setVisibleMonth(currentMonth)
            renderMonthTitle()
            renderSelectedDateTitle()
        }
        recycler.layoutManager = GridLayoutManager(this, 7)
        recycler.adapter = calendarAdapter
    }

    private fun setupTasks() {
        taskAdapter = TaskAdapter(
            onItemClick = { task ->
                startActivity(Intent(this, TaskDetailActivity::class.java).putExtra(TaskDetailActivity.EXTRA_TASK_ID, task.id))
            },
            onDoneChanged = { task, isDone -> viewModel.updateTask(task.copy(isDone = isDone)) }
        )
        taskRecycler.layoutManager = LinearLayoutManager(this)
        taskRecycler.adapter = taskAdapter
        ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder, target: RecyclerView.ViewHolder): Boolean = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.bindingAdapterPosition
                if (position == RecyclerView.NO_POSITION) return
                val task = taskAdapter.currentList.getOrNull(position)
                if (task == null) {
                    taskAdapter.notifyItemChanged(position)
                    return
                }
                MaterialAlertDialogBuilder(this@MainActivity)
                    .setTitle(R.string.confirm_delete_title)
                    .setMessage(R.string.confirm_delete_message)
                    .setNegativeButton(R.string.cancel) { _, _ -> taskAdapter.notifyItemChanged(position) }
                    .setPositiveButton(R.string.delete) { _, _ ->
                        viewModel.deleteTask(task)
                        android.widget.Toast.makeText(this@MainActivity, R.string.task_deleted, android.widget.Toast.LENGTH_SHORT).show()
                    }
                    .setOnCancelListener { taskAdapter.notifyItemChanged(position) }
                    .show()
            }
        }).attachToRecyclerView(taskRecycler)
    }

    private fun setupControls() {
        findViewById<MaterialButton>(R.id.buttonPreviousMonth).setOnClickListener {
            currentMonth = currentMonth.minusMonths(1)
            selectedDate = currentMonth.atDay(1)
            viewModel.setSelectedDate(selectedDate)
            viewModel.setVisibleMonth(currentMonth)
            renderMonthTitle()
            renderSelectedDateTitle()
        }
        findViewById<MaterialButton>(R.id.buttonNextMonth).setOnClickListener {
            currentMonth = currentMonth.plusMonths(1)
            selectedDate = currentMonth.atDay(1)
            viewModel.setSelectedDate(selectedDate)
            viewModel.setVisibleMonth(currentMonth)
            renderMonthTitle()
            renderSelectedDateTitle()
        }
        findViewById<MaterialButton>(R.id.buttonSettings).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
        findViewById<FloatingActionButton>(R.id.fabAddTask).setOnClickListener {
            startActivity(Intent(this, AddTaskActivity::class.java).putExtra(AddEditTaskActivity.EXTRA_DATE, selectedDate.toString()))
        }

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                currentQuery = query.orEmpty()
                viewModel.setSearchQuery(currentQuery)
                searchView.clearFocus()
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                currentQuery = newText.orEmpty()
                viewModel.setSearchQuery(currentQuery)
                return true
            }
        })

        val options = listOf(
            getString(R.string.sort_time),
            getString(R.string.sort_title),
            getString(R.string.sort_active)
        )
        val sortAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, options)
        sortAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        sortSpinner.adapter = sortAdapter
        sortSpinner.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) = Unit
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                viewModel.setSortOrder(
                    when (position) {
                        1 -> TaskSortOrder.TITLE
                        2 -> TaskSortOrder.ACTIVE_FIRST
                        else -> TaskSortOrder.TIME
                    }
                )
            }
        }
        sortSpinner.setSelection(
            when (viewModel.sortOrderState.value) {
                TaskSortOrder.TITLE -> 1
                TaskSortOrder.ACTIVE_FIRST -> 2
                else -> 0
            },
            false
        )
        searchView.setQuery(currentQuery, false)
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private fun renderMonthTitle() {
        monthTitle.text = currentMonth.atDay(1).format(DateTimeFormatter.ofPattern("LLLL yyyy", Locale("ru")))
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale("ru")) else it.toString() }
    }

    private fun renderSelectedDateTitle() {
        val formatter = DateTimeFormatter.ofPattern("d MMMM, EEEE", Locale("ru"))
        selectedDateTitle.text = selectedDate.format(formatter).replaceFirstChar {
            if (it.isLowerCase()) it.titlecase(Locale("ru")) else it.toString()
        }
    }

    private fun renderCalendar(datesWithTasks: Set<String>) {
        val items = mutableListOf<CalendarDayItem>()
        val firstDayOffset = currentMonth.atDay(1).dayOfWeek.value - 1
        repeat(firstDayOffset) { items += CalendarDayItem(null, false, false, false) }
        for (day in 1..currentMonth.lengthOfMonth()) {
            val date = currentMonth.atDay(day)
            items += CalendarDayItem(
                date = date,
                hasTasks = date.toString() in datesWithTasks,
                isSelected = date == selectedDate,
                isToday = date == LocalDate.now()
            )
        }
        while (items.size % 7 != 0) items += CalendarDayItem(null, false, false, false)
        calendarAdapter.submitItems(items)
    }
}
