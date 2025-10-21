# API调用示例

本文档提供了MCP Database Tools Server的API调用示例。

## 目录
- [初始化](#初始化)
- [MySQL示例](#mysql示例)
- [Redis示例](#redis示例)

## 初始化

### 1. 初始化MCP连接

```bash
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": "1",
    "method": "initialize",
    "params": {
      "protocolVersion": "2024-11-05",
      "clientInfo": {
        "name": "test-client",
        "version": "1.0.0"
      }
    }
  }'
```

### 2. 获取可用工具列表

```bash
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": "2",
    "method": "tools/list",
    "params": {}
  }'
```

## MySQL示例

### 1. 获取所有表信息（包含列详情）

```bash
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": "3",
    "method": "tools/call",
    "params": {
      "name": "mysql_get_tables",
      "arguments": {
        "host": "localhost",
        "port": 3306,
        "database": "test_db",
        "username": "root",
        "password": "your_password",
        "includeColumns": true,
        "batchSize": 50
      }
    }
  }'
```

### 2. 获取所有表信息（仅表信息，不含列）

```bash
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": "4",
    "method": "tools/call",
    "params": {
      "name": "mysql_get_tables",
      "arguments": {
        "host": "localhost",
        "port": 3306,
        "database": "test_db",
        "username": "root",
        "password": "your_password",
        "includeColumns": false
      }
    }
  }'
```

### 3. 获取分表信息（user_0 ~ user_511）

```bash
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": "5",
    "method": "tools/call",
    "params": {
      "name": "mysql_get_tables",
      "arguments": {
        "host": "localhost",
        "port": 3306,
        "database": "test_db",
        "username": "root",
        "password": "your_password",
        "tablePattern": "user_%",
        "includeColumns": true,
        "batchSize": 100
      }
    }
  }'
```

### 4. 获取指定表的DDL

```bash
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": "6",
    "method": "tools/call",
    "params": {
      "name": "mysql_get_table_ddl",
      "arguments": {
        "host": "localhost",
        "port": 3306,
        "database": "test_db",
        "username": "root",
        "password": "your_password",
        "tableName": "users"
      }
    }
  }'
```

### 5. 执行SQL查询

执行SELECT查询并返回结果（仅支持查询操作，不支持修改操作）：

```bash
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": "7",
    "method": "tools/call",
    "params": {
      "name": "mysql_execute_query",
      "arguments": {
        "host": "localhost",
        "port": 3306,
        "database": "test_db",
        "username": "root",
        "password": "your_password",
        "sql": "SELECT * FROM users WHERE age > 18",
        "limit": 100
      }
    }
  }'
```

**返回结果包含：**
- `sql`: 实际执行的SQL语句
- `columns`: 结果集的列信息（名称、类型、标签）
- `rows`: 查询结果数据
- `rowCount`: 返回的行数

**更多SQL查询示例：**

带条件的查询：
```json
{
  "sql": "SELECT id, name, email FROM users WHERE status = 1 AND age > 18"
}
```

带排序和限制：
```json
{
  "sql": "SELECT * FROM orders WHERE create_time >= '2024-01-01' ORDER BY id DESC"
}
```

聚合查询：
```json
{
  "sql": "SELECT category, COUNT(*) as count, AVG(price) as avg_price FROM products GROUP BY category"
}
```

多表JOIN查询：
```json
{
  "sql": "SELECT u.name, o.order_no, o.total FROM users u JOIN orders o ON u.id = o.user_id WHERE o.status = 1"
}
```

## Redis示例

### 字符串操作

#### SET - 设置键值

```bash
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": "10",
    "method": "tools/call",
    "params": {
      "name": "redis_set",
      "arguments": {
        "host": "localhost",
        "port": 6379,
        "key": "user:1000",
        "value": "张三"
      }
    }
  }'
```

#### SET with Expire - 设置键值（带过期时间）

```bash
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": "11",
    "method": "tools/call",
    "params": {
      "name": "redis_set",
      "arguments": {
        "host": "localhost",
        "port": 6379,
        "key": "session:abc123",
        "value": "user_session_data",
        "expireSeconds": 3600
      }
    }
  }'
```

#### GET - 获取值

```bash
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": "12",
    "method": "tools/call",
    "params": {
      "name": "redis_get",
      "arguments": {
        "host": "localhost",
        "port": 6379,
        "key": "user:1000"
      }
    }
  }'
```

#### DEL - 删除键

```bash
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": "13",
    "method": "tools/call",
    "params": {
      "name": "redis_del",
      "arguments": {
        "host": "localhost",
        "port": 6379,
        "keys": ["user:1000", "user:1001"]
      }
    }
  }'
```

#### EXISTS - 检查键是否存在

```bash
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": "14",
    "method": "tools/call",
    "params": {
      "name": "redis_exists",
      "arguments": {
        "host": "localhost",
        "port": 6379,
        "key": "user:1000"
      }
    }
  }'
```

#### TTL - 获取过期时间

```bash
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": "15",
    "method": "tools/call",
    "params": {
      "name": "redis_ttl",
      "arguments": {
        "host": "localhost",
        "port": 6379,
        "key": "session:abc123"
      }
    }
  }'
```

#### EXPIRE - 设置过期时间

```bash
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": "16",
    "method": "tools/call",
    "params": {
      "name": "redis_expire",
      "arguments": {
        "host": "localhost",
        "port": 6379,
        "key": "user:1000",
        "seconds": 7200
      }
    }
  }'
```

### Hash操作

#### HSET - 设置Hash字段

```bash
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": "20",
    "method": "tools/call",
    "params": {
      "name": "redis_hset",
      "arguments": {
        "host": "localhost",
        "port": 6379,
        "key": "user:1000:info",
        "field": "name",
        "value": "张三"
      }
    }
  }'
```

#### HGET - 获取Hash字段值

```bash
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": "21",
    "method": "tools/call",
    "params": {
      "name": "redis_hget",
      "arguments": {
        "host": "localhost",
        "port": 6379,
        "key": "user:1000:info",
        "field": "name"
      }
    }
  }'
```

#### HGETALL - 获取Hash所有字段

```bash
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": "22",
    "method": "tools/call",
    "params": {
      "name": "redis_hgetall",
      "arguments": {
        "host": "localhost",
        "port": 6379,
        "key": "user:1000:info"
      }
    }
  }'
```

### 列表操作

#### LPUSH - 从左侧插入

```bash
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": "30",
    "method": "tools/call",
    "params": {
      "name": "redis_lpush",
      "arguments": {
        "host": "localhost",
        "port": 6379,
        "key": "queue:tasks",
        "values": ["task1", "task2", "task3"]
      }
    }
  }'
```

#### RPUSH - 从右侧插入

```bash
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": "31",
    "method": "tools/call",
    "params": {
      "name": "redis_rpush",
      "arguments": {
        "host": "localhost",
        "port": 6379,
        "key": "queue:tasks",
        "values": ["task4", "task5"]
      }
    }
  }'
```

#### LRANGE - 获取列表范围

```bash
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": "32",
    "method": "tools/call",
    "params": {
      "name": "redis_lrange",
      "arguments": {
        "host": "localhost",
        "port": 6379,
        "key": "queue:tasks",
        "start": 0,
        "stop": -1
      }
    }
  }'
```

### 集合操作

#### SADD - 添加集合成员

```bash
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": "40",
    "method": "tools/call",
    "params": {
      "name": "redis_sadd",
      "arguments": {
        "host": "localhost",
        "port": 6379,
        "key": "tags:user:1000",
        "members": ["vip", "active", "verified"]
      }
    }
  }'
```

#### SMEMBERS - 获取集合所有成员

```bash
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": "41",
    "method": "tools/call",
    "params": {
      "name": "redis_smembers",
      "arguments": {
        "host": "localhost",
        "port": 6379,
        "key": "tags:user:1000"
      }
    }
  }'
```

### 查询操作

#### KEYS - 查找键（慎用）

```bash
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": "50",
    "method": "tools/call",
    "params": {
      "name": "redis_keys",
      "arguments": {
        "host": "localhost",
        "port": 6379,
        "pattern": "user:*",
        "limit": 100
      }
    }
  }'
```

### 服务器信息

#### INFO - 获取服务器信息

```bash
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": "60",
    "method": "tools/call",
    "params": {
      "name": "redis_info",
      "arguments": {
        "host": "localhost",
        "port": 6379
      }
    }
  }'
```

#### INFO with Section - 获取特定段信息

```bash
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": "61",
    "method": "tools/call",
    "params": {
      "name": "redis_info",
      "arguments": {
        "host": "localhost",
        "port": 6379,
        "section": "memory"
      }
    }
  }'
```

## Redis带密码示例

如果Redis设置了密码，添加`password`参数：

```bash
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": "70",
    "method": "tools/call",
    "params": {
      "name": "redis_get",
      "arguments": {
        "host": "localhost",
        "port": 6379,
        "password": "your_redis_password",
        "key": "user:1000"
      }
    }
  }'
```

## Redis多数据库示例

切换到不同的Redis数据库（默认是db 0）：

```bash
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": "71",
    "method": "tools/call",
    "params": {
      "name": "redis_set",
      "arguments": {
        "host": "localhost",
        "port": 6379,
        "db": 1,
        "key": "test_key",
        "value": "test_value"
      }
    }
  }'
```

## 注意事项

1. 所有请求都使用POST方法
2. Content-Type必须是application/json
3. 请求体必须符合JSON-RPC 2.0规范
4. 将示例中的数据库连接信息替换为实际值
5. 生产环境请注意安全，不要暴露数据库凭据

