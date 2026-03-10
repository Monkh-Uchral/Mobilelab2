package com.example.taskscheduler.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.taskscheduler.R
import com.example.taskscheduler.database.Project

class ProjectAdapter(
    private var projects: List<Project>,
    private val onDelete: (Project) -> Unit
) : RecyclerView.Adapter<ProjectAdapter.ProjectViewHolder>() {

    inner class ProjectViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle: TextView = view.findViewById(R.id.tvProjectTitle)
        val tvStatus: TextView = view.findViewById(R.id.tvProjectStatus)
        val tvProgress: TextView = view.findViewById(R.id.tvProjectProgress)
        val tvDeadline: TextView = view.findViewById(R.id.tvProjectDeadline)
        val progressBar: ProgressBar = view.findViewById(R.id.progressProject)
        val colorStripe: View = view.findViewById(R.id.viewColorStripe)
        val btnDelete: ImageButton = view.findViewById(R.id.btnDeleteProject)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProjectViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_project, parent, false)
        return ProjectViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProjectViewHolder, position: Int) {
        val project = projects[position]
        holder.tvTitle.text = project.title
        holder.tvStatus.text = "In progress"
        holder.tvDeadline.text = "${project.deadline}"

        val progress = if (project.totalTasks > 0)
            (project.completedTasks * 100) / project.totalTasks else 0
        holder.progressBar.progress = progress
        holder.tvProgress.text = "${project.completedTasks}/${project.totalTasks} completed"

        try {
            holder.colorStripe.setBackgroundColor(Color.parseColor(project.color))
        } catch (e: Exception) {
            holder.colorStripe.setBackgroundColor(Color.parseColor("#E8536A"))
        }

        // Устгах товч
        holder.btnDelete.setOnClickListener {
            onDelete(project)
        }
    }

    override fun getItemCount() = projects.size

    fun updateProjects(newProjects: List<Project>) {
        projects = newProjects
        notifyDataSetChanged()
    }
}