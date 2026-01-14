package com.lazy.coroutines

import com.lazy.coroutines.TaskState.*

data class TaskDashboardState(
    val canStartProcesses: Boolean = false,
    val user: TaskState = Idle,
    val notifications: TaskState = Idle,
    val recommendations: TaskState = Idle,
)
