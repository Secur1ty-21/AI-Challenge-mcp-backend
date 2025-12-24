package ru.yamost.mcp.demo.mcpdemo.tool.embedding.service

import org.springframework.stereotype.Service
import ru.yamost.mcp.demo.mcpdemo.tool.embedding.EmbeddingConfig

@Service
class TextChunkingService(
    private val config: EmbeddingConfig
) {

    fun chunkText(text: String): List<String> {
        val chunks = mutableListOf<String>()
        var startIndex = 0

        while (startIndex < text.length) {
            val endIndex = minOf(startIndex + config.chunkSize, text.length)
            val chunk = text.substring(startIndex, endIndex)
            chunks.add(chunk)

            // Двигаемся вперед с учетом overlap
            startIndex += config.chunkSize - config.chunkOverlap

            // Прерываем, если дошли до конца
            if (endIndex == text.length) break
        }

        return chunks
    }

    fun chunkTextByWords(text: String): List<String> {
        val words = text.split(' ')
        val chunks = mutableListOf<String>()
        var currentChunk = StringBuilder()

        for (word in words) {
            if (currentChunk.length + word.length > config.chunkSize) {
                if (currentChunk.isNotEmpty()) {
                    chunks.add(currentChunk.toString().trim())

                    // Добавляем overlap из последних слов
                    val words = currentChunk.toString().split(" ")
                    val overlapWords = words.takeLast(config.chunkOverlap / 10)
                    currentChunk = StringBuilder(overlapWords.joinToString(" ") + " ")
                }
            }
            currentChunk.append(word).append(" ")
        }

        if (currentChunk.isNotEmpty()) {
            chunks.add(currentChunk.toString().trim())
        }

        return chunks
    }
}
