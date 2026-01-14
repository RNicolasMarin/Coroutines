package com.lazy.coroutines

sealed class TaskState {
    object Idle : TaskState()
    object Loading : TaskState()
    data class Success(val value: String) : TaskState()
    data class Error(val message: String) : TaskState()
    object Cancelled : TaskState()
}

fun TaskState.canPressButton(): Boolean {
    return when (this) {
        TaskState.Idle, is TaskState.Success, is TaskState.Error, TaskState.Cancelled -> true
        else -> false
    }
}