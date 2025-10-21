package com.mcp.dbtools.tools.redis;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mcp.dbtools.model.ToolInfo;
import com.mcp.dbtools.config.RedisConnectionManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import redis.clients.jedis.Jedis;

import java.util.*;

/**
 * Redis DEL命令工具
 */
@Component
@RequiredArgsConstructor
public class DelTool implements RedisTool {

    private final RedisConnectionManager connectionManager;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String getToolName() {
        return "redis_del";
    }

    @Override
    public ToolInfo getToolInfo() {
        Map<String, Object> schema = new HashMap<>();
        schema.put("type", "object");

        Map<String, Object> properties = RedisToolHelper.createBaseProperties();
        properties.put("keys", RedisToolHelper.createProperty("array", "Redis键名列表"));

        schema.put("properties", properties);
        schema.put("required", Arrays.asList("host", "keys"));

        return ToolInfo.builder()
                .name(getToolName())
                .description("删除一个或多个Redis键")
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
            Object keysObj = arguments.get("keys");
            String[] keys = RedisToolHelper.convertToStringArray(keysObj);

            Long deletedCount = jedis.del(keys);

            Map<String, Object> response = new HashMap<>();
            response.put("deletedCount", deletedCount);
            response.put("keys", Arrays.asList(keys));

            return objectMapper.writeValueAsString(response);
        }
    }
}
