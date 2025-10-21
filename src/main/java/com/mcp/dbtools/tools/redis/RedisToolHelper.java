package com.mcp.dbtools.tools.redis;

import java.util.*;

/**
 * Redis工具辅助类
 */
public class RedisToolHelper {

    /**
     * 创建属性定义
     */
    public static Map<String, Object> createProperty(String type, String description) {
        Map<String, Object> property = new HashMap<>();
        property.put("type", type);
        property.put("description", description);
        return property;
    }

    /**
     * 创建基础属性（host, port, password, db）
     */
    public static Map<String, Object> createBaseProperties() {
        Map<String, Object> properties = new HashMap<>();
        properties.put("host", createProperty("string", "Redis服务器地址"));
        properties.put("port", createProperty("integer", "Redis服务器端口，默认6379"));
        properties.put("password", createProperty("string", "Redis密码，如果有的话"));
        properties.put("db", createProperty("integer", "Redis数据库编号，默认0"));
        return properties;
    }

    /**
     * 从参数中获取整数值
     */
    public static Integer getIntegerArgument(Map<String, Object> arguments, String key, Integer defaultValue) {
        if (arguments.containsKey(key)) {
            return ((Number) arguments.get(key)).intValue();
        }
        return defaultValue;
    }

    /**
     * 从参数中获取长整数值
     */
    public static Long getLongArgument(Map<String, Object> arguments, String key) {
        if (arguments.containsKey(key)) {
            return ((Number) arguments.get(key)).longValue();
        }
        return null;
    }

    /**
     * 转换为字符串数组
     */
    public static String[] convertToStringArray(Object obj) {
        if (obj instanceof List) {
            List<?> list = (List<?>) obj;
            return list.stream().map(String::valueOf).toArray(String[]::new);
        } else {
            return new String[] { String.valueOf(obj) };
        }
    }
}
