package com.example.calendar
// Этап 2. Реализовано взаимодействие с базой данных.

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: Task): Long

    @Update
    suspend fun update(task: Task)

    @Delete
    suspend fun delete(task: Task)

    @Query("DELETE FROM tasks WHERE id = :taskId")
    suspend fun deleteById(taskId: Int)

    @Query("SELECT * FROM tasks ORDER BY date ASC, time ASC")
    fun observeAllTasks(): Flow<List<Task>>

    @Query("SELECT * FROM tasks WHERE id = :taskId LIMIT 1")
    fun observeTaskById(taskId: Int): Flow<Task?>

    @Query("SELECT * FROM tasks WHERE date = :selectedDate ORDER BY time ASC")
    fun observeTasksForDate(selectedDate: String): Flow<List<Task>>

    @Query("SELECT date FROM tasks WHERE date LIKE :monthPrefix || '%' GROUP BY date")
    fun observeDatesWithTasks(monthPrefix: String): Flow<List<String>>

    @Query("SELECT * FROM tasks")
    suspend fun getAllTasksSnapshot(): List<Task>
}
