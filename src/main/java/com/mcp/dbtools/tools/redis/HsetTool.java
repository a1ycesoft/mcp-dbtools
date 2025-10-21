package com.mcp.dbtools.tools.redis;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mcp.dbtools.model.ToolInfo;
import com.mcp.dbtools.config.RedisConnectionManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import redis.clients.jedis.Jedis;

import java.util.*;

/**
 * Redis HSET命令工具
 */
@Component
@RequiredArgsConstructor
public class HsetTool implements RedisTool {

    private final RedisConnectionManager connectionManager;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String getToolName() {
        return "redis_hset";
    }

    @Override
    public ToolInfo getToolInfo() {
        Map<String, Object> schema = new HashMap<>();
        schema.put("type", "object");

        Map<String, Object> properties = RedisToolHelper.createBaseProperties();
        properties.put("key", RedisToolHelper.createProperty("string", "Redis键名"));
        properties.put("field", RedisToolHelper.createProperty("string", "Hash字段名"));
        properties.put("value", RedisToolHelper.createProperty("string", "值"));

        schema.put("properties", properties);
        schema.put("required", Arrays.asList("host", "key", "field", "value"));

        return ToolInfo.builder()
                .name(getToolName())
                .description("设置Hash表字段值")
                .inputSchema(schema)
                .build();
    }

    @Override
    public Object execute(Map<String, Object> arguments) throws Exception {
        String host = (String) arguments.get("host");
        Integer port = RedisToolHelper.getIntegerArgument(arguments, "port", 6379);
        String password = (String) arguments.get("password");
        Integer db = RedisToolHelper.getIntegerArgument(arguments, "db", 0);

        try (Jedis jedis = connectionManager.getJedis(host, port, password, db)) {
            String key = (String) arguments.get("key");
            String field = (String) arguments.get("field");
            String value = String.valueOf(arguments.get("value"));

            Long result = jedis.hset(key, field, value);

            Map<String, Object> response = new HashMap<>();
            response.put("key", key);
            response.put("field", field);
            response.put("value", value);
            response.put("newField", result == 1);

            return objectMapper.writeValueAsString(response);
        }
    }
}
