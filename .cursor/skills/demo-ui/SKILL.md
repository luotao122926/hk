---
name: demo-ui
description: >-
  Scans a Spring Controller and entity/table metadata to generate Vue 3 list
  pages under ui/ with CRUD toolbar buttons only when matching endpoints exist.
  Uses ui shared public styles, hk-admin-aligned admin layout conventions,
  module-based folders, and shared composables. Use when generating frontend
  list pages, CRUD UI from XxxController, or demo-ui references for buttons,
  charts, and tables.
disable-model-invocation: true
---

# Demo UI 列表页生成

根据**实体/表**与 **Controller 类**，在 `ui/` 模块生成列表页（Vue 3 + `<script setup lang="ts">`）。**仅当 Controller
中存在对应接口时才生成对应按钮**；样式必须复用 `ui/src/assets/styles` 公共类，并整体对齐 `hk-now/hk-admin`
的后台风格：浅灰页面底、白色内容卡、紧凑工具栏、克制按钮层级、规整表格与弹层。业务 API 与页面按**模块目录**划分；可复用逻辑放入公共
composable / 组件。

生成前**必须**阅读：

- [references/controller-scan.md](references/controller-scan.md) — 接口识别规则
- [references/folder-structure.md](references/folder-structure.md) — 目录与命名
- [references/hk-common-extract.md](references/hk-common-extract.md) — 公共代码提取约定
- [references/data-list.md](references/data-list.md) — 列表、分页、表格
- [references/form-inputs.md](references/form-inputs.md) — 列表筛选输入框 224×39、圆角与边框
- [references/confirm-dialog.md](references/confirm-dialog.md) — 居中确认弹框、AppModal / ConfirmDialog
- [references/error-dialog.md](references/error-dialog.md) — 居中错误提示框、3s 自动关闭、request 拦截
- [references/buttons.md](references/buttons.md) — 工具栏按钮与请求路径
- [references/hk-api-request.md](references/hk-api-request.md) — axios 与代理
- [references/charts.md](references/charts.md) — 图表（仪表盘场景）

并配合 **vue-best-practices** skill（Composition API、SFC 结构）。

## 触发条件

- 用户提供 `*Controller.java` 和/或实体类、表 DDL
- 用户要求「根据 Controller 生成列表页 / 前端 CRUD 页面 / demo-ui」
- 用户引用 `@demo-ui`

## 生成前必确认

| 参数                 | 说明                                        | 默认                          |
|--------------------|-------------------------------------------|-----------------------------|
| `controllerPath`   | 如 `demo-admin/.../SysPostController.java` | 用户给定                        |
| `entityPath`       | 如 `demo-hk-system/.../SysPost.java`       | 从 Controller 泛型/返回类型推断      |
| `module`           | URL 第一段，如 `hk-system`                     | 从 `@RequestMapping` 解析      |
| `resource`         | URL 资源段，如 `post`                          | 从 `@RequestMapping` 解析      |
| `businessName`     | PascalCase，如 `SysPost`                    | 类名去掉 Controller             |
| `permissionPrefix` | 权限标识，如 `hk-system:post`                   | `{module}:{resource}`       |
| `pageTitle`        | 页面中文标题                                    | 类注释或用户指定                    |
| **`frontendPage`** | **菜单路由 path**（列表页挂载位置）                    | 用户指定；crud-codegen 联动时**必填** |

未指定 Controller 时先向用户确认路径。

**由 crud-codegen 联动调用时**：用户必须在 crud-codegen 侧已提供 `frontendPage`（如 `/algorithm-exec/log`
）。若未提供，crud-codegen **不会**调用本 skill；本 skill 单独被触发时，若用户未给 `frontendPage`，须询问「要生成到哪个菜单
path？」再注册路由。

## 工作流程（按顺序）

```
- [ ] 1. 扫描 Controller → 产出 ApiCapability 清单（见 controller-scan.md）
- [ ] 2. 解析实体/表字段 → 列表列、表单字段（**默认不含主键 `*Id` 列**，见 data-list.md）
- [ ] 3. 按 folder-structure.md 创建 hk-api / views / types 文件
- [ ] 4. 生成 hk-api/{module}/{resource}.ts（仅包含已识别能力的请求函数）
- [ ] 5. 生成 views/{module}/{resource}/index.vue（列表 + 条件渲染按钮）
- [ ] 6. 若存在新增/编辑 → 生成 Form 子组件或抽屉（仍放在同模块目录）
- [ ] 7. 确认复用 useCrudList、CrudListToolbar、request（hk-common-extract.md）
- [ ] 8. 引入 @/assets/styles/index.scss；禁止内联复制设计色值；页面观感需与 hk-admin 风格一致
- [ ] 9. 需要图表时按 charts.md，不混入列表页 unless 用户要求
- [ ] 10. 注册 `frontendPage` 到 `ui/src/router/index.ts`（MENU_PAGE_OVERRIDES、LIST_PAGE_PATHS）
```

## Controller → 能力 → 按钮（核心规则）

| 能力       | 识别条件（典型）               | 工具栏/行内    | 无接口时        |
|----------|------------------------|-----------|-------------|
| `list`   | `GET` + `/list`        | 页面加载自动请求  | 不生成列表页，提示用户 |
| `get`    | `GET` + `/{id}`        | 编辑前拉详情    | 编辑用行数据填充    |
| `add`    | `POST` + 类路径根          | **新增** 按钮 | **不生成**新增按钮 |
| `edit`   | `PUT` + 类路径根           | 行内 **编辑** | **不生成**编辑按钮 |
| `remove` | `DELETE` + `/{xxxIds}` | 行内 **删除** | **不生成**删除按钮 |
| `export` | `POST` + `/export`     | **导出** 按钮 | 不生成导出按钮     |

