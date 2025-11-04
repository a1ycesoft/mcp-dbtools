package com.mcp.dbtools.tools.redis;

import com.mcp.dbtools.config.RedisConnectionManager;
import org.springframework.stereotype.Component;
import redis.clients.jedis.JedisCluster;

import java.util.*;

/**
 * Redis SADD命令工具（集群模式）
 */
@Component
public class SaddTool extends AbstractRedisTool {

    public SaddTool(RedisConnectionManager connectionManager) {
        super(connectionManager);
    }

    @Override
    public String getToolName() {
        return "redis_sadd";
    }

    @Override
    protected String getToolDescription() {
        return "向集合添加一个或多个成员";
    }

    @Override
    protected Map<String, Object> getAdditionalProperties() {
        Map<String, Object> properties = new HashMap<>();
        properties.put("key", RedisToolHelper.createProperty("string", "Redis键名"));
        properties.put("members", RedisToolHelper.createProperty("array", "集合成员列表"));
        return properties;
    }

    @Override
    protected List<String> getAdditionalRequiredFields() {
        return Arrays.asList("key", "members");
    }

    @Override
    protected Map<String, Object> executeRedisCommand(
            JedisCluster jedisCluster, Map<String, Object> arguments) {
        String key = (String) arguments.get("key");
        Object membersObj = arguments.get("members");
        String[] members = RedisToolHelper.convertToStringArray(membersObj);

        Long addedCount = jedisCluster.sadd(key, members);

        Map<String, Object> response = new HashMap<>();
        response.put("key", key);
        response.put("addedCount", addedCount);
        response.put("members", Arrays.asList(members));
        return response;
    }
}
