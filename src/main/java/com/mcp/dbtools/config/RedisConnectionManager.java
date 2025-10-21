package com.mcp.dbtools.config;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import redis.clients.jedis.HostAndPort;
import redis.clients.jedis.JedisCluster;
import redis.clients.jedis.JedisPoolConfig;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Redis集群连接管理器
 */
@Slf4j
@Component
public class RedisConnectionManager {

    private final Map<String, JedisCluster> jedisClusterCache = new ConcurrentHashMap<>();

    /**
     * 获取JedisCluster连接
     */
    public JedisCluster getJedisCluster(String host, int port, String password) {
        String key = host + ":" + port;

        return jedisClusterCache.computeIfAbsent(key, k -> {
            log.info("创建新的Redis集群连接: {}", key);

            JedisPoolConfig config = new JedisPoolConfig();
            config.setMaxTotal(10);
            config.setMaxIdle(5);
            config.setMinIdle(1);
            config.setTestOnBorrow(true);

            Set<HostAndPort> nodes = new HashSet<>();
            nodes.add(new HostAndPort(host, port));

            if (StringUtils.isNotEmpty(password)) {
                return new JedisCluster(nodes, 10000, 10000, 5, password, config);
            } else {
                return new JedisCluster(nodes, 10000, 10000, 5, config);
            }
        });
    }

    /**
     * 关闭所有连接
     */
    public void closeAll() {
        jedisClusterCache.values().forEach(cluster -> {
            try {
                cluster.close();
            } catch (Exception e) {
                log.error("关闭Redis集群连接失败", e);
            }
        });
        jedisClusterCache.clear();
    }
}
