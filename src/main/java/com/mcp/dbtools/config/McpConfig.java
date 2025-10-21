package com.mcp.dbtools.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * MCP服务器配置
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "mcp.server")
public class McpConfig {
    private String name = "mcp-dbtools";
    private String version = "1.0.0";
    private String description = "MCP Server for MySQL and Redis database operations";
}
