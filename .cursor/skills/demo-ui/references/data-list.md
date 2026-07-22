# 数据列表与表格

样式见 `ui/src/assets/styles/list.scss`、`ui/src/assets/styles/base.scss`。列表页必须使用 `demo-list-panel` + `demo-table`
，整体视觉需对齐 `hk-admin`：浅灰内容背景、白色卡片式列表容器、紧凑顶部工具栏、弱化边框与清晰表头。

列表工具栏**筛选输入框/下拉框**尺寸与样式见 [form-inputs.md](form-inputs.md)（按当前 `ui` 公共样式实现；参照 hk-admin
紧凑筛选栏密度）。

## 列表查询请求

| 项    | 值                                                                                            |
|------|----------------------------------------------------------------------------------------------|
| 前置条件 | Controller 存在 `GET .../list`                                                                 |
| HTTP | `GET`                                                                                        |
| 路径   | `{basePath}/list`                                                                            |
| 示例   | `GET /algorithm/task/list?pageNum=1&pageSize=10&status=&orderByColumn=createTime&isAsc=desc` |

### 表头排序（必做）

| 规则       | 说明                                                                       |
|----------|--------------------------------------------------------------------------|
| **排序按钮** | 每个数据列**表头**在属性名右侧展示 **▲▼** 双三角按钮（`ListDataTable` 内置）                     |
| **▼ 高亮** | 当前列 **倒序**（`isAsc=desc`）                                                 |
| **▲ 高亮** | 当前列 **正序**（`isAsc=asc`）                                                  |
| **点击行为** | 点击某列排序按钮 → 调用 `GET .../list`，携带 `orderByColumn`（实体属性 camelCase）与 `isAsc` |
| **切换**   | 首次点某列默认 **desc**；再次点击同列在 **desc ↔ asc** 间切换                              |
| **重置**   | 「重置」筛选时须 `clearListSort(query)` 清除排序                                     |

请求参数与后端 `PageDomain` 一致：

| 参数              | 说明                                                        |
|-----------------|-----------------------------------------------------------|
| `orderByColumn` | 排序字段，camelCase（如 `createTime`、`orderCode`），后端转 snake_case |
| `isAsc`         | `asc` 正序 / `desc` 倒序                                      |

```ts
import { useCrudList } from '@/composables/useCrudList'
import { clearListSort } from '@/composables/useListSort'

const { query, changeSort, loadList } = useCrudList({ listApi, defaultQuery })

function onResetQuery() {
  query.status = ''
  query.pageNum = 1
  clearListSort(query)
  void loadList()
}
```

```vue
<ListDataTable
  :columns="columns"
  :rows="rows"
  :loading="loading"
  :row-key="rowKey"
  :order-by-column="query.orderByColumn as string | undefined"
  :is-asc="query.isAsc as 'asc' | 'desc' | undefined"
  :get-cell-text="formatCellText"
  @sort-change="changeSort"
/>
```

同页多列表时，各列表独立 `query` + `changeSort`（或 `createSortHandler(query, reload)`）。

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

## 列表展示规范（默认）

| 规则          | 说明                                                                                                        |
|-------------|-----------------------------------------------------------------------------------------------------------|
| **字段**      | 展示实体/VO 业务字段 + 常用审计字段（`createTime`、`remark` 等）；**默认不展示主键 ID 列**（如 `itemId`、`orderId`、`taskId` 等 `*Id` 字段） |
| **主键 ID 列** | **默认排除**；仅当用户**明确要求**「展示 ID / 展示 xxxId」时才加入 `columns.ts`；`rowKey` 仍用主键，可不占表格列                             |
| **详情按钮**    | **默认不提供**行内「查看/详情」按钮；仅当产品明确要求且 `capabilities.get === true` 时单独加列                                          |
| **操作列**     | 默认无操作列；仅存在 `edit` / `remove` 等能力时增加「操作」列（位于表格最右）                                                          |
| **列宽**      | `min-width: 30px`，列宽随**表头中文**与内容撑开（修饰类 `demo-table--col-fixed-30`）                                        |
| **可见列数**    | 视口内**最多同时展示 10 个数据属性列**；复选框列、操作列**不计入**该 10 列                                                             |
| **超出列**     | 属性列总数 **> 10** 时，第 11 列及以后须通过容器**底部横向滚动条**查看（见下文「列数与横向滚动」）                                                |
| **单元格边框**   | **每个属性列**的表头、数据格均显示 `1px` 边框（`demo-table--col-fixed-30` 已内置）                                              |
| **横向滚动**    | 表格外包 `demo-list-panel__scroll-x`；列数或总宽超出可见区时出现**底部横向滚动条**                                                 |
| **表头**      | `white-space: nowrap`；字号约 **12-14px**、**居中**，风格接近 hk-admin                                                |
| **单元格（值）**  | 字号 **14px**、**居中**；溢出 `ellipsis`，`title` 展示全文                                                             |

