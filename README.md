# MCP Database Tools Server

一个基于Java 8和Spring Boot开发的MCP（Model Context Protocol）服务器，提供MySQL和Redis数据库操作功能。

## 功能特性

### MySQL功能
- **获取数据库表信息**：根据数据库连接参数，获取所有表的详细信息
  - 支持表名、注释、引擎、行数、数据长度等基本信息
  - 支持获取列详细信息（列名、类型、注释、约束等）
  - 支持表名模式匹配（如分表场景：`table_%`）
  - 并发批量查询优化，处理大量表时性能优异
  
- **获取表DDL**：获取指定表的CREATE TABLE语句

- **执行SQL查询**：执行SELECT查询并返回结果
  - 仅支持SELECT查询，确保数据安全
  - 自动限制返回行数，防止大量数据
  - 返回完整的列信息和查询结果

### Redis功能
提供常用Redis命令的自然语言操作接口：

- **字符串操作**：SET、GET、DEL、EXISTS、TTL、EXPIRE
- **Hash操作**：HSET、HGET、HGETALL
- **列表操作**：LPUSH、RPUSH、LRANGE
- **集合操作**：SADD、SMEMBERS
- **服务器信息**：INFO、KEYS

## 技术栈

- **JDK**: 1.8
- **Spring Boot**: 2.3.12.RELEASE
- **MySQL Connector**: 8.0.28
- **Redis Client**: Jedis 3.8.0
- **Connection Pool**: HikariCP 3.4.5
- **JSON处理**: Jackson
- **工具库**: Lombok, Apache Commons Lang3

## 快速开始

### 1. 环境要求

- JDK 1.8+
- Maven 3.3+
- MySQL 5.7+ 或 8.0+（可选，如需使用MySQL功能）
- Redis 3.0+（可选，如需使用Redis功能）

### 2. 编译项目

```bash
mvn clean package
```

### 3. 运行服务

```bash
java -jar target/mcp-dbtools-1.0.0.jar
```

或者使用Maven运行：

```bash
mvn spring-boot:run
```

默认端口：`8080`

### 4. 健康检查

```bash
curl http://localhost:8080/mcp/health
```

## MCP协议使用

### 初始化连接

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

### 获取工具列表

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

## 使用示例

### MySQL示例

#### 1. 获取所有表信息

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
        "password": "password",
        "includeColumns": true,
        "batchSize": 50
      }
    }
  }'
```

#### 2. 获取分表信息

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
        "password": "password",
        "tablePattern": "user_%",
        "includeColumns": true,
        "batchSize": 100
      }
    }
  }'
```

#### 3. 获取表DDL

```bash
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": "5",
    "method": "tools/call",
    "params": {
      "name": "mysql_get_table_ddl",
      "arguments": {
        "host": "localhost",
        "port": 3306,
        "database": "test_db",
        "username": "root",
        "password": "password",
        "tableName": "users"
      }
    }
  }'
```

#### 4. 执行SQL查询

```bash
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": "6",
    "method": "tools/call",
    "params": {
      "name": "mysql_execute_query",
      "arguments": {
        "host": "localhost",
        "port": 3306,
        "database": "test_db",
        "username": "root",
        "password": "password",
        "sql": "SELECT * FROM users WHERE age > 18 ORDER BY id DESC",
        "limit": 100
      }
    }
  }'
```

### Redis示例

#### 1. SET操作

```bash
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": "7",
    "method": "tools/call",
    "params": {
      "name": "redis_set",
      "arguments": {
        "host": "localhost",
        "port": 6379,
        "key": "user:1000",
        "value": "张三",
        "expireSeconds": 3600
      }
    }
  }'
```

#### 2. GET操作

```bash
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": "8",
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

#### 3. HSET操作

```bash
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": "9",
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

#### 4. KEYS查询

