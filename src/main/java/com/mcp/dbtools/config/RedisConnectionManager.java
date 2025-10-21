package com.mcp.dbtools.config;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Redis连接管理器
 */
@Slf4j
@Component
public class RedisConnectionManager {

    private final Map<String, JedisPool> jedisPoolCache = new ConcurrentHashMap<>();

    /**
     * 获取Jedis连接
     */
    @SuppressWarnings("deprecation")
    public Jedis getJedis(String host, int port, String password, int db) {
        String key = host + ":" + port;

        JedisPool pool = jedisPoolCache.computeIfAbsent(key, k -> {
            log.info("创建新的Redis连接池: {}", key);
            JedisPoolConfig config = new JedisPoolConfig();
            config.setMaxTotal(10);
            config.setMaxIdle(5);
            config.setMinIdle(1);
            config.setTestOnBorrow(true);

            if (StringUtils.isNotEmpty(password)) {
                return new JedisPool(config, host, port, 10000, password);
            } else {
                return new JedisPool(config, host, port, 10000);
            }
        });

        Jedis jedis = pool.getResource();
        if (db > 0) {
            // Note: select() is marked as deprecated in Jedis 3.x but still functional
            jedis.select(db);
        }

        return jedis;
    }
}