## 列数与横向滚动（必做）

| 规则           | 说明                                                           |
|--------------|--------------------------------------------------------------|
| **上限**       | 同一列表视口内，**最多完整展示 10 个数据属性列**（`columns` 中的字段列）                |
| **不计入 10 列** | 复选框列（批量删除）、行内「操作」列单独附加，不占用 10 列名额                            |
| **超过 10 列**  | `columns.ts` 可定义 11 列及以上；表格总宽超出可见区域时，**必须**出现底部横向滚动条，拖动查看剩余列 |
| **容器**       | 表格放在 `demo-list-panel__scroll-x` 内；`ListDataTable` 已内置该容器    |
| **列顺序**      | 业务上最重要的字段排在前面，保证不滚动时用户优先看到前 10 列                             |

```vue
<!-- ListDataTable 已包含 scroll-x；列数 > 10 时自动出现横向滚动条 -->
<div class="demo-list-panel__scroll-x">
  <table class="demo-table demo-table--col-fixed-30">
    <!-- 前 10 列在视口内；第 11 列起向右拖动底部滚动条查看 -->
  </table>
</div>
```

| 列数示例   | 行为                      |
|--------|-------------------------|
| ≤ 10 列 | 尽量在视口内完整展示，可不出现横向滚动条    |
| 11+ 列  | 表格宽于容器，**底部横向滚动条**查看后续列 |
| 同页多列表  | 每一层列表各自遵守上述规则           |

## 布局铺满（无四周留白）— 必做

列表页应保持 hk-admin 式内容编排：页面级保留统一外边距，列表卡片内部再承载工具栏、表格和分页；不要额外叠加无规律的边距。

| 层级     | 类名 / 配置                                  | 作用                         |
|--------|------------------------------------------|----------------------------|
| 路由     | `meta: { layout: 'list' }`               | 主内容区使用统一列表布局模式             |
| 单列表根节点 | `demo-list-panel demo-list-panel--flush` | 占满内容区，但保留 hk-admin 式卡片容器外观 |
| 多列表根节点 | `demo-list-stack`                        | 见下文「同页多列表分层」               |

**禁止**列表页根节点额外叠加自定义大块留白或重新发明一套容器皮肤。

## 工具栏按钮

| 区域                | 按钮                            | 说明                                          |
|-------------------|-------------------------------|---------------------------------------------|
| 筛选区               | **查询**、**重置**                 | 查询触发 `loadList()`；重置清空条件后重新查询               |
| `CrudListToolbar` | **新增**、**导入**、**导出**、**批量删除** | 按 `capabilities` 显隐；`remove` 为 true 时显示批量删除 |
| —                 | **不提供「刷新」**                   | 列表由查询、分页、增删改及导入/导出成功后自动刷新，勿单独加刷新按钮          |

## 行选择与批量删除（有 `remove` 时必做）

