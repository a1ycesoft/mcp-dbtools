package com.mcp.dbtools.tools.mysql;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mcp.dbtools.model.ColumnInfo;
import com.mcp.dbtools.model.TableInfo;
import com.mcp.dbtools.model.ToolInfo;
import com.mcp.dbtools.config.MySqlDataSourceManager;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

/**
 * 获取MySQL表信息工具
 */
@Component
@RequiredArgsConstructor
public class GetTablesTool implements MySqlTool {

    private static final Logger LOGGER = LoggerFactory.getLogger(GetTablesTool.class);

    private final MySqlDataSourceManager dataSourceManager;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String getToolName() {
        return "mysql_get_tables";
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
        properties.put("includeColumns", MySqlToolHelper.createBooleanProperty("是否包含列信息", true));
        properties.put("tablePattern", MySqlToolHelper.createStringProperty("表名匹配模式(支持%通配符)"));

        schema.put("properties", properties);
        schema.put("required", Arrays.asList("host", "database", "username", "password"));

        return ToolInfo.builder()
                .name(getToolName())
                .description("获取MySQL数据库中所有表的信息，包括表名、注释、列信息等。支持分表场景，自动去重分表后查询独特表名的详细信息。")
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
        Boolean includeColumns = MySqlToolHelper.getBooleanArgument(arguments, "includeColumns", true);
        String tablePattern = (String) arguments.get("tablePattern");

        DataSource dataSource = dataSourceManager.getDataSource(host, port, database, username, password);

        try (Connection conn = dataSource.getConnection()) {
            // 1. 先查询所有表名
            Set<String> allTableNames = getAllTableNames(conn, database, tablePattern);
            LOGGER.info("数据库中总共有{}个表", allTableNames.size());

            // 2. 对表名去重，提取独特的表名（去除分表后缀）
            Set<String> uniqueTableNames = extractUniqueTableNames(allTableNames);
            LOGGER.info("去重后有{}个独特的表名", uniqueTableNames.size());

            // 3. 根据独特的表名查询详细信息
            List<TableInfo> tables = new ArrayList<>();
            for (String uniqueTableName : uniqueTableNames) {
                TableInfo tableInfo = getTableInfoByPattern(conn, database, uniqueTableName, includeColumns);
                if (tableInfo != null) {
                    tables.add(tableInfo);
                }
            }

            // 构建结果
            Map<String, Object> result = new HashMap<>();
            result.put("database", database);
            result.put("tableCount", tables.size());
            result.put("tables", tables);

            return objectMapper.writeValueAsString(result);
        }
    }

