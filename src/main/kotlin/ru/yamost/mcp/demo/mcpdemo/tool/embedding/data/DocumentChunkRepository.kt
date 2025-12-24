package ru.yamost.mcp.demo.mcpdemo.tool.embedding.data

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import ru.yamost.mcp.demo.mcpdemo.tool.embedding.model.DocumentChunk

@Repository
interface DocumentChunkRepository : JpaRepository<DocumentChunk, Long> {

    fun findByFilePath(filePath: String): List<DocumentChunk>

    fun deleteByFilePath(filePath: String)

    @Query("SELECT COUNT(DISTINCT c.filePath) FROM DocumentChunk c")
    fun countDistinctDocuments(): Long

    @Query(value = """
        SELECT 
                d.id,
                d.file_name,
                d.file_path,
                d.content,
                d.chunk_index,
                1 - (d.embedding <=> CAST(:queryEmbedding AS vector)) as cosine_similarity,
                (d.embedding <=> CAST(:queryEmbedding AS vector)) as cosine_distance
            FROM document_chunks d
            WHERE d.embedding IS NOT NULL
              AND 1 - (d.embedding <=> CAST(:queryEmbedding AS vector)) > :similarityThreshold
            ORDER BY d.embedding <=> CAST(:queryEmbedding AS vector)
            LIMIT :limit
    """, nativeQuery = true)
    fun findSimilarChunksRAG(
        @Param("queryEmbedding") queryEmbedding: String,
        @Param("similarityThreshold") similarityThreshold: Double,
        @Param("limit") limit: Int
    ): List<VectorSearchResult>
}
