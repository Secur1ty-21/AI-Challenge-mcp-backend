package ru.yamost.mcp.demo.mcpdemo

import com.fasterxml.jackson.annotation.JsonProperty

data class JsonRpcRequest(
    @JsonProperty("jsonrpc")
    val jsonrpc: String = "2.0",

    @JsonProperty("id")
    val id: Any,

    @JsonProperty("method")
    val method: String,

    @JsonProperty("params")
    val params: Map<String, Any>? = null
)

data class JsonRpcResponse(
    @JsonProperty("jsonrpc")
    val jsonrpc: String = "2.0",

    @JsonProperty("id")
    val id: Any,

    @JsonProperty("result")
    val result: Any? = null,

    @JsonProperty("error")
    val error: JsonRpcError? = null
)

data class JsonRpcError(
    @JsonProperty("code")
    val code: Int,

    @JsonProperty("message")
    val message: String,

    @JsonProperty("data")
    val data: Any? = null
)

// MCP specific DTOs
data class InitializeParams(
    val protocolVersion: String,
    val capabilities: Map<String, Any>,
    val clientInfo: ClientInfo
)

data class ClientInfo(
    val name: String,
    val version: String
)

data class InitializeResult(
    val protocolVersion: String = "2024-11-05",
    val capabilities: ServerCapabilities,
    val serverInfo: ServerInfo
)

data class ServerCapabilities(
    val tools: ToolCapabilities = ToolCapabilities()
)

data class ToolCapabilities(
    val listChanged: Boolean = true
)

data class ServerInfo(
    val name: String = "mcp-spring-server",
    val version: String = "1.0.0"
)

data class ToolInfo(
    val name: String,
    val description: String,
    val inputSchema: InputSchema,
    val fewShotExamples: List<FewShotExample>? = null,
    val returnParameters: ReturnParameters? = null
)

data class InputSchema(
    val type: String = "object",
    val properties: Map<String, PropertySchema>,
    val required: List<String> = emptyList()
)

data class FewShotExample(
    val request: String,
    val params: Map<String, Any>,
)

data class ReturnParameters(
    val type: String = "object",
    val properties: Map<String, PropertySchema>,
    val description: String? = null
)

data class PropertySchema(
    val type: String,
    val description: String
)

data class ToolsListResult(
    val tools: List<ToolInfo>
)

data class ToolCallParams(
    val name: String,
    val arguments: Map<String, Any>
)

data class ToolCallResult(
    val content: List<ContentItem>
)

data class ContentItem(
    val type: String = "text",
    val text: String
)
