package com.mcp.dbtools.tools.redis;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mcp.dbtools.config.RedisConnectionManager;
import com.mcp.dbtools.model.ToolInfo;
import lombok.RequiredArgsConstructor;
import redis.clients.jedis.JedisCluster;

import java.util.*;

/**
 * Redis工具抽象基类 - 封装公共逻辑
 */
@RequiredArgsConstructor
public abstract class AbstractRedisTool implements RedisTool {

    protected final RedisConnectionManager connectionManager;
    protected final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 获取工具描述
     */
    protected abstract String getToolDescription();

    /**
     * 获取额外的属性定义（子类可以覆盖添加自定义参数）
     */
    protected abstract Map<String, Object> getAdditionalProperties();

    /**
     * 获取额外的必填参数
     */
    protected abstract List<String> getAdditionalRequiredFields();

    /**
     * 执行 Redis 命令并返回结果
     */
    protected abstract Map<String, Object> executeRedisCommand(
            JedisCluster jedisCluster, Map<String, Object> arguments) throws Exception;

    @Override
    public ToolInfo getToolInfo() {
        Map<String, Object> schema = new HashMap<>();
        schema.put("type", "object");

        // 构建基础连接参数
        Map<String, Object> properties = RedisToolHelper.createBaseProperties();

        // 添加子类自定义参数
        properties.putAll(getAdditionalProperties());

        schema.put("properties", properties);

        // 构建必填字段列表
        List<String> required = new ArrayList<>(Arrays.asList("host"));
        required.addAll(getAdditionalRequiredFields());
        schema.put("required", required);

        return ToolInfo.builder()
                .name(getToolName())
                .description(getToolDescription())
                .inputSchema(schema)
                .build();
    }

    @Override
    public Object execute(Map<String, Object> arguments) throws Exception {
        // 解析连接参数
        RedisConnectionParams params = parseConnectionParams(arguments);

        // 获取 Jedis 集群连接
        JedisCluster jedisCluster = connectionManager.getJedisCluster(
                params.host, params.port, params.password);

        // 执行 Redis 命令
        Map<String, Object> result = executeRedisCommand(jedisCluster, arguments);

        // 序列化并返回结果
        return objectMapper.writeValueAsString(result);
    }

    /**
     * 解析 Redis 连接参数
     */
    protected RedisConnectionParams parseConnectionParams(Map<String, Object> arguments) {
        return new RedisConnectionParams(
                (String) arguments.get("host"),
                RedisToolHelper.getIntegerArgument(arguments, "port", 6379),
                (String) arguments.get("password"));
    }

    /**
     * Redis 连接参数封装
     */
    protected static class RedisConnectionParams {
        public final String host;
        public final Integer port;
        public final String password;

        public RedisConnectionParams(String host, Integer port, String password) {
            this.host = host;
            this.port = port;
            this.password = password;
        }
    }
}
