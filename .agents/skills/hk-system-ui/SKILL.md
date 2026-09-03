---
name: hk-system-ui
description: 按 HK 管理控制台约定生成或改造 Vue 3 系统管理页面，统一页面结构、权限资源、列表分页、表单控件、平台嵌入和视觉交互规范。
---

# HK 系统管理前端

本 skill 仅负责前端页面生成与改造。规范以本目录 `references/` 中的中文文档为唯一依据，不读取项目已生成页面、README、源码路径或构建产物来推导规则。

## 规范引用

根据当前任务按主题读取对应文件，避免加载无关规则：

- 页面视觉、布局和可访问性：阅读 [frontend-product-baseline.md](references/frontend-product-baseline.md)。
- 共享组件、指令和组合式函数边界：阅读 [frontend-component-contracts.md](references/frontend-component-contracts.md)。
- 权限元数据、按钮列资源和迁移关系：阅读 [frontend-permissions.md](references/frontend-permissions.md)。
- 列表、表格、分页、排序和文本截断：阅读 [frontend-list-table.md](references/frontend-list-table.md)。
- 表单、日期、下拉、布尔控件和对话框：阅读 [frontend-form-controls.md](references/frontend-form-controls.md)。
- 平台嵌入、路由、历史标签和全局页面身份：阅读 [frontend-platform.md](references/frontend-platform.md)。
- 交付前完整检查：阅读 [frontend-validation.md](references/frontend-validation.md)。

## 页面生成流程

1. 先确认页面属于系统管理或被系统平台嵌入的业务页面，识别列表、详情、创建、编辑、删除、导出等真实业务动作。
2. 按任务主题读取引用文件，确认宿主已有的共享组件、指令、组合式函数和 API 契约；缺失实现记录为共享能力缺口。
3. 使用 `<script setup lang="ts">` 组织页面，把请求状态和变更操作放入聚焦的组合式函数，页面保持布局组合职责。
4. 使用统一外壳、工具栏、结果面板和分页器。筛选项来自权限过滤后的列元数据，列表查询使用现有 GET `/list` 契约并在数据库阶段分页。
5. 为页面实际业务资源生成带日期、可重复执行的 SQL，按权限文档绑定全局页面、菜单、按钮和列资源；不要默认授予角色。
6. 完成 [frontend-validation.md](references/frontend-validation.md) 的逐项检查，并在交付说明中给出迁移文件路径和执行状态。

## 范围边界

- 不修改后端实体、DTO、Mapper 或 Service 生成规范；后端任务应使用 `hk-system-db-object-codegen`。
- 不把页面局部实现当作共享组件的替代品，不复制第二套系统外壳或权限模型。
- 不因页面视觉调整改变后端请求字段、分页排序参数、DTO/VO 语义或资源名称。

## 历史标签视觉

- 系统平台与业务平台统一使用公共 `HistoryTabs` 组件。标签采用紧凑矩形样式：未选中为浅灰边框和浅灰底色，当前页为浅色强调底色与强调文字；高度稳定，关闭按钮与标签垂直对齐，不使用大圆角或渐变装饰。
- 分页选项统一使用 `SystemPagedSelectField`（基于 `SystemSelectField` 的公共分页组件）：首次只请求第一页，滚动到选项面板底部再触发下一页加载；通过 `has-more`、`loading-more` 和 `load-more` 管理追加状态，禁止在页面初始化时循环请求全部选项。选项接口的页码作为独立参数传递，不得混入业务查询条件。
- 首页按钮使用固定尺寸并保持图标居中，首个历史标签与后续标签保持一致的左侧间距。
- 点击首页按钮只跳转到当前平台配置的默认首页，不清理或关闭已有历史标签；切换系统时才按平台规则清理标签。
- 历史标签只在当前页面生命周期内保留；浏览器刷新或重新登录后必须从空标签开始，不恢复上一次会话的 Tab。
