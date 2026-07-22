# 公共代码提取约定

业务列表页只保留：**列配置、查询字段、capabilities、事件处理**。以下逻辑必须复用 `ui/src` 已有文件。生成页面时，视觉风格以
`hk-now/hk-admin` 的后台页面语气为准，而不是临时写一套独立样式。

## 文件清单

| 文件                                         | 职责                                          |
|--------------------------------------------|---------------------------------------------|
| `utils/request.ts`                         | axios 实例、拦截器（默认同域，无 `/dev-hk-api` 前缀）       |
| `types/crud.ts`                            | `ApiCapability`、`TableDataInfo`、`PageQuery` |
| `composables/useCrudList.ts`               | 分页列表加载、删除确认                                 |
| `composables/useChartResize.ts`            | 图表窗口 resize                                 |
| `components/crud/CrudListToolbar.vue`      | 新增/导入/导出/批量删除（按 capabilities 显隐）            |
| `components/crud/ListDataTable.vue`        | 列表表格（复选框 + 数据列 + 操作列）                       |
| `composables/useListSelection.ts`          | 列表多选 ID 管理                                  |
| `components/feedback/AppModal.vue`         | 居中弹框壳（`variant`: form / confirm）            |
| `components/feedback/ConfirmDialog.vue`    | 确认提示弹框（删除等）                                 |
| `components/feedback/GlobalErrorAlert.vue` | 全局错误提示（挂 MainLayout）                        |
| `composables/useErrorAlert.ts`             | `showErrorAlert` / `closeErrorAlert`        |
| `utils/httpError.ts`                       | `extractHttpErrorMessage`                   |
| `assets/styles/index.scss`                 | 全部公共样式（含 `modal.scss`），统一承接 hk-admin 风格     |
| `theme/echarts.ts`                         | 图表 option 模板                                |

## ApiCapability

```ts
// types/crud.ts
export interface ApiCapability {
  list?: boolean
  get?: boolean
  add?: boolean
  edit?: boolean
  remove?: boolean
  export?: boolean
}
```

由 Controller 扫描脚本或 Agent 手工填入，**仅 true 的能力才绑定 UI**。

## 生成 API 文件规则

`hk-api/{module}/{resource}.ts` 中：

- 只导出 capabilities 为 true 的函数
- 每个函数上方注释写明：`// POST /hk-system/post`

示例（岗位：有 list/add/edit/remove/export，无则删函数）：

```ts
/** GET /hk-system/post/list */
export function listPost(query: SysPostQuery) { ... }

/** POST /hk-system/post */
export function addPost(data: SysPostVO) { ... }

/** PUT /hk-system/post */
export function updatePost(data: SysPostVO) { ... }

/** DELETE /hk-system/post/{postIds} */
export function delPost(postIds: number | number[]) { ... }

/** POST /hk-system/post/export */
export function exportPost(query: SysPostQuery) { ... }
```

## 业务页禁止复制的内容

- axios 创建与 `baseURL` 配置
- `pageNum` / `pageSize` / `total` / `loading` 样板（用 `useCrudList`）
- 工具栏三个按钮的完整 DOM（用 `CrudListToolbar`）
- ECharts 颜色与 grid 默认项（用 `theme/echarts.ts`）

## 可提取到本资源目录的专用组件

当同一模块多个列表复用时，放在：

```
views/{module}/components/
  XxxForm.vue        # 多资源共用表单布局时
```

单资源专用表单：

```
views/{module}/{resource}/components/XxxForm.vue
```

## 生成后检查

```bash
cd ui && npm run build
```

确保无 unused import、capabilities 与 API 文件函数一致。
