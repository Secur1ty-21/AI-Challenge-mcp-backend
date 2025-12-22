package ru.yamost.mcp.demo.mcpdemo.tool.adb

import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Configuration

@Configuration
@ConfigurationProperties(prefix = "adb")
data class AdbConfig(
    var projectPath: String = "",
    var packageName: String = "",
    var activityName: String = "",
    var apkPath: String = ""
)
