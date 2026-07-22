# Controller 接口扫描规则

从 `XxxController.java` 解析 `@RequestMapping` 与 HTTP 方法，得到 `ApiCapability` 与 API 路径前缀。

## 1. 解析类级路径

```java
@RestController
@RequestMapping("/hk-system/post")
public class SysPostController extends BaseController {
```

| 字段             | 值                           |
|----------------|-----------------------------|
| `basePath`     | `/hk-system/post`           |
| `module`       | `hk-system`（第一段）            |
| `resource`     | `post`（第二段，若无则与 module 同名）  |
| `businessName` | `SysPost`（类名去 `Controller`） |

## 2. 能力识别表

扫描所有 public 方法上的映射注解，**方法级路径**与 `basePath` 拼接（注意勿重复斜杠）。

| 能力 key   | HTTP   | 路径模式          | 示例                                 |
|----------|--------|---------------|------------------------------------|
| `list`   | GET    | `/list`       | `GET /hk-system/post/list`         |
| `get`    | GET    | `/{id}` 单参数   | `GET /hk-system/post/{postId}`     |
| `add`    | POST   | 空或 `/`（无子路径）  | `POST /hk-system/post`             |
| `edit`   | PUT    | 空或 `/`        | `PUT /hk-system/post`              |
| `remove` | DELETE | `/{ids}` 数组主键 | `DELETE /hk-system/post/{postIds}` |
| `export` | POST   | `/export`     | `POST /hk-system/post/export`      |

### 排除（不生成默认按钮）

| 路径                                         | 说明           |
|--------------------------------------------|--------------|
| `/importData`、`/importTemplate`            | 通用导入另议       |
| `/optionselect`、`/deptTree`、`/hk-authRole` | 辅助接口         |
| `changeStatus`、`resetPwd`                  | 业务扩展，需用户单独说明 |

### 模糊匹配

- `list`：优先精确 `/list`；若无且存在返回 `TableDataInfo` 的 GET，记为 `list` 并记录实际路径。
- `get`：`@GetMapping("/{xxxId}")` 或 `@GetMapping(value = {"/", "/{userId}"})` 取带路径变量的一种。
- `remove`：`@DeleteMapping("/{postIds}")` 等，路径变量类型为数组或 `Long[]`。

## 3. 产出结构（供代码生成）

```ts
export interface ControllerMeta {
  basePath: string       // "/hk-system/post"
  module: string         // "hk-system"
  resource: string       // "post"
  businessName: string   // "SysPost"
  primaryKey: string     // "postId" 从路径变量或实体推断
  capabilities: {
    list: { method: 'GET'; path: string } | null
    get: { method: 'GET'; path: string } | null
    add: { method: 'POST'; path: string } | null
    edit: { method: 'PUT'; path: string } | null
    remove: { method: 'DELETE'; path: string } | null
    export: { method: 'POST'; path: string } | null
  }
}
```

## 4. 前端完整 URL

默认同域直连（`baseURL` 为空）：

```
{basePath}{methodPath}
```

示例：`GET /algorithm/task/list`
