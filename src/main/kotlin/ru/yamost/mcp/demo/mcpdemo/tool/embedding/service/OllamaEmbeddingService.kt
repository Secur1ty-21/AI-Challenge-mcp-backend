package ru.yamost.mcp.demo.mcpdemo.tool.embedding.service

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.springframework.stereotype.Service
import ru.yamost.mcp.demo.mcpdemo.tool.embedding.EmbeddingConfig
import ru.yamost.mcp.demo.mcpdemo.tool.embedding.model.OllamaEmbeddingRequest
import ru.yamost.mcp.demo.mcpdemo.tool.embedding.model.OllamaEmbeddingResponse
import java.util.concurrent.TimeUnit

@Service
class OllamaEmbeddingService(
    private val config: EmbeddingConfig
) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val objectMapper = jacksonObjectMapper()
    private val jsonMediaType = "application/json".toMediaType()

    fun generateEmbeddings(texts: List<String>): List<List<Float>> {
        val requestBody = OllamaEmbeddingRequest(
            model = config.ollamaModel,
            input = texts
        )

        val json = objectMapper.writeValueAsString(requestBody)
        val request = Request.Builder()
            .url("http://localhost:11434/api/embed")
            .post(json.toRequestBody(jsonMediaType))
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw RuntimeException("Ollama request failed: ${response.code} - ${response.message}")
            }

            val responseBody = response.body?.string()
                ?: throw RuntimeException("Empty response from Ollama")

            val ollamaResponse = objectMapper.readValue(responseBody, OllamaEmbeddingResponse::class.java)
            return ollamaResponse.embeddings.map { chunk ->
                chunk.map { it.toFloat() }
            }
        }
    }

    fun generateEmbedding(text: String): List<Float> {
        return generateEmbeddings(listOf(text)).first()
    }
}
