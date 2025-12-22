package ru.yamost.mcp.demo.mcpdemo.tool

import ru.yamost.mcp.demo.mcpdemo.ToolCallResult
import ru.yamost.mcp.demo.mcpdemo.ToolInfo

interface Tool {
    fun getInfo(): ToolInfo
    fun execute(arguments: Map<String, Any>): ToolCallResult
}