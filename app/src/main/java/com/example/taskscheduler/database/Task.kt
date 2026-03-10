package com.example.taskscheduler.database

data class Task(
    val id: Int = 0,
    val title: String,
    val description: String,
    val date: String,
    val startTime: String,
    val endTime: String,
    val category: String,  // "Work", "Life", "Study"
    val priority: Int = 1, // 1=Low, 2=Medium, 3=High
    val isCompleted: Boolean = false,
    val remindMe: Boolean = false,
    val projectId: Int = -1
)

data class Project(
    val id: Int = 0,
    val title: String,
    val description: String,
    val deadline: String,
    val totalTasks: Int = 0,
    val completedTasks: Int = 0,
    val color: String = "#E8536A"
)