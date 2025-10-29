package com.mcp.dbtools.tools.mysql;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mcp.dbtools.config.MySqlDataSourceManager;
import com.mcp.dbtools.model.ToolInfo;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.*;
import java.util.*;

/**
 * 执行SQL UPDATE工具
 */
@Component
@RequiredArgsConstructor
public class ExecuteUpdateTool implements MySqlTool {

    private static final Logger LOGGER = LoggerFactory.getLogger(ExecuteUpdateTool.class);

    private final MySqlDataSourceManager dataSourceManager;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String getToolName() {
        return "mysql_execute_update";
    }

    @Override
    public ToolInfo getToolInfo() {
        Map<String, Object> schema = new HashMap<>();
        schema.put("type", "object");

        Map<String, Object> properties = new HashMap<>();
        properties.put("host", MySqlToolHelper.createStringProperty("数据库地址"));
        properties.put("port", MySqlToolHelper.createIntegerProperty("数据库端口", 33066));
        properties.put("database", MySqlToolHelper.createStringProperty("数据库名称"));
        properties.put("username", MySqlToolHelper.createStringProperty("用户名"));
        properties.put("password", MySqlToolHelper.createStringProperty("密码"));
        properties.put("sql", MySqlToolHelper.createStringProperty("要执行的UPDATE语句"));

        schema.put("properties", properties);
        schema.put("required", Arrays.asList("host", "database", "username", "password", "sql"));

        return ToolInfo.builder()
                .name(getToolName())
                .description("执行SQL UPDATE语句更新数据。仅支持UPDATE操作。")
                .inputSchema(schema)
                .build();
    }

    @Override
    public Object execute(Map<String, Object> arguments) throws Exception {
        String host = (String) arguments.get("host");
        Integer port = MySqlToolHelper.getIntegerArgument(arguments, "port", 33066);
        String database = (String) arguments.get("database");
        String username = (String) arguments.get("username");
        String password = (String) arguments.get("password");
        String sql = (String) arguments.get("sql");

        // 安全检查：只允许UPDATE语句
        if (!isValidUpdate(sql)) {
            throw new IllegalArgumentException("只支持UPDATE语句，请检查SQL语法");
        }

        DataSource dataSource = dataSourceManager.getDataSource(host, port, database, username, password);

        try (Connection conn = dataSource.getConnection()) {
            String finalSql = sql.trim();
            LOGGER.info("执行UPDATE语句: {}", finalSql);

            try (Statement stmt = conn.createStatement()) {
                int affectedRows = stmt.executeUpdate(finalSql);

                // 构建结果
                Map<String, Object> result = new HashMap<>();
                result.put("sql", finalSql);
                result.put("affectedRows", affectedRows);
                result.put("success", true);

                return objectMapper.writeValueAsString(result);
            }
        }
    }

    /**
     * 检查SQL是否是有效的UPDATE语句
     */
    private boolean isValidUpdate(String sql) {
        if (sql == null || sql.trim().isEmpty()) {
            return false;
        }

        // 移除注释和多余空格
        String cleanSql = sql.replaceAll("--.*", "")
                .replaceAll("/\\*.*?\\*/", "")
                .trim()
                .toUpperCase();

        // 检查是否以UPDATE开头
        if (!cleanSql.startsWith("UPDATE")) {
            return false;
        }

        // 检查是否包含WHERE子句（安全考虑，防止误操作更新全表）
        if (!cleanSql.contains("WHERE")) {
            LOGGER.warn("UPDATE语句缺少WHERE子句，可能会更新全表数据");
            // 这里可以选择抛出异常，或者只是警告
            // throw new IllegalArgumentException("UPDATE语句必须包含WHERE子句");
        }

        // 检查是否包含其他危险关键字
        String[] dangerousKeywords = {
                "DROP", "TRUNCATE", "ALTER", "CREATE", "GRANT", "REVOKE", "EXEC", "EXECUTE"
        };

        for (String keyword : dangerousKeywords) {
            if (cleanSql.contains(keyword)) {
                return false;
            }
        }

        return true;
    }
}
