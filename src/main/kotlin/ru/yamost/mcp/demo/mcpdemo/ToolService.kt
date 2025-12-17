package ru.yamost.mcp.demo.mcpdemo

import org.springframework.stereotype.Service

@Service
class ToolService {

    private val availableTools = listOf(
        ToolInfo(
            name = "square",
            description = "Возводит число в квадрат. Принимает число и возвращает его квадрат.",
            inputSchema = InputSchema(
                type = "object",
                properties = mapOf(
                    "number" to PropertySchema(
                        type = "number",
                        description = "Число для возведения в квадрат"
                    )
                ),
                required = listOf("number")
            ),
            fewShotExamples = listOf(
                FewShotExample(
                    request = "5 * 5 = ?",
                    params = mapOf("number" to 5)
                ),
                FewShotExample(
                    request = "Сколько будет -3 в квадрате",
                    params = mapOf("number" to -3),
                ),
                FewShotExample(
                    request = "Возведи 10 в квадрат",
                    params = mapOf("number" to 10),
                )
            ),
            returnParameters = ReturnParameters(
                type = "object",
                properties = mapOf(
                    "content" to PropertySchema(
                        type = "array",
                        description = "Массив элементов содержимого с результатом вычисления"
                    )
                ),
                description = "Возвращает объект с массивом content, содержащим текстовое описание результата возведения в квадрат"
            )
        )
    )

    fun listTools(): List<ToolInfo> {
        return availableTools
    }

    fun executeTool(toolName: String, arguments: Map<String, Any>): ToolCallResult {
        return when (toolName) {
            "square" -> executeSquare(arguments)
            else -> throw IllegalArgumentException("Unknown tool: $toolName")
        }
    }

    private fun executeSquare(arguments: Map<String, Any>): ToolCallResult {
        val number = arguments["number"] as? Number
            ?: throw IllegalArgumentException("Parameter 'number' is required and must be a number")

        val result = number.toDouble() * number.toDouble()

        return ToolCallResult(
            content = listOf(
                ContentItem(
                    type = "text",
                    text = "Квадрат числа $number равен $result"
                )
            )
        )
    }
}
