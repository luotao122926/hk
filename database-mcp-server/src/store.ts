import { mkdir, readFile, rename, writeFile } from "node:fs/promises";
import { dirname, join } from "node:path";
import type { ConnectionConfig } from "./types.js";

const FILE_NAME = "connections.json";

export class ConnectionStore {
  private readonly filePath: string;
  private connections = new Map<string, ConnectionConfig>();

  constructor(dataDirectory = process.env.MCP_DATA_DIR || join(process.cwd(), "data")) {
    this.filePath = join(dataDirectory, FILE_NAME);
  }

  async load(): Promise<void> {
    try {
      const content = await readFile(this.filePath, "utf8");
      const parsed: unknown = JSON.parse(content);
      if (!Array.isArray(parsed)) {
        throw new Error("connections.json must contain an array");
      }
      this.connections = new Map(parsed.map((entry) => {
        if (!entry || typeof entry !== "object" || typeof (entry as { name?: unknown }).name !== "string") {
          throw new Error("connections.json contains an invalid connection");
        }
        return [(entry as ConnectionConfig).name, entry as ConnectionConfig];
      }));
    } catch (error) {
      if ((error as NodeJS.ErrnoException).code !== "ENOENT") {
        throw new Error(`无法读取连接配置：${error instanceof Error ? error.message : String(error)}`);
      }
    }
  }

  list(): ConnectionConfig[] {
    return [...this.connections.values()].map((config) => ({ ...config }));
  }

  get(name: string): ConnectionConfig | undefined {
    const config = this.connections.get(name);
    return config ? { ...config } : undefined;
  }

  async upsert(config: ConnectionConfig): Promise<void> {
    this.connections.set(config.name, { ...config });
    await this.persist();
  }

  async remove(name: string): Promise<boolean> {
    const removed = this.connections.delete(name);
    if (removed) await this.persist();
    return removed;
  }

  private async persist(): Promise<void> {
    const temporaryPath = `${this.filePath}.tmp`;
    await mkdir(dirname(this.filePath), { recursive: true });
    await writeFile(temporaryPath, `${JSON.stringify(this.list(), null, 2)}\n`, { encoding: "utf8", mode: 0o600 });
    await rename(temporaryPath, this.filePath);
  }
}
