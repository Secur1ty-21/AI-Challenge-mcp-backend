package ru.yamost.mcp.demo.mcpdemo.tool.embedding.model

data class OllamaEmbeddingRequest(
    val model: String,
    val input: List<String>
)