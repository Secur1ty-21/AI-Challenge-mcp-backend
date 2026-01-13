package ru.yamost.mcp.demo.mcpdemo.tool.git

import org.springframework.stereotype.Component
import ru.yamost.mcp.demo.mcpdemo.ContentItem
import ru.yamost.mcp.demo.mcpdemo.FewShotExample
import ru.yamost.mcp.demo.mcpdemo.InputSchema
import ru.yamost.mcp.demo.mcpdemo.PropertySchema
import ru.yamost.mcp.demo.mcpdemo.ReturnParameters
import ru.yamost.mcp.demo.mcpdemo.ToolCallResult
import ru.yamost.mcp.demo.mcpdemo.ToolInfo
import ru.yamost.mcp.demo.mcpdemo.tool.Tool
import java.io.File

@Component
class GitTool(
    private val gitConfig: GitConfig
) : Tool {

    override fun getInfo(): ToolInfo {
        return ToolInfo(
            name = "git",
            description = "Работа с Git репозиторием. Позволяет выполнять git команды для получения информации о коде, истории изменений, ветках, коммитах.",
            inputSchema = InputSchema(
                type = "object",
                properties = mapOf(
                    "command" to PropertySchema(
                        type = "string",
                        description = "Git команда (log, show, diff, branch, status, blame и др.)"
                    ),
                    "args" to PropertySchema(
                        type = "string",
                        description = "Аргументы команды (например: '--oneline -10', '<commit_hash>', 'HEAD~5..HEAD')"
                    )
                ),
                required = listOf("command")
            ),
            fewShotExamples = listOf(
                FewShotExample(
                    request = "Покажи последние 10 коммитов",
                    params = mapOf(
                        "command" to "log",
                        "args" to "--oneline -10"
                    )
                ),
                FewShotExample(
                    request = "Покажи содержимое коммита abc123",
                    params = mapOf(
                        "command" to "show",
                        "args" to "abc123"
                    )
                ),
                FewShotExample(
                    request = "Покажи изменения за последние 5 коммитов",
                    params = mapOf(
                        "command" to "diff",
                        "args" to "HEAD~5..HEAD"
                    )
                ),
                FewShotExample(
                    request = "Покажи все ветки",
                    params = mapOf(
                        "command" to "branch",
                        "args" to "-a"
                    )
                ),
                FewShotExample(
                    request = "Покажи историю файла README.md",
                    params = mapOf(
                        "command" to "log",
                        "args" to "--all --oneline -- README.md"
                    )
                ),
                FewShotExample(
                    request = "Покажи текущий статус",
                    params = mapOf(
                        "command" to "status"
                    )
                )
            ),
            returnParameters = ReturnParameters(
                type = "object",
                properties = mapOf(
                    "content" to PropertySchema(
                        type = "array",
                        description = "Массив с результатом выполнения Git команды"
                    )
                ),
                description = "Возвращает объект с массивом content, содержащим вывод Git команды"
            )
        )
    }

    override fun execute(arguments: Map<String, Any>): ToolCallResult {
        val command = arguments["command"] as? String
            ?: throw IllegalArgumentException("Parameter 'command' is required")

        val args = arguments["args"] as? String ?: ""

        // Проверка на опасные команды, которые изменяют репозиторий
        val dangerousCommands = setOf("push", "reset", "rebase", "merge", "checkout", "commit", "stash", "clean", "rm", "mv")
        if (command in dangerousCommands) {
            return ToolCallResult(
                content = listOf(
                    ContentItem(
                        type = "text",
                        text = "Ошибка: команда '$command' запрещена. Этот инструмент предназначен только для чтения информации из репозитория."
                    )
                )
            )
        }

        val result = executeGitCommand(command, args)

        val output = if (result.exitCode == 0) {
            val text = result.output.trim()
            if (text.isEmpty()) {
                "Команда выполнена успешно, но вывод пустой."
            } else {
                text
            }
        } else {
            "Ошибка (код ${result.exitCode}):\n${result.error.trim()}"
        }

        return ToolCallResult(
            content = listOf(
                ContentItem(
                    type = "text",
                    text = output
                )
            )
        )
    }

    private fun executeGitCommand(command: String, args: String): CommandResult {
        val repoDir = File(gitConfig.repositoryPath)
        if (!repoDir.exists() || !repoDir.isDirectory) {
            return CommandResult(
                exitCode = 1,
                output = "",
                error = "Директория репозитория не найдена: ${gitConfig.repositoryPath}"
            )
        }

        val gitDir = File(repoDir, ".git")
        if (!gitDir.exists()) {
            return CommandResult(
                exitCode = 1,
                output = "",
                error = "Указанная директория не является Git репозиторием: ${gitConfig.repositoryPath}"
            )
        }

        // Разбираем аргументы с учетом кавычек
        val argsList = parseArgs(args)
        val fullCommand = listOf("git", command) + argsList

        val process = ProcessBuilder()
            .command(fullCommand)
            .directory(repoDir)
            .redirectErrorStream(false)
            .start()

        val outputBuilder = StringBuilder()
        val errorBuilder = StringBuilder()

        process.inputStream.bufferedReader().use { reader ->
            reader.lines().forEach { line ->
                outputBuilder.appendLine(line)
            }
        }

        process.errorStream.bufferedReader().use { reader ->
            reader.lines().forEach { line ->
                errorBuilder.appendLine(line)
            }
        }

        val exitCode = process.waitFor()

        return CommandResult(
            exitCode = exitCode,
            output = outputBuilder.toString(),
            error = errorBuilder.toString()
        )
    }

    private fun parseArgs(args: String): List<String> {
        if (args.isBlank()) return emptyList()

        val result = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        var quoteChar = ' '

        for (char in args) {
            when {
                !inQuotes && (char == '"' || char == '\'') -> {
                    inQuotes = true
                    quoteChar = char
                }
                inQuotes && char == quoteChar -> {
                    inQuotes = false
                }
                !inQuotes && char.isWhitespace() -> {
                    if (current.isNotEmpty()) {
                        result.add(current.toString())
                        current.clear()
                    }
                }
                else -> current.append(char)
            }
        }

        if (current.isNotEmpty()) {
            result.add(current.toString())
        }

        return result
    }

    private data class CommandResult(
        val exitCode: Int,
        val output: String,
        val error: String
    )
}
