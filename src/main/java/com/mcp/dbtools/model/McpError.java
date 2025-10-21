package com.mcp.dbtools.model;

import lombok.Data;

/**
 * MCP错误模型
 */
@Data
public class McpError {
    private int code;
    private String message;
    private Object data;
}
