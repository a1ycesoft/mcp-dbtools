# MCP Database Tools

基于 Model Context Protocol (MCP) 的数据库工具服务器，为 AI 助手提供 MySQL 和 Redis 数据库操作能力。

## 📖 项目简介

MCP Database Tools 是一个实现了 MCP 协议的数据库工具服务器，允许 AI 助手（如 Cursor、Claude Desktop 等）通过标准化接口直接操作 MySQL 和 Redis 数据库。项目采用 Spring Boot 开发，通过简洁的 HTTP 接口提供服务，**Cursor 可直接连接，无需 Python 中间层**。

### 核心特性

- ✅ **MySQL 数据库操作**：支持查询、插入、更新、删除等 SQL 操作
- ✅ **Redis 缓存操作**：支持 String、Hash、List、Set 等数据类型操作
- ✅ **直接 HTTP 连接**：Cursor 直接连接，无需 Python 中间层
- ✅ **简洁高效**：纯 HTTP 请求-响应，无复杂的 SSE 机制
- ✅ **动态连接管理**：无需预配置，支持运行时动态连接数据库
- ✅ **MCP 协议标准**：完全遵循 MCP 协议规范
- ✅ **连接池管理**：使用 HikariCP 优化 MySQL 连接性能
- ✅ **远程部署支持**：支持本地和远程服务器部署

## 🏗️ 项目架构

### 整体架构

```
┌─────────────────┐          SSE           ┌─────────────────────┐
│  Cursor / IDE   │ ←────────────────────→ │  Spring Boot Server │
│  AI Assistant   │   (持久连接+消息)      │  (MCP DB Tools)     │
└─────────────────┘                         │  - MCP 协议处理     │
                                            │  - SSE 连接管理     │
                                            │  - 工具路由分发     │
                                            │  - 数据库连接管理   │
                                            └──────────┬──────────┘
                                                       │
                                                  ┌────┴────┐
                                                  │         │
                                              ┌───▼───┐ ┌──▼──┐
                                              │ MySQL │ │Redis│
                                              └───────┘ └─────┘
```

**特点**：
- ✅ **零中间层**：Cursor 直接通过 SSE 与服务器通信
- ✅ **持久连接**：使用 Server-Sent Events 保持长连接
- ✅ **实时通信**：支持双向消息传递
- ✅ **支持远程**：可连接远程部署的服务器

### 代码结构

```
src/main/java/com/mcp/dbtools/
├── config/                     # 配置层
│   ├── McpConfig.java         # MCP 服务器配置
│   ├── MySqlDataSourceManager.java  # MySQL 连接池管理
│   └── RedisConnectionManager.java  # Redis 连接管理
├── controller/                 # 控制器层
│   └── McpController.java     # HTTP 接口控制器
├── service/                    # 服务层
│   ├── McpService.java        # MCP 协议处理
│   ├── MySqlToolService.java  # MySQL 工具管理
│   └── RedisToolService.java  # Redis 工具管理
├── tools/                      # 工具层
│   ├── mysql/                 # MySQL 工具集
│   │   ├── MySqlTool.java     # 工具接口
│   │   ├── ExecuteQueryTool.java    # 查询工具
│   │   ├── ExecuteInsertTool.java   # 插入工具
│   │   ├── ExecuteUpdateTool.java   # 更新工具
│   │   ├── ExecuteDeleteTool.java   # 删除工具
│   │   ├── GetTablesTool.java       # 获取表列表
│   │   └── GetTableDdlTool.java     # 获取表结构
│   └── redis/                 # Redis 工具集
│       ├── RedisTool.java     # 工具接口
│       ├── GetTool.java       # GET 操作
│       ├── SetTool.java       # SET 操作
│       ├── DelTool.java       # DEL 操作
│       ├── ExistsTool.java    # EXISTS 操作
│       ├── ExpireTool.java    # EXPIRE 操作
│       ├── TtlTool.java       # TTL 操作
│       ├── HgetTool.java      # HGET 操作
│       ├── HsetTool.java      # HSET 操作
│       ├── HgetallTool.java   # HGETALL 操作
│       ├── LpushTool.java     # LPUSH 操作
│       ├── RpushTool.java     # RPUSH 操作
│       ├── LrangeTool.java    # LRANGE 操作
│       ├── SaddTool.java      # SADD 操作
│       └── SmembersTool.java  # SMEMBERS 操作
└── model/                      # 模型层
    ├── McpRequest.java        # MCP 请求模型
    ├── McpResponse.java       # MCP 响应模型
    ├── ToolInfo.java          # 工具信息模型
    ├── TableInfo.java         # 表信息模型
    └── ColumnInfo.java        # 字段信息模型
```