| 规则         | 说明                                                                      |
|------------|-------------------------------------------------------------------------|
| **复选框列**   | 表格**首列**；表头为当前页全选，每行一个复选框                                               |
| **显示条件**   | `capabilities.remove === true` 时 `ListDataTable` 传 `:selectable="true"` |
| **选中状态**   | `v-model:selected-ids` 绑定主键 ID 字符串数组（与 `rowKey` 一致）                     |
| **跨页**     | 翻页后保留已选 ID；**查询 / 重置 / 删除成功**后清空选中                                      |
| **批量删除按钮** | `CrudListToolbar` 展示「批量删除」；未选中任何行时 `disabled`                           |
| **确认**     | 使用 `ConfirmDialog`，文案示例：`确定删除选中的 N 条xxx吗？`                              |
| **接口**     | `DELETE {basePath}/{ids}`，多个 ID 逗号拼接，与单行删除同一 API                        |

```vue
<CrudListToolbar
  :capabilities="capabilities"
  :batch-remove-disabled="batchRemoveDisabled"
  @batch-remove="onBatchDelete"
/>

<ListDataTable
  v-model:selected-ids="selectedIds"
  :selectable="capabilities.remove"
  :capabilities="capabilities"
  :columns="columns"
  :rows="rows"
  :loading="loading"
  :row-key="rowKey"
  :get-cell-text="formatCellText"
  @edit="onEdit"
  @delete="onDelete"
/>
```

```ts
import { useListSelection } from '@/composables/useListSelection'

const rowKey = 'itemId'
const { selectedIds, selectedCount, clearSelection } = useListSelection(rowKey)
const batchRemoveDisabled = computed(() => selectedCount.value === 0)

async function confirmDelete() {
  const ids = batchDeleteMode.value ? selectedIds.value : [deleteTarget.value!.itemId]
  await delBizItem(ids.length === 1 ? ids[0]! : ids)
  clearSelection()
  await loadList()
}
```

| 组件 / 文件               | 职责                        |
|-----------------------|---------------------------|
| `ListDataTable.vue`   | 复选框列 + 数据列 + 可选操作列        |
| `CrudListToolbar.vue` | 批量删除按钮                    |
| `useListSelection.ts` | 选中 ID 集合、`clearSelection` |
| `ConfirmDialog.vue`   | 单行 / 批量删除二次确认             |

**无删除能力**的列表（如只读执行日志）不传 `selectable`，工具栏不出现批量删除。

## 单列表页面骨架

```vue
<template>
  <div class="demo-list-panel demo-list-panel--flush">
    <div class="demo-list-panel__toolbar">
      <!-- 筛选（查询/重置）+ CrudListToolbar（新增/导入/导出）；无「刷新」按钮 -->
    </div>

    <ListDataTable
      v-model:selected-ids="selectedIds"
      :selectable="capabilities.remove"
      :capabilities="capabilities"
      :columns="columns"
      :rows="rows"
      :loading="loading"
      :row-key="rowKey"
      :order-by-column="query.orderByColumn as string | undefined"
      :is-asc="query.isAsc as 'asc' | 'desc' | undefined"
      :get-cell-text="formatCellText"
      @sort-change="changeSort"
      @edit="onEdit"
      @delete="onDelete"
    />

    <ListPagination
      :total="total"
      :page-num="query.pageNum ?? 1"
      :page-size="query.pageSize ?? 10"
      @change-page="changePage"
      @change-page-size="changePageSize"
    />
  </div>
</template>
```

## 分页规范

列表底部分页使用公共组件 `ListPagination`（`ui/src/components/crud/ListPagination.vue`），页码生成逻辑见
`ui/src/utils/pagination.ts`。

