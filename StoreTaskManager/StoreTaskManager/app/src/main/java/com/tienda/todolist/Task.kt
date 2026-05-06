package com.tienda.todolist

data class Task(
    val id: Long,
    val title: String,
    val description: String = "",
    val priority: Priority = Priority.MEDIUM,
    val deadline: String? = null,
    val assignedTo: String? = null,
    val isCompleted: Boolean = false
)

enum class Priority {
    HIGH, MEDIUM, LOW
}
