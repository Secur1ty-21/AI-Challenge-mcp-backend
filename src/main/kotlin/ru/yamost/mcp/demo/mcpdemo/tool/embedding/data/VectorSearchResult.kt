package ru.yamost.mcp.demo.mcpdemo.tool.embedding.data

data class VectorSearchResult(
    val id: Long,
    val fileName: String,
    val filePath: String,
    val content: String,
    val chunkIndex: Int,
    val cosineSimilarity: Double,
    val cosineDistance: Double
)