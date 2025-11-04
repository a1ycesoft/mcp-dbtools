package com.mcp.dbtools.tools.mysql;

import com.mcp.dbtools.config.MySqlDataSourceManager;
import org.springframework.stereotype.Component;

import java.sql.*;
import java.util.*;

/**
 * 执行SQL查询工具（只支持SELECT查询）
 */
@Component
public class ExecuteQueryTool extends AbstractMySqlExecuteTool {

    public ExecuteQueryTool(MySqlDataSourceManager dataSourceManager) {
        super(dataSourceManager);
    }

    @Override
    public String getToolName() {
        return "mysql_execute_query";
    }

    @Override
    protected String getSqlDescription() {
        return "要执行的SQL查询语句（仅支持SELECT）";
    }

    @Override
    protected String getToolDescription() {
        return "执行SQL SELECT查询并返回结果。仅支持SELECT查询，不支持INSERT/UPDATE/DELETE等修改操作。";
    }

    @Override
    protected Map<String, Object> getAdditionalProperties() {
        Map<String, Object> properties = new HashMap<>();
        properties.put("limit", MySqlToolHelper.createIntegerProperty("返回结果的最大行数", 100));
        return properties;
    }

    @Override
    protected boolean isValidSql(String sql) {
        if (sql == null || sql.trim().isEmpty()) {
            return false;
        }

        String cleanSql = cleanSql(sql);

        // 检查是否以SELECT开头
        if (!cleanSql.startsWith("SELECT")) {
            return false;
        }

        // 检查危险关键字
        return !containsDangerousKeywords(cleanSql,
                "INSERT", "UPDATE", "DELETE", "DROP", "CREATE", "ALTER",
                "TRUNCATE", "GRANT", "REVOKE", "EXEC", "EXECUTE");
    }

    @Override
    protected Map<String, Object> executeSql(Connection conn, String sql,
            Map<String, Object> arguments) throws Exception {
        Integer limit = MySqlToolHelper.getIntegerArgument(arguments, "limit", 100);

        // 如果SQL没有LIMIT子句，自动添加
        String finalSql = sql;
        if (!sql.toUpperCase().contains("LIMIT")) {
            finalSql += " LIMIT " + limit;
        }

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

                Map<String, Object> result = new HashMap<>();
                result.put("columns", columns);
                result.put("rows", rows);
                result.put("rowCount", rows.size());

                return result;
            }
        }
    }
}
