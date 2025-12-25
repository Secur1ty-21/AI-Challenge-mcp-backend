package ru.yamost.mcp.demo.mcpdemo.tool.embedding.service

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.stereotype.Service

@Service
@ConditionalOnProperty(
    prefix = "embedding",
    name = ["rerank-enabled"],
    havingValue = "false"
)
class NoOpReranker : Reranker {
    override fun rerank(query: String, results: List<RerankableResult>, topK: Int): List<RerankableResult> {
        return results.take(topK)
    }
}
