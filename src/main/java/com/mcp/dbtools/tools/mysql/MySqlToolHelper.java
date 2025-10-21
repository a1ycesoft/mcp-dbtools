package com.mcp.dbtools.tools.mysql;

import java.util.HashMap;
import java.util.Map;

/**
 * MySQL工具辅助类
 */
public class MySqlToolHelper {

    /**
     * 创建字符串属性
     */
    public static Map<String, Object> createStringProperty(String description) {
        Map<String, Object> property = new HashMap<>();
        property.put("type", "string");
        property.put("description", description);
        return property;
    }

    /**
     * 创建整数属性
     */
    public static Map<String, Object> createIntegerProperty(String description, Integer defaultValue) {
        Map<String, Object> property = new HashMap<>();
        property.put("type", "integer");
        property.put("description", description);
        if (defaultValue != null) {
            property.put("default", defaultValue);
        }
        return property;
    }

    /**
     * 创建布尔属性
     */
    public static Map<String, Object> createBooleanProperty(String description, Boolean defaultValue) {
        Map<String, Object> property = new HashMap<>();
        property.put("type", "boolean");
        property.put("description", description);
        if (defaultValue != null) {
            property.put("default", defaultValue);
        }
        return property;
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
     * 从参数中获取布尔值
     */
    public static Boolean getBooleanArgument(Map<String, Object> arguments, String key, Boolean defaultValue) {
        if (arguments.containsKey(key)) {
            return (Boolean) arguments.get(key);
        }
        return defaultValue;
    }
}
