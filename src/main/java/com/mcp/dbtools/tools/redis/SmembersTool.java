package com.mcp.dbtools.tools.redis;

import com.mcp.dbtools.config.RedisConnectionManager;
import org.springframework.stereotype.Component;
import redis.clients.jedis.JedisCluster;

import java.util.*;

/**
 * Redis SMEMBERS命令工具（集群模式）
 */
@Component
public class SmembersTool extends AbstractRedisTool {

    public SmembersTool(RedisConnectionManager connectionManager) {
        super(connectionManager);
    }

    @Override
    public String getToolName() {
        return "redis_smembers";
    }

    @Override
    protected String getToolDescription() {
        return "获取集合的所有成员";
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
        Set<String> members = jedisCluster.smembers(key);

        Map<String, Object> response = new HashMap<>();
        response.put("key", key);
        response.put("count", members.size());
        response.put("members", new ArrayList<>(members));
        return response;
    }
}
