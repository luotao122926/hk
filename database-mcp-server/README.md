# database-mcp-server

一个通过 MCP 管理多个 SQL 数据库连接的本地 stdio 服务。支持 SQLite、MySQL 和 PostgreSQL。

## 安装与启动

```bash
cd database-mcp-server
npm install
npm run build
node dist/index.js
```

在 MCP 客户端中配置：

```json
{
  "mcpServers": {
    "database": {
      "command": "node",
      "args": ["C:/project/hk/database-mcp-server/dist/index.js"],
      "env": {
        "MCP_DATA_DIR": "C:/project/hk/database-mcp-server/data",
        "MY_DATABASE_PASSWORD": "your-password"
      }
    }
  }
}
```

连接配置保存在 `MCP_DATA_DIR/connections.json`。建议用 `password_env` 引用 MCP 客户端提供的环境变量，不要把密码写进 URL 或配置文件。

## 工具

- `db_add_connection`：创建并立即测试连接。`type` 为 `sqlite`、`mysql` 或 `postgres`。
- `db_list_connections`：列出连接名称和脱敏地址。
- `db_test_connection`：执行 `SELECT 1` 测试连接。
- `db_execute_sql`：执行一条 SQL，默认只允许查询；写入需要 `allow_write=true`。
- `db_remove_connection`：关闭并删除连接配置。

### SQLite

```json
{
  "name": "local",
  "type": "sqlite",
  "url": "C:/data/example.db"
}
```

### MySQL

```json
{
  "name": "mysql-dev",
  "type": "mysql",
  "host": "127.0.0.1",
  "port": 3306,
  "database": "app",
  "username": "app_user",
  "password_env": "MY_DATABASE_PASSWORD"
}
```

也可以用不带密码的 `url`，例如 `mysql://app_user@127.0.0.1:3306/app`，并通过 `password_env` 指定密码变量。

### PostgreSQL

```json
{
  "name": "postgres-dev",
  "type": "postgres",
  "url": "postgresql://127.0.0.1:5432/app",
  "username": "app_user",
  "password_env": "PGPASSWORD"
}
```

执行查询时：

```json
{
  "name": "mysql-dev",
  "sql": "SELECT id, name FROM users WHERE status = ?",
  "params": ["ACTIVE"],
  "max_rows": 50
}
```

写操作必须显式授权：

```json
{
  "name": "mysql-dev",
  "sql": "UPDATE users SET status = ? WHERE id = ?",
  "params": ["DISABLED", 10],
  "allow_write": true
}
```

将连接设置为 `read_only: true` 后，即使调用方传入 `allow_write=true` 也会拒绝写入。数据库账号仍建议按最小权限创建，查询账号只授予所需表的 SELECT 权限。每次只允许一条 SQL，结果默认最多返回 100 行，避免把大表直接塞入模型上下文。
