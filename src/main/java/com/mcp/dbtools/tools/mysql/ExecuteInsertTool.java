package com.mcp.dbtools.tools.mysql;

import com.mcp.dbtools.config.MySqlDataSourceManager;
import org.springframework.stereotype.Component;

import java.sql.*;
import java.util.*;

/**
 * 执行SQL INSERT工具
 */
@Component
public class ExecuteInsertTool extends AbstractMySqlExecuteTool {

    public ExecuteInsertTool(MySqlDataSourceManager dataSourceManager) {
        super(dataSourceManager);
    }

    @Override
    public String getToolName() {
        return "mysql_execute_insert";
    }

    @Override
    protected String getSqlDescription() {
        return "要执行的INSERT语句";
    }

    @Override
    protected String getToolDescription() {
        return "执行SQL INSERT语句插入数据。仅支持INSERT操作。";
    }

    @Override
    protected boolean isValidSql(String sql) {
        if (sql == null || sql.trim().isEmpty()) {
            return false;
        }

        String cleanSql = cleanSql(sql);

        // 检查是否以INSERT开头
        if (!cleanSql.startsWith("INSERT")) {
            return false;
        }

        // 检查危险关键字
        return !containsDangerousKeywords(cleanSql,
                "DROP", "TRUNCATE", "ALTER", "CREATE", "GRANT", "REVOKE", "EXEC", "EXECUTE");
    }

    @Override
    protected Map<String, Object> executeSql(Connection conn, String sql,
            Map<String, Object> arguments) throws Exception {
        try (Statement stmt = conn.createStatement()) {
            int affectedRows = stmt.executeUpdate(sql, Statement.RETURN_GENERATED_KEYS);

            // 尝试获取自增ID
            List<Long> generatedIds = new ArrayList<>();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                while (rs.next()) {
                    generatedIds.add(rs.getLong(1));
                }
            }

            Map<String, Object> result = new HashMap<>();
            result.put("affectedRows", affectedRows);
            if (!generatedIds.isEmpty()) {
                result.put("generatedIds", generatedIds);
            }

            return result;
        }
    }
}
