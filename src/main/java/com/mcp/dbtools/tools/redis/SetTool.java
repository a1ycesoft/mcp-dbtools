package com.mcp.dbtools.tools.redis;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mcp.dbtools.model.ToolInfo;
import com.mcp.dbtools.config.RedisConnectionManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import redis.clients.jedis.Jedis;

import java.util.*;

/**
 * Redis SET命令工具
 */
@Component
@RequiredArgsConstructor
public class SetTool implements RedisTool {

    private final RedisConnectionManager connectionManager;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String getToolName() {
        return "redis_set";
    }

    @Override
    public ToolInfo getToolInfo() {
        Map<String, Object> schema = new HashMap<>();
        schema.put("type", "object");

        Map<String, Object> properties = RedisToolHelper.createBaseProperties();
        properties.put("key", RedisToolHelper.createProperty("string", "Redis键名"));
        properties.put("value", RedisToolHelper.createProperty("string", "值"));
        properties.put("expireSeconds", RedisToolHelper.createProperty("integer", "过期时间(秒)"));

        schema.put("properties", properties);
        schema.put("required", Arrays.asList("host", "key", "value"));

        return ToolInfo.builder()
                .name(getToolName())
                .description("设置Redis键值对，支持过期时间(秒)")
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
            String value = String.valueOf(arguments.get("value"));

            String result;
            if (arguments.containsKey("expireSeconds")) {
                long seconds = ((Number) arguments.get("expireSeconds")).longValue();
                result = jedis.setex(key, seconds, value);
            } else {
                result = jedis.set(key, value);
            }

            Map<String, Object> response = new HashMap<>();
            response.put("success", "OK".equals(result));
            response.put("key", key);
            response.put("value", value);

            return objectMapper.writeValueAsString(response);
        }
    }
}
