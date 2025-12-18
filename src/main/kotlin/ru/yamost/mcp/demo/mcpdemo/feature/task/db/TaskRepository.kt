package ru.yamost.mcp.demo.mcpdemo.feature.task.db

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import ru.yamost.mcp.demo.mcpdemo.feature.task.db.model.Task
import java.time.LocalDate

@Repository
interface TaskRepository : JpaRepository<Task, Long> {

    fun findByTaskDate(taskDate: LocalDate): List<Task>

    fun findByTaskDateAndCompleted(taskDate: LocalDate, completed: Boolean): List<Task>

    fun findByCompletedOrderByTaskDateDesc(completed: Boolean): List<Task>
}
