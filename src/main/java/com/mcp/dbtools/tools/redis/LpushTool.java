package com.mcp.dbtools.tools.redis;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mcp.dbtools.model.ToolInfo;
import com.mcp.dbtools.config.RedisConnectionManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import redis.clients.jedis.Jedis;

import java.util.*;

/**
 * Redis LPUSH命令工具
 */
@Component
@RequiredArgsConstructor
public class LpushTool implements RedisTool {

    private final RedisConnectionManager connectionManager;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String getToolName() {
        return "redis_lpush";
    }

    @Override
    public ToolInfo getToolInfo() {
        Map<String, Object> schema = new HashMap<>();
        schema.put("type", "object");

        Map<String, Object> properties = RedisToolHelper.createBaseProperties();
        properties.put("key", RedisToolHelper.createProperty("string", "Redis键名"));
        properties.put("values", RedisToolHelper.createProperty("array", "值列表"));

        schema.put("properties", properties);
        schema.put("required", Arrays.asList("host", "key", "values"));

        return ToolInfo.builder()
                .name(getToolName())
                .description("将一个或多个值插入到列表头部")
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
            Object valuesObj = arguments.get("values");
            String[] values = RedisToolHelper.convertToStringArray(valuesObj);

            Long length = jedis.lpush(key, values);

            Map<String, Object> response = new HashMap<>();
            response.put("key", key);
            response.put("length", length);
            response.put("values", Arrays.asList(values));

            return objectMapper.writeValueAsString(response);
        }
    }
}
