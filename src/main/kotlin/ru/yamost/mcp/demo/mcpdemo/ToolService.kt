package ru.yamost.mcp.demo.mcpdemo

// ToolService.kt

import org.springframework.stereotype.Service
import ru.yamost.mcp.demo.mcpdemo.tool.Tool

@Service
class ToolService(
    private val tools: List<Tool>
) {
    private val toolsMap: Map<String, Tool> = tools.associateBy { it.getInfo().name }

    fun listTools(): List<ToolInfo> {
        return tools.map { it.getInfo() }
    }

    fun executeTool(toolName: String, arguments: Map<String, Any>): ToolCallResult {
        val tool = toolsMap[toolName]
            ?: throw IllegalArgumentException("Unknown tool: $toolName. Available tools: ${toolsMap.keys}")

        return tool.execute(arguments)
    }
}
