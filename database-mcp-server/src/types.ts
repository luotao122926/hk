export type DatabaseType = "sqlite" | "mysql" | "postgres";

export interface ConnectionConfig {
  name: string;
  type: DatabaseType;
  url?: string;
  host?: string;
  port?: number;
  database?: string;
  username?: string;
  password?: string;
  password_env?: string;
  ssl?: boolean;
  read_only?: boolean;
}

export interface ConnectionSummary {
  name: string;
  type: DatabaseType;
  endpoint: string;
  database?: string;
  username?: string;
  read_only: boolean;
  connected: boolean;
}

export interface QueryResult {
  connection: string;
  columns: string[];
  rows: Record<string, unknown>[];
  row_count: number;
  truncated: boolean;
  affected_rows?: number;
}

export interface SqliteDatabase {
  prepare(sql: string): {
    all(...params: unknown[]): unknown[];
    run(...params: unknown[]): { changes: number };
  };
  close(): void;
}

export interface MysqlConnection {
  query(sql: string, values?: unknown[]): Promise<[unknown, unknown]>;
  execute(sql: string, values?: unknown[]): Promise<[unknown, unknown]>;
  ping(): Promise<void>;
  end(): Promise<void>;
}

export interface PostgresClient {
  query(config: { text: string; values?: unknown[] }): Promise<{
    rows: Record<string, unknown>[];
    fields: Array<{ name: string }>;
    rowCount: number | null;
  }>;
  end(): Promise<void>;
}
