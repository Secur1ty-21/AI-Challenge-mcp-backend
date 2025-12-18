package ru.yamost.mcp.demo.mcpdemo.feature.task.controller.model

data class CreateTaskRequest(
    val title: String,
    val description: String? = null,
    val taskDate: String  // формат: "2025-12-18"
)

data class UpdateTaskRequest(
    val id: Long,
    val title: String? = null,
    val description: String? = null,
    val taskDate: String? = null
)

data class CompleteTaskRequest(
    val id: Long
)

data class TaskResponse(
    val id: Long,
    val title: String,
    val description: String?,
    val taskDate: String,
    val completed: Boolean,
    val createdAt: String,
    val updatedAt: String
)
