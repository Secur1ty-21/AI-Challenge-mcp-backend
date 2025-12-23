package ru.yamost.mcp.demo.mcpdemo.tool.embedding.model

import com.fasterxml.jackson.annotation.JsonIgnoreProperties

@JsonIgnoreProperties(ignoreUnknown = true)
data class OllamaEmbeddingResponse(
    val model: String,
    val embeddings: List<List<Double>>
)