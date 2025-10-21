package com.mcp.dbtools.tools.redis;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mcp.dbtools.model.ToolInfo;
import com.mcp.dbtools.config.RedisConnectionManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import redis.clients.jedis.Jedis;

import java.util.*;

/**
 * Redis LRANGE命令工具
 */
@Component
@RequiredArgsConstructor
public class LrangeTool implements RedisTool {

    private final RedisConnectionManager connectionManager;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String getToolName() {
        return "redis_lrange";
    }

    @Override
    public ToolInfo getToolInfo() {
        Map<String, Object> schema = new HashMap<>();
        schema.put("type", "object");

        Map<String, Object> properties = RedisToolHelper.createBaseProperties();
        properties.put("key", RedisToolHelper.createProperty("string", "Redis键名"));
        properties.put("start", RedisToolHelper.createProperty("integer", "起始位置"));
        properties.put("stop", RedisToolHelper.createProperty("integer", "结束位置"));

        schema.put("properties", properties);
        schema.put("required", Arrays.asList("host", "key", "start", "stop"));

        return ToolInfo.builder()
                .name(getToolName())
                .description("获取列表指定范围内的元素")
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
            long start = ((Number) arguments.get("start")).longValue();
            long stop = ((Number) arguments.get("stop")).longValue();

            List<String> values = jedis.lrange(key, start, stop);

            Map<String, Object> response = new HashMap<>();
            response.put("key", key);
            response.put("start", start);
            response.put("stop", stop);
            response.put("count", values.size());
            response.put("values", values);

            return objectMapper.writeValueAsString(response);
        }
    }
}
