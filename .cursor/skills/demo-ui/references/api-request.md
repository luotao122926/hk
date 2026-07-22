# HTTP 请求

## 环境变量

| 变量                  | 默认值     | 说明                                      |
|---------------------|---------|-----------------------------------------|
| `VITE_APP_BASE_API` | `''`（空） | axios `baseURL`；与后端同域部署（8080 静态资源）时保持为空 |

前端与 Spring Boot 同域时，请求路径与 Controller 一致，例如：

```
GET /algorithm/task/list
POST /algorithm/task/export
```

**不要**使用 `/dev-hk-api` 前缀（会被当作静态资源路径）。

## 通用导入

```ts
import { importCommonData } from '@/hk-api/hk-common/import'

// POST /hk-common/import/data?importType=biz_item，请求体 multipart 字段 hk-file
await importCommonData(hk-file, 'biz_item')
```

`request.ts` 对 `FormData` 会自动移除默认 `Content-Type: application/json`，否则后端报 `not a multipart request`。

## 错误提示

`request.ts` 在 `code !== 200` 或 HTTP 异常时自动调用 `showErrorAlert`（居中错误框，3
秒自动关闭）。见 [error-dialog.md](error-dialog.md)。

业务 `catch` 中**勿再** `window.alert` 重复提示接口错误。

## 公共 request 封装

使用 `ui/src/utils/request.ts`：

```ts
import request from '@/utils/request'
import type { TableDataInfo } from '@/types/crud'

export function listAlgorithmTask(query: AlgorithmTaskQuery) {
  return request<TableDataInfo<AlgorithmTaskVO>>({
    url: '/algorithm/task/list',
    method: 'get',
    params: query,
  })
}
```

## 独立 Vite 开发（可选）

若 `npm run dev` 与后端不同端口，在 `ui/.env.development` 配置：

```
VITE_APP_BASE_API=http://localhost:8080
```

此时浏览器跨域请求后端，需后端已开启 CORS（本项目 `ResourcesConfig` 已配置）。

## 响应结构（与 Demo 后端一致）

**分页列表** `TableDataInfo`：

```json
{
  "code": 200,
  "msg": "查询成功",
  "rows": [],
  "total": 0
}
```

**单条/操作** `CommonResult`：

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {}
}
```

## 分页查询参数

| 参数         | 说明        |
|------------|-----------|
| `pageNum`  | 页码，从 1 开始 |
| `pageSize` | 每页条数      |

实体查询字段与 Controller 方法参数同名（camelCase）。
