package com.mcp.dbtools.tools.redis;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mcp.dbtools.model.ToolInfo;
import com.mcp.dbtools.config.RedisConnectionManager;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import redis.clients.jedis.Jedis;

import java.util.*;

/**
 * Redis INFO命令工具
 */
@Component
@RequiredArgsConstructor
public class InfoTool implements RedisTool {

    private final RedisConnectionManager connectionManager;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String getToolName() {
        return "redis_info";
    }

    @Override
    public ToolInfo getToolInfo() {
        Map<String, Object> schema = new HashMap<>();
        schema.put("type", "object");

        Map<String, Object> properties = RedisToolHelper.createBaseProperties();
        properties.put("section", RedisToolHelper.createProperty("string", "信息段，如：server、clients等"));

        schema.put("properties", properties);
        schema.put("required", Collections.singletonList("host"));

        return ToolInfo.builder()
                .name(getToolName())
                .description("获取Redis服务器信息")
                .inputSchema(schema)
                .build();
    }

    @Override
    @SuppressWarnings("deprecation")
    public Object execute(Map<String, Object> arguments) throws Exception {
        String host = (String) arguments.get("host");
        Integer port = RedisToolHelper.getIntegerArgument(arguments, "port", 6379);
        String password = (String) arguments.get("password");
        Integer db = RedisToolHelper.getIntegerArgument(arguments, "db", 0);

        try (Jedis jedis = connectionManager.getJedis(host, port, password, db)) {
            String section = arguments.containsKey("section") ? (String) arguments.get("section") : null;

            // Note: info() methods are marked as deprecated in Jedis 3.x but still
            // functional
            String info = StringUtils.isNotEmpty(section) ? jedis.info(section) : jedis.info();

            Map<String, Object> response = new HashMap<>();
            response.put("info", info);
            response.put("section", section);

            return objectMapper.writeValueAsString(response);
        }
    }
}
