package ru.yamost.mcp.demo.mcpdemo.tool.embedding

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.stereotype.Component

@Component
@ConfigurationProperties(prefix = "embedding")
class EmbeddingConfig {
    var documentsPath: String = ""
    var ollamaUrl: String = "http://localhost:11434"
    var ollamaModel: String = "nomic-embed-text"
    var chunkSize: Int = 64
    var chunkOverlap: Int = 10
    var rerankEnabled: Boolean = true
    var rerankTopK: Int = 10
}