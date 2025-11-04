package com.mcp.dbtools.tools.redis;

import com.mcp.dbtools.config.RedisConnectionManager;
import org.springframework.stereotype.Component;
import redis.clients.jedis.JedisCluster;

import java.util.*;

/**
 * Redis TTL命令工具（集群模式）
 */
@Component
public class TtlTool extends AbstractRedisTool {

    public TtlTool(RedisConnectionManager connectionManager) {
        super(connectionManager);
    }

    @Override
    public String getToolName() {
        return "redis_ttl";
    }

    @Override
    protected String getToolDescription() {
        return "获取键的剩余过期时间(秒)，-1表示永久，-2表示不存在";
    }

    @Override
    protected Map<String, Object> getAdditionalProperties() {
        Map<String, Object> properties = new HashMap<>();
        properties.put("key", RedisToolHelper.createProperty("string", "Redis键名"));
        return properties;
    }

    @Override
    protected List<String> getAdditionalRequiredFields() {
        return Arrays.asList("key");
    }

    @Override
    protected Map<String, Object> executeRedisCommand(
            JedisCluster jedisCluster, Map<String, Object> arguments) {
        String key = (String) arguments.get("key");
        Long ttl = jedisCluster.ttl(key);

        Map<String, Object> response = new HashMap<>();
        response.put("key", key);
        response.put("ttl", ttl);
        response.put("description", ttl == -1 ? "永久" : (ttl == -2 ? "不存在" : ttl + "秒"));
        return response;
    }
}