    /**
     * 获取所有表名
     */
    private Set<String> getAllTableNames(Connection conn, String database, String tablePattern) throws SQLException {
        Set<String> tableNames = new LinkedHashSet<>();

        String sql = "SELECT TABLE_NAME FROM information_schema.TABLES WHERE TABLE_SCHEMA = ?";

        if (tablePattern != null && !tablePattern.isEmpty()) {
            sql += " AND TABLE_NAME LIKE ?";
        }

        sql += " ORDER BY TABLE_NAME";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, database);
            if (tablePattern != null && !tablePattern.isEmpty()) {
                pstmt.setString(2, tablePattern);
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    tableNames.add(rs.getString("TABLE_NAME"));
                }
            }
        }

        return tableNames;
    }

    /**
     * 提取独特的表名（去除分表后缀）
     * 分表模式：table_0, table_1, table_2 或 table0, table1, table2
     */
    private Set<String> extractUniqueTableNames(Set<String> allTableNames) {
        Set<String> uniqueTableNames = new LinkedHashSet<>();

        for (String tableName : allTableNames) {
            // 尝试去除末尾的数字或_数字后缀
            String baseTableName = tableName.replaceAll("_\\d+$", "").replaceAll("\\d+$", "");

            // 如果去掉后缀后的名称为空或与原名相同，说明不是分表，直接使用原表名
            if (baseTableName.isEmpty() || baseTableName.equals(tableName)) {
                uniqueTableNames.add(tableName);
            } else {
                // 是分表，添加基础表名
                uniqueTableNames.add(baseTableName);
            }
        }

        return uniqueTableNames;
    }

    /**
     * 根据表名模式获取表信息（取第一个匹配的表）
     */
    private TableInfo getTableInfoByPattern(Connection conn, String database, String uniqueTableName,
            boolean includeColumns) throws SQLException {

        // 查找匹配的实际表名（可能是 tableName, tableName_0, tableName0 等）
        String actualTableName = findActualTableName(conn, database, uniqueTableName);
        if (actualTableName == null) {
            LOGGER.warn("未找到匹配的表：{}", uniqueTableName);
            return null;
        }

        // 获取表的基本信息
        String sql = "SELECT " +
                "TABLE_NAME, TABLE_COMMENT, ENGINE, TABLE_COLLATION, " +
                "TABLE_ROWS, DATA_LENGTH, CREATE_TIME " +
                "FROM information_schema.TABLES " +
                "WHERE TABLE_SCHEMA = ? AND TABLE_NAME = ?";

        TableInfo tableInfo = null;

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, database);
            pstmt.setString(2, actualTableName);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    tableInfo = TableInfo.builder()
                            .tableName(uniqueTableName) // 使用去重后的表名
                            .tableComment(rs.getString("TABLE_COMMENT"))
                            .engine(rs.getString("ENGINE"))
                            .tableCollation(rs.getString("TABLE_COLLATION"))
                            .tableRows(rs.getLong("TABLE_ROWS"))
                            .dataLength(rs.getLong("DATA_LENGTH"))
                            .createTime(
                                    rs.getTimestamp("CREATE_TIME") != null ? rs.getTimestamp("CREATE_TIME").toString()
                                            : null)
                            .build();
                }
            }
        }

        // 如果需要列信息，获取列信息
        if (tableInfo != null && includeColumns) {
            List<ColumnInfo> columns = getTableColumns(conn, database, actualTableName);
            tableInfo.setColumns(columns);
        }

        return tableInfo;
    }

    /**
     * 查找实际存在的表名
     */
    private String findActualTableName(Connection conn, String database, String uniqueTableName) throws SQLException {
        // 先尝试精确匹配
        String sql = "SELECT TABLE_NAME FROM information_schema.TABLES " +
                "WHERE TABLE_SCHEMA = ? AND TABLE_NAME = ? LIMIT 1";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, database);
            pstmt.setString(2, uniqueTableName);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("TABLE_NAME");
                }
            }
        }

        // 如果精确匹配失败，尝试模糊匹配分表（tableName_数字 或 tableName数字）
        sql = "SELECT TABLE_NAME FROM information_schema.TABLES " +
                "WHERE TABLE_SCHEMA = ? AND (TABLE_NAME LIKE ? OR TABLE_NAME LIKE ?) " +
                "ORDER BY TABLE_NAME LIMIT 1";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, database);
            pstmt.setString(2, uniqueTableName + "_%");
            pstmt.setString(3, uniqueTableName + "%");

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("TABLE_NAME");
                }
            }
        }

        return null;
    }

    /**
     * 获取表的列信息
     */
    private List<ColumnInfo> getTableColumns(Connection conn, String database, String tableName)
            throws SQLException {
        List<ColumnInfo> columns = new ArrayList<>();

        String sql = "SELECT " +
                "COLUMN_NAME, COLUMN_TYPE, DATA_TYPE, COLUMN_COMMENT, " +
                "IS_NULLABLE, COLUMN_KEY, COLUMN_DEFAULT, EXTRA, " +
                "CHARACTER_MAXIMUM_LENGTH, NUMERIC_PRECISION, NUMERIC_SCALE " +
                "FROM information_schema.COLUMNS " +
                "WHERE TABLE_SCHEMA = ? AND TABLE_NAME = ? " +
                "ORDER BY ORDINAL_POSITION";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, database);
            pstmt.setString(2, tableName);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    ColumnInfo column = ColumnInfo.builder()
                            .columnName(rs.getString("COLUMN_NAME"))
                            .columnType(rs.getString("COLUMN_TYPE"))
                            .dataType(rs.getString("DATA_TYPE"))
                            .columnComment(rs.getString("COLUMN_COMMENT"))
                            .isNullable(rs.getString("IS_NULLABLE"))
                            .columnKey(rs.getString("COLUMN_KEY"))
                            .columnDefault(rs.getString("COLUMN_DEFAULT"))
                            .extra(rs.getString("EXTRA"))
                            .characterMaximumLength(rs.getObject("CHARACTER_MAXIMUM_LENGTH") != null
                                    ? rs.getLong("CHARACTER_MAXIMUM_LENGTH")
                                    : null)
                            .numericPrecision(
                                    rs.getObject("NUMERIC_PRECISION") != null ? rs.getLong("NUMERIC_PRECISION") : null)
                            .numericScale(rs.getObject("NUMERIC_SCALE") != null ? rs.getLong("NUMERIC_SCALE") : null)
                            .build();
                    columns.add(column);
                }
            }
        }

        return columns;
    }
}
