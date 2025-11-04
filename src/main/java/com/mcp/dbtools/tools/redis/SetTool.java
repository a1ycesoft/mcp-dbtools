package com.mcp.dbtools.tools.redis;

import com.mcp.dbtools.config.RedisConnectionManager;
import org.springframework.stereotype.Component;
import redis.clients.jedis.JedisCluster;

import java.util.*;

/**
 * Redis SET命令工具（集群模式）
 */
@Component
public class SetTool extends AbstractRedisTool {

    public SetTool(RedisConnectionManager connectionManager) {
        super(connectionManager);
    }

    @Override
    public String getToolName() {
        return "redis_set";
    }

    @Override
    protected String getToolDescription() {
        return "设置Redis键值对，支持过期时间(秒)";
    }

    @Override
    protected Map<String, Object> getAdditionalProperties() {
        Map<String, Object> properties = new HashMap<>();
        properties.put("key", RedisToolHelper.createProperty("string", "Redis键名"));
        properties.put("value", RedisToolHelper.createProperty("string", "值"));
        properties.put("expireSeconds", RedisToolHelper.createProperty("integer", "过期时间(秒)"));
        return properties;
    }

    @Override
    protected List<String> getAdditionalRequiredFields() {
        return Arrays.asList("key", "value");
    }

    @Override
    protected Map<String, Object> executeRedisCommand(
            JedisCluster jedisCluster, Map<String, Object> arguments) {
        String key = (String) arguments.get("key");
        String value = String.valueOf(arguments.get("value"));

        String result;
        if (arguments.containsKey("expireSeconds")) {
            long seconds = ((Number) arguments.get("expireSeconds")).longValue();
            result = jedisCluster.setex(key, seconds, value);
        } else {
            result = jedisCluster.set(key, value);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("success", "OK".equals(result));
        response.put("key", key);
        response.put("value", value);
        return response;
    }
}
