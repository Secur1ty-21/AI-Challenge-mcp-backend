-- Создать расширение pgvector
CREATE EXTENSION IF NOT EXISTS vector;

-- Создать индекс для быстрого поиска
CREATE INDEX IF NOT EXISTS document_chunks_embedding_idx
    ON document_chunks
    USING ivfflat (embedding vector_cosine_ops)
    WITH (lists = 100);
