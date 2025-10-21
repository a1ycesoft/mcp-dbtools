package com.mcp.dbtools.tools.redis;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mcp.dbtools.model.ToolInfo;
import com.mcp.dbtools.config.RedisConnectionManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import redis.clients.jedis.JedisCluster;

import java.util.*;

/**
 * Redis HGET命令工具（集群模式）
 */
@Component
@RequiredArgsConstructor
public class HgetTool implements RedisTool {

    private final RedisConnectionManager connectionManager;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String getToolName() {
        return "redis_hget";
    }

    @Override
    public ToolInfo getToolInfo() {
        Map<String, Object> schema = new HashMap<>();
        schema.put("type", "object");

        Map<String, Object> properties = RedisToolHelper.createBaseProperties();
        properties.put("key", RedisToolHelper.createProperty("string", "Redis键名"));
        properties.put("field", RedisToolHelper.createProperty("string", "Hash字段名"));

        schema.put("properties", properties);
        schema.put("required", Arrays.asList("host", "key", "field"));

        return ToolInfo.builder()
                .name(getToolName())
                .description("获取Hash表字段值")
                .inputSchema(schema)
                .build();
    }

    @Override
    public Object execute(Map<String, Object> arguments) throws Exception {
        String host = (String) arguments.get("host");
        Integer port = RedisToolHelper.getIntegerArgument(arguments, "port", 6379);
        String password = (String) arguments.get("password");

        JedisCluster jedisCluster = connectionManager.getJedisCluster(host, port, password);

        String key = (String) arguments.get("key");
        String field = (String) arguments.get("field");
        String value = jedisCluster.hget(key, field);

        Map<String, Object> response = new HashMap<>();
        response.put("key", key);
        response.put("field", field);
        response.put("value", value);

        return objectMapper.writeValueAsString(response);
    }
}
