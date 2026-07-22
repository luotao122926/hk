# 功能按钮与请求路径

样式类见 `ui/src/assets/styles/buttons.scss`。生成按钮前必须确认 Controller 存在对应接口。按钮层级与密度应对齐
hk-admin：主按钮明确、次按钮描边、行内操作轻量。

## 工具栏按钮

### 新增（仅 `capabilities.add === true`）

| 项    | 值                                            |
|------|----------------------------------------------|
| 显示条件 | Controller 存在 `@PostMapping` 且无子路径（根路径 POST） |
| 样式   | `demo-btn demo-btn--primary`                 |
| HTTP | `POST`                                       |
| 路径   | `{basePath}`，例：`POST /hk-system/post`        |
| Body | `@RequestBody` 实体 JSON                       |

```ts
// hk-api/hk-system/post.ts
export function addPost(data: SysPostVO) {
  return request({
    url: '/hk-system/post',
    method: 'post',
    data,
  })
}
```

```vue
<button
  v-if="capabilities.add"
  type="button"
  class="demo-btn demo-btn--primary demo-btn--sm"
  @click="onAdd"
>
  新增
</button>
```

### 导出（仅 `capabilities.export === true`）

| 项    | 值                                                   |
|------|-----------------------------------------------------|
| 显示条件 | `@PostMapping("/export")`                           |
| 样式   | `demo-btn demo-btn--outline`                        |
| HTTP | `POST`                                              |
| 路径   | `{basePath}/export`，例：`POST /hk-system/post/export` |
| 响应   | 文件流（`responseType: 'blob'`）                         |

```ts
export function exportPost(query: SysPostQuery) {
  return request({
    url: '/hk-system/post/export',
    method: 'post',
    params: query,
    responseType: 'blob',
  })
}
```

列表数据刷新由筛选区 **查询**、分页切换及增删改/导入导出成功后的 `loadList()` 完成；**不提供**
工具栏「刷新」按钮（见 [data-list.md](data-list.md)）。

### 批量删除（仅 `capabilities.remove === true`）

| 项    | 值                                                                |
|------|------------------------------------------------------------------|
| 位置   | `CrudListToolbar`「批量删除」                                          |
| 样式   | `demo-btn demo-btn--outline demo-btn--sm demo-btn--batch-remove` |
| 启用   | 至少选中一行（`selectedIds.length > 0`）                                 |
| HTTP | `DELETE`                                                         |
| 路径   | `{basePath}/{ids}`，例：`DELETE /hk-system/item/id1,id2,id3`        |

与行内删除共用 `delXxx(ids)`；选中 ID 来自表格复选框（见 [data-list.md](data-list.md)）。

## 行内操作按钮

### 编辑（仅 `capabilities.edit === true`）

| 项      | 值                                                               |
|--------|-----------------------------------------------------------------|
| 样式     | `demo-btn demo-btn--icon-action demo-btn--icon-action--primary` |
| 详情（可选） | `GET {basePath}/{id}`，例：`GET /hk-system/post/1`                 |
| 提交     | `PUT {basePath}`，例：`PUT /hk-system/post`                        |

```ts
export function getPost(postId: number) {
  return request({ url: `/hk-system/post/${postId}`, method: 'get' })
}

export function updatePost(data: SysPostVO) {
  return request({ url: '/hk-system/post', method: 'put', data })
}
```

### 删除（仅 `capabilities.remove === true`）

| 项    | 值                                                              |
|------|----------------------------------------------------------------|
| 样式   | `demo-btn demo-btn--icon-action demo-btn--icon-action--danger` |
| HTTP | `DELETE`                                                       |
| 路径   | `{basePath}/{ids}`，例：`DELETE /hk-system/post/1,2,3`            |

```ts
export function delPost(postIds: number | number[]) {
  const ids = Array.isArray(postIds) ? postIds.join(',') : postIds
  return request({ url: `/hk-system/post/${ids}`, method: 'delete' })
}
```

## 使用 CrudListToolbar

```vue
<CrudListToolbar
  :capabilities="capabilities"
  :batch-remove-disabled="batchRemoveDisabled"
  @add="openForm()"
  @export="handleExport"
  @batch-remove="onBatchDelete"
/>
```

`capabilities` 由 Controller 扫描结果填入；组件内部 `v-if` 控制按钮显隐。

## 禁止事项

- Controller 无 `POST` 根路径时，不得出现「新增」按钮或 `addXxx` 函数。
- 无 `DELETE /{ids}` 时，不得出现行内删除。
- 无 `PUT` 时，不得出现「编辑」或提交修改逻辑。
