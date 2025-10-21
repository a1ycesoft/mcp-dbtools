package com.mcp.dbtools.service;

import com.mcp.dbtools.model.ToolInfo;
import com.mcp.dbtools.tools.mysql.MySqlTool;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * MySQL工具服务 - 工具管理器
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MySqlToolService {

    private final List<MySqlTool> mysqlTools;

    /**
     * 获取工具信息列表
     */
    public List<ToolInfo> getToolInfos() {
        return mysqlTools.stream()
                .map(MySqlTool::getToolInfo)
                .collect(Collectors.toList());
    }

    /**
     * 执行工具
     */
    public Object executeTool(String toolName, Map<String, Object> arguments) throws Exception {
        MySqlTool tool = mysqlTools.stream()
                .filter(t -> t.getToolName().equals(toolName))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown tool: " + toolName));

        log.info("执行MySQL工具: {}", toolName);
        return tool.execute(arguments);
    }
}