> 默认 CRUD 指：**新增、编辑、删除** + 筛选区 **查询/重置** 触发列表加载（**无**工具栏「刷新」按钮）。**未在 Controller
中找到的接口，不得生成对应按钮或 API 函数。**

详细匹配规则与路径拼接见 [controller-scan.md](references/controller-scan.md)。

## 路径与代码示例约定

- 后端前缀：`@RequestMapping("/hk-system/post")` → API 模块 `hk-system`，资源 `post`
- 前端与后端同域，`baseURL` 为空，路径与 Controller 一致
- 完整列表示例：`GET /algorithm/task/list`（勿加 `/dev-hk-api` 前缀）

各能力请求写法见 [buttons.md](references/buttons.md)、[data-list.md](references/data-list.md)。

## 模块目录划分（强制）

```
ui/src/
  hk-api/{module}/{resource}.ts
  types/{module}/{resource}.ts
  views/{module}/{resource}/
    index.vue              # 列表页入口
    components/            # 本资源专用子组件（表单等）
  composables/useCrudList.ts    # 公共，已存在
  components/crud/CrudListToolbar.vue
  utils/request.ts
```

跨模块不得共用 `views/foo/bar` 存放 `hk-system` 与 `hk-monitor` 资源。

## 公共代码提取（强制）

| 逻辑        | 位置                                      | 页面中禁止                    |
|-----------|-----------------------------------------|--------------------------|
| HTTP 客户端  | `utils/request.ts`                      | 直接 `fetch` / 重复 axios 实例 |
| 列表分页加载    | `composables/useCrudList.ts`            | 重复 pageNum/pageSize 模板   |
| 工具栏按钮区    | `components/crud/CrudListToolbar.vue`   | 复制一整段 toolbar HTML       |
| 确认弹框      | `components/feedback/ConfirmDialog.vue` | `window.confirm`、自写遮罩层   |
| 错误提示      | `showErrorAlert`（`GlobalErrorAlert`）    | `window.alert` 展示接口错误    |
| 表单弹框      | `components/feedback/AppModal.vue`      | 页面内重复 modal SCSS         |
| 图表 option | `theme/echarts.ts`                      | 硬编码 #2787f5 等色值          |

见 [hk-common-extract.md](references/hk-common-extract.md)。

## 列表页结构模板

```vue
<script setup lang="ts">
import { useCrudList } from '@/composables/useCrudList'
import CrudListToolbar from '@/components/crud/CrudListToolbar.vue'
import { listXxx, delXxx } from '@/hk-api/{module}/{resource}'
import type { XxxQuery, XxxVO } from '@/types/{module}/{resource}'
import type { ApiCapability } from '@/types/crud'

const capabilities: ApiCapability = {
  list: true,
  add: true,   // 仅当 Controller 有 POST 根路径
  edit: true,  // 仅当 Controller 有 PUT 根路径
  remove: true,
  export: false,
}

const { loading, rows, total, query, handleDelete } = useCrudList({
  listApi: listXxx,
  deleteApi: capabilities.remove ? delXxx : undefined,
})
</script>

<template>
  <div class="demo-list-panel">
    <CrudListToolbar
      :capabilities="capabilities"
      :batch-remove-disabled="batchRemoveDisabled"
      @add="onAdd"
      @export="onExport"
      @batch-remove="onBatchDelete"
    />
    <!-- ListDataTable + 复选框批量删除见 data-list.md -->
  </div>
</template>
```

## 与 crud-codegen 协作

| 场景                                  | 行为                                                                                          |
|-------------------------------------|---------------------------------------------------------------------------------------------|
| crud-codegen **已指定** `frontendPage` | 后端生成并编译通过后，由 crud-codegen 流程**自动调用**本 skill；扫描**刚生成**的 Controller/实体，列表页注册到该 `frontendPage` |
| crud-codegen **未指定** `frontendPage` | **不生成**任何前端文件；仅完成后端                                                                         |
| 单独使用 demo-ui                        | 用户须给出 `controllerPath` + `frontendPage`（或明确菜单 path）                                         |

约定：

- **API 路径**以 Controller `@RequestMapping` 为准（可与菜单 path 不同）。
- **视图目录**：`ui/src/views` + 去掉首斜杠的 `frontendPage`（`/algorithm-exec/log` → `views/algorithm-exec/log/`）。
- **路由注册**（本项目）：

```ts
// ui/src/router/index.ts
const MENU_PAGE_OVERRIDES = {
  '/algorithm-exec/log': () => import('@/views/algorithm-exec/log/index.vue'),
}
const LIST_PAGE_PATHS = new Set(['/algorithm-exec/log'])
```

- 导入走 `/hk-common/import/data` 的，**不要**在列表页生成「导入」按钮，除非 Controller 显式暴露 `/importData` 且用户要求。

## 自检

- [ ] 每个按钮在 Controller 中都有对应映射
- [ ] `hk-api/*.ts` 中无未使用、无「占位」假接口
- [ ] 文件位于正确 `{module}/{resource}` 目录
- [ ] 使用 `demo-btn`、`demo-table`、`demo-list-panel` 等公共类，并保持 hk-admin 风格的一致留白、层级与密度
- [ ] 公共逻辑已提取，页面仅保留编排与字段配置
