# MCP Database Tools

基于 Model Context Protocol (MCP) 的数据库工具服务器，为 Cursor AI 提供 MySQL 和 Redis 数据库操作能力。

## ✨ 特性

- 🔌 **直接集成** - Cursor 通过 HTTP 直接调用，无需 Python 中间层
- 🛢️ **MySQL 支持** - 查询、插入、更新、删除、表结构等完整操作
- 🔴 **Redis 支持** - String、Hash、List、Set 等所有数据类型
- 🔄 **动态连接** - 无需预配置，运行时动态连接任意数据库
- 🏊 **连接池** - HikariCP 连接池，性能优异
- 📦 **单 JAR 部署** - 编译后一个 JAR 文件即可运行

## 🚀 快速开始

### 1. 编译项目

```bash
mvn clean package
```

### 2. 启动服务器

```bash
java -jar target/mcp-dbtools-1.0.0.jar
```

服务器将在 `http://localhost:1733` 启动。

### 3. 配置 Cursor

![image-20251029173813772](D:\Users\80416491\AppData\Roaming\Typora\typora-user-images\image-20251029173813772.png)

编辑 Cursor 的 MCP 配置文件：
- **Windows**: `%APPDATA%\Cursor\User\globalStorage\mcp.json`
- **Mac/Linux**: `~/.cursor/mcp.json`

添加配置：

```json
{
  "mcpServers": {
    "dbtools": {
      "url": "http://localhost:1733/mcp"
    }
  }
}
```

### 4. 重启 Cursor

配置生效，现在可以在 Cursor 中使用数据库工具了！

![image-20251029173702066](D:\Users\80416491\AppData\Roaming\Typora\typora-user-images\image-20251029173702066.png)

## 📚 可用工具

### MySQL 工具（6个）

| 工具名称 | 功能说明 |
|---------|---------|
| `mysql_get_tables` | 获取数据库表列表和结构信息 |
| `mysql_get_table_ddl` | 获取表的 DDL 建表语句 |
| `mysql_execute_query` | 执行 SELECT 查询 |
| `mysql_execute_insert` | 执行 INSERT 插入 |
| `mysql_execute_update` | 执行 UPDATE 更新 |
| `mysql_execute_delete` | 执行 DELETE 删除 |

### Redis 工具（17个）

| 工具名称 | 功能说明 |
|---------|---------|
| `redis_get` / `redis_set` | 字符串读写 |
| `redis_del` / `redis_exists` | 删除键、检查存在 |
| `redis_expire` / `redis_ttl` | 设置过期、查询TTL |
| `redis_hget` / `redis_hset` / `redis_hgetall` | Hash 操作 |
| `redis_lpush` / `redis_rpush` / `redis_lrange` | List 操作 |
| `redis_sadd` / `redis_smembers` | Set 操作 |

## 💡 使用示例

连接配置完成后，可以直接在 Cursor 中与 AI 对话：

**示例 1：根据数据库中表信息生成对应实体类（兼容大量分表情况）**

```
地址：game-instant-farm-bhw.mysql.oppo.test:33066
数据库：farm_game
账号：dev_user
密码：jRm8wLfydxHUdCoAj9dPflG4_X6vu8d7
根据表信息为我在entity下生成对应实体类，包含getter setter toString方法。
```

