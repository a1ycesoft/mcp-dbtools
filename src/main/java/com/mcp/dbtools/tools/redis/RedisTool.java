package com.mcp.dbtools.tools.redis;

import com.mcp.dbtools.model.ToolInfo;

import java.util.Map;

/**
 * Redis工具接口
 */
public interface RedisTool {

    /**
     * 获取工具信息
     */
    ToolInfo getToolInfo();

    /**
     * 执行工具
     */
    Object execute(Map<String, Object> arguments) throws Exception;

    /**
     * 获取工具名称
     */
    String getToolName();
}
