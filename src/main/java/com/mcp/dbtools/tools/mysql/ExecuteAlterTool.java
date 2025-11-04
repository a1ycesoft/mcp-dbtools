package com.mcp.dbtools.tools.mysql;

import com.mcp.dbtools.config.MySqlDataSourceManager;
import org.springframework.stereotype.Component;

import java.sql.*;
import java.util.*;

/**
 * 执行SQL ALTER工具
 */
@Component
public class ExecuteAlterTool extends AbstractMySqlExecuteTool {

    public ExecuteAlterTool(MySqlDataSourceManager dataSourceManager) {
        super(dataSourceManager);
    }

    @Override
    public String getToolName() {
        return "mysql_execute_alter";
    }

    @Override
    protected String getSqlDescription() {
        return "要执行的ALTER语句";
    }

    @Override
    protected String getToolDescription() {
        return "执行SQL ALTER语句修改表结构。仅支持ALTER TABLE操作，可用于添加、修改、删除列，添加、删除索引等。";
    }

    @Override
    protected boolean isValidSql(String sql) {
        if (sql == null || sql.trim().isEmpty()) {
            return false;
        }

        String cleanSql = cleanSql(sql);

        // 检查是否以ALTER TABLE开头
        if (!cleanSql.startsWith("ALTER TABLE")) {
            logger.warn("只支持ALTER TABLE操作");
            return false;
        }

        // 检查危险关键字
        return !containsDangerousKeywords(cleanSql,
                "DROP DATABASE", "TRUNCATE", "CREATE", "GRANT", "REVOKE", "EXEC", "EXECUTE");
    }

    @Override
    protected Map<String, Object> executeSql(Connection conn, String sql,
            Map<String, Object> arguments) throws Exception {
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);

            Map<String, Object> result = new HashMap<>();
            result.put("message", "表结构修改成功");

            return result;
        }
    }
}
