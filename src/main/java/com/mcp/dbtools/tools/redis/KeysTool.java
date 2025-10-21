package com.mcp.dbtools.tools.redis;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mcp.dbtools.model.ToolInfo;
import com.mcp.dbtools.config.RedisConnectionManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import redis.clients.jedis.Jedis;

import java.util.*;

/**
 * Redis KEYS命令工具
 */
@Component
@RequiredArgsConstructor
public class KeysTool implements RedisTool {

    private final RedisConnectionManager connectionManager;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String getToolName() {
        return "redis_keys";
    }

    @Override
    public ToolInfo getToolInfo() {
        Map<String, Object> schema = new HashMap<>();
        schema.put("type", "object");

        Map<String, Object> properties = RedisToolHelper.createBaseProperties();
        properties.put("pattern", RedisToolHelper.createProperty("string", "匹配模式，如：user:*"));
        properties.put("limit", RedisToolHelper.createProperty("integer", "返回数量限制，默认1000"));

        schema.put("properties", properties);
        schema.put("required", Arrays.asList("host", "pattern"));

        return ToolInfo.builder()
                .name(getToolName())
                .description("查找所有符合给定模式的键（建议在开发环境使用，生产环境慎用）")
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
            String pattern = (String) arguments.get("pattern");
            Integer limit = RedisToolHelper.getIntegerArgument(arguments, "limit", 1000);

            Set<String> keys = jedis.keys(pattern);
            List<String> keysList = new ArrayList<>(keys);

            // 限制返回数量
            if (keysList.size() > limit) {
                keysList = keysList.subList(0, limit);
            }

            Map<String, Object> response = new HashMap<>();
            response.put("pattern", pattern);
            response.put("count", keysList.size());
            response.put("keys", keysList);
            response.put("truncated", keys.size() > limit);

            return objectMapper.writeValueAsString(response);
        }
    }
}
