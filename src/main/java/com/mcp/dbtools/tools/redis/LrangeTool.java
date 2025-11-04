package com.mcp.dbtools.tools.redis;

import com.mcp.dbtools.config.RedisConnectionManager;
import org.springframework.stereotype.Component;
import redis.clients.jedis.JedisCluster;

import java.util.*;

/**
 * Redis LRANGE命令工具（集群模式）
 */
@Component
public class LrangeTool extends AbstractRedisTool {

    public LrangeTool(RedisConnectionManager connectionManager) {
        super(connectionManager);
    }

    @Override
    public String getToolName() {
        return "redis_lrange";
    }

    @Override
    protected String getToolDescription() {
        return "获取列表指定范围内的元素";
    }

    @Override
    protected Map<String, Object> getAdditionalProperties() {
        Map<String, Object> properties = new HashMap<>();
        properties.put("key", RedisToolHelper.createProperty("string", "Redis键名"));
        properties.put("start", RedisToolHelper.createProperty("integer", "起始位置"));
        properties.put("stop", RedisToolHelper.createProperty("integer", "结束位置"));
        return properties;
    }

    @Override
    protected List<String> getAdditionalRequiredFields() {
        return Arrays.asList("key", "start", "stop");
    }

    @Override
    protected Map<String, Object> executeRedisCommand(
            JedisCluster jedisCluster, Map<String, Object> arguments) {
        String key = (String) arguments.get("key");
        long start = ((Number) arguments.get("start")).longValue();
        long stop = ((Number) arguments.get("stop")).longValue();

        List<String> values = jedisCluster.lrange(key, start, stop);

        Map<String, Object> response = new HashMap<>();
        response.put("key", key);
        response.put("start", start);
        response.put("stop", stop);
        response.put("count", values.size());
        response.put("values", values);
        return response;
    }
}
