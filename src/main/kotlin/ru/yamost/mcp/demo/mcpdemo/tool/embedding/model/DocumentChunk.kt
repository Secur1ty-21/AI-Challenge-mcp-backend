package ru.yamost.mcp.demo.mcpdemo.tool.embedding.model

import com.pgvector.PGvector
import jakarta.persistence.*
import ru.yamost.mcp.demo.mcpdemo.tool.embedding.data.VectorAttributeConverter
import java.time.LocalDateTime

@Entity
@Table(name = "document_chunks")
data class DocumentChunk(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(nullable = false)
    val fileName: String,

    @Column(nullable = false)
    val filePath: String,

    @Column(nullable = false, columnDefinition = "TEXT")
    val content: String,

    @Column(nullable = false)
    val chunkIndex: Int,

    @Column(columnDefinition = "vector(768)")
    val embedding: List<Float>? = null,

    @Column(nullable = false)
    val createdAt: LocalDateTime = LocalDateTime.now()
)
