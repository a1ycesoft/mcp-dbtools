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
 * 执行SQL查询工具（只支持SELECT查询）
 */
@Component
@RequiredArgsConstructor
public class ExecuteQueryTool implements MySqlTool {

    private static final Logger LOGGER = LoggerFactory.getLogger(ExecuteQueryTool.class);

    private final MySqlDataSourceManager dataSourceManager;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String getToolName() {
        return "mysql_execute_query";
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
        properties.put("sql", MySqlToolHelper.createStringProperty("要执行的SQL查询语句（仅支持SELECT）"));
        properties.put("limit", MySqlToolHelper.createIntegerProperty("返回结果的最大行数", 100));

        schema.put("properties", properties);
        schema.put("required", Arrays.asList("host", "database", "username", "password", "sql"));

        return ToolInfo.builder()
                .name(getToolName())
                .description("执行SQL SELECT查询并返回结果。仅支持SELECT查询，不支持INSERT/UPDATE/DELETE等修改操作。")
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
        Integer limit = MySqlToolHelper.getIntegerArgument(arguments, "limit", 100);

        // 安全检查：只允许SELECT查询
        if (!isSafeQuery(sql)) {
            throw new IllegalArgumentException("只支持SELECT查询，不允许执行修改数据的操作");
        }

        DataSource dataSource = dataSourceManager.getDataSource(host, port, database, username, password);

        try (Connection conn = dataSource.getConnection()) {
            // 如果SQL没有LIMIT子句，自动添加
            String finalSql = sql.trim();
            if (!finalSql.toUpperCase().contains("LIMIT")) {
                finalSql += " LIMIT " + limit;
            }

            LOGGER.info("执行SQL查询: {}", finalSql);

            try (Statement stmt = conn.createStatement()) {
                stmt.setMaxRows(limit);

                try (ResultSet rs = stmt.executeQuery(finalSql)) {
                    ResultSetMetaData metaData = rs.getMetaData();
                    int columnCount = metaData.getColumnCount();

                    // 构建列信息
                    List<Map<String, String>> columns = new ArrayList<>();
                    for (int i = 1; i <= columnCount; i++) {
                        Map<String, String> column = new HashMap<>();
                        column.put("name", metaData.getColumnName(i));
                        column.put("type", metaData.getColumnTypeName(i));
                        column.put("label", metaData.getColumnLabel(i));
                        columns.add(column);
                    }

                    // 读取数据行
                    List<Map<String, Object>> rows = new ArrayList<>();
                    while (rs.next()) {
                        Map<String, Object> row = new LinkedHashMap<>();
                        for (int i = 1; i <= columnCount; i++) {
                            String columnName = metaData.getColumnName(i);
                            Object value = rs.getObject(i);
                            row.put(columnName, value);
                        }
                        rows.add(row);
                    }

                    // 构建结果
                    Map<String, Object> result = new HashMap<>();
                    result.put("sql", finalSql);
                    result.put("columns", columns);
                    result.put("rows", rows);
                    result.put("rowCount", rows.size());

                    return objectMapper.writeValueAsString(result);
                }
            }
        }
    }

    /**
     * 检查SQL是否安全（只允许SELECT）
     */
    private boolean isSafeQuery(String sql) {
        if (sql == null || sql.trim().isEmpty()) {
            return false;
        }

        // 移除注释和多余空格
        String cleanSql = sql.replaceAll("--.*", "")
                .replaceAll("/\\*.*?\\*/", "")
                .trim()
                .toUpperCase();

        // 检查是否以SELECT开头
        if (!cleanSql.startsWith("SELECT")) {
            return false;
        }

        // 检查是否包含危险关键字
        String[] dangerousKeywords = {
                "INSERT", "UPDATE", "DELETE", "DROP", "CREATE", "ALTER",
                "TRUNCATE", "GRANT", "REVOKE", "EXEC", "EXECUTE"
        };

        for (String keyword : dangerousKeywords) {
            if (cleanSql.contains(keyword)) {
                return false;
            }
        }

        return true;
    }
}