### 技术栈

- **后端框架**: Spring Boot 2.3.12
- **Java 版本**: JDK 1.8
- **通信协议**: Server-Sent Events (SSE)
- **数据库驱动**: 
  - MySQL Connector 8.0.28
  - Jedis 3.8.0 (Redis)
- **连接池**: HikariCP 3.4.5
- **构建工具**: Maven

## 🚀 快速开始

### 环境要求

- JDK 1.8+
- Maven 3.x
- Cursor IDE（支持 HTTP 传输的版本）

### 安装步骤

#### 1. 编译项目

```bash
# 克隆项目
git clone <repository-url>
cd mcp-dbtools

# 使用 Maven 编译打包
mvn clean package
```

#### 2. 启动服务

```bash
# Windows
java -jar target/mcp-dbtools-1.0.0.jar

# Linux/Mac
java -jar target/mcp-dbtools-1.0.0.jar
```

服务将在 `http://localhost:1733` 启动

#### 3. 验证服务

```bash
# 健康检查
curl http://localhost:1733/mcp/health
# 预期返回: OK
```

### Cursor 集成配置

#### 配置 Cursor

编辑 Cursor 的 MCP 配置文件：
- Windows: `%APPDATA%\Cursor\User\globalStorage\mcp.json`
- Mac/Linux: `~/.cursor/mcp.json`

**使用 SSE 模式（推荐）**：

```json
{
  "mcpServers": {
    "dbtools": {
      "url": "http://localhost:1733/mcp"
    }
  }
}
```

**就这么简单！** 无需安装 Python，无需任何依赖，Cursor 直接通过 SSE 连接服务器。

#### 重启 Cursor

配置完成后重启 Cursor，即可在 AI 对话中使用数据库工具。

## 📚 功能说明

### MySQL 工具

| 工具名称 | 功能说明 | 主要参数 |
|---------|---------|---------|
| `mysql_get_tables` | 获取数据库表列表 | host, port, username, password, database |
| `mysql_get_table_ddl` | 获取表结构定义 | host, port, username, password, database, tableName |
| `mysql_execute_query` | 执行 SELECT 查询 | host, port, username, password, database, sql |
| `mysql_execute_insert` | 执行 INSERT 插入 | host, port, username, password, database, sql |
| `mysql_execute_update` | 执行 UPDATE 更新 | host, port, username, password, database, sql |
| `mysql_execute_delete` | 执行 DELETE 删除 | host, port, username, password, database, sql |

### Redis 工具

| 工具名称 | 功能说明 | 主要参数 |
|---------|---------|---------|
| `redis_get` | 获取字符串值 | host, port, password, key |
| `redis_set` | 设置字符串值 | host, port, password, key, value, expireSeconds |
| `redis_del` | 删除键 | host, port, password, keys |
| `redis_exists` | 检查键是否存在 | host, port, password, key |
| `redis_expire` | 设置过期时间 | host, port, password, key, seconds |
| `redis_ttl` | 查询剩余存活时间 | host, port, password, key |
| `redis_hget` | 获取 Hash 字段值 | host, port, password, key, field |
| `redis_hset` | 设置 Hash 字段值 | host, port, password, key, field, value |
| `redis_hgetall` | 获取 Hash 所有字段 | host, port, password, key |
| `redis_lpush` | 从左侧插入列表元素 | host, port, password, key, values |
| `redis_rpush` | 从右侧插入列表元素 | host, port, password, key, values |
| `redis_lrange` | 获取列表范围元素 | host, port, password, key, start, stop |
| `redis_sadd` | 添加集合成员 | host, port, password, key, members |
| `redis_smembers` | 获取集合所有成员 | host, port, password, key |

## 💡 使用示例

### 在 Cursor 中使用

连接配置完成后，可以直接在 Cursor 中与 AI 对话：

**示例 1：根据数据库中表信息生成对应实体类（兼容分表情况）**

```
地址：game-instant-farm-bhw.mysql.oppo.test:33066
数据库：farm_game
账号：dev_user
密码：jRm8wLfydxHUdCoAj9dPflG4_X6vu8d7
根据表信息为我在entity下生成对应实体类，包含getter setter toString方法。
```

![image-20251022101827945](D:\Users\80416491\AppData\Roaming\Typora\typora-user-images\image-20251022101827945.png)



**示例 2：数据库表记录的增删改查**

