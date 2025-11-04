package com.mcp.dbtools.tools.redis;

import com.mcp.dbtools.config.RedisConnectionManager;
import org.springframework.stereotype.Component;
import redis.clients.jedis.JedisCluster;

import java.util.*;

/**
 * Redis EXISTS命令工具（集群模式）
 */
@Component
public class ExistsTool extends AbstractRedisTool {

    public ExistsTool(RedisConnectionManager connectionManager) {
        super(connectionManager);
    }

    @Override
    public String getToolName() {
        return "redis_exists";
    }

    @Override
    protected String getToolDescription() {
        return "检查Redis键是否存在";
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
        Boolean exists = jedisCluster.exists(key);

        Map<String, Object> response = new HashMap<>();
        response.put("key", key);
        response.put("exists", exists);
        return response;
    }
}
