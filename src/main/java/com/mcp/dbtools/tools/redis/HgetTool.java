package com.mcp.dbtools.tools.redis;

import com.mcp.dbtools.config.RedisConnectionManager;
import org.springframework.stereotype.Component;
import redis.clients.jedis.JedisCluster;

import java.util.*;

/**
 * Redis HGET命令工具（集群模式）
 */
@Component
public class HgetTool extends AbstractRedisTool {

    public HgetTool(RedisConnectionManager connectionManager) {
        super(connectionManager);
    }

    @Override
    public String getToolName() {
        return "redis_hget";
    }

    @Override
    protected String getToolDescription() {
        return "获取Hash表字段值";
    }

    @Override
    protected Map<String, Object> getAdditionalProperties() {
        Map<String, Object> properties = new HashMap<>();
        properties.put("key", RedisToolHelper.createProperty("string", "Redis键名"));
        properties.put("field", RedisToolHelper.createProperty("string", "Hash字段名"));
        return properties;
    }

    @Override
    protected List<String> getAdditionalRequiredFields() {
        return Arrays.asList("key", "field");
    }

    @Override
    protected Map<String, Object> executeRedisCommand(
            JedisCluster jedisCluster, Map<String, Object> arguments) {
        String key = (String) arguments.get("key");
        String field = (String) arguments.get("field");
        String value = jedisCluster.hget(key, field);

        Map<String, Object> response = new HashMap<>();
        response.put("key", key);
        response.put("field", field);
        response.put("value", value);
        return response;
    }
}
