import { DatabaseSync } from "node:sqlite";
import mysql from "mysql2/promise";
import pg from "pg";
import type { ConnectionConfig, ConnectionSummary, DatabaseType, QueryResult } from "./types.js";
import { ConnectionStore } from "./store.js";

const { Client } = pg;

type RuntimeConnection = {
  config: ConnectionConfig;
  handle: DatabaseSync | mysql.Connection | pg.Client;
};

export class DatabaseManager {
  private readonly runtime = new Map<string, RuntimeConnection>();

  constructor(private readonly store: ConnectionStore) {}

  async load(): Promise<void> {
    await this.store.load();
  }

  list(): ConnectionSummary[] {
    return this.store.list().map((config) => ({
      name: config.name,
      type: config.type,
      endpoint: this.endpoint(config),
      database: config.database,
      username: config.username,
      read_only: config.read_only === true,
      connected: this.runtime.has(config.name)
    }));
  }

  async add(config: ConnectionConfig): Promise<ConnectionSummary> {
    const previous = this.store.get(config.name);
    await this.close(config.name);
    try {
      await this.verify(await this.open(config));
      await this.store.upsert(config);
    } catch (error) {
      await this.close(config.name);
      if (previous) await this.store.upsert(previous);
      throw error;
    }
    return this.list().find((item) => item.name === config.name)!;
  }

  async remove(name: string): Promise<boolean> {
    await this.close(name);
    return this.store.remove(name);
  }

  async test(name: string): Promise<{ name: string; type: DatabaseType; ok: true; message: string }> {
    const config = this.requireConfig(name);
    await this.verify(await this.open(config));
    return { name, type: config.type, ok: true, message: "连接成功" };
  }

  async execute(name: string, sql: string, params: unknown[], maxRows: number): Promise<QueryResult> {
    const config = this.requireConfig(name);
    const runtime = await this.open(config);
    if (config.type === "sqlite") {
      return this.executeSqlite(name, runtime.handle as DatabaseSync, sql, params, maxRows);
    }
    if (config.type === "mysql") {
      return this.executeMysql(name, runtime.handle as mysql.Connection, sql, params, maxRows);
    }
    return this.executePostgres(name, runtime.handle as pg.Client, sql, params, maxRows);
  }

  async close(name: string): Promise<void> {
    const runtime = this.runtime.get(name);
    if (!runtime) return;
    this.runtime.delete(name);
    if (runtime.config.type === "sqlite") {
      (runtime.handle as DatabaseSync).close();
    } else {
      await (runtime.handle as mysql.Connection | pg.Client).end();
    }
  }

  async closeAll(): Promise<void> {
    await Promise.all([...this.runtime.keys()].map((name) => this.close(name)));
  }

