package com.example.calendar
// Этап 2. Разработано управление хранением данных задач.

import kotlinx.coroutines.flow.Flow

/** Единственная точка доступа бизнес-слоя к Room DAO. */
class TaskRepository(private val taskDao: TaskDao) {
    fun observeAllTasks(): Flow<List<Task>> = taskDao.observeAllTasks()
    fun observeTaskById(id: Int): Flow<Task?> = taskDao.observeTaskById(id)
    fun observeTasksForDate(date: String): Flow<List<Task>> = taskDao.observeTasksForDate(date)
    fun observeDatesWithTasks(monthPrefix: String): Flow<List<String>> =
        taskDao.observeDatesWithTasks(monthPrefix)

    suspend fun insert(task: Task): Int = taskDao.insert(task).toInt()
    suspend fun update(task: Task) = taskDao.update(task)
    suspend fun delete(task: Task) = taskDao.delete(task)
    suspend fun getAllTasksSnapshot(): List<Task> = taskDao.getAllTasksSnapshot()
}