| 规则             | 说明                                                                                   |
|----------------|--------------------------------------------------------------------------------------|
| **页码数量**       | 默认联动展示 **5** 个页码按钮（`LIST_PAGE_NUMBER_WINDOW`）                                        |
| **前段固定**       | 当前页 **≤ 3**：固定 `1` `2` `3` `4` `5`（总页数不足 5 时展示全部）                                    |
| **后段固定**       | 当前页 **≥ 总页数−2**：固定末 5 页（共 10 页时第 **8–10** 页为 `6` `7` `8` `9` `10`）                   |
| **中间滑动**       | 其余情况以当前页**居中**：如第 4 页 → `2` `3` `4` `5` `6`                                          |
| **总页数 ≤ 5**    | 展示全部页码                                                                               |
| **示例（共 10 页）** | 第 1–3 页：`1`–`5`；第 4 页：`2`–`6`；第 7 页：`5`–`9`；第 8–10 页：`6`–`10`                        |
| **左右按钮**       | 「上一页」「下一页」；首页/末页时对应禁用                                                                |
| **左侧统计**       | `共 N 条`                                                                              |
| **每页条数**       | 下拉可选 **10、50、100、1000**（`LIST_PAGE_SIZE_OPTIONS`）；切换后 `pageNum` 重置为 **1** 并重新请求列表    |
| **请求参数**       | `pageSize` 随选项传入 `GET .../list`（如 `pageNum=1&pageSize=50`）                           |
| **样式类**        | 当前页 `demo-btn--page-active`；其它页 `demo-btn--page`；条数下拉 `demo-pagination__size-select` |

```ts
import ListPagination from '@/components/crud/ListPagination.vue'
import {
  LIST_PAGE_SIZE_OPTIONS,
  LIST_PAGE_NUMBER_WINDOW,
  buildPaginationItems,
  calcTotalPages,
} from '@/utils/pagination'

// 共 10 页：第 1 页 → [1..5]；第 4 页 → [2..6]；第 7 页 → [5..9]；第 8 页 → [6..10]

<ListPagination
  :total="total"
  :page-num="query.pageNum ?? 1"
  :page-size="query.pageSize ?? 10"
  @change-page="changePage"
  @change-page-size="changePageSize"
/>
```

`useCrudList` 提供 `changePageSize(pageSize)`，内部设置 `query.pageSize` 并 `loadList()`。

## 同页多列表分层

当**同一页面**需展示 **2 个及以上**独立列表（不同数据源 / 不同实体）时，使用 `demo-list-stack` 纵向分层：

| 规则   | 说明                                                                          |
|------|-----------------------------------------------------------------------------|
| 层数   | 两层（上/下）或三层（上/中/下）等                                                          |
| 层间距  | 固定 **10px**（`gap: 10px`）                                                    |
| 高度比例 | 用 `flex` 比例分配，如 `flex: 4 1 0` 与 `flex: 6 1 0` → 上 40% / 下 60%               |
| 每层结构 | **完整**的单列表：`demo-list-panel` + toolbar + scroll-x + table + footer，样式与单列表一致 |
| 每层缩放 | 各层在分配高度内独立滚动，内部仍用 `demo-list-panel--flush` + `demo-table--col-fixed-30`     |

### 两层 50% : 50%

```vue
<template>
  <div class="demo-list-stack">
    <div class="demo-list-stack__pane" style="flex: 5 1 0">
      <div class="demo-list-panel demo-list-panel--flush">
        <!-- 列表 A：toolbar + table + footer -->
      </div>
    </div>
    <div class="demo-list-stack__pane" style="flex: 5 1 0">
      <div class="demo-list-panel demo-list-panel--flush">
        <!-- 列表 B -->
      </div>
    </div>
  </div>
</template>
```

### 三层均分（各约 33%）

```vue
<div class="demo-list-stack">
  <div class="demo-list-stack__pane" style="flex: 1 1 0">
    <div class="demo-list-panel demo-list-panel--flush"><!-- 上 --></div>
  </div>
  <div class="demo-list-stack__pane" style="flex: 1 1 0">
    <div class="demo-list-panel demo-list-panel--flush"><!-- 中 --></div>
  </div>
  <div class="demo-list-stack__pane" style="flex: 1 1 0">
    <div class="demo-list-panel demo-list-panel--flush"><!-- 下 --></div>
  </div>
</div>
```

### 两层 40% : 60%

```vue
<div class="demo-list-stack">
  <div class="demo-list-stack__pane" style="flex: 4 1 0">...</div>
  <div class="demo-list-stack__pane" style="flex: 6 1 0">...</div>
</div>
```

比例写法：`flex: {比例权重} 1 0`，权重之和一般为 10（如 4+6、5+5、3+3+4）。

路由仍使用 `meta.layout: 'list'`；页面根节点为 `demo-list-stack`，外包 `demo-page-view--list`（由 `MainLayout` 提供）。

