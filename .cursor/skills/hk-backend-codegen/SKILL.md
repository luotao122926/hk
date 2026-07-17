---
name: hk-backend-codegen
description: 项目内后端代码生成规范，适用于 hk 项目的系统类 CRUD、角色关联表、Mapper XML 和 SQL 脚本生成。
disable-model-invocation: true
---

# HK Backend Codegen

用于当前仓库的后端代码生成与改造，优先遵循现有 `sys_dept`、`sys_role`、`sys_user` 的代码风格。

## 分层规范

- 主业务实体放在 `hk-api/hk-api-system/src/main/java/com/hk/system/api/domain`
- Controller、Service、ServiceImpl、Mapper 放在 `hk-system/src/main/java/com/hk/system`
- Mapper XML 放在 `hk-system/src/main/resources/mapper/system`
- 角色、部门、系统这类关联实体放在 `hk-system/src/main/java/com/hk/system/domain`

## 实体规范

- 主业务实体参考 `SysDept`
- 主业务实体继承 `BaseEntity`
- 关联实体不继承基类，只保留关联字段
- 使用 Lombok `@Getter`、`@Setter`
- 保留项目当前 `ToStringBuilder` 风格

## Controller 规范

- 参考 `SysDeptController`、`SysRoleController`
- 默认提供 `list`、`export`、`getInfo`、`add`、`edit`、`remove`、`optionselect`
- 权限前缀统一使用 `system:模块:动作`

## Service 规范

- 注入统一使用 `@Resource`
- 删除前优先校验是否存在被引用关系
- 角色关联资源时，要在角色新增、修改、删除时同步维护中间表

## Mapper / XML 规范

- XML 中 `namespace` 必须是 Mapper 接口全限定名
- XML 中 `parameterType`、`resultMap type` 必须写完整类路径
- 批量插入关联表使用 `<foreach collection="list">`
- 更新时间统一使用 `sysdate()`

## SQL 规范

- 使用 MySQL 语法
- 表和字段注释必须补齐
- 主键优先使用 `bigint(20)` + `auto_increment`
- 关联表使用联合主键
- 初始化脚本放在 `sql/` 目录
- 如果业务仅要求启停状态，只保留 `status`，不要生成 `del_flag`

## 角色关联规则

- 例如 `sys_role_system`
- 在 `SysRole` 中增加对应的 `xxxIds`
- 在 `SysRoleServiceImpl.selectRoleById()` 中回填 `xxxIds`
- 在 `insertRole()`、`updateRole()`、`deleteRoleById()`、`deleteRoleByIds()` 中同步维护中间表
- 在 `SysRoleController` 中补充已选资源查询接口
