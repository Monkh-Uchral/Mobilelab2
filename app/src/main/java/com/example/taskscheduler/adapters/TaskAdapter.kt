package com.example.taskscheduler.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.taskscheduler.R
import com.example.taskscheduler.database.Task
import android.widget.ImageButton

class TaskAdapter(
    private var tasks: List<Task>,
    private val onChecked: (Task, Boolean) -> Unit,
    private val onDelete: (Task) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    inner class TaskViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle: TextView = view.findViewById(R.id.tvTaskTitle)
        val tvDate: TextView = view.findViewById(R.id.tvTaskDate)
        val tvTime: TextView = view.findViewById(R.id.tvTaskTime)
        val tvCategory: TextView = view.findViewById(R.id.tvTaskCategory)
        val cbComplete: CheckBox = view.findViewById(R.id.cbTaskComplete)
        val indicatorDot: View = view.findViewById(R.id.viewDot)
        val btnDelete: ImageButton = view.findViewById(R.id.btnDeleteTask)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = tasks[position]
        holder.tvTitle.text = task.title
        holder.tvDate.text = task.date
        holder.tvTime.text = "${task.startTime} - ${task.endTime}"
        holder.tvCategory.text = task.category
        holder.cbComplete.isChecked = task.isCompleted
        holder.btnDelete.setOnClickListener {
            onDelete(task)
        }

        val color = when (task.category) {
            "Work" -> Color.parseColor("#E8536A")
            "Life" -> Color.parseColor("#F5A623")
            "Study" -> Color.parseColor("#4A90D9")
            else -> Color.parseColor("#9E9E9E")
        }
        holder.indicatorDot.setBackgroundColor(color)
        holder.tvCategory.setTextColor(color)

        holder.cbComplete.setOnCheckedChangeListener { _, isChecked ->
            onChecked(task, isChecked)
        }


        holder.itemView.setOnLongClickListener {
            onDelete(task)
            true
        }
    }

    override fun getItemCount() = tasks.size

    fun updateTasks(newTasks: List<Task>) {
        tasks = newTasks
        notifyDataSetChanged()
    }
}