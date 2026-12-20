package com.example.calendar
// Этап 3. Отображение и обработка календарных дней.

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
import com.google.android.material.color.MaterialColors
import java.time.LocalDate

data class CalendarDayItem(
    val date: LocalDate?,
    val hasTasks: Boolean,
    val isSelected: Boolean,
    val isToday: Boolean
)

class CalendarAdapter(
    private val onDayClick: (LocalDate) -> Unit
) : RecyclerView.Adapter<CalendarAdapter.DayViewHolder>() {
    private var items: List<CalendarDayItem> = emptyList()

    fun submitItems(newItems: List<CalendarDayItem>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DayViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_calendar_day, parent, false)
        return DayViewHolder(view)
    }

    override fun onBindViewHolder(holder: DayViewHolder, position: Int) {
        val item = items[position]
        if (item.date == null) {
            holder.card.visibility = View.INVISIBLE
            holder.card.setOnClickListener(null)
            return
        }
        holder.card.visibility = View.VISIBLE
        holder.dayNumber.text = item.date.dayOfMonth.toString()
        holder.taskDot.visibility = if (item.hasTasks) View.VISIBLE else View.GONE
        holder.card.setCardBackgroundColor(
            if (item.isSelected) MaterialColors.getColor(holder.card, com.google.android.material.R.attr.colorPrimaryContainer)
            else MaterialColors.getColor(holder.card, com.google.android.material.R.attr.colorSurface)
        )
        holder.dayNumber.setTextColor(
            if (item.isSelected) MaterialColors.getColor(holder.card, com.google.android.material.R.attr.colorOnPrimaryContainer)
            else MaterialColors.getColor(holder.card, com.google.android.material.R.attr.colorOnSurface)
        )
        holder.card.strokeWidth = if (item.isToday) 2 else 0
        holder.card.strokeColor = androidx.core.content.ContextCompat.getColor(holder.card.context, R.color.primary)
        holder.card.setOnClickListener { onDayClick(item.date) }
    }

    override fun getItemCount(): Int = items.size

    class DayViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val card: MaterialCardView = view.findViewById(R.id.dayCard)
        val dayNumber: TextView = view.findViewById(R.id.textDayNumber)
        val taskDot: View = view.findViewById(R.id.viewTaskDot)
    }
}

