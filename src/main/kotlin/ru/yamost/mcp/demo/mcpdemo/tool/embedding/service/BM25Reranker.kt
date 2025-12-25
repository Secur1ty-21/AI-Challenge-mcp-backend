package ru.yamost.mcp.demo.mcpdemo.tool.embedding.service

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.stereotype.Service
import kotlin.math.ln

@Service
@ConditionalOnProperty(
    prefix = "embedding",
    name = ["rerank-enabled"],
    havingValue = "true",
    matchIfMissing = true
)
class BM25Reranker : Reranker {

    companion object {
        private const val K1 = 1.5
        private const val B = 0.75
    }

    override fun rerank(query: String, results: List<RerankableResult>, topK: Int): List<RerankableResult> {
        if (results.isEmpty()) return emptyList()

        val queryTerms = tokenize(query)
        val documents = results.map { tokenize(it.content) }
        val avgDocLength = documents.map { it.size }.average()
        val documentCount = documents.size

        val termDocumentFrequency = calculateTermDocumentFrequency(documents)

        results.forEachIndexed { index, result ->
            val doc = documents[index]
            val docLength = doc.size
            var bm25Score = 0.0

            queryTerms.forEach { term ->
                val termFreq = doc.count { it == term }.toDouble()
                val docFreq = termDocumentFrequency[term] ?: 0
                val idf = calculateIDF(documentCount, docFreq)

                val numerator = termFreq * (K1 + 1)
                val denominator = termFreq + K1 * (1 - B + B * (docLength / avgDocLength))

                bm25Score += idf * (numerator / denominator)
            }

            result.rerankScore = combineScores(result.originalScore, bm25Score)
        }

        return results.sortedByDescending { it.rerankScore }.take(topK)
    }

    private fun tokenize(text: String): List<String> {
        return text.lowercase()
            .split(Regex("[^a-z0-9]+"))
            .filter { it.isNotEmpty() }
    }

    private fun calculateTermDocumentFrequency(documents: List<List<String>>): Map<String, Int> {
        val termDocFreq = mutableMapOf<String, Int>()
        documents.forEach { doc ->
            doc.toSet().forEach { term ->
                termDocFreq[term] = termDocFreq.getOrDefault(term, 0) + 1
            }
        }
        return termDocFreq
    }

    private fun calculateIDF(docCount: Int, docFreq: Int): Double {
        if (docFreq == 0) return 0.0
        return ln((docCount - docFreq + 0.5) / (docFreq + 0.5) + 1.0)
    }

    private fun combineScores(vectorScore: Double, bm25Score: Double): Double {
        val vectorWeight = 0.6
        val bm25Weight = 0.4
        return vectorScore * vectorWeight + bm25Score * bm25Weight
    }
}
