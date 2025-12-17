package ru.yamost.mcp.demo.mcpdemo

import org.springframework.stereotype.Service
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

@Service
class McpSessionService {

    private val sessions = ConcurrentHashMap<String, SessionData>()

    data class SessionData(
        val sessionId: String,
        val clientInfo: ClientInfo,
        val createdAt: Long = System.currentTimeMillis()
    )

    fun createSession(clientInfo: ClientInfo): String {
        val sessionId = "mcp-session-${UUID.randomUUID()}"
        sessions[sessionId] = SessionData(
            sessionId = sessionId,
            clientInfo = clientInfo
        )
        return sessionId
    }

    fun validateSession(sessionId: String): Boolean {
        return sessions.containsKey(sessionId)
    }

    fun getSession(sessionId: String): SessionData? {
        return sessions[sessionId]
    }
}