```
地址：game-instant-farm-bhw.mysql.oppo.test:33066
数据库：xxl_job
账号：dev_user
密码：jRm8wLfydxHUdCoAj9dPflG4_X6vu8d7
为我在用户表中创建几条测试数据。
```

![image-20251022102309600](D:\Users\80416491\AppData\Roaming\Typora\typora-user-images\image-20251022102309600.png)

可以看到，ai采用了递进式的思考过程。由于“用户表”的指代不明确，ai先查询所有表，确定用户表名称，然后查看现有数据，确定数据样式，再插入测试数据，最后检查。



**示例 3：Redis操作**

```
地址：instant-platform-farm-redis-test.redis.oppo.test
端口：6379
密码：123456
帮我hset shirokey k1 v1 k2 v2 k3 v3，并检查。
```

![image-20251022103110566](D:\Users\80416491\AppData\Roaming\Typora\typora-user-images\image-20251022103110566.png)

### 直接 HTTP 调用（不推荐）

也可以直接通过 HTTP 接口调用：

```bash
# 获取工具列表
curl -X POST http://localhost:1733/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": 1,
    "method": "tools/list"
  }'

# 调用 Redis SET 工具
curl -X POST http://localhost:1733/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": 1,
    "method": "tools/call",
    "params": {
      "name": "redis_set",
      "arguments": {
        "host": "localhost",
        "port": 6379,
        "password": "123456",
        "key": "test_key",
        "value": "test_value"
      }
    }
  }'
```

## ⚙️ 配置说明

### 服务器配置

编辑 `src/main/resources/application.yml`：

```yaml
server:
  port: 1733  # HTTP 服务端口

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

### 连接管理

- **MySQL**: 使用 HikariCP 连接池，自动管理连接生命周期
- **Redis**: 支持单机和集群模式，自动检测并适配
- **动态连接**: 无需预配置数据库信息，运行时动态建立连接

## 🔒 安全说明

⚠️ **重要提醒**：

1. **生产环境部署**：
   - 建议启用身份验证机制
   - 限制网络访问范围
   - 使用防火墙规则保护服务端口

2. **数据库凭证**：
   - 不要在代码中硬编码数据库密码
   - 使用环境变量或密钥管理系统
   - 定期更换数据库密码

3. **SQL 注入防护**：
   - 工具层已实现基本的 SQL 注入检测
   - 建议在应用层额外验证输入参数
   - 限制用户可执行的 SQL 语句类型

## 🛠️ 开发指南

### 添加新工具

#### 1. MySQL 工具

创建新的工具类，继承 `MySqlTool` 接口：

```java
@Component
public class MyCustomTool implements MySqlTool {
    
    @Override
    public String getToolName() {
        return "mysql_my_custom_tool";
    }
    
    @Override
    public ToolInfo getToolInfo() {
        // 定义工具元信息
    }
    
    @Override
    public Object execute(Map<String, Object> arguments) throws Exception {
        // 实现工具逻辑
    }
}
```

#### 2. Redis 工具

创建新的工具类，继承 `RedisTool` 接口：

```java
@Component
public class MyRedisTool implements RedisTool {
    
    @Override
    public String getToolName() {
        return "redis_my_tool";
    }
    
    @Override
    public ToolInfo getToolInfo() {
        // 定义工具元信息
    }
    
    @Override
    public Object execute(Map<String, Object> arguments) throws Exception {
        // 实现工具逻辑
    }
}
```

工具会自动被 Spring 容器扫描并注册。

## 📝 API 参考

### MCP 协议方法

| 方法 | 说明 | 参数 |
|-----|------|-----|
| `initialize` | 初始化 MCP 连接 | clientInfo |
| `tools/list` | 获取可用工具列表 | 无 |
| `tools/call` | 调用指定工具 | name, arguments |

### 响应格式

成功响应：
```json
{
  "jsonrpc": "2.0",
  "id": 1,
  "result": {
    "content": [
      {
        "type": "text",
        "text": "执行结果"
      }
    ]
  }
}
```

错误响应：
```json
{
  "jsonrpc": "2.0",
  "id": 1,
  "error": {
    "code": -32603,
    "message": "错误信息"
  }
}
```

## 🤝 贡献指南

欢迎提交 Issue 和 Pull Request！

1. Fork 本项目
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 开启 Pull Request

## 📄 许可证

本项目采用 MIT 许可证 - 详见 [LICENSE](LICENSE) 文件

## 📮 联系方式

如有问题或建议，请通过以下方式联系：

- @黄炜家

---

**享受使用 MCP Database Tools！** 🎉

