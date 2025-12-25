package ru.yamost.mcp.demo.mcpdemo.tool.embedding.service

interface Reranker {
    fun rerank(query: String, results: List<RerankableResult>, topK: Int): List<RerankableResult>
}

data class RerankableResult(
    val content: String,
    val originalScore: Double,
    val metadata: Map<String, Any> = emptyMap()
) {
    var rerankScore: Double = originalScore
}
