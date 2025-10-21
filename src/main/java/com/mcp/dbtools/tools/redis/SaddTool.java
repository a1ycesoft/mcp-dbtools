package com.mcp.dbtools.tools.redis;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mcp.dbtools.model.ToolInfo;
import com.mcp.dbtools.config.RedisConnectionManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import redis.clients.jedis.Jedis;

import java.util.*;

/**
 * Redis SADD命令工具
 */
@Component
@RequiredArgsConstructor
public class SaddTool implements RedisTool {

    private final RedisConnectionManager connectionManager;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String getToolName() {
        return "redis_sadd";
    }

    @Override
    public ToolInfo getToolInfo() {
        Map<String, Object> schema = new HashMap<>();
        schema.put("type", "object");

        Map<String, Object> properties = RedisToolHelper.createBaseProperties();
        properties.put("key", RedisToolHelper.createProperty("string", "Redis键名"));
        properties.put("members", RedisToolHelper.createProperty("array", "集合成员列表"));

        schema.put("properties", properties);
        schema.put("required", Arrays.asList("host", "key", "members"));

        return ToolInfo.builder()
                .name(getToolName())
                .description("向集合添加一个或多个成员")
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
            Object membersObj = arguments.get("members");
            String[] members = RedisToolHelper.convertToStringArray(membersObj);

            Long addedCount = jedis.sadd(key, members);

            Map<String, Object> response = new HashMap<>();
            response.put("key", key);
            response.put("addedCount", addedCount);
            response.put("members", Arrays.asList(members));

            return objectMapper.writeValueAsString(response);
        }
    }
}
