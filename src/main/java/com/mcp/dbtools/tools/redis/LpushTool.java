package com.mcp.dbtools.tools.redis;

import com.mcp.dbtools.config.RedisConnectionManager;
import org.springframework.stereotype.Component;
import redis.clients.jedis.JedisCluster;

import java.util.*;

/**
 * Redis LPUSH命令工具（集群模式）
 */
@Component
public class LpushTool extends AbstractRedisTool {

    public LpushTool(RedisConnectionManager connectionManager) {
        super(connectionManager);
    }

    @Override
    public String getToolName() {
        return "redis_lpush";
    }

    @Override
    protected String getToolDescription() {
        return "将一个或多个值插入到列表头部";
    }

    @Override
    protected Map<String, Object> getAdditionalProperties() {
        Map<String, Object> properties = new HashMap<>();
        properties.put("key", RedisToolHelper.createProperty("string", "Redis键名"));
        properties.put("values", RedisToolHelper.createProperty("array", "值列表"));
        return properties;
    }

    @Override
    protected List<String> getAdditionalRequiredFields() {
        return Arrays.asList("key", "values");
    }

    @Override
    protected Map<String, Object> executeRedisCommand(
            JedisCluster jedisCluster, Map<String, Object> arguments) {
        String key = (String) arguments.get("key");
        Object valuesObj = arguments.get("values");
        String[] values = RedisToolHelper.convertToStringArray(valuesObj);

        Long length = jedisCluster.lpush(key, values);

        Map<String, Object> response = new HashMap<>();
        response.put("key", key);
        response.put("length", length);
        response.put("values", Arrays.asList(values));
        return response;
    }
}
