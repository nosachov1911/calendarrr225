package com.example.calendar
// Этап 3. Отображение списка задач пользователя.

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView

class TaskAdapter(
    private val onItemClick: (Task) -> Unit,
    private val onDoneChanged: (Task, Boolean) -> Unit
) : ListAdapter<Task, TaskAdapter.TaskViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = getItem(position)
        holder.title.text = task.title
        holder.description.text = task.description.ifBlank { "Без описания" }
        holder.time.text = task.time
        holder.reminder.visibility = if (task.reminderEnabled) View.VISIBLE else View.GONE
        holder.title.alpha = if (task.isDone) 0.55f else 1f
        holder.title.paint.isStrikeThruText = task.isDone
        holder.checkbox.setOnCheckedChangeListener(null)
        holder.checkbox.isChecked = task.isDone
        holder.checkbox.setOnCheckedChangeListener { _, checked ->
            if (checked != task.isDone) onDoneChanged(task, checked)
        }
        holder.card.setOnClickListener { onItemClick(task) }
    }

    class TaskViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val card: MaterialCardView = view.findViewById(R.id.cardTask)
        val title: TextView = view.findViewById(R.id.textTaskTitle)
        val description: TextView = view.findViewById(R.id.textTaskDescription)
        val time: TextView = view.findViewById(R.id.textTaskTime)
        val reminder: TextView = view.findViewById(R.id.textTaskReminder)
        val checkbox: CheckBox = view.findViewById(R.id.checkTaskDone)
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Task>() {
            override fun areItemsTheSame(oldItem: Task, newItem: Task): Boolean = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: Task, newItem: Task): Boolean = oldItem == newItem
        }
    }
}
