package com.mcp.dbtools.controller;

import com.mcp.dbtools.model.McpRequest;
import com.mcp.dbtools.model.McpResponse;
import com.mcp.dbtools.service.McpService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * MCP协议控制器
 */
@RestController
@RequestMapping("/mcp")
public class McpController {

    private static final Logger LOGGER = LoggerFactory.getLogger(McpController.class);

    @Autowired
    private McpService mcpService;

    /**
     * 处理 MCP 请求
     * 这是 Cursor 调用的主要端点
     */
    @PostMapping
    public McpResponse handleRequest(@RequestBody McpRequest request) {
        LOGGER.info("收到MCP请求: method={}, id={}", request.getMethod(), request.getId());
        try {
            return mcpService.handleRequest(request);
        } catch (Exception e) {
            LOGGER.error("处理MCP请求失败", e);
            return McpResponse.error(request.getId(), -32603, "Internal error: " + e.getMessage());
        }
    }

    /**
     * 健康检查
     */
    @GetMapping("/health")
    public String health() {
        return "OK";
    }

    /**
     * 获取服务器信息
     */
    @GetMapping("/info")
    public Map<String, Object> info() {
        Map<String, Object> info = new HashMap<>();
        info.put("name", "MCP Database Tools");
        info.put("version", "1.0.0");
        info.put("protocols", new String[] { "http", "sse" });
        return info;
    }
}
