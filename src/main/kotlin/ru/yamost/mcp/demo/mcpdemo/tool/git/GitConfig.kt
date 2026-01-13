package ru.yamost.mcp.demo.mcpdemo.tool.git

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Configuration

@Configuration
@ConfigurationProperties(prefix = "git")
data class GitConfig(
    var repositoryPath: String = ""
)
