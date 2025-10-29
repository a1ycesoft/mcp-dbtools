package com.mcp.dbtools.tools.mysql;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mcp.dbtools.model.ToolInfo;
import com.mcp.dbtools.config.MySqlDataSourceManager;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.*;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * 获取MySQL表DDL工具
 */
@Component
@RequiredArgsConstructor
public class GetTableDdlTool implements MySqlTool {

    private static final Logger LOGGER = LoggerFactory.getLogger(GetTableDdlTool.class);

    private final MySqlDataSourceManager dataSourceManager;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String getToolName() {
        return "mysql_get_table_ddl";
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
        properties.put("tableName", MySqlToolHelper.createStringProperty("表名"));

        schema.put("properties", properties);
        schema.put("required", Arrays.asList("host", "database", "username", "password", "tableName"));

        return ToolInfo.builder()
                .name(getToolName())
                .description("获取指定表的CREATE TABLE DDL语句")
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
        String tableName = (String) arguments.get("tableName");

        DataSource dataSource = dataSourceManager.getDataSource(host, port, database, username, password);

        try (Connection conn = dataSource.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SHOW CREATE TABLE `" + tableName + "`")) {

            if (rs.next()) {
                String ddl = rs.getString(2);

                Map<String, Object> result = new HashMap<>();
                result.put("tableName", tableName);
                result.put("ddl", ddl);

                return objectMapper.writeValueAsString(result);
            } else {
                throw new SQLException("Table not found: " + tableName);
            }
        }
    }
}
