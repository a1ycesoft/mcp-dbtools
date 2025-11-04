package com.mcp.dbtools.tools.mysql;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mcp.dbtools.config.MySqlDataSourceManager;
import com.mcp.dbtools.model.ToolInfo;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sql.DataSource;
import java.sql.Connection;
import java.util.*;

/**
 * MySQL工具抽象基类 - 封装公共逻辑
 */
@RequiredArgsConstructor
public abstract class AbstractMySqlExecuteTool implements MySqlTool {

    protected final Logger logger = LoggerFactory.getLogger(getClass());
    protected final MySqlDataSourceManager dataSourceManager;
    protected final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 获取 SQL 参数的描述（如 "要执行的INSERT语句"）
     */
    protected abstract String getSqlDescription();

    /**
     * 获取工具描述
     */
    protected abstract String getToolDescription();

    /**
     * 验证 SQL 语句是否合法
     */
    protected abstract boolean isValidSql(String sql);

    /**
     * 执行 SQL 并返回结果
     */
    protected abstract Map<String, Object> executeSql(Connection conn, String sql,
            Map<String, Object> arguments) throws Exception;

    /**
     * 获取额外的属性定义（子类可以覆盖添加自定义参数）
     */
    protected Map<String, Object> getAdditionalProperties() {
        return new HashMap<>();
    }

    /**
     * 获取额外的必填参数（子类可以覆盖添加自定义必填参数）
     */
    protected List<String> getAdditionalRequiredFields() {
        return new ArrayList<>();
    }

    @Override
    public ToolInfo getToolInfo() {
        Map<String, Object> schema = new HashMap<>();
        schema.put("type", "object");

        // 构建基础连接参数
        Map<String, Object> properties = new HashMap<>();
        properties.put("host", MySqlToolHelper.createStringProperty("数据库地址"));
        properties.put("port", MySqlToolHelper.createIntegerProperty("数据库端口", 33066));
        properties.put("database", MySqlToolHelper.createStringProperty("数据库名称"));
        properties.put("username", MySqlToolHelper.createStringProperty("用户名"));
        properties.put("password", MySqlToolHelper.createStringProperty("密码"));
        properties.put("sql", MySqlToolHelper.createStringProperty(getSqlDescription()));

        // 添加子类自定义参数
        properties.putAll(getAdditionalProperties());

        schema.put("properties", properties);

        // 构建必填字段列表
        List<String> required = new ArrayList<>(Arrays.asList(
                "host", "database", "username", "password", "sql"));
        required.addAll(getAdditionalRequiredFields());
        schema.put("required", required);

        return ToolInfo.builder()
                .name(getToolName())
                .description(getToolDescription())
                .inputSchema(schema)
                .build();
    }

    @Override
    public Object execute(Map<String, Object> arguments) throws Exception {
        // 解析连接参数
        MySqlConnectionParams params = parseConnectionParams(arguments);
        String sql = (String) arguments.get("sql");

        // SQL 安全验证
        if (!isValidSql(sql)) {
            throw new IllegalArgumentException("SQL语句不符合安全要求，请检查SQL语法");
        }

        // 获取数据源并执行
        DataSource dataSource = dataSourceManager.getDataSource(
                params.host, params.port, params.database,
                params.username, params.password);

        try (Connection conn = dataSource.getConnection()) {
            String finalSql = sql.trim();
            logger.info("执行{}语句: {}", getToolName(), finalSql);

            Map<String, Object> result = executeSql(conn, finalSql, arguments);
            result.put("sql", finalSql);
            result.put("success", true);

            return objectMapper.writeValueAsString(result);
        }
    }

    /**
     * 解析数据库连接参数
     */
    protected MySqlConnectionParams parseConnectionParams(Map<String, Object> arguments) {
        return new MySqlConnectionParams(
                (String) arguments.get("host"),
                MySqlToolHelper.getIntegerArgument(arguments, "port", 33066),
                (String) arguments.get("database"),
                (String) arguments.get("username"),
                (String) arguments.get("password"));
    }

    /**
     * 清理 SQL 语句（移除注释和多余空格）
     */
    protected String cleanSql(String sql) {
        return sql.replaceAll("--.*", "")
                .replaceAll("/\\*.*?\\*/", "")
                .trim()
                .toUpperCase();
    }

    /**
     * 检查是否包含危险关键字
     */
    protected boolean containsDangerousKeywords(String cleanSql, String... keywords) {
        for (String keyword : keywords) {
            if (cleanSql.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 数据库连接参数封装
     */
    protected static class MySqlConnectionParams {
        public final String host;
        public final Integer port;
        public final String database;
        public final String username;
        public final String password;

        public MySqlConnectionParams(String host, Integer port, String database,
                String username, String password) {
            this.host = host;
            this.port = port;
            this.database = database;
            this.username = username;
            this.password = password;
        }
    }
}