  private async open(config: ConnectionConfig): Promise<RuntimeConnection> {
    const existing = this.runtime.get(config.name);
    if (existing) return existing;
    const password = config.password_env ? process.env[config.password_env] : undefined;
    if (config.password_env && password === undefined) {
      throw new Error(`连接 ${config.name} 需要环境变量 ${config.password_env}，但该变量未设置`);
    }
    let handle: RuntimeConnection["handle"];
    if (config.type === "sqlite") {
      handle = new DatabaseSync(config.url || ":memory:");
      if (config.read_only) handle.exec("PRAGMA query_only = ON");
    } else if (config.type === "mysql") {
      const urlConfig = config.url ? new URL(config.url) : undefined;
      handle = await mysql.createConnection({
        host: config.host || urlConfig?.hostname,
        port: config.port || (urlConfig?.port ? Number(urlConfig.port) : undefined),
        database: config.database || urlConfig?.pathname.replace(/^\//, ""),
        user: config.username || (urlConfig?.username ? decodeURIComponent(urlConfig.username) : undefined),
        password: password ?? (urlConfig?.password ? decodeURIComponent(urlConfig.password) : undefined),
        ssl: config.ssl ? {} : undefined
      });
      if (config.read_only) await handle.query("SET SESSION TRANSACTION READ ONLY");
    } else {
      handle = new Client(config.url ? {
        connectionString: config.url,
        host: config.host,
        port: config.port,
        database: config.database,
        user: config.username,
        password: password ?? undefined,
        ssl: config.ssl ? { rejectUnauthorized: false } : undefined
      } : {
        host: config.host,
        port: config.port,
        database: config.database,
        user: config.username,
        password,
        ssl: config.ssl ? { rejectUnauthorized: false } : undefined
      });
      await handle.connect();
      if (config.read_only) await handle.query({ text: "SET default_transaction_read_only = on" });
    }
    const runtime = { config, handle };
    this.runtime.set(config.name, runtime);
    return runtime;
  }

  private async verify(runtime: RuntimeConnection): Promise<void> {
    if (runtime.config.type === "sqlite") {
      (runtime.handle as DatabaseSync).prepare("SELECT 1").get();
    } else if (runtime.config.type === "mysql") {
      await (runtime.handle as mysql.Connection).query("SELECT 1");
    } else {
      await (runtime.handle as pg.Client).query({ text: "SELECT 1" });
    }
  }

  private executeSqlite(name: string, database: DatabaseSync, sql: string, params: unknown[], maxRows: number): QueryResult {
    const statement = database.prepare(sql);
    if (isReadQuery(sql)) {
      const rows: Record<string, unknown>[] = [];
      for (const row of statement.iterate(...params as never[])) {
        rows.push(row as Record<string, unknown>);
        if (rows.length > maxRows) break;
      }
      const resultRows = rows.slice(0, maxRows);
      return { connection: name, columns: resultRows[0] ? Object.keys(resultRows[0]) : [], rows: resultRows, row_count: resultRows.length, truncated: rows.length > maxRows };
    }
    const result = statement.run(...params as never[]);
    return { connection: name, columns: [], rows: [], row_count: 0, truncated: false, affected_rows: Number(result.changes) };
  }

  private async executeMysql(name: string, connection: mysql.Connection, sql: string, params: unknown[], maxRows: number): Promise<QueryResult> {
    const query = isBoundedSelect(sql) ? `SELECT * FROM (${sql.replace(/;\s*$/, "")}) AS __mcp_rows LIMIT ${maxRows + 1}` : sql;
    const [result] = await connection.execute(query, params as never[]);
    if (isReadQuery(sql)) {
      const rows = Array.isArray(result) ? result as Record<string, unknown>[] : [];
      const resultRows = rows.slice(0, maxRows);
      return { connection: name, columns: resultRows[0] ? Object.keys(resultRows[0]) : [], rows: resultRows, row_count: resultRows.length, truncated: rows.length > maxRows };
    }
    const affected = typeof result === "object" && result !== null && "affectedRows" in result ? Number((result as { affectedRows: number }).affectedRows) : 0;
    return { connection: name, columns: [], rows: [], row_count: 0, truncated: false, affected_rows: affected };
  }

  private async executePostgres(name: string, client: pg.Client, sql: string, params: unknown[], maxRows: number): Promise<QueryResult> {
    const query = isBoundedSelect(sql) ? `SELECT * FROM (${sql.replace(/;\s*$/, "")}) AS __mcp_rows LIMIT ${maxRows + 1}` : sql;
    const result = await client.query({ text: query, values: params });
    if (isReadQuery(sql)) {
      const rows = result.rows.slice(0, maxRows);
      return { connection: name, columns: result.fields.map((field) => field.name), rows, row_count: rows.length, truncated: result.rows.length > maxRows };
    }
    return { connection: name, columns: [], rows: [], row_count: 0, truncated: false, affected_rows: result.rowCount ?? 0 };
  }

  private requireConfig(name: string): ConnectionConfig {
    const config = this.store.get(name);
    if (!config) throw new Error(`连接 ${name} 不存在，请先调用 db_add_connection`);
    return config;
  }

  private endpoint(config: ConnectionConfig): string {
    if (config.type === "sqlite") return config.url || ":memory:";
    if (config.url) {
      try {
        const parsed = new URL(config.url);
        return `${parsed.protocol}//${parsed.host}/${config.database || parsed.pathname.replace(/^\//, "")}`;
      } catch {
        return "configured-url";
      }
    }
    return `${config.host || "localhost"}:${config.port || (config.type === "mysql" ? 3306 : 5432)}/${config.database || ""}`;
  }
}

export function isReadQuery(sql: string): boolean {
  const normalized = stripLeadingComments(sql.trim());
  if (/^(select|show|describe|desc|explain)\b/i.test(normalized)) return true;
  return /^with\b/i.test(normalized) && !/\b(insert|update|delete|merge)\b/i.test(normalized);
}

function isBoundedSelect(sql: string): boolean {
  return /^(select|with)\b/i.test(stripLeadingComments(sql.trim()));
}

function stripLeadingComments(sql: string): string {
  let remaining = sql;
  while (true) {
    const next = remaining.replace(/^(?:\/\*[\s\S]*?\*\/\s*|--[^\n]*(?:\n|$)\s*)+/, "");
    if (next === remaining) return remaining;
    remaining = next;
  }
}

export function validateSql(sql: string, allowWrite: boolean, readOnly: boolean): void {
  const normalized = sql.trim();
  if (!normalized) throw new Error("SQL 不能为空");
  if (normalized.includes("\0")) throw new Error("SQL 包含非法字符");
  if (hasMultipleStatements(normalized)) throw new Error("一次只允许执行一条 SQL");
  if (/\bselect\b[\s\S]*\binto\b|\bfor\s+(update|share)\b/i.test(normalized)) {
    throw new Error("只读查询不允许使用 SELECT INTO 或 FOR UPDATE/SHARE");
  }
  if (!allowWrite && !isReadQuery(normalized)) throw new Error("默认只允许执行查询 SQL；如需 INSERT/UPDATE/DELETE/DDL，请将 allow_write=true");
  if (readOnly && !isReadQuery(normalized)) throw new Error("该连接已标记为 read_only，不能执行写入 SQL");
}

function hasMultipleStatements(sql: string): boolean {
  let singleQuoted = false;
  let doubleQuoted = false;
  let backtickQuoted = false;
  let lineComment = false;
  let blockComment = false;
  let statementEnded = false;

  for (let index = 0; index < sql.length; index += 1) {
    const char = sql[index];
    const next = sql[index + 1];
    if (lineComment) {
      if (char === "\n") lineComment = false;
      continue;
    }
    if (blockComment) {
      if (char === "*" && next === "/") {
        blockComment = false;
        index += 1;
      }
      continue;
    }
    if (statementEnded) {
      if (/\s/.test(char)) continue;
      if (char === "-" && next === "-") {
        lineComment = true;
        index += 1;
        continue;
      }
      if (char === "/" && next === "*") {
        blockComment = true;
        index += 1;
        continue;
      }
      return true;
    }
    if (singleQuoted || doubleQuoted || backtickQuoted) {
      const quote = singleQuoted ? "'" : doubleQuoted ? '"' : "`";
      if (char === "\\") {
        index += 1;
      } else if (char === quote) {
        if (next === quote) index += 1;
        else if (singleQuoted) singleQuoted = false;
        else if (doubleQuoted) doubleQuoted = false;
        else backtickQuoted = false;
      }
      continue;
    }
    if (char === "-" && next === "-") {
      lineComment = true;
      index += 1;
    } else if (char === "/" && next === "*") {
      blockComment = true;
      index += 1;
    } else if (char === "'") {
      singleQuoted = true;
    } else if (char === '"') {
      doubleQuoted = true;
    } else if (char === "`") {
      backtickQuoted = true;
    } else if (char === ";") {
      statementEnded = true;
    }
  }
  return false;
}
