package com.mcp.dbtools.tools.mysql;

import com.mcp.dbtools.config.MySqlDataSourceManager;
import org.springframework.stereotype.Component;

import java.sql.*;
import java.util.*;

/**
 * 执行SQL DELETE工具
 */
@Component
public class ExecuteDeleteTool extends AbstractMySqlExecuteTool {

    public ExecuteDeleteTool(MySqlDataSourceManager dataSourceManager) {
        super(dataSourceManager);
    }

    @Override
    public String getToolName() {
        return "mysql_execute_delete";
    }

    @Override
    protected String getSqlDescription() {
        return "要执行的DELETE语句";
    }

    @Override
    protected String getToolDescription() {
        return "执行SQL DELETE语句删除数据。仅支持DELETE操作。";
    }

    @Override
    protected boolean isValidSql(String sql) {
        if (sql == null || sql.trim().isEmpty()) {
            return false;
        }

        String cleanSql = cleanSql(sql);

        // 检查是否以DELETE开头
        if (!cleanSql.startsWith("DELETE")) {
            return false;
        }

        // 检查是否包含WHERE子句（安全考虑，防止误操作删除全表）
        if (!cleanSql.contains("WHERE")) {
            logger.warn("DELETE语句缺少WHERE子句，可能会删除全表数据");
            // 这里可以选择抛出异常，或者只是警告
            // throw new IllegalArgumentException("DELETE语句必须包含WHERE子句");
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
