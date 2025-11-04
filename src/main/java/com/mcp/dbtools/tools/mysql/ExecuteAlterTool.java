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
 * 执行SQL ALTER工具
 */
@Component
@RequiredArgsConstructor
public class ExecuteAlterTool implements MySqlTool {

    private static final Logger LOGGER = LoggerFactory.getLogger(ExecuteAlterTool.class);

    private final MySqlDataSourceManager dataSourceManager;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String getToolName() {
        return "mysql_execute_alter";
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
        properties.put("sql", MySqlToolHelper.createStringProperty("要执行的ALTER语句"));

        schema.put("properties", properties);
        schema.put("required", Arrays.asList("host", "database", "username", "password", "sql"));

        return ToolInfo.builder()
                .name(getToolName())
                .description("执行SQL ALTER语句修改表结构。仅支持ALTER TABLE操作，可用于添加、修改、删除列，添加、删除索引等。")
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

        // 安全检查：只允许ALTER语句
        if (!isValidAlter(sql)) {
            throw new IllegalArgumentException("只支持ALTER TABLE语句，请检查SQL语法");
        }

        DataSource dataSource = dataSourceManager.getDataSource(host, port, database, username, password);

        try (Connection conn = dataSource.getConnection()) {
            String finalSql = sql.trim();
            LOGGER.info("执行ALTER语句: {}", finalSql);

            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate(finalSql);

                // 构建结果
                Map<String, Object> result = new HashMap<>();
                result.put("sql", finalSql);
                result.put("success", true);
                result.put("message", "表结构修改成功");

                return objectMapper.writeValueAsString(result);
            }
        }
    }

    /**
     * 检查SQL是否是有效的ALTER语句
     */
    private boolean isValidAlter(String sql) {
        if (sql == null || sql.trim().isEmpty()) {
            return false;
        }

        // 移除注释和多余空格
        String cleanSql = sql.replaceAll("--.*", "")
                .replaceAll("/\\*.*?\\*/", "")
                .trim()
                .toUpperCase();

        // 检查是否以ALTER TABLE开头
        if (!cleanSql.startsWith("ALTER")) {
            return false;
        }

        // 确保是 ALTER TABLE 操作
        if (!cleanSql.startsWith("ALTER TABLE")) {
            LOGGER.warn("只支持ALTER TABLE操作");
            return false;
        }

        // 检查是否包含其他危险关键字
        String[] dangerousKeywords = {
                "DROP DATABASE", "TRUNCATE", "CREATE", "GRANT", "REVOKE", "EXEC", "EXECUTE"
        };

        for (String keyword : dangerousKeywords) {
            if (cleanSql.contains(keyword)) {
                return false;
            }
        }

        return true;
    }
}
