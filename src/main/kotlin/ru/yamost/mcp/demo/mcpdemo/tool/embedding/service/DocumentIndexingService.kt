package ru.yamost.mcp.demo.mcpdemo.tool.embedding.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.yamost.mcp.demo.mcpdemo.tool.embedding.EmbeddingConfig
import ru.yamost.mcp.demo.mcpdemo.tool.embedding.data.DocumentChunkRepository
import ru.yamost.mcp.demo.mcpdemo.tool.embedding.model.DocumentChunk
import java.io.File
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.extension
import kotlin.io.path.isRegularFile
import kotlin.io.path.name

@Service
class DocumentIndexingService(
    private val config: EmbeddingConfig,
    private val chunkingService: TextChunkingService,
    private val embeddingService: OllamaEmbeddingService,
    private val repository: DocumentChunkRepository,
    private val reranker: Reranker
) {

    private val supportedExtensions = setOf("txt", "md", "java", "kt", "py", "js", "ts")

    @Transactional
    fun indexDocuments(directoryPath: String? = null): IndexingResult {
        val targetPath = directoryPath ?: config.documentsPath
        val directory = File(targetPath)

        if (!directory.exists() || !directory.isDirectory) {
            throw IllegalArgumentException("Directory not found: $targetPath")
        }

        val files = Files.walk(directory.toPath())
            .filter { it.isRegularFile() && it.extension in supportedExtensions }
            .toList()

        if (files.isEmpty()) {
            return IndexingResult(
                success = false,
                message = "No supported files found in directory",
                filesProcessed = 0,
                chunksCreated = 0,
                documentsInIndex = repository.countDistinctDocuments()
            )
        }

        var totalChunks = 0
        val processedFiles = mutableListOf<String>()

        for (file in files) {
            try {
                val chunks = processFile(file)
                totalChunks += chunks
                processedFiles.add(file.name)
            } catch (e: Exception) {
                // Логируем ошибку, но продолжаем обработку
                println("Error processing file ${file.name}: ${e.message}")
            }
        }

        return IndexingResult(
            success = true,
            message = "Indexing completed successfully",
            filesProcessed = processedFiles.size,
            chunksCreated = totalChunks,
            documentsInIndex = repository.countDistinctDocuments(),
            processedFiles = processedFiles
        )
    }

    @Transactional
    fun processFile(filePath: Path): Int {
        // Удаляем старые чанки этого файла
        repository.deleteByFilePath(filePath.toString())

        // Читаем содержимое
        val content = Files.readString(filePath)

        // Разбиваем на чанки
        val textChunks = chunkingService.chunkTextByWords(content)

        if (textChunks.isEmpty()) {
            return 0
        }

        // Генерируем embeddings батчами по 10
        val batchSize = 10
        val chunks = mutableListOf<DocumentChunk>()

        for (i in textChunks.indices step batchSize) {
            val batch = textChunks.subList(i, minOf(i + batchSize, textChunks.size))
            val embeddings = embeddingService.generateEmbeddings(batch)

            batch.forEachIndexed { batchIndex, text ->
                val chunk = DocumentChunk(
                    fileName = filePath.name,
                    filePath = filePath.toString(),
                    content = text,
                    chunkIndex = i + batchIndex,
                    embedding = embeddings[batchIndex]
                )
                chunks.add(chunk)
            }
        }

        // Сохраняем в БД
        repository.saveAll(chunks)

        return chunks.size
    }

    fun searchSimilar(
        query: String,
        limit: Int = 5,
        similarityThreshold: Double = 0.75
    ): List<SearchResult> {
        val queryEmbedding = embeddingService.generateEmbedding(query)
        val queryEmbeddingStr = queryEmbedding.joinToString(",", "[", "]")

        val fetchLimit = if (config.rerankEnabled) {
            maxOf(limit * 3, config.rerankTopK)
        } else {
            limit
        }

        val searchResults = repository.findSimilarChunksRAG(
            queryEmbedding = queryEmbeddingStr,
            similarityThreshold = similarityThreshold,
            limit = fetchLimit
        )

        val results = if (config.rerankEnabled && searchResults.isNotEmpty()) {
            val rerankableResults = searchResults.map { result ->
                RerankableResult(
                    content = result.content,
                    originalScore = result.cosineSimilarity,
                    metadata = mapOf(
                        "fileName" to result.fileName,
                        "filePath" to result.filePath,
                        "chunkIndex" to result.chunkIndex
                    )
                )
            }

            val rerankedResults = reranker.rerank(query, rerankableResults, limit)

            rerankedResults.map { rerankResult ->
                SearchResult(
                    fileName = rerankResult.metadata["fileName"] as String,
                    filePath = rerankResult.metadata["filePath"] as String,
                    content = rerankResult.content,
                    chunkIndex = rerankResult.metadata["chunkIndex"] as Int,
                    similarityScore = rerankResult.rerankScore
                )
            }
        } else {
            searchResults.take(limit).map { result ->
                SearchResult(
                    fileName = result.fileName,
                    filePath = result.filePath,
                    content = result.content,
                    chunkIndex = result.chunkIndex,
                    similarityScore = result.cosineSimilarity
                )
            }
        }

        return results
    }

    fun getIndexStats(): IndexStats {
        val totalChunks = repository.count()
        val totalDocuments = repository.countDistinctDocuments()

        return IndexStats(
            totalDocuments = totalDocuments,
            totalChunks = totalChunks
        )
    }
}

data class IndexingResult(
    val success: Boolean,
    val message: String,
    val filesProcessed: Int,
    val chunksCreated: Int,
    val documentsInIndex: Long,
    val processedFiles: List<String> = emptyList()
)

data class SearchResult(
    val fileName: String,
    val filePath: String,
    val content: String,
    val chunkIndex: Int,
    val similarityScore: Double? = null
)

data class IndexStats(
    val totalDocuments: Long,
    val totalChunks: Long
)
