# 项目 Skills（Cursor 已加载）

本目录为 Cursor 识别的**项目级 Skills** 路径（`.cursor/skills/`）。内容与仓库 `cursor/skills/` 保持同步。

| Skill           | 路径                                             | 说明                                                                                          |
|-----------------|------------------------------------------------|---------------------------------------------------------------------------------------------|
| CRUD 代码生成       | [crud-codegen/SKILL.md](crud-codegen/SKILL.md) | 根据表结构/类生成后端 CRUD；若指定 `frontendPage`（菜单路由）则联动 [demo-ui](demo-ui/SKILL.md) 生成前端列表页，未指定则仅后端    |
| 前端列表页生成         | [demo-ui/SKILL.md](demo-ui/SKILL.md)           | 根据 Controller 生成 `ui/` 列表页；筛选框见 [form-inputs.md](demo-ui/references/form-inputs.md)（224×39） |
| Controller 接口测试 | [tests/SKILL.md](tests/SKILL.md)               | 扫描 Controller 全部接口，在 `test/{ControllerName}/run-tests.ps1` 生成单文件集成测试（新增→查询→修改→独立删除）         |

## 在 Cursor 中使用

- 对话中 `@crud-codegen`、`@demo-ui`、`@controller-hk-api-tests` 引用对应 Skill
- 或说明「按 crud-codegen / demo-ui / controller-hk-api-tests 生成」

## 维护说明

新增或修改 Skill 时，请同时更新 `cursor/skills/` 与 `.cursor/skills/`（或从 `cursor/skills/` 复制到本目录），以便 Cursor
能自动发现。
