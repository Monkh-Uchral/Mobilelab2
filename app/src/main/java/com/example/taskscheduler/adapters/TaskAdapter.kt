package com.example.taskscheduler.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.taskscheduler.database.Task
import com.example.taskscheduler.databinding.ItemTaskBinding
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

class TaskAdapter(
    private var tasks: List<Task>,
    private val onTaskChecked: (Task, Boolean) -> Unit,
    private val onTaskDeleted: (Task) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    inner class TaskViewHolder(val binding: ItemTaskBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = tasks[position]
        with(holder.binding) {
            tvTaskTitle.text = task.title
            tvTaskDate.text = task.date
            tvTaskTime.text = "${task.startTime} - ${task.endTime}"
            tvTaskCategory.text = task.category

            // Category badge color
            val categoryColor = when (task.category) {
                "Work" -> "#E8536A"
                "Life" -> "#FFA726"
                "Study" -> "#66BB6A"
                else -> "#9E9E9E"
            }
            tvTaskCategory.setBackgroundColor(Color.parseColor(categoryColor))
            viewPriorityBar.setBackgroundColor(Color.parseColor(categoryColor))

            // Time remaining calculation
            calculateTimeRemaining(task, holder)

            cbTaskComplete.isChecked = task.isCompleted
            cbTaskComplete.setOnCheckedChangeListener { _, isChecked ->
                onTaskChecked(task, isChecked)
            }

            btnDeleteTask.setOnClickListener {
                onTaskDeleted(task)
            }
        }
    }

    private fun calculateTimeRemaining(task: Task, holder: TaskViewHolder) {
        try {
            val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
            val taskDateTime = dateFormat.parse("${task.date} ${task.endTime}")
            val currentTime = Date()

            if (taskDateTime != null && taskDateTime.after(currentTime)) {
                val diff = taskDateTime.time - currentTime.time
                val hours = TimeUnit.MILLISECONDS.toHours(diff)
                val minutes = TimeUnit.MILLISECONDS.toMinutes(diff) % 60

                holder.binding.layoutTimeRemaining.visibility = View.VISIBLE
                holder.binding.tvTimeRemaining.text = when {
                    hours > 24 -> "Due in ${hours / 24} days"
                    hours > 0 -> "Due in ${hours}h ${minutes}m"
                    else -> "Due in ${minutes}m"
                }
            } else {
                holder.binding.layoutTimeRemaining.visibility = View.GONE
            }
        } catch (e: Exception) {
            holder.binding.layoutTimeRemaining.visibility = View.GONE
        }
    }

    override fun getItemCount() = tasks.size

    fun updateTasks(newTasks: List<Task>) {
        tasks = newTasks
        notifyDataSetChanged()
    }
}