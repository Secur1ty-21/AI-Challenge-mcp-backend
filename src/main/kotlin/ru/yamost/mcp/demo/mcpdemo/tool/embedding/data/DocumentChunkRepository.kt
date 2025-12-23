package ru.yamost.mcp.demo.mcpdemo.tool.embedding.data

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import ru.yamost.mcp.demo.mcpdemo.tool.embedding.model.DocumentChunk

@Repository
interface DocumentChunkRepository : JpaRepository<DocumentChunk, Long> {

    fun findByFilePath(filePath: String): List<DocumentChunk>

    fun deleteByFilePath(filePath: String)

    @Query("SELECT COUNT(DISTINCT c.filePath) FROM DocumentChunk c")
    fun countDistinctDocuments(): Long

    @Query(value = """
        SELECT * FROM document_chunks 
        ORDER BY embedding <-> CAST(:embedding AS vector) 
        LIMIT :limit
    """, nativeQuery = true)
    fun findSimilarChunks(embedding: String, limit: Int): List<DocumentChunk>
}
