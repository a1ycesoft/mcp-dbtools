package com.mcp.dbtools.controller;

import com.mcp.dbtools.model.McpRequest;
import com.mcp.dbtools.model.McpResponse;
import com.mcp.dbtools.service.McpService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * MCP协议控制器
 */
@Slf4j
@RestController
@RequestMapping("/mcp")
public class McpController {

    @Autowired
    private McpService mcpService;

    /**
     * 处理MCP请求
     */
    @PostMapping
    public McpResponse handleRequest(@RequestBody McpRequest request) {
        log.info("收到MCP请求: method={}, id={}", request.getMethod(), request.getId());
        try {
            return mcpService.handleRequest(request);
        } catch (Exception e) {
            log.error("处理MCP请求失败", e);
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
}
