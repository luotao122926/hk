# 列表筛选输入框规范

样式实现见 `ui/src/assets/styles/list.scss`（`.demo-list-filter-field`）与 `ui/src/assets/styles/forms.scss`（基础
`demo-input` / `demo-select`）。

**参照页面**：执行日志 `/algorithm-exec/log` → 工具栏筛选区；风格对齐 hk-admin 的紧凑后台筛选栏。

## 尺寸与外观（必做）

| 项        | 值                                     | 说明                                                  |
|----------|---------------------------------------|-----------------------------------------------------|
| **外框**   | 以 `ui` 当前公共样式为准（默认约 **224px × 32px**） | 使用 `demo-list-filter-field`，不要在业务页单独写死尺寸            |
| **圆角**   | 跟随公共变量（当前为轻量后台圆角）                     | 使用 `ui/src/assets/styles/_variables.scss`           |
| **边框**   | **1px**                               | `border: 1px solid #d1d5db`（`$demo-color-gray-300`） |
| **文字区域** | 以当前公共类为准                              | 追求 hk-admin 式紧凑和整齐，而不是逐页手调                          |
| **背景**   | 白色                                    | `#ffffff`                                           |
| **文字色**  | 主文字                                   | `#333333`                                           |
| **占位符**  | 辅助色                                   | `#999999`                                           |

列表筛选 **`<select>`** 须使用 `ListFilterSelect`（`ui/src/components/crud/ListFilterSelect.vue`）：

| 项        | 说明                                                                 |
|----------|--------------------------------------------------------------------|
| **默认文案** | `placeholder` 为「**全部** + 字段名」，如 `全部状态`、`全部算法类型`、`全部物料类型`、`是否同质并行机` |
| **未选样式** | 值为空时文字色 `#999999`，与输入框 `placeholder` 一致                            |
| **选项**   | `options: { label, value }[]`；首项「全部」由组件内置，勿重复添加                    |

尺寸、内边距、焦点态统一从公共类继承，业务页不要重新计算。

## 类名（生成代码时使用）

列表工具栏内的 **`<input>`**、**`<select>`** 统一增加：

```html
class="demo-input demo-list-filter-field"
<!-- 或 -->
class="demo-select demo-list-filter-field"
```

| 类名                           | 作用                                 |
|------------------------------|------------------------------------|
| `demo-input` / `demo-select` | 基础字体、focus、disabled（`forms.scss`）  |
| `demo-list-filter-field`     | **224×39** 外框、8px 圆角、1px 边框、文字区内边距 |

**禁止**在列表筛选区绕开公共类自己写输入框尺寸；新生成页面一律 `demo-list-filter-field`。

## 布局

- 多个筛选控件放在 `demo-list-panel__toolbar-filters` 内
- 同一行：优先紧凑排列，贴近 hk-admin 常见后台筛选栏
- 每个控件使用公共类宽度与 flex 约束，避免被压缩

## Vue 模板示例（执行日志）

```vue
<div class="demo-list-panel__toolbar-filters">
  <ListFilterSelect
    v-model="query.status"
    placeholder="全部状态"
    :options="taskStatusOptions"
  />
  <ListFilterSelect
    v-model="query.type"
    placeholder="全部算法类型"
    :options="packageTypeOptions"
  />
  <button type="button" class="demo-btn demo-btn--muted demo-btn--sm" @click="onSearch">查询</button>
  <button type="button" class="demo-btn demo-btn--outline demo-btn--sm" @click="onResetQuery">重置</button>
</div>
```

文本筛选示例：

```vue
<input
  v-model="query.itemCode"
  class="demo-input demo-list-filter-field"
  placeholder="物料编码"
/>
```

## SCSS 参考（已内置，勿在业务页重复写）

```scss
.demo-list-filter-field {
  box-sizing: border-box;
  width: 224px;
  height: 32px;
  flex: 0 0 224px;
  padding: 5px 11px;
  font-size: 14px;
  line-height: 20px;
  border: 1px solid $demo-color-gray-300;
  border-radius: $demo-radius-md;
  background-color: $demo-color-white;
}
```

## 与 data-list 的关系

- 列表页工具栏筛选控件遵循本文档
- 表格、分页见 [data-list.md](data-list.md)
- 弹窗表单（新增/编辑）可使用 `demo-input` / `demo-select` 全宽布局，**不强制** 224×39，除非产品要求与筛选区一致

## 自检

- [ ] 是否复用 `demo-list-filter-field`，且观感与 hk-admin 筛选栏一致
- [ ] 是否没有在业务页重写尺寸、圆角、焦点态
- [ ] 是否使用 `demo-list-filter-field`
- [ ] 下拉筛选是否使用 `ListFilterSelect`，且 `placeholder` 为「全部XXX」
- [ ] 未选择时下拉文字是否为 `#999999` 辅助色
