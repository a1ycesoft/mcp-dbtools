package com.mcp.dbtools.tools.redis;

import com.mcp.dbtools.config.RedisConnectionManager;
import org.springframework.stereotype.Component;
import redis.clients.jedis.JedisCluster;

import java.util.*;

/**
 * Redis EXPIRE命令工具
 */
@Component
public class ExpireTool extends AbstractRedisTool {

    public ExpireTool(RedisConnectionManager connectionManager) {
        super(connectionManager);
    }

    @Override
    public String getToolName() {
        return "redis_expire";
    }

    @Override
    protected String getToolDescription() {
        return "设置键的过期时间(秒)";
    }

    @Override
    protected Map<String, Object> getAdditionalProperties() {
        Map<String, Object> properties = new HashMap<>();
        properties.put("key", RedisToolHelper.createProperty("string", "Redis键名"));
        properties.put("seconds", RedisToolHelper.createProperty("integer", "秒数"));
        return properties;
    }

    @Override
    protected List<String> getAdditionalRequiredFields() {
        return Arrays.asList("key", "seconds");
    }

    @Override
    protected Map<String, Object> executeRedisCommand(
            JedisCluster jedisCluster, Map<String, Object> arguments) {
        String key = (String) arguments.get("key");
        long seconds = ((Number) arguments.get("seconds")).longValue();
        Long result = jedisCluster.expire(key, seconds);

        Map<String, Object> response = new HashMap<>();
        response.put("key", key);
        response.put("success", result == 1);
        response.put("seconds", seconds);
        return response;
    }
}
