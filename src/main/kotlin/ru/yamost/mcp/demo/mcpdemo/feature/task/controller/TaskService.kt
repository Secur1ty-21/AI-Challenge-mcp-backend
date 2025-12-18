package ru.yamost.mcp.demo.mcpdemo.feature.task.controller

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.yamost.mcp.demo.mcpdemo.feature.task.controller.model.TaskResponse
import ru.yamost.mcp.demo.mcpdemo.feature.task.db.TaskRepository
import ru.yamost.mcp.demo.mcpdemo.feature.task.db.model.Task
import java.time.LocalDate
import java.time.LocalDateTime

@Service
@Transactional
class TaskService(
    private val taskRepository: TaskRepository
) {
    fun createTask(title: String, description: String?, taskDate: LocalDate): TaskResponse {
        val task = Task(
            title = title,
            description = description,
            taskDate = taskDate
        )
        val saved = taskRepository.save(task)
        return saved.toResponse()
    }

    fun updateTask(id: Long, title: String?, description: String?, taskDate: LocalDate?): TaskResponse {
        val task = taskRepository.findById(id).orElseThrow {
            IllegalArgumentException("Task with id $id not found")
        }

        title?.let { task.title = it }
        description?.let { task.description = it }
        taskDate?.let { task.taskDate = it }
        task.updatedAt = LocalDateTime.now()

        val updated = taskRepository.save(task)
        return updated.toResponse()
    }

    fun completeTask(id: Long): TaskResponse {
        val task = taskRepository.findById(id).orElseThrow {
            IllegalArgumentException("Task with id $id not found")
        }

        task.completed = true
        task.updatedAt = LocalDateTime.now()

        val updated = taskRepository.save(task)
        return updated.toResponse()
    }

    fun getAllTasks(): List<TaskResponse> {
        return taskRepository.findAll().map { it.toResponse() }
    }

    private fun Task.toResponse() = TaskResponse(
        id = id,
        title = title,
        description = description,
        taskDate = taskDate.toString(),
        completed = completed,
        createdAt = createdAt.toString(),
        updatedAt = updatedAt.toString()
    )
}

