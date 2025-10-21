# 快速入门指南

欢迎使用MCP Database Tools Server！本指南将帮助你快速启动并使用这个工具。

## 前置条件

在开始之前，请确保你的系统已安装：

- ✅ **JDK 1.8或更高版本**
  ```bash
  java -version
  ```

- ✅ **Maven 3.3或更高版本**
  ```bash
  mvn -version
  ```

- ⭕ **MySQL数据库**（可选，如需使用MySQL功能）
- ⭕ **Redis服务**（可选，如需使用Redis功能）

## 五分钟快速启动

### 步骤1：编译项目

```bash
# 进入项目目录
cd mcp-dbtools

# 编译项目（跳过测试）
mvn clean package -DskipTests
```

编译成功后，会在 `target/` 目录生成 `mcp-dbtools-1.0.0.jar` 文件。

### 步骤2：启动服务

#### 方式1：使用启动脚本（推荐）

**Windows系统：**
```cmd
start.bat
```

**Linux/Mac系统：**
```bash
chmod +x start.sh
./start.sh
```

#### 方式2：直接运行JAR

```bash
java -jar target/mcp-dbtools-1.0.0.jar
```

#### 方式3：使用Maven运行

```bash
mvn spring-boot:run
```

### 步骤3：验证服务

打开浏览器或使用curl测试：

```bash
curl http://localhost:8080/mcp/health
```

如果返回 `OK`，说明服务启动成功！🎉

## 第一次调用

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
        "name": "my-client",
        "version": "1.0.0"
      }
    }
  }'
```

### 2. 查看可用工具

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

你会看到所有可用的MySQL和Redis工具列表。

## MySQL快速示例

### 连接到MySQL并获取表信息

**请根据实际情况修改连接参数！**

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
        "port": 33066,
        "database": "your_database",
        "username": "your_username",
        "password": "your_password",
        "includeColumns": false
      }
    }
  }'
```

### 获取表的详细信息（含列）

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
        "database": "your_database",
        "username": "your_username",
        "password": "your_password",
        "includeColumns": true,
        "batchSize": 50
      }
    }
  }'
```

## Redis快速示例

### 设置键值

```bash
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": "5",
    "method": "tools/call",
    "params": {
      "name": "redis_set",
      "arguments": {
        "host": "localhost",
        "port": 6379,
        "key": "test:hello",
        "value": "world",
        "expireSeconds": 3600
      }
    }
  }'
```

### 获取键值

```bash
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": "6",
    "method": "tools/call",
    "params": {
      "name": "redis_get",
      "arguments": {
        "host": "localhost",
        "port": 6379,
        "key": "test:hello"
      }
    }
  }'
```

## 使用测试脚本

为了方便测试，我们提供了测试脚本：

### 基本功能测试

**Linux/Mac:**
```bash
chmod +x test-scripts/test-api.sh
./test-scripts/test-api.sh
```

**Windows:**
```cmd
test-scripts\test-api.bat
```

### MySQL功能测试

1. 编辑 `test-scripts/test-mysql.sh`
2. 修改数据库连接参数
3. 运行测试：
```bash
chmod +x test-scripts/test-mysql.sh
./test-scripts/test-mysql.sh
```

### Redis功能测试

1. 编辑 `test-scripts/test-redis.sh`
2. 修改Redis连接参数
3. 运行测试：
```bash
chmod +x test-scripts/test-redis.sh
./test-scripts/test-redis.sh
```

## 常见使用场景

### 场景1：获取分表信息

如果你的数据库有大量分表（如 user_0 到 user_511）：

```bash
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": "7",
    "method": "tools/call",
    "params": {
      "name": "mysql_get_tables",
      "arguments": {
        "host": "localhost",
        "port": 3306,
        "database": "your_database",
        "username": "root",
        "password": "password",
        "tablePattern": "user_%",
        "includeColumns": true,
        "batchSize": 100
      }
    }
  }'
```

### 场景2：获取表DDL用于建表

```bash
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": "8",
    "method": "tools/call",
    "params": {
      "name": "mysql_get_table_ddl",
      "arguments": {
        "host": "localhost",
        "port": 3306,
        "database": "your_database",
        "username": "root",
        "password": "password",
        "tableName": "users"
      }
    }
  }'
```

### 场景3：Redis批量查询键

```bash
curl -X POST http://localhost:8080/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": "9",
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

## 配置说明

### 修改服务端口

编辑 `src/main/resources/application.yml`：

```yaml
server:
  port: 9090  # 修改为你想要的端口
```

然后重新编译和启动。

### JVM内存配置

如果需要处理大量表，可以增加内存：

```bash
java -Xms1g -Xmx2g -jar target/mcp-dbtools-1.0.0.jar
```

## 性能优化建议

### 对于大量表的数据库

1. **使用表名模式过滤**
   ```json
   "tablePattern": "user_%"
   ```

2. **增大批量大小**
   ```json
   "batchSize": 100
   ```

3. **仅获取需要的信息**
   ```json
   "includeColumns": false
   ```

### 分表最佳实践

如果有512个分表：
- 第一次调用：获取单个表的详细信息（如 user_0）
- 第二次调用：获取所有分表的基本信息（不含列）

## 常见问题

### Q1: 端口被占用怎么办？

**错误信息**：`Port 8080 was already in use`

**解决方案**：
1. 修改 `application.yml` 中的端口
2. 或者停止占用8080端口的程序

### Q2: 连接MySQL失败？

**错误信息**：`Unable to connect to database`

**检查清单**：
- ✅ MySQL服务是否运行
- ✅ 连接参数（host、port、database、username、password）是否正确
- ✅ 用户是否有足够权限
- ✅ 防火墙是否允许连接

### Q3: 查询大量表很慢？

**优化方案**：
1. 使用 `tablePattern` 过滤
2. 增加 `batchSize` 到 100
3. 设置 `includeColumns: false`
4. 增加JVM内存

### Q4: Redis连接失败？

**检查清单**：
- ✅ Redis服务是否运行
- ✅ 端口是否正确（默认6379）
- ✅ 如果设置了密码，是否提供 `password` 参数
- ✅ 数据库编号是否正确（默认db 0）

## 下一步

- 📖 阅读 [README.md](README.md) 了解完整功能
- 🔧 查看 [INTEGRATION_GUIDE.md](docs/INTEGRATION_GUIDE.md) 学习如何与AI助手集成
- ⚡ 查看 [PERFORMANCE_TUNING.md](docs/PERFORMANCE_TUNING.md) 了解性能优化
- 💡 查看 [api-examples.md](examples/api-examples.md) 查看更多API示例

## 获取帮助

如果遇到问题：
1. 查看日志输出
2. 检查 [README.md](README.md) 的故障排除部分
3. 提交Issue到项目仓库

## 停止服务

按 `Ctrl+C` 停止服务。

---

祝使用愉快！🚀

