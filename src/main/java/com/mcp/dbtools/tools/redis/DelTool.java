package com.mcp.dbtools.tools.redis;

import com.mcp.dbtools.config.RedisConnectionManager;
import org.springframework.stereotype.Component;
import redis.clients.jedis.JedisCluster;

import java.util.*;

/**
 * Redis DEL命令工具（集群模式）
 */
@Component
public class DelTool extends AbstractRedisTool {

    public DelTool(RedisConnectionManager connectionManager) {
        super(connectionManager);
    }

    @Override
    public String getToolName() {
        return "redis_del";
    }

    @Override
    protected String getToolDescription() {
        return "删除一个或多个Redis键";
    }

    @Override
    protected Map<String, Object> getAdditionalProperties() {
        Map<String, Object> properties = new HashMap<>();
        properties.put("keys", RedisToolHelper.createProperty("array", "Redis键名列表"));
        return properties;
    }

    @Override
    protected List<String> getAdditionalRequiredFields() {
        return Arrays.asList("keys");
    }

    @Override
    protected Map<String, Object> executeRedisCommand(
            JedisCluster jedisCluster, Map<String, Object> arguments) {
        Object keysObj = arguments.get("keys");
        String[] keys = RedisToolHelper.convertToStringArray(keysObj);

        Long deletedCount = jedisCluster.del(keys);

        Map<String, Object> response = new HashMap<>();
        response.put("deletedCount", deletedCount);
        response.put("keys", Arrays.asList(keys));
        return response;
    }
}
