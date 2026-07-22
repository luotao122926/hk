# 居中提示弹框（确认 / 取消）

实现见 `ui/src/components/feedback/AppModal.vue`、`ConfirmDialog.vue`，样式见 `ui/src/assets/styles/modal.scss`。

## 使用场景

- 删除、危险操作二次确认
- 替代 `window.confirm`

**表单编辑弹框**使用 `AppModal` + `variant="form"`（宽 640px），与确认弹框区分。

## 确认弹框规范

| 项        | 值                                                                       |
|----------|-------------------------------------------------------------------------|
| **尺寸**   | 固定 **420px** 宽，`min-height: 200px`（约 **420:200** 比例）；`max-width: 92vw`  |
| **位置**   | 视口居中，半透明遮罩 `rgb(15 23 42 / 45%)`                                        |
| **标题**   | 默认「提示」，可自定义                                                             |
| **正文**   | 居中，支持换行                                                                 |
| **确定按钮** | 背景 **#2787f5**（`$demo-color-primary`），白字，类名 `demo-btn--confirm-primary` |
| **取消按钮** | **无背景色**，透明底，类名 `demo-btn--confirm-cancel`                              |
| **圆角**   | 弹框 8px（`$demo-radius-md`）                                               |

## 生成代码（推荐）

```vue
<script setup lang="ts">
import ConfirmDialog from '@/components/feedback/ConfirmDialog.vue'
import { ref } from 'vue'

const confirmVisible = ref(false)
const confirmMessage = ref('')
let pendingAction: (() => void) | null = null

function askConfirm(message: string, action: () => void) {
  confirmMessage.value = message
  pendingAction = action
  confirmVisible.value = true
}

function onConfirm() {
  pendingAction?.()
  confirmVisible.value = false
  pendingAction = null
}

function onCancel() {
  confirmVisible.value = false
  pendingAction = null
}
</script>

<template>
  <ConfirmDialog
    v-model:visible="confirmVisible"
    :message="confirmMessage"
    @confirm="onConfirm"
    @cancel="onCancel"
  />
</template>
```

### Props（ConfirmDialog）

| Prop              | 说明     | 默认      |
|-------------------|--------|---------|
| `v-model:visible` | 是否显示   | `false` |
| `title`           | 标题     | `提示`    |
| `message`         | 正文（必填） | —       |
| `confirmText`     | 确定文案   | `确定`    |
| `cancelText`      | 取消文案   | `取消`    |
| `loading`         | 确定按钮禁用 | `false` |

### Events

| 事件        | 说明                   |
|-----------|----------------------|
| `confirm` | 点击确定（由页面内执行删除/提交后关闭） |
| `cancel`  | 点击取消或遮罩关闭            |

## 删除确认示例（物料页）

提示语保持业务原文，例如：

```vue
<ConfirmDialog
  v-model:visible="deleteDialogVisible"
  :message="deleteTarget ? `确定删除物料「${deleteTarget.itemName}」吗？` : ''"
  :loading="deleteLoading"
  @confirm="confirmDelete"
  @cancel="cancelDelete"
/>
```

## AppModal（底层壳）

| variant   | 宽度               | 用途              |
|-----------|------------------|-----------------|
| `confirm` | 420px            | `ConfirmDialog` |
| `form`    | min(640px, 92vw) | 新增/编辑表单         |

```vue
<AppModal title="编辑物料" variant="form" @close="onClose">
  <!-- 表单字段 -->
  <template #footer>
    <button class="demo-btn demo-btn--outline" @click="onClose">取消</button>
    <button class="demo-btn demo-btn--primary" @click="onSave">保存</button>
  </template>
</AppModal>
```

## 禁止

- 不要在新页面使用 `window.confirm` / `window.alert` 做删除确认（导入结果等可暂用 alert，后续可换 Toast）
- 不要在业务目录复制一份弹框 SCSS，统一用 `modal.scss`
