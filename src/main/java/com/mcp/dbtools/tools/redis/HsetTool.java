package com.mcp.dbtools.tools.redis;

import com.mcp.dbtools.config.RedisConnectionManager;
import org.springframework.stereotype.Component;
import redis.clients.jedis.JedisCluster;

import java.util.*;

/**
 * Redis HSET命令工具（集群模式）
 */
@Component
public class HsetTool extends AbstractRedisTool {

    public HsetTool(RedisConnectionManager connectionManager) {
        super(connectionManager);
    }

    @Override
    public String getToolName() {
        return "redis_hset";
    }

    @Override
    protected String getToolDescription() {
        return "设置Hash表字段值";
    }

    @Override
    protected Map<String, Object> getAdditionalProperties() {
        Map<String, Object> properties = new HashMap<>();
        properties.put("key", RedisToolHelper.createProperty("string", "Redis键名"));
        properties.put("field", RedisToolHelper.createProperty("string", "Hash字段名"));
        properties.put("value", RedisToolHelper.createProperty("string", "值"));
        return properties;
    }

    @Override
    protected List<String> getAdditionalRequiredFields() {
        return Arrays.asList("key", "field", "value");
    }

    @Override
    protected Map<String, Object> executeRedisCommand(
            JedisCluster jedisCluster, Map<String, Object> arguments) {
        String key = (String) arguments.get("key");
        String field = (String) arguments.get("field");
        String value = String.valueOf(arguments.get("value"));

        Long result = jedisCluster.hset(key, field, value);

        Map<String, Object> response = new HashMap<>();
        response.put("key", key);
        response.put("field", field);
        response.put("value", value);
        response.put("newField", result == 1);
        return response;
    }
}
