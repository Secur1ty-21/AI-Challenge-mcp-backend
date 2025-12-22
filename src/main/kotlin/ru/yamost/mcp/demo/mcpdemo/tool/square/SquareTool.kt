package ru.yamost.mcp.demo.mcpdemo.tool.square

import org.springframework.stereotype.Component
import ru.yamost.mcp.demo.mcpdemo.ContentItem
import ru.yamost.mcp.demo.mcpdemo.FewShotExample
import ru.yamost.mcp.demo.mcpdemo.InputSchema
import ru.yamost.mcp.demo.mcpdemo.PropertySchema
import ru.yamost.mcp.demo.mcpdemo.ReturnParameters
import ru.yamost.mcp.demo.mcpdemo.ToolCallResult
import ru.yamost.mcp.demo.mcpdemo.ToolInfo
import ru.yamost.mcp.demo.mcpdemo.tool.Tool

@Component
class SquareTool : Tool {

    override fun getInfo(): ToolInfo {
        return ToolInfo(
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
                    request = "Возведение положительного числа в квадрат",
                    params = mapOf("number" to 5)
                ),
                FewShotExample(
                    request = "Возведение отрицательного числа в квадрат",
                    params = mapOf("number" to -3)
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
                description = "Возвращает объект с массивом content, содержащим текстовое описание результата"
            )
        )
    }

    override fun execute(arguments: Map<String, Any>): ToolCallResult {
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
