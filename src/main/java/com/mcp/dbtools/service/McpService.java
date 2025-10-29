package com.mcp.dbtools.service;

import com.mcp.dbtools.config.McpConfig;
import com.mcp.dbtools.model.McpRequest;
import com.mcp.dbtools.model.McpResponse;
import com.mcp.dbtools.model.ToolInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * MCP服务核心处理
 */
@Service
public class McpService {

    private static final Logger LOGGER = LoggerFactory.getLogger(McpService.class);

    @Autowired
    private McpConfig mcpConfig;

    @Autowired
    private MySqlToolService mySqlToolService;

    @Autowired
    private RedisToolService redisToolService;

    /**
     * 处理MCP请求
     */
    public McpResponse handleRequest(McpRequest request) {
        String method = request.getMethod();

        switch (method) {
            case "initialize":
                return handleInitialize(request);
            case "tools/list":
                return handleToolsList(request);
            case "tools/call":
                return handleToolsCall(request);
            default:
                return McpResponse.error(request.getId(), -32601, "Method not found: " + method);
        }
    }

    /**
     * 处理初始化请求
     */
    private McpResponse handleInitialize(McpRequest request) {
        Map<String, Object> result = new HashMap<>();
        result.put("protocolVersion", "2024-11-05");
        result.put("serverInfo", createServerInfo());
        result.put("capabilities", createCapabilities());

        return McpResponse.success(request.getId(), result);
    }

    /**
     * 处理工具列表请求
     */
    private McpResponse handleToolsList(McpRequest request) {
        List<ToolInfo> tools = new ArrayList<>();

        // MySQL工具
        tools.addAll(mySqlToolService.getToolInfos());

        // Redis工具
        tools.addAll(redisToolService.getToolInfos());

        Map<String, Object> result = new HashMap<>();
        result.put("tools", tools);

        return McpResponse.success(request.getId(), result);
    }

    /**
     * 处理工具调用请求
     */
    private McpResponse handleToolsCall(McpRequest request) {
        Map<String, Object> params = request.getParams();
        if (params == null) {
            return McpResponse.error(request.getId(), -32602, "Invalid params");
        }

        String toolName = (String) params.get("name");
        @SuppressWarnings("unchecked")
        Map<String, Object> arguments = (Map<String, Object>) params.get("arguments");

        if (toolName == null || arguments == null) {
            return McpResponse.error(request.getId(), -32602, "Missing tool name or arguments");
        }

        try {
            Object result;

            // 根据工具名称路由到相应的服务
            if (toolName.startsWith("mysql_")) {
                result = mySqlToolService.executeTool(toolName, arguments);
            } else if (toolName.startsWith("redis_")) {
                result = redisToolService.executeTool(toolName, arguments);
            } else {
                return McpResponse.error(request.getId(), -32601, "Unknown tool: " + toolName);
            }

            Map<String, Object> response = new HashMap<>();
            response.put("content", Collections.singletonList(createTextContent(result)));

            return McpResponse.success(request.getId(), response);

        } catch (Exception e) {
            LOGGER.error("执行工具失败: {}", toolName, e);
            return McpResponse.error(request.getId(), -32603, "Tool execution failed: " + e.getMessage());
        }
    }

    /**
     * 创建服务器信息
     */
    private Map<String, Object> createServerInfo() {
        Map<String, Object> serverInfo = new HashMap<>();
        serverInfo.put("name", mcpConfig.getName());
        serverInfo.put("version", mcpConfig.getVersion());
        return serverInfo;
    }

    /**
     * 创建服务器能力
     */
    private Map<String, Object> createCapabilities() {
        Map<String, Object> capabilities = new HashMap<>();

        Map<String, Object> tools = new HashMap<>();
        tools.put("supported", true);
        capabilities.put("tools", tools);

        return capabilities;
    }

    /**
     * 创建文本内容
     */
    private Map<String, Object> createTextContent(Object data) {
        Map<String, Object> content = new HashMap<>();
        content.put("type", "text");

        if (data instanceof String) {
            content.put("text", data);
        } else {
            // 将对象转为JSON字符串
            try {
                content.put("text", com.fasterxml.jackson.databind.ObjectMapper.class
                        .getDeclaredConstructor()
                        .newInstance()
                        .writeValueAsString(data));
            } catch (Exception e) {
                content.put("text", String.valueOf(data));
            }
        }

        return content;
    }
}