![img](https://odocs.myoas.com/uploader/f/9Wlp9jFDlMqBr5DE.png?source=all&accessToken=eyJhbGciOiJIUzI1NiIsImtpZCI6ImRlZmF1bHQiLCJ0eXAiOiJKV1QifQ.eyJleHAiOjE3NjE3MzEzMTYsImZpbGVHVUlEIjoiOTAzME1XMVg1TmZ4MW5xdyIsImlhdCI6MTc2MTczMDcxNiwiaXNzIjoidXBsb2FkZXJfYWNjZXNzX3Jlc291cmNlIiwicGFhIjoiYWxsOmFsbDo4ZmUzNjY3OC04NWE4LTQ0YWItYWQ4MC1lYWYyOTEwMjA3MDAiLCJ1c2VySWQiOjMzOTYxOH0.Btr30Sgzm2xjNrFoFV8DlgC-o4JpuDw4neelTWmydG8)

 

**示例 2：数据库表记录的增删改查**

```
地址：game-instant-farm-bhw.mysql.oppo.test:33066
数据库：xxl_job
账号：dev_user
密码：jRm8wLfydxHUdCoAj9dPflG4_X6vu8d7
为我在用户表中创建几条测试数据。
```

### ![img](https://odocs.myoas.com/uploader/f/jwk0Qy0ajRgQexyE.png?source=all&accessToken=eyJhbGciOiJIUzI1NiIsImtpZCI6ImRlZmF1bHQiLCJ0eXAiOiJKV1QifQ.eyJleHAiOjE3NjE3MzEzMTYsImZpbGVHVUlEIjoiOTAzME1XMVg1TmZ4MW5xdyIsImlhdCI6MTc2MTczMDcxNiwiaXNzIjoidXBsb2FkZXJfYWNjZXNzX3Jlc291cmNlIiwicGFhIjoiYWxsOmFsbDo4ZmUzNjY3OC04NWE4LTQ0YWItYWQ4MC1lYWYyOTEwMjA3MDAiLCJ1c2VySWQiOjMzOTYxOH0.Btr30Sgzm2xjNrFoFV8DlgC-o4JpuDw4neelTWmydG8)

可以看到，ai采用了递进式的思考过程。由于“用户表”的指代不明确，ai先查询所有表，确定用户表名称，然后查看现有数据，确定数据样式，再插入测试数据，最后检查。

 

**示例 3：Redis操作**

```
地址：instant-platform-farm-redis-test.redis.oppo.test
端口：6379
密码：123456
帮我hset shirokey k1 v1 k2 v2 k3 v3，并检查。
```

![img](https://odocs.myoas.com/uploader/f/ZoFMsh9N7wdTGiA1.png?source=all&accessToken=eyJhbGciOiJIUzI1NiIsImtpZCI6ImRlZmF1bHQiLCJ0eXAiOiJKV1QifQ.eyJleHAiOjE3NjE3MzEzMTYsImZpbGVHVUlEIjoiOTAzME1XMVg1TmZ4MW5xdyIsImlhdCI6MTc2MTczMDcxNiwiaXNzIjoidXBsb2FkZXJfYWNjZXNzX3Jlc291cmNlIiwicGFhIjoiYWxsOmFsbDo4ZmUzNjY3OC04NWE4LTQ0YWItYWQ4MC1lYWYyOTEwMjA3MDAiLCJ1c2VySWQiOjMzOTYxOH0.Btr30Sgzm2xjNrFoFV8DlgC-o4JpuDw4neelTWmydG8)



## 🏗️ 项目架构

```
┌──────────────┐          HTTP              ┌─────────────────┐
│    Cursor    │  ←────────────────────→    │  Spring Boot    │
│      AI      │                            │   MCP Server    │
└──────────────┘                            └────────┬────────┘
                                                     │
                                            ┌────────┴────────┐
                                            │                 │
                                        ┌───▼────┐      ┌────▼────┐
                                        │  MySQL │      │  Redis  │
                                        └────────┘      └─────────┘
```

**核心优势**：
- ✅ 零中间层，Cursor 直连服务器
- ✅ 标准 MCP 协议，完全兼容
- ✅ 纯 Java 实现，易于维护

## 🔧 技术栈

- **框架**: Spring Boot 2.3.12
- **Java**: JDK 1.8+
- **协议**: Model Context Protocol (MCP)
- **通信**: HTTP
- **数据库**: MySQL 8.0.28 / Redis (Jedis 3.8.0)
- **连接池**: HikariCP 3.4.5
- **构建**: Maven

## 📖 工作原理

### 1. 工具发现

Cursor 启动时自动调用：
```http
POST /mcp
Content-Type: application/json

{
  "method": "tools/list"
}
```

服务器返回所有可用工具列表（23+个工具）。

### 2. 工具调用

当用户提问时，Cursor 智能选择工具并调用：
```http
POST /mcp
Content-Type: application/json

{
  "method": "tools/call",
  "params": {
    "name": "mysql_get_tables",
    "arguments": {
      "host": "localhost",
      "port": 3306,
      "database": "mydb",
      "username": "root",
      "password": "password"
    }
  }
}
```

### 3. 返回结果

服务器执行操作并返回结果，Cursor 自动格式化展示给用户。

## 🔐 安全建议

### 本地开发
- ✅ 默认配置即可，仅监听 localhost

### 生产环境
- 🔒 启用 HTTPS
- 🔒 添加身份认证（API Key / OAuth）
- 🔒 限制来源 IP
- 🔒 配置防火墙规则

## 🧪 测试

### 健康检查
```bash
curl http://localhost:1733/mcp/health
# 返回: OK
```

### 查看服务信息
```bash
curl http://localhost:1733/mcp/info
```

### 测试工具调用
```bash
curl -X POST http://localhost:1733/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": "1",
    "method": "tools/list"
  }'
```

## 📁 项目结构

```
src/main/java/com/mcp/dbtools/
├── controller/          # HTTP 控制器
│   └── McpController.java
├── service/             # MCP 协议处理
│   ├── McpService.java
│   ├── MySqlToolService.java
│   └── RedisToolService.java
├── tools/               # 工具实现
│   ├── mysql/          # MySQL 工具（6个）
│   └── redis/          # Redis 工具（17个）
├── model/              # 数据模型
└── config/             # 配置管理
```

## 🔄 添加新工具

创建新工具非常简单：

```java
@Component
public class MyNewTool implements MySqlTool {
    
    @Override
    public String getToolName() {
        return "mysql_my_tool";
    }
    
    @Override
    public ToolInfo getToolInfo() {
        // 定义工具信息和参数
        return ToolInfo.builder()
            .name(getToolName())
            .description("我的新工具")
            .inputSchema(参数定义)
            .build();
    }
    
    @Override
    public Object execute(Map<String, Object> arguments) {
        // 实现工具逻辑
        return 执行结果;
    }
}
```

重启服务器，Cursor 自动发现新工具！

## 🐛 故障排查

### Cursor 连接失败
1. 检查服务器是否运行：`curl http://localhost:1733/mcp/health`
2. 检查配置文件路径和格式是否正确
3. 重启 Cursor

### 工具调用失败
1. 查看服务器日志
2. 检查数据库连接参数
3. 验证数据库权限

### 性能问题
1. 检查连接池配置
2. 优化 SQL 查询
3. 增加服务器资源

## 🤝 贡献

欢迎提交 Issue 和 Pull Request！

## 📄 许可证

MIT License

## 📮 联系方式

@黄炜家

---

**让 mcp-dbtools 成为你的数据库专家！** 🎉

