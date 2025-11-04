package com.mcp.dbtools.tools.redis;

import com.mcp.dbtools.config.RedisConnectionManager;
import org.springframework.stereotype.Component;
import redis.clients.jedis.JedisCluster;

import java.util.*;

/**
 * Redis HGETALL命令工具（集群模式）
 */
@Component
public class HgetallTool extends AbstractRedisTool {

    public HgetallTool(RedisConnectionManager connectionManager) {
        super(connectionManager);
    }

    @Override
    public String getToolName() {
        return "redis_hgetall";
    }

    @Override
    protected String getToolDescription() {
        return "获取Hash表所有字段和值";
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
        Map<String, String> values = jedisCluster.hgetAll(key);

        Map<String, Object> response = new HashMap<>();
        response.put("key", key);
        response.put("count", values.size());
        response.put("values", values);
        return response;
    }
}
