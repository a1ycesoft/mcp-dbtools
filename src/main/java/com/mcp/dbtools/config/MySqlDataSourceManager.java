package com.mcp.dbtools.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * MySQL数据源管理器
 */
@Component
public class MySqlDataSourceManager {

    private static final Logger LOGGER = LoggerFactory.getLogger(MySqlDataSourceManager.class);

    private final Map<String, DataSource> dataSourceCache = new ConcurrentHashMap<>();

    /**
     * 获取或创建数据源
     */
    public DataSource getDataSource(String host, int port, String database,
            String username, String password) {
        String key = host + ":" + port + "/" + database + "/" + username;

        return dataSourceCache.computeIfAbsent(key, k -> {
            LOGGER.info("创建新的数据源连接: {}", key);
            HikariConfig config = new HikariConfig();
            config.setJdbcUrl("jdbc:mysql://" + host + ":" + port + "/" + database +
                    "?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai");
            config.setUsername(username);
            config.setPassword(password);
            config.setMaximumPoolSize(5);
            config.setConnectionTimeout(30000);
            config.setIdleTimeout(600000);
            config.setMaxLifetime(1800000);

            return new HikariDataSource(config);
        });
    }
}
