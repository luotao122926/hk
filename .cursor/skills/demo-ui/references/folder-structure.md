# 前端模块目录划分

不同业务模块/表必须在 `ui/src` 下按 **module + resource** 分目录，禁止混放。

## 路径对照

| 后端 Controller                            | module     | resource | 前端目录                        |
|------------------------------------------|------------|----------|-----------------------------|
| `@RequestMapping("/hk-system/post")`     | hk-system  | post     | `views/hk-system/post/`     |
| `@RequestMapping("/hk-system/user")`     | hk-system  | user     | `views/hk-system/user/`     |
| `@RequestMapping("/hk-monitor/operlog")` | hk-monitor | operlog  | `views/hk-monitor/operlog/` |
| `@RequestMapping("/tool/gen")`           | tool       | gen      | `views/tool/gen/`           |

## 标准树

```
ui/src/
├── hk-api/
│   └── {module}/
│       └── {resource}.ts          # listXxx, getXxx, addXxx, delXxx ...
├── types/
│   └── {module}/
│       └── {resource}.ts          # XxxVO, XxxQuery
├── views/
│   └── {module}/
│       └── {resource}/
│           ├── index.vue          # 列表页
│           └── components/
│               └── XxxForm.vue    # 新增/编辑表单（可选）
├── components/crud/               # 全局 CRUD 公共组件
├── composables/                   # 全局 composables
└── assets/styles/               # 公共样式，不复制到业务目录
```

## 命名

| 类型           | 规则                            | 示例                         |
|--------------|-------------------------------|----------------------------|
| API 文件       | 小写 resource                   | `hk-api/hk-system/post.ts` |
| 列表函数         | `list` + BusinessName         | `listPost`                 |
| 类型           | BusinessName + `VO` / `Query` | `SysPostVO`                |
| 路由 path（若注册） | `/{module}/{resource}`        | `/hk-system/post`          |

## 路由注册（生成列表页后）

本项目菜单路由在 `ui/src/config/menu.ts` 写死；业务页需在 `ui/src/router/index.ts` 覆盖占位页：

| 参数             | 说明                                    |
|----------------|---------------------------------------|
| `frontendPage` | 与菜单 `path` 一致，如 `/algorithm-exec/log` |
| 视图路径           | `views` + 去掉首 `/` 的 `frontendPage`    |

```ts
// ui/src/router/index.ts
const MENU_PAGE_OVERRIDES: Record<string, RouteRecordRaw['component']> = {
  '/algorithm-exec/log': () => import('@/views/algorithm-exec/log/index.vue'),
}

const LIST_PAGE_PATHS = new Set<string>(['/algorithm-exec/log'])
```

列表页在 `meta` 中增加 `layout: 'list'`（由 `collectMenuRoutes` 根据 `LIST_PAGE_PATHS` 注入）。

> 由 **crud-codegen** 联动生成时，`frontendPage` 由用户在 codegen 阶段指定；未指定则不生成前端、不修改 router。