## 路由 meta 示例

```ts
const LIST_PAGE_PATHS = new Set(['/algorithm-exec/log', '/your/module/list'])

meta: {
  title: '执行日志',
  layout: 'list',
}
```

## 列定义来源

1. 实体 / VO 字段中选取**业务可见列**（编码、名称、状态、类型等）
2. **默认不生成**主键 ID 列（`xxxId`）；用户特别声明时再添加
3. 中文标题：优先 `@Excel(name)`，否则注释或用户指定
4. 审计字段（`createBy`、`createTime`、`updateBy`、`updateTime`）可按项目习惯保留，非必须全部展示
5. **超过 10 个属性列**时仍可在 `columns.ts` 中全量定义，但须依赖 `demo-list-panel__scroll-x` 横向滚动查看超出列；优先把高频字段放在数组前部

```ts
// 默认：无 itemId 列
export const BIZ_ITEM_COLUMNS = [
  { prop: 'itemCode', label: '物料编码' },
  { prop: 'itemName', label: '物料名称' },
  // ...
]
// rowKey 仍为 'itemId'，供编辑/删除定位
```

## 样式类说明

| 类名                             | 作用                                                         |
|--------------------------------|------------------------------------------------------------|
| `demo-page-content--list`      | 主内容区零 padding                                              |
| `demo-list-panel--flush`       | 单列表贴边铺满                                                    |
| `demo-list-stack`              | 多列表纵向容器，`gap: 10px`                                        |
| `demo-list-stack__pane`        | 一层，配合 `style="flex: N 1 0"` 定比例                            |
| `demo-list-panel__scroll-x`    | 表格局部横向滚动；**列数 > 10 时必用**                                   |
| `demo-table--col-fixed-30`     | 最小列宽 30px、**单元格边框**、14px 居中                                |
| `ListDataTable`                | 表格（复选框 + 列 + 操作列 + **表头排序**）                               |
| `useListSort`                  | `applySortToQuery` / `clearListSort` / `createSortHandler` |
| `ListPagination`               | 列表底部分页（5 页码滑动窗口 + 每页条数）                                    |
| `useListSelection`             | 列表多选状态                                                     |
| `demo-table__select-col`       | 复选框列宽 3rem                                                 |
| `demo-btn--batch-remove`       | 批量删除按钮样式                                                   |
| `LIST_PAGE_NUMBER_WINDOW`      | 页码按钮数量，默认 `5`                                              |
| `LIST_PAGE_SIZE_OPTIONS`       | 每页条数常量 `[10, 50, 100, 1000]`                               |
| `demo-pagination__size-select` | 每页条数下拉框                                                    |

```scss
// 单元格边框（list.scss 已内置）
.demo-table--col-fixed-30 th,
.demo-table--col-fixed-30 td {
  border: 1px solid #e5e7eb;
  font-size: 14px;
  text-align: center;
}
```

## 状态等特殊字段

```ts
if (prop === 'status') return statusLabel(row.status)
```

## 与 useCrudList 配合

每个列表层各自调用一份 `useCrudList`（或独立 composable），互不影响。

```ts
const listA = useCrudList({ listApi: listFoo, defaultQuery: { pageNum: 1, pageSize: 10 } })
// changeSort 已内置；重置时 clearListSort(query)
const listB = useCrudList({ listApi: listBar, defaultQuery: { pageNum: 1, pageSize: 10 } })
```

`deleteApi` 未传入时不渲染删除按钮；**默认不渲染详情按钮**。

## 自检

- [ ] 是否使用 `demo-list-panel__scroll-x` + `demo-table--col-fixed-30`
- [ ] 数据属性列是否 **≤ 10 列可在视口内完整看到**，超出部分能否通过**底部横向滚动条**查看
- [ ] 复选框列、操作列是否未计入 10 列上限
- [ ] 表头每列是否有 ▲▼ 排序按钮，点击是否携带 `orderByColumn` / `isAsc` 请求后端
- [ ] 「重置」是否 `clearListSort(query)`
