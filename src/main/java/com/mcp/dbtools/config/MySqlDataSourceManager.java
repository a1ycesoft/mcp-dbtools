package com.mcp.dbtools.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * MySQL数据源管理器
 */
@Slf4j
@Component
public class MySqlDataSourceManager {

    private final Map<String, DataSource> dataSourceCache = new ConcurrentHashMap<>();

    /**
     * 获取或创建数据源
     */
    public DataSource getDataSource(String host, int port, String database,
            String username, String password) {
        String key = host + ":" + port + "/" + database + "/" + username;

        return dataSourceCache.computeIfAbsent(key, k -> {
            log.info("创建新的数据源连接: {}", key);
            HikariConfig config = new HikariConfig();
            config.setJdbcUrl("jdbc:mysql://" + host + ":" + port + "/" + database +
                    "?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai");
            config.setUsername(username);
            config.setPassword(password);
            config.setMaximumPoolSize(30);
            config.setMinimumIdle(10);
            config.setConnectionTimeout(10000);
            config.setIdleTimeout(600000);
            config.setMaxLifetime(1800000);

            return new HikariDataSource(config);
        });
    }
}
