package com.mcp.dbtools.service;

import com.mcp.dbtools.model.ToolInfo;
import com.mcp.dbtools.tools.redis.RedisTool;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Redis工具服务 - 工具管理器
 */
@Service
@RequiredArgsConstructor
public class RedisToolService {

    private static final Logger LOGGER = LoggerFactory.getLogger(RedisToolService.class);

    private final List<RedisTool> redisTools;

    /**
     * 获取工具信息列表
     */
    public List<ToolInfo> getToolInfos() {
        return redisTools.stream()
                .map(RedisTool::getToolInfo)
                .collect(Collectors.toList());
    }

    /**
     * 执行工具
     */
    public Object executeTool(String toolName, Map<String, Object> arguments) throws Exception {
        RedisTool tool = redisTools.stream()
                .filter(t -> t.getToolName().equals(toolName))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown tool: " + toolName));

        LOGGER.info("执行Redis工具: {}", toolName);
        return tool.execute(arguments);
    }
}
