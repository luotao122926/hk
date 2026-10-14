import { McpServer } from "@modelcontextprotocol/sdk/server/mcp.js";
import { StdioServerTransport } from "@modelcontextprotocol/sdk/server/stdio.js";
import { z } from "zod";
import { DatabaseManager, validateSql } from "./database.js";
import { ConnectionStore } from "./store.js";
import type { ConnectionConfig } from "./types.js";

const server = new McpServer({ name: "database-mcp-server", version: "0.1.0" });
const manager = new DatabaseManager(new ConnectionStore());

const connectionFields = {
  name: z.string().trim().min(1).max(64).regex(/^[a-zA-Z0-9][a-zA-Z0-9_.-]*$/, "name 只能包含字母、数字、下划线、点和连字符"),
  type: z.enum(["sqlite", "mysql", "postgres"]),
  url: z.string().trim().min(1).optional(),
  host: z.string().trim().min(1).max(253).optional(),
  port: z.number().int().min(1).max(65535).optional(),
  database: z.string().trim().min(1).max(128).optional(),
  username: z.string().trim().min(1).max(128).optional(),
  password_env: z.string().trim().regex(/^[A-Z_][A-Z0-9_]*$/).optional(),
  ssl: z.boolean().default(false),
  read_only: z.boolean().default(false)
};
const connectionSchema = z.object(connectionFields).strict().superRefine((value, context) => {
  if (value.type === "sqlite") {
    if (!value.url) context.addIssue({ code: z.ZodIssueCode.custom, path: ["url"], message: "sqlite 必须提供 url（文件路径或 :memory:）" });
  } else if (!value.url && !value.host) {
    context.addIssue({ code: z.ZodIssueCode.custom, path: ["host"], message: "mysql/postgres 需要提供 url 或 host" });
  }
  if (value.url && value.type !== "sqlite") {
    try {
      const parsed = new URL(value.url);
      const allowedProtocols = value.type === "mysql" ? ["mysql:", "mysql2:"] : ["postgres:", "postgresql:"];
      if (!allowedProtocols.includes(parsed.protocol)) {
        context.addIssue({ code: z.ZodIssueCode.custom, path: ["url"], message: `url 协议与 ${value.type} 类型不匹配` });
      }
      if (parsed.password) {
        context.addIssue({ code: z.ZodIssueCode.custom, path: ["url"], message: "URL 不允许包含密码，请使用 password_env 引用 MCP 客户端的环境变量" });
      }
    } catch {
      context.addIssue({ code: z.ZodIssueCode.custom, path: ["url"], message: "url 必须是有效的数据库连接地址" });
    }
  }
});
type ConnectionInput = z.infer<typeof connectionSchema>;

const responseText = (value: unknown) => JSON.stringify(value, null, 2);
const success = (output: object) => ({
  content: [{ type: "text" as const, text: responseText(output) }],
  structuredContent: { ...output }
});

server.registerTool("db_list_connections", {
  title: "列出数据库连接",
  description: "列出已保存的数据库连接名称、类型和脱敏地址，不返回密码。",
  inputSchema: {},
  annotations: { readOnlyHint: true, destructiveHint: false, idempotentHint: true, openWorldHint: false }
}, async () => {
  const output = { connections: manager.list() };
  return success(output);
});

server.registerTool("db_add_connection", {
  title: "创建数据库连接",
  description: "保存并立即打开一个 SQLite、MySQL 或 PostgreSQL 连接。密码优先使用 password_env 引用环境变量；工具不会在返回值中显示密码。重名连接会被替换。",
  inputSchema: connectionFields,
  annotations: { readOnlyHint: false, destructiveHint: false, idempotentHint: true, openWorldHint: true }
}, async (input: ConnectionInput) => {
  try {
    const parsed = connectionSchema.parse(input) as ConnectionConfig;
    const summary = await manager.add(parsed);
    return success(summary);
  } catch (error) {
    return { isError: true, content: [{ type: "text", text: `创建连接失败：${error instanceof Error ? error.message : String(error)}` }] };
  }
});

server.registerTool("db_test_connection", {
  title: "测试数据库连接",
  description: "打开指定连接并执行 SELECT 1，确认数据库可用。",
  inputSchema: { name: z.string().trim().min(1) },
  annotations: { readOnlyHint: true, destructiveHint: false, idempotentHint: true, openWorldHint: true }
}, async ({ name }) => {
  try {
    const output = await manager.test(name);
    return success(output);
  } catch (error) {
    return { isError: true, content: [{ type: "text", text: `连接测试失败：${error instanceof Error ? error.message : String(error)}` }] };
  }
});

server.registerTool("db_execute_sql", {
  title: "执行 SQL",
  description: "在指定连接执行一条参数化 SQL。默认只允许 SELECT/SHOW/DESCRIBE/EXPLAIN 查询；执行写入 SQL 必须显式设置 allow_write=true。PostgreSQL 使用 $1、$2 参数占位符，SQLite/MySQL 使用 ?。返回结果默认最多 100 行。",
  inputSchema: {
    name: z.string().trim().min(1),
    sql: z.string().min(1).max(100000),
    params: z.array(z.unknown()).max(100).default([]),
    max_rows: z.number().int().min(1).max(1000).default(100),
    allow_write: z.boolean().default(false)
  },
  annotations: { readOnlyHint: false, destructiveHint: true, idempotentHint: false, openWorldHint: true }
}, async ({ name, sql, params, max_rows, allow_write }) => {
  try {
    const config = manager.list().find((item) => item.name === name);
    if (!config) throw new Error(`连接 ${name} 不存在，请先调用 db_add_connection`);
    validateSql(sql, allow_write, config.read_only);
    const output = await manager.execute(name, sql, params, max_rows);
    return success(output);
  } catch (error) {
    return { isError: true, content: [{ type: "text", text: `SQL 执行失败：${error instanceof Error ? error.message : String(error)}` }] };
  }
});

server.registerTool("db_remove_connection", {
  title: "删除数据库连接",
  description: "关闭并删除已保存的数据库连接配置。",
  inputSchema: { name: z.string().trim().min(1) },
  annotations: { readOnlyHint: false, destructiveHint: true, idempotentHint: true, openWorldHint: false }
}, async ({ name }) => {
  try {
    const removed = await manager.remove(name);
    const output = { name, removed };
    return success(output);
  } catch (error) {
    return { isError: true, content: [{ type: "text", text: `删除连接失败：${error instanceof Error ? error.message : String(error)}` }] };
  }
});

async function main(): Promise<void> {
  await manager.load();
  const transport = new StdioServerTransport();
  await server.connect(transport);
}

process.once("SIGINT", () => void manager.closeAll().finally(() => process.exit(0)));
process.once("SIGTERM", () => void manager.closeAll().finally(() => process.exit(0)));
main().catch((error) => {
  console.error(error);
  process.exit(1);
});
