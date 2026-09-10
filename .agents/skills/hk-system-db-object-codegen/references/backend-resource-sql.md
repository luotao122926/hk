# 页面资源 SQL 规范

当生成对象同时包含前端页面、路由或管理界面时，必须新增带日期且可重复执行的 SQL 迁移；只有表 DDL 不需要虚构页面资源。

- `sys_page` 只创建或更新一条真实页面资源，填写名称、路由、组件、路由名、排序、可见性、状态、图标和审计字段。
- 页面实际展示的业务按钮逐项写入 `sys_btn`，通过 `page_id` 关联；`btn_name` 必须与前端 `data-button-name`
  和可见文本完全一致。弹窗确认、取消、关闭、分页、下拉、标签等结构控件不登记。
- 页面列表、创建、编辑和详情使用的字段逐项写入 `sys_column`，通过 `page_id` 关联；`column_code` 必须匹配 DTO、VO
  或前端字段代码，并填写名称、数据类型、数据源、父级、排序和状态。
- 页面通过 `sys_menu_page(menu_id, page_id)` 绑定菜单，再通过 `sys_system_menu(system_id, menu_id)` 绑定系统。系统、菜单和页面
  ID 通过稳定业务键解析，不硬编码生成 ID。
- 新菜单或菜单组必须同时维护 `sys_menu` 和 `sys_system_menu`，再建立页面关系。
- SQL 必须使用 `not exists`、`insert ignore` 或等价保护，使脚本重复执行不产生重复资源和关系；不得默认给所有角色授权。
- 页面迁移时保留既有 `sys_role_page`、`sys_role_btn`、`sys_role_column` 权限上下文；旧关系表只允许出现在明确的兼容清理迁移中。
