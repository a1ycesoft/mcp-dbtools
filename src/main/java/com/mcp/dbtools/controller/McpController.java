package com.mcp.dbtools.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mcp.dbtools.model.McpRequest;
import com.mcp.dbtools.model.McpResponse;
import com.mcp.dbtools.service.McpService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * MCP协议控制器
 * 支持 HTTP 和 SSE 两种模式
 */
@Slf4j
@RestController
@RequestMapping("/mcp")
@CrossOrigin(origins = "*")
public class McpController {

    @Autowired
    private McpService mcpService;

    @Autowired
    private ObjectMapper objectMapper;

    // 存储 SSE 连接
    private final Map<String, SseEmitter> sseConnections = new ConcurrentHashMap<>();

    /**
     * 处理 MCP 请求
     * 这是 Cursor 调用的主要端点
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

    /**
     * SSE 端点 - Cursor 通过此端点建立 SSE 连接
     */
    @GetMapping(produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter sse() {
        String sessionId = "session-" + System.currentTimeMillis();
        log.info("建立 SSE 连接: sessionId={}", sessionId);

        SseEmitter emitter = new SseEmitter(Long.MAX_VALUE);
        sseConnections.put(sessionId, emitter);

        emitter.onCompletion(() -> {
            log.info("SSE 连接关闭: sessionId={}", sessionId);
            sseConnections.remove(sessionId);
        });

        emitter.onTimeout(() -> {
            log.info("SSE 连接超时: sessionId={}", sessionId);
            sseConnections.remove(sessionId);
        });

        emitter.onError(e -> {
            log.error("SSE 连接错误: sessionId={}", sessionId, e);
            sseConnections.remove(sessionId);
        });

        // 发送连接成功事件
        try {
            Map<String, Object> endpoint = new HashMap<>();
            endpoint.put("uri", "/mcp/message");

            emitter.send(SseEmitter.event()
                    .name("endpoint")
                    .data(objectMapper.writeValueAsString(endpoint)));
        } catch (IOException e) {
            log.error("发送 endpoint 事件失败", e);
        }

        return emitter;
    }

    /**
     * 接收 Cursor 通过 POST 发送的消息
     */
    @PostMapping("/message")
    public void handleMessage(@RequestBody String message) {
        log.info("收到消息: {}", message);

        try {
            McpRequest request = objectMapper.readValue(message, McpRequest.class);
            McpResponse response = mcpService.handleRequest(request);

            // 将响应发送到所有 SSE 连接（简化版，实际应该根据 session 路由）
            String responseJson = objectMapper.writeValueAsString(response);

            for (SseEmitter emitter : sseConnections.values()) {
                try {
                    emitter.send(SseEmitter.event()
                            .name("message")
                            .data(responseJson));
                } catch (IOException e) {
                    log.error("发送响应失败", e);
                }
            }
        } catch (Exception e) {
            log.error("处理消息失败", e);
        }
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
        info.put("sseConnections", sseConnections.size());
        return info;
    }
}