```bash
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": "10",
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

## 性能优化

### MySQL性能优化

1. **连接池**：使用HikariCP连接池，复用数据库连接
2. **批量查询**：支持配置批量大小（`batchSize`），默认50个表一批
3. **并发查询**：使用线程池并发获取列信息，大幅提升性能
4. **模式匹配**：支持使用`tablePattern`参数过滤表，减少不必要的查询
5. **可选列信息**：通过`includeColumns`参数控制是否获取列信息

### Redis性能优化

1. **连接池**：使用Jedis连接池，复用Redis连接
2. **KEYS限制**：KEYS命令默认限制返回1000个，防止阻塞
3. **连接缓存**：相同连接参数复用连接池

## 分表场景最佳实践

对于包含大量分表的数据库（如user_0 ~ user_511），建议：

1. 使用`tablePattern`参数过滤特定前缀的表
2. 增加`batchSize`到100或更高（根据数据库性能调整）
3. 如果只需要表结构信息，可以查询单个表，其他表使用相同结构

示例：
```json
{
  "tablePattern": "user_%",
  "batchSize": 100,
  "includeColumns": true
}
```

## 配置说明

### application.yml配置

```yaml
server:
  port: 8080

mcp:
  server:
    name: mcp-dbtools
    version: 1.0.0
    description: MCP Server for MySQL and Redis database operations

logging:
  level:
    root: INFO
    com.mcp.dbtools: DEBUG
```

### JVM参数建议

对于大规模表查询，建议增加堆内存：

```bash
java -Xms512m -Xmx2048m -jar target/mcp-dbtools-1.0.0.jar
```

## 注意事项

1. **安全性**：
   - 生产环境建议添加认证机制
   - 不要在公网暴露此服务
   - 数据库密码建议加密存储

2. **Redis KEYS命令**：
   - 生产环境慎用KEYS命令，可能导致阻塞
   - 已添加返回数量限制，默认1000个

3. **连接池**：
   - 服务会缓存数据库连接池
   - 长时间不使用的连接会自动关闭

4. **并发限制**：
   - MySQL列信息查询使用10个线程的线程池
   - 可根据实际情况调整

## 与AI助手集成

此MCP服务器设计用于与AI助手（如Claude、Cursor等）集成，使AI能够：

1. 连接到MySQL数据库并获取表结构信息
2. 基于表结构生成实体类、Mapper接口、XML文件等
3. 将自然语言查询转换为SQL并执行查询（AI负责生成SQL，工具负责执行）
4. 执行常见的Redis操作
5. 根据自然语言指令操作数据库

### 典型工作流程

**自然语言查询数据：**
1. 用户：查询所有年龄大于18岁的用户
2. AI调用 `mysql_get_tables` 了解表结构
3. AI根据表结构生成SQL：`SELECT * FROM users WHERE age > 18`
4. AI调用 `mysql_execute_query` 执行SQL并返回结果
5. AI将结果以友好的方式呈现给用户

## 故障排除

### 1. MySQL连接失败

- 检查数据库地址、端口、用户名、密码是否正确
- 确认MySQL服务正在运行
- 检查防火墙设置
- 验证用户权限是否足够

### 2. Redis连接失败

- 检查Redis地址、端口是否正确
- 确认Redis服务正在运行
- 如果设置了密码，确保提供正确的密码参数

### 3. 查询超时

- 对于大量表的查询，增加`batchSize`参数
- 使用`tablePattern`参数过滤表
- 检查数据库服务器性能

## 许可证

MIT License

## 作者

MCP Database Tools Team

## 更新日志

### v1.1.0 (2024-10-21)
- 新增MySQL SQL查询执行工具（`mysql_execute_query`）
- 支持AI助手自然语言转SQL查询场景
- 增强安全性：SQL执行仅支持SELECT查询
- 更新文档，补充SQL查询示例

### v1.0.0 (2024-11-05)
- 初始版本发布
- 支持MySQL表信息获取
- 支持MySQL表DDL获取
- 支持Redis常用命令
- 实现MCP协议支持
- 性能优化（连接池、并发查询）

