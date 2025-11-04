package com.mcp.dbtools.tools.mysql;

import com.mcp.dbtools.config.MySqlDataSourceManager;
import org.springframework.stereotype.Component;

import java.sql.*;
import java.util.*;

/**
 * 执行SQL UPDATE工具
 */
@Component
public class ExecuteUpdateTool extends AbstractMySqlExecuteTool {

    public ExecuteUpdateTool(MySqlDataSourceManager dataSourceManager) {
        super(dataSourceManager);
    }

    @Override
    public String getToolName() {
        return "mysql_execute_update";
    }

    @Override
    protected String getSqlDescription() {
        return "要执行的UPDATE语句";
    }

    @Override
    protected String getToolDescription() {
        return "执行SQL UPDATE语句更新数据。仅支持UPDATE操作。";
    }

    @Override
    protected boolean isValidSql(String sql) {
        if (sql == null || sql.trim().isEmpty()) {
            return false;
        }

        String cleanSql = cleanSql(sql);

        // 检查是否以UPDATE开头
        if (!cleanSql.startsWith("UPDATE")) {
            return false;
        }

        // 检查是否包含WHERE子句（安全考虑，防止误操作更新全表）
        if (!cleanSql.contains("WHERE")) {
            logger.warn("UPDATE语句缺少WHERE子句，可能会更新全表数据");
            // 这里可以选择抛出异常，或者只是警告
            // throw new IllegalArgumentException("UPDATE语句必须包含WHERE子句");
        }

        // 检查危险关键字
        return !containsDangerousKeywords(cleanSql,
                "DROP", "TRUNCATE", "ALTER", "CREATE", "GRANT", "REVOKE", "EXEC", "EXECUTE");
    }

    @Override
    protected Map<String, Object> executeSql(Connection conn, String sql,
            Map<String, Object> arguments) throws Exception {
        try (Statement stmt = conn.createStatement()) {
            int affectedRows = stmt.executeUpdate(sql);

            Map<String, Object> result = new HashMap<>();
            result.put("affectedRows", affectedRows);

            return result;
        }
    }
}
