# 居中错误提示框

实现见 `ui/src/components/feedback/ErrorAlertDialog.vue`、`GlobalErrorAlert.vue`，逻辑见 `composables/useErrorAlert.ts`
，HTTP 统一拦截见 `utils/request.ts`。

## 使用场景

- 后端返回 `code !== 200` 或抛出异常时提示用户
- 替代 `window.alert` 展示接口错误与成功/普通提示

**与确认弹框区别**：仅**确定**按钮，无取消；**3 秒**未点击自动关闭。

## 规范（与确认弹框一致）

| 项        | 值                                                               |
|----------|-----------------------------------------------------------------|
| **尺寸**   | **420px** 宽，`min-height: 200px`（`AppModal` `variant="confirm"`） |
| **位置**   | 视口居中（列表页与其它页面相同，遮罩盖住主内容区）                                       |
| **标题**   | 默认「错误」                                                          |
| **正文**   | 后端 `msg` 或异常信息，居中换行                                             |
| **确定按钮** | `#2787f5`，类名 `demo-btn--confirm-primary`                        |
| **自动关闭** | 展示后 **3000ms** 未点确定则关闭；点确定立即关闭并重置计时                             |

## 全局接入（已内置）

`MainLayout.vue` 挂载 `<GlobalErrorAlert />`。`utils/request.ts` 响应拦截器在失败时调用：

```ts
import { showErrorAlert } from '@/composables/useErrorAlert'
import { extractHttpErrorMessage } from '@/utils/httpError'

// code !== 200 → showErrorAlert(data.msg)
// axios 异常 → showErrorAlert(extractHttpErrorMessage(error))
```

生成列表页时**无需**每页单独挂错误框；保证 API 走 `@/utils/request` 即可。

## 手动调用

```ts
import { showErrorAlert } from '@/composables/useErrorAlert'

showErrorAlert('导入失败：文件格式不正确')
showErrorAlert('无权限', { title: '错误' })

// 成功、导入完成等（标题默认「提示」）
import { showInfoAlert } from '@/composables/useErrorAlert'

showInfoAlert('导入完成')
showInfoAlert(res.msg || '操作成功')
```

## 组件（一般不必在业务页引用）

```vue
<!-- 仅特殊场景自建状态时使用；常规用 showErrorAlert -->
<ErrorAlertDialog
  v-model:visible="errorVisible"
  message="操作失败"
  @confirm="errorVisible = false"
/>
```

| 组件 / API                          | 说明               |
|-----------------------------------|------------------|
| `showErrorAlert(msg, { title? })` | 错误提示，标题默认「错误」    |
| `showInfoAlert(msg, { title? })`  | 普通/成功提示，标题默认「提示」 |
| `closeErrorAlert()`               | 立即关闭             |
| `ErrorAlertDialog`                | 单页内可控实例          |
| `GlobalErrorAlert`                | 全局单例，挂布局根节点      |

## 禁止

- 不要用 `window.alert`：错误用 `showErrorAlert`，成功/普通提示用 `showInfoAlert`
- 不要复制一套错误弹框样式，复用 `modal.scss`

## 与 confirm-dialog 对照

|      | 确认弹框 `ConfirmDialog` | 错误提示 `ErrorAlertDialog` |
|------|----------------------|-------------------------|
| 按钮   | 取消 + 确定              | 仅确定                     |
| 自动关闭 | 无                    | 3 秒                     |
| 典型场景 | 删除确认                 | 接口/业务错误                 |
