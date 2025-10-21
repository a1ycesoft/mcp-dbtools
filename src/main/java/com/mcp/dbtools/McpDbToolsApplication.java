package com.mcp.dbtools;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * MCP Database Tools Application
 * 提供MySQL和Redis数据库操作的MCP服务器
 */
@SpringBootApplication
public class McpDbToolsApplication {

    public static void main(String[] args) {
        SpringApplication.run(McpDbToolsApplication.class, args);
    }
}
