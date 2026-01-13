package ru.yamost.mcp.demo.mcpdemo.tool.embedding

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
import ru.yamost.mcp.demo.mcpdemo.tool.embedding.service.DocumentIndexingService

@Component
class EmbeddingTool(
    private val indexingService: DocumentIndexingService,
    private val config: EmbeddingConfig
) : Tool {

    private val objectMapper = jacksonObjectMapper()

    override fun getInfo(): ToolInfo {
        return ToolInfo(
            name = "embeddings",
            description = "Индексация локальных документов с генерацией embeddings через Ollama. " +
                    "Поддерживает создание индекса, поиск похожих документов и получение статистики.",
            inputSchema = InputSchema(
                type = "object",
                properties = mapOf(
                    "action" to PropertySchema(
                        type = "string",
                        description = "Действие: index, search, stats"
                    ),
                    "query" to PropertySchema(
                        type = "string",
                        description = "Поисковый запрос (для action: search)"
                    ),
                    "limit" to PropertySchema(
                        type = "number",
                        description = "Максимальное количество результатов поиска (по умолчанию 10)"
                    ),
                    "similarityThreshold" to PropertySchema(
                        type = "number",
                        description = "Минимальный порог схожести (по умолчанию 0.3)"
                    )
                ),
                required = listOf("action")
            ),
            fewShotExamples = listOf(
                FewShotExample(
                    request = "Индексировать документы из директории",
                    params = mapOf(
                        "action" to "index"
                    )
                ),
                FewShotExample(
                    request = "Найти похожие документы",
                    params = mapOf(
                        "action" to "search",
                        "query" to "Tool classes",
                        "limit" to 10
                    )
                ),
                FewShotExample(
                    request = "Получить статистику индекса",
                    params = mapOf(
                        "action" to "stats"
                    )
                )
            ),
            returnParameters = ReturnParameters(
                type = "object",
                properties = mapOf(
                    "content" to PropertySchema(
                        type = "array",
                        description = "Результат операции в JSON формате"
                    )
                ),
                description = "Возвращает результат индексации, поиска или статистики"
            )
        )
    }

    override fun execute(arguments: Map<String, Any>): ToolCallResult {
        val action = arguments["action"] as? String
            ?: throw IllegalArgumentException("Parameter 'action' is required")

        val result = when (action) {
            "index" -> handleIndex(arguments)
            "search" -> handleSearch(arguments)
            "stats" -> handleStats()
            else -> throw IllegalArgumentException("Unknown action: $action. Allowed: index, search, stats")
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

    private fun handleIndex(arguments: Map<String, Any>): Any {
        val directoryPath = arguments["directoryPath"] as? String

        return try {
            indexingService.indexDocuments(directoryPath)
        } catch (e: Exception) {
            mapOf(
                "success" to false,
                "message" to "Indexing failed: ${e.message}"
            )
        }
    }

    private fun handleSearch(arguments: Map<String, Any>): Any {
        val query = arguments["query"] as? String
            ?: throw IllegalArgumentException("Parameter 'query' is required for search action")

        val limit = (arguments["limit"] as? Number)?.toInt() ?: config.defaultLimit
        val similarityThreshold = (arguments["similarityThreshold"] as? Number)?.toDouble() ?: config.similarityThreshold

        return try {
            val results = indexingService.searchSimilar(query, limit, similarityThreshold)
            mapOf(
                "success" to true,
                "query" to query,
                "threshold" to similarityThreshold,
                "resultsCount" to results.size,
                "results" to results.map { result ->
                    mapOf(
                        "fileName" to result.fileName,
                        "filePath" to result.filePath,
                        "chunkIndex" to result.chunkIndex,
                        "content" to result.content,
                        "similarityScore" to "%.3f".format(result.similarityScore)
                    )
                }
            )
        } catch (e: Exception) {
            mapOf(
                "success" to false,
                "message" to "Search failed: ${e.message}"
            )
        }
    }

    private fun handleStats(): Any {
        return try {
            indexingService.getIndexStats()
        } catch (e: Exception) {
            mapOf(
                "success" to false,
                "message" to "Failed to get stats: ${e.message}"
            )
        }
    }
}
