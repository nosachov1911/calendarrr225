package com.example.calendar
// Этап 3. Реализовано управление состоянием задач.

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.YearMonth


enum class TaskSortOrder { TIME, TITLE, ACTIVE_FIRST }

@OptIn(ExperimentalCoroutinesApi::class)
class TaskViewModel(
    application: Application,
    private val repository: TaskRepository
) : AndroidViewModel(application) {
    private val allTasksFlow = repository.observeAllTasks()

    /** Наблюдаемый полный список используется экраном деталей и отладки. */
    val allTasks: LiveData<List<Task>> = allTasksFlow.asLiveData()

    private val selectedDate = MutableStateFlow(LocalDate.now())
    private val monthPrefix = MutableStateFlow(YearMonth.now().toString())
    private val searchQuery = MutableStateFlow("")
    private val sortOrder = MutableStateFlow(TaskSortOrder.TIME)

    val selectedDateState = selectedDate.asStateFlow()
    val searchQueryState = searchQuery.asStateFlow()
    val sortOrderState = sortOrder.asStateFlow()

    val tasksForSelectedDate = combine(
        selectedDate.flatMapLatest { date -> repository.observeTasksForDate(date.toString()) },
        searchQuery,
        sortOrder
    ) { tasks, query, order ->
        val filtered = tasks.filter { task ->
            query.isBlank() || task.title.contains(query, ignoreCase = true) ||
                task.description.contains(query, ignoreCase = true)
        }
        when (order) {
            TaskSortOrder.TIME -> filtered.sortedWith(compareBy<Task> { it.time }.thenBy { it.title.lowercase() })
            TaskSortOrder.TITLE -> filtered.sortedBy { it.title.lowercase() }
            TaskSortOrder.ACTIVE_FIRST -> filtered.sortedWith(compareBy<Task> { it.isDone }.thenBy { it.time })
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val datesWithTasks = monthPrefix
        .flatMapLatest { prefix -> repository.observeDatesWithTasks(prefix) }
        .map { it.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    fun setSelectedDate(date: LocalDate) {
        selectedDate.value = date
    }

    fun setVisibleMonth(month: YearMonth) {
        monthPrefix.value = month.toString()
    }

    fun setSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun setSortOrder(order: TaskSortOrder) {
        sortOrder.value = order
    }

    fun addTask(task: Task, onComplete: (() -> Unit)? = null) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                val newId = repository.insert(task)
                if (task.reminderEnabled) {
                    TaskAlarmManager.schedule(getApplication<Application>(), task.copy(id = newId))
                }
            }
            onComplete?.invoke()
        }
    }

    fun updateTask(task: Task, onComplete: (() -> Unit)? = null) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                TaskAlarmManager.cancel(getApplication<Application>(), task.id)
                repository.update(task)
                if (task.reminderEnabled) TaskAlarmManager.schedule(getApplication<Application>(), task)
            }
            onComplete?.invoke()
        }
    }

    fun deleteTask(task: Task, onComplete: (() -> Unit)? = null) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                TaskAlarmManager.cancel(getApplication<Application>(), task.id)
                repository.delete(task)
            }
            onComplete?.invoke()
        }
    }
}
