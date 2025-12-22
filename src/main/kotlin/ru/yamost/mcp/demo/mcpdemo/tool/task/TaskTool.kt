package ru.yamost.mcp.demo.mcpdemo.tool.task


import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import org.springframework.stereotype.Component
import ru.yamost.mcp.demo.mcpdemo.ContentItem
import ru.yamost.mcp.demo.mcpdemo.FewShotExample
import ru.yamost.mcp.demo.mcpdemo.InputSchema
import ru.yamost.mcp.demo.mcpdemo.PropertySchema
import ru.yamost.mcp.demo.mcpdemo.ReturnParameters
import ru.yamost.mcp.demo.mcpdemo.ToolCallResult
import ru.yamost.mcp.demo.mcpdemo.ToolInfo
import ru.yamost.mcp.demo.mcpdemo.tool.Tool
import ru.yamost.mcp.demo.mcpdemo.tool.task.controller.TaskService
import ru.yamost.mcp.demo.mcpdemo.tool.task.controller.model.TaskResponse
import java.time.LocalDate

@Component
class TasksTool(
    private val taskService: TaskService
) : Tool {

    private val objectMapper = jacksonObjectMapper()

    override fun getInfo(): ToolInfo {
        return ToolInfo(
            name = "tasks",
            description = "Управление задачами: создание, обновление, пометка выполненными, получение списка за день." +
                    "При удалении или выполнении задачи необходимо сначала получить список задач (action: list). В списке задач надо найти похожую задачу по описанию. После чего выполнить удаление по id (action:complete)",
            inputSchema = InputSchema(
                type = "object",
                properties = mapOf(
                    "action" to PropertySchema(
                        type = "string",
                        description = "Действие: create, update, complete, list"
                    ),
                    "title" to PropertySchema(
                        type = "string",
                        description = "Название задачи (для create и update). Обязательное поле. Заполняется в первую очередь."
                    ),
                    "description" to PropertySchema(
                        type = "string",
                        description = "Описание задачи (опционально для create и update). Заполняется если пользователь явно указал что необходимо добавить описание к задаче."
                    ),
                    "taskDate" to PropertySchema(
                        type = "string",
                        description = "Обязательное поле. Дата в формате ISO8601. Пример: 2025-12-20. Должны быть только цифры и - в формате YYYY-MM-DD"
                    ),
                    "id" to PropertySchema(
                        type = "number",
                        description = "ID задачи (для update и complete)"
                    )
                ),
                required = listOf("action")
            ),
            fewShotExamples = listOf(
                FewShotExample(
                    request = "Создание новой задачи",
                    params = mapOf(
                        "action" to "create",
                        "title" to "Купить продукты",
                        "description" to "Молоко, хлеб, яйца",
                        "taskDate" to "2025-12-18"
                    )
                ),
                FewShotExample(
                    request = "Обновление существующей задачи",
                    params = mapOf(
                        "action" to "update",
                        "id" to 1,
                        "title" to "Купить продукты и фрукты"
                    )
                ),
                FewShotExample(
                    request = "Пометка задачи как выполненной",
                    params = mapOf(
                        "action" to "complete",
                        "id" to 1
                    )
                ),
                FewShotExample(
                    request = "Получение списка задач за день",
                    params = mapOf(
                        "action" to "list"
                    )
                )
            ),
            returnParameters = ReturnParameters(
                type = "object",
                properties = mapOf(
                    "content" to PropertySchema(
                        type = "array",
                        description = "Массив с результатом операции в JSON формате"
                    )
                ),
                description = "Возвращает объект с массивом content, содержащим JSON результат операции с задачами"
            )
        )
    }

    override fun execute(arguments: Map<String, Any>): ToolCallResult {
        val action = arguments["action"] as? String
            ?: throw IllegalArgumentException("Parameter 'action' is required")

        val result = when (action) {
            "create" -> handleCreateTask(arguments)
            "update" -> handleUpdateTask(arguments)
            "complete" -> handleCompleteTask(arguments)
            "list" -> handleListTasks()
            else -> throw IllegalArgumentException("Unknown action: $action. Allowed: create, update, complete, list")
        }

        return ToolCallResult(
            content = listOf(
                ContentItem(
                    type = "text",
                    text = objectMapper.writeValueAsString(result)
                )
            )
        )
    }

    private fun handleCreateTask(arguments: Map<String, Any>): TaskResponse {
        val title = arguments["title"] as? String
            ?: throw IllegalArgumentException("Parameter 'title' is required for create action")
        val description = arguments["description"] as? String
        val taskDateStr = arguments["taskDate"] as? String ?: "2025-12-18"

        val taskDate = runCatching {
            LocalDate.parse(taskDateStr)
        }.getOrDefault(LocalDate.parse("2025-12-18"))

        return taskService.createTask(title, description, taskDate)
    }

    private fun handleUpdateTask(arguments: Map<String, Any>): TaskResponse {
        val id = (arguments["id"] as? Number)?.toLong()
            ?: throw IllegalArgumentException("Parameter 'id' is required for update action")
        val title = arguments["title"] as? String
        val description = arguments["description"] as? String
        val taskDateStr = arguments["taskDate"] as? String
        val taskDate = taskDateStr?.let { LocalDate.parse(it) }

        return taskService.updateTask(id, title, description, taskDate)
    }

    private fun handleCompleteTask(arguments: Map<String, Any>): TaskResponse {
        val id = (arguments["id"] as? Number)?.toLong()
            ?: throw IllegalArgumentException("Parameter 'id' is required for complete action")

        return taskService.completeTask(id)
    }

    private fun handleListTasks(): List<TaskResponse> {
        return taskService.getAllTasks()
    }
}
