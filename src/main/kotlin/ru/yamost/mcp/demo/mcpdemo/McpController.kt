package ru.yamost.mcp.demo.mcpdemo

import org.springframework.http.HttpHeaders
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/mcp")
class McpController(
    private val sessionService: McpSessionService,
    private val toolService: ToolService
) {
    /**
     * Единственный endpoint для всех MCP операций
     * POST /mcp
     * Метод определяется параметром "method" в JSON-RPC запросе
     */
    @PostMapping
    fun handleMcpRequest(
        @RequestHeader(value = "Mcp-Session-Id", required = false) sessionId: String?,
        @RequestBody request: JsonRpcRequest
    ): ResponseEntity<JsonRpcResponse> {

        return when (request.method) {
            "initialize" -> handleInitialize(request)
            "tools/list" -> handleToolsList(sessionId, request)
            "tools/call" -> handleToolsCall(sessionId, request)
            else -> ResponseEntity.badRequest().body(
                JsonRpcResponse(
                    jsonrpc = "2.0",
                    id = request.id,
                    error = JsonRpcError(
                        code = -32601,
                        message = "Method not found: ${request.method}"
                    )
                )
            )
        }
    }

    /**
     * Обработка метода initialize
     * Session ID возвращается в header Mcp-Session-Id
     */
    private fun handleInitialize(request: JsonRpcRequest): ResponseEntity<JsonRpcResponse> {
        return try {
            val params = request.params ?: throw IllegalArgumentException("Params are required")

            // Парсим параметры инициализации
            val clientInfo = ClientInfo(
                name = (params["clientInfo"] as? Map<*, *>)?.get("name") as? String ?: "unknown",
                version = (params["clientInfo"] as? Map<*, *>)?.get("version") as? String ?: "1.0.0"
            )

            // Создаем сессию
            val sessionId = sessionService.createSession(clientInfo)

            // Формируем ответ БЕЗ sessionId в body
            val result = InitializeResult(
                protocolVersion = "2024-11-05",
                capabilities = ServerCapabilities(
                    tools = ToolCapabilities(listChanged = true)
                ),
                serverInfo = ServerInfo(
                    name = "mcp-spring-server",
                    version = "1.0.0"
                )
            )

            // Возвращаем session ID в header
            val headers = HttpHeaders()
            headers.set("Mcp-Session-Id", sessionId)

            ResponseEntity.ok()
                .headers(headers)
                .body(
                    JsonRpcResponse(
                        jsonrpc = "2.0",
                        id = request.id,
                        result = result
                    )
                )
        } catch (e: Exception) {
            ResponseEntity.badRequest().body(
                JsonRpcResponse(
                    jsonrpc = "2.0",
                    id = request.id,
                    error = JsonRpcError(
                        code = -32602,
                        message = "Invalid params: ${e.message}"
                    )
                )
            )
        }
    }

    /**
     * Обработка метода tools/list
     * Требует валидный Mcp-Session-Id в header
     */
    private fun handleToolsList(
        sessionId: String?,
        request: JsonRpcRequest
    ): ResponseEntity<JsonRpcResponse> {
        return try {
            // Валидация сессии
            if (sessionId == null || !sessionService.validateSession(sessionId)) {
                return ResponseEntity.status(401).body(
                    JsonRpcResponse(
                        jsonrpc = "2.0",
                        id = request.id,
                        error = JsonRpcError(
                            code = -32001,
                            message = "Invalid or expired session"
                        )
                    )
                )
            }

            val tools = toolService.listTools()
            val result = ToolsListResult(tools = tools)

            ResponseEntity.ok(
                JsonRpcResponse(
                    jsonrpc = "2.0",
                    id = request.id,
                    result = result
                )
            )
        } catch (e: Exception) {
            ResponseEntity.badRequest().body(
                JsonRpcResponse(
                    jsonrpc = "2.0",
                    id = request.id,
                    error = JsonRpcError(
                        code = -32603,
                        message = "Internal error: ${e.message}"
                    )
                )
            )
        }
    }

    /**
     * Обработка метода tools/call
     * Требует валидный Mcp-Session-Id в header
     */
    private fun handleToolsCall(
        sessionId: String?,
        request: JsonRpcRequest
    ): ResponseEntity<JsonRpcResponse> {
        return try {
            // Валидация сессии
            if (sessionId == null || !sessionService.validateSession(sessionId)) {
                return ResponseEntity.status(401).body(
                    JsonRpcResponse(
                        jsonrpc = "2.0",
                        id = request.id,
                        error = JsonRpcError(
                            code = -32001,
                            message = "Invalid or expired session"
                        )
                    )
                )
            }

            val params = request.params ?: throw IllegalArgumentException("Params are required")
            val toolName = params["name"] as? String
                ?: throw IllegalArgumentException("Tool name is required")
            val arguments = params["arguments"] as? Map<String, Any> ?: emptyMap()

            val result = toolService.executeTool(toolName, arguments)

            ResponseEntity.ok(
                JsonRpcResponse(
                    jsonrpc = "2.0",
                    id = request.id,
                    result = result
                )
            )
        } catch (e: IllegalArgumentException) {
            ResponseEntity.badRequest().body(
                JsonRpcResponse(
                    jsonrpc = "2.0",
                    id = request.id,
                    error = JsonRpcError(
                        code = -32602,
                        message = "Invalid params: ${e.message}"
                    )
                )
            )
        } catch (e: Exception) {
            ResponseEntity.badRequest().body(
                JsonRpcResponse(
                    jsonrpc = "2.0",
                    id = request.id,
                    error = JsonRpcError(
                        code = -32603,
                        message = "Internal error: ${e.message}"
                    )
                )
            )
        }
    }
}


