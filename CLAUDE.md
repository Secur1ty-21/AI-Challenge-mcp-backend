# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build & Run Commands

```bash
# Build
./gradlew build
./gradlew build -x test  # skip tests

# Run application
./gradlew bootRun

# Run tests
./gradlew test
./gradlew test --tests McpDemoApplicationTests  # single test

# Infrastructure (PostgreSQL + Ollama)
docker-compose up -d
docker-compose down

# Pull embedding model for Ollama
curl http://localhost:11434/api/pull -d '{"name": "nomic-embed-text"}'
```

## Architecture Overview

This is an **MCP (Model Context Protocol) server** built with Spring Boot 4.0 and Kotlin. It exposes tools that AI assistants can call via JSON-RPC 2.0.

### Request Flow

```
HTTP POST /mcp (JSON-RPC 2.0)
       ↓
McpController → McpSessionService (session validation)
       ↓
ToolService → Tool.execute()
       ↓
JSON-RPC Response
```

### MCP Protocol Methods

- `initialize` - creates session, returns session ID in `Mcp-Session-Id` header
- `tools/list` - returns available tools with schemas
- `tools/call` - executes a tool with arguments

### Tool System

All tools implement `Tool` interface (`src/main/kotlin/.../tool/Tool.kt`):

```kotlin
interface Tool {
    fun getInfo(): ToolInfo
    fun execute(arguments: Map<String, Any>): ToolCallResult
}
```

Tools are auto-discovered by Spring when annotated with `@Component`. Each tool lives in its own subdirectory under `tool/`.

### Key Components

| Component | Purpose |
|-----------|---------|
| `McpController` | REST endpoint, JSON-RPC routing |
| `McpSessionService` | Session management (in-memory) |
| `ToolService` | Collects all Tool beans, dispatches calls |
| `EmbeddingTool` | RAG: document indexing & semantic search |
| `GitTool` | Git repo info: branch, status, commits |
| `TasksTool` | Task CRUD with PostgreSQL |
| `AdbTool` | Android device control via ADB |

### RAG Pipeline (EmbeddingTool)

1. **Indexing**: Files → TextChunkingService → OllamaEmbeddingService → PostgreSQL (pgvector)
2. **Search**: Query → Embedding → Vector similarity (cosine) → BM25 reranking → Results

Supported file types: `.txt`, `.md`, `.java`, `.kt`, `.py`, `.js`, `.ts`

### Database

PostgreSQL with pgvector extension for vector similarity search. Tables:
- `document_chunks` - RAG chunks with 768-dim embeddings
- `tasks` - task management

## Configuration

Key settings in `application.properties`:

```properties
# Database
spring.datasource.url=jdbc:postgresql://localhost:5432/mcp_db

# Embedding/RAG
embedding.documents-path=...       # directory to index
embedding.ollama-model=nomic-embed-text
embedding.rerank-enabled=true      # BM25 reranking

# Git tool
git.repository-path=...            # repo to inspect
```

## Adding a New Tool

1. Create directory: `src/main/kotlin/.../tool/yourtool/`
2. Create `YourTool.kt` implementing `Tool` interface with `@Component`
3. Optionally create `YourConfig.kt` with `@Configuration` and `@ConfigurationProperties`
4. Add config to `application.properties` if needed

Tool is automatically registered by Spring's component scanning.
