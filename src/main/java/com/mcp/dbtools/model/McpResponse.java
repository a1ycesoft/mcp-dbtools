package com.mcp.dbtools.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

/**
 * MCP响应模型
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class McpResponse {
    private String jsonrpc = "2.0";
    private String id;
    private Object result;
    private McpError error;

    public static McpResponse success(String id, Object result) {
        McpResponse response = new McpResponse();
        response.setId(id);
        response.setResult(result);
        return response;
    }

    public static McpResponse error(String id, int code, String message) {
        McpResponse response = new McpResponse();
        response.setId(id);
        McpError error = new McpError();
        error.setCode(code);
        error.setMessage(message);
        response.setError(error);
        return response;
    }
}
