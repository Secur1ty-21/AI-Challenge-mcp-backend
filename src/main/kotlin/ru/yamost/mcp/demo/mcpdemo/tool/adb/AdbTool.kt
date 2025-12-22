package ru.yamost.mcp.demo.mcpdemo.tool.adb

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
import java.util.concurrent.Executors

@Component
class AdbTool(
    private val adbConfig: AdbConfig
) : Tool {

    override fun getInfo(): ToolInfo {
        return ToolInfo(
            name = "adb",
            description = "Управление Android устройством через ADB (Android Debug Bridge). " +
                    "Позволяет открывать приложения, пересобирать и устанавливать APK, управлять состоянием устройства.",
            inputSchema = InputSchema(
                type = "object",
                properties = mapOf(
                    "action" to PropertySchema(
                        type = "string",
                        description = "Действие: open_youtube, build_and_install, screen_off"
                    )
                ),
                required = listOf("action")
            ),
            fewShotExamples = listOf(
                FewShotExample(
                    request = "Открыть YouTube на устройстве",
                    params = mapOf(
                        "action" to "open_youtube"
                    )
                ),
                FewShotExample(
                    request = "Пересобрать приложение и установить на устройство",
                    params = mapOf(
                        "action" to "build_and_install",
                        "projectPath" to "/path/to/android/project",
                        "packageName" to "com.example.myapp",
                        "activityName" to ".MainActivity"
                    )
                ),
                FewShotExample(
                    request = "Выключить экран устройства",
                    params = mapOf(
                        "action" to "screen_off"
                    )
                )
            ),
            returnParameters = ReturnParameters(
                type = "object",
                properties = mapOf(
                    "content" to PropertySchema(
                        type = "array",
                        description = "Массив с результатом выполнения ADB команды"
                    )
                ),
                description = "Возвращает объект с массивом content, содержащим результат выполнения ADB операции"
            )
        )
    }

    override fun execute(arguments: Map<String, Any>): ToolCallResult {
        val action = arguments["action"] as? String
            ?: throw IllegalArgumentException("Parameter 'action' is required")

        val result = when (action) {
            "open_youtube" -> handleOpenYoutube()
            "build_and_install" -> handleBuildAndInstall(arguments)
            "screen_off" -> handleScreenOff()
            else -> throw IllegalArgumentException("Unknown action: $action. Allowed: open_youtube, build_and_install, screen_off")
        }

        return ToolCallResult(
            content = listOf(
                ContentItem(
                    type = "text",
                    text = result
                )
            )
        )
    }

    private fun handleOpenYoutube(): String {
        return try {
            val command = "$ADB_PATH shell am start -n com.google.android.youtube/.HomeActivity"
            val result = executeCommand(command)

            if (result.exitCode == 0) {
                "YouTube успешно запущен на устройстве.\nВывод: ${result.output}"
            } else {
                "Ошибка при запуске YouTube.\nВывод: ${result.output}\nОшибки: ${result.error}"
            }
        } catch (e: Exception) {
            "Ошибка при выполнении команды: ${e.message}"
        }
    }

    private fun handleBuildAndInstall(arguments: Map<String, Any>): String {
        val projectPath = adbConfig.projectPath
        val packageName = adbConfig.packageName
        val activityName = adbConfig.activityName
        val apkPath = adbConfig.apkPath
        val projectDir = File(projectPath)
        if (!projectDir.exists() || !projectDir.isDirectory) {
            return "Ошибка: директория проекта не найдена: $projectPath"
        }
        val steps = mutableListOf<String>()
        try {
            // Шаг 1: Пересборка приложения через Gradle
            val step1 = "=== Шаг 1: Пересборка приложения ==="
            println(step1)
            steps.add(step1)
            val gradleBuild = if (System.getProperty("os.name").lowercase().contains("windows")) {
                executeCommand("gradlew.bat clean assembleDebug", projectDir)
            } else {
                executeCommand("bash gradlew clean assembleDebug", projectDir)
            }

            if (gradleBuild.exitCode != 0) {
                return "Ошибка сборки проекта.\nВывод: ${gradleBuild.output}\nОшибки: ${gradleBuild.error}"
            }
            println("Сборка завершена успешно")
            steps.add("Сборка завершена успешно")

            // Шаг 2: Проверка существования APK
            val apkFile = File(projectDir, apkPath)
            if (!apkFile.exists()) {
                return "Ошибка: APK файл не найден по пути: ${apkFile.absolutePath}"
            }
            println("APK файл найден: ${apkFile.absolutePath}")
            steps.add("APK файл найден: ${apkFile.absolutePath}")

            // Шаг 3: Копирование APK на устройство
            println("=== Шаг 2: Копирование APK на устройство ===")
            steps.add("=== Шаг 2: Копирование APK на устройство ===")
            val devicePath = "/data/local/tmp/temp_app.apk"
            val pushResult = executeCommand("$ADB_PATH push ${apkFile.absolutePath} $devicePath")

            if (pushResult.exitCode != 0) {
                return "Ошибка при копировании APK на устройство.\nВывод: ${pushResult.output}\nОшибки: ${pushResult.error}"
            }
            println("APK скопирован на устройство")
            steps.add("APK скопирован на устройство")

            // Шаг 4: Установка APK
            println("=== Шаг 3: Установка APK ===")
            steps.add("=== Шаг 3: Установка APK ===")
            val installResult = executeCommand("$ADB_PATH shell pm install -r $devicePath")
            if (installResult.exitCode != 0) {
                return "Ошибка при установке APK.\nВывод: ${installResult.output}\nОшибки: ${installResult.error}"
            }
            println("APK установлен успешно")
            Executors.newSingleThreadExecutor().execute {
                steps.add("APK установлен успешно")

                // Шаг 5: Очистка временного файла
                executeCommand("$ADB_PATH shell rm $devicePath")

                // Шаг 6: Запуск приложения
                println("=== Шаг 4: Запуск приложения ===")
                steps.add("=== Шаг 4: Запуск приложения ===")
                val startResult = executeCommand("$ADB_PATH shell am start -n $packageName/$activityName")

                if (startResult.exitCode != 0) {
                    println("Приложение установлено, но произошла ошибка при запуске.\nВывод: ${startResult.output}\nОшибки: ${startResult.error}")
                }
                println("Приложение запущено успешно")
                steps.add("Приложение запущено успешно")
            }

            return steps.joinToString("\n")

        } catch (e: Exception) {
            return "Ошибка при выполнении операции: ${e.message}\n\nВыполненные шаги:\n${steps.joinToString("\n")}"
        }
    }

    private fun handleScreenOff(): String {
        return try {
            val command = "$ADB_PATH shell input keyevent KEYCODE_POWER"
            val result = executeCommand(command)

            if (result.exitCode == 0) {
                "Экран устройства выключен успешно.\nВывод: ${result.output}"
            } else {
                "Ошибка при выключении экрана.\nВывод: ${result.output}\nОшибки: ${result.error}"
            }
        } catch (e: Exception) {
            "Ошибка при выполнении команды: ${e.message}"
        }
    }

    private fun executeCommand(command: String, workingDir: File? = null): CommandResult {
        val process = ProcessBuilder()
            .command(command.split(" "))
            .directory(workingDir)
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

    private data class CommandResult(
        val exitCode: Int,
        val output: String,
        val error: String
    )

    private companion object {
        const val ADB_PATH = "/Users/cdarius/Library/Android/sdk/platform-tools/adb"
    }
}
