---
name: hk-system-db-object-codegen
description: Generate hk-system backend database-object code from table DDL, schema notes, or a requested domain object. Use when Codex must create a complete hk-system chain in the existing project style: entity/domain object, Controller, Service, ServiceImpl, Mapper, and MyBatis mapper XML under hk-system, including list/detail/add/edit/delete endpoints, uniqueness checks, BaseMapper/IService/ServiceImpl conventions, and Chinese JavaDoc.
---

# HK System Database Object Codegen

## Overview

Generate a complete `hk-system` database-object backend chain that matches the local system module style, not a generic CRUD template.

Always read `references/system-chain-patterns.md` before creating or modifying files. Also follow the project Java documentation rules when generating Java code.

## Workflow

1. Inspect nearby `hk-system` examples before editing:
   - Entity: `Config`, `Post`, or the closest existing object.
   - Controller: matching `XxxController`.
   - Service and implementation: `IXxxService`, `XxxServiceImpl`.
   - Mapper and XML: `XxxMapper`, `mapper/system/XxxMapper.xml`.
2. Derive names from the table or requested object:
   - Table `sys_demo_item` -> entity `DemoItem`.
   - Primary key `demo_item_id` -> Java field `demoItemId`.
   - Request path usually drops the `Sys` prefix and uses a lower-camel segment, such as `/demoItem`.
3. Generate exactly the requested chain unless the user asks for DTO, VO, Convert, Excel import/export, tests, or frontend.
4. Keep changes scoped to `hk-system` and required SQL scripts; do not refactor unrelated mappers or services.
5. Run the narrowest compile check available after code generation, normally `mvn -pl hk-system -DskipTests compile` or a narrower reactor command if dependencies need rebuilding.

## Required Output Shape

Create or update these files for a full backend object:

- `hk-system/src/main/java/com/hk/system/domain/Xxx.java`
- `hk-system/src/main/java/com/hk/system/controller/XxxController.java`
- `hk-system/src/main/java/com/hk/system/service/IXxxService.java`
- `hk-system/src/main/java/com/hk/system/service/impl/XxxServiceImpl.java`
- `hk-system/src/main/java/com/hk/system/mapper/XxxMapper.java`
- `hk-system/src/main/resources/mapper/system/XxxMapper.xml`

If the table needs migration SQL, add a dated SQL file under `sql/` rather than changing unrelated historical scripts.

## Guardrails

- Preserve existing package conventions: `com.hk.system.domain`, `controller`, `service`, `service.impl`, `mapper`.
- Use MyBatis-Plus inheritance consistently: entity plus `BaseMapper`, service plus `IService`, implementation plus `ServiceImpl`.
- Use Chinese JavaDoc on classes, methods, fields, and interface methods.
- When a DTO is explicitly requested for a database object, generate a plain request class without `BaseDTO`,
  `Serializable`, or `serialVersionUID`. Do not copy technical fields inherited from `BaseEntity`, including
  `createBy`, `createTime`, `updateBy`, `updateTime`, `searchValue`, and `params`. Keep an editable field such as
  `remark` only when the API actually accepts it, and add separate Chinese JavaDoc to every retained field.
- Use `BaseController`, `AjaxResult`, `TableDataInfo`, `@Log`, `BusinessType`, `SecurityUtils`, and `@Validated @RequestBody` in controllers.
- Use mapper XML for list queries, unique checks, and custom selects; use MyBatis-Plus built-ins for simple `getById`, `save`, `updateById`, and batch delete when that matches the local examples.
- Do not introduce DTO/VO/Convert dependencies unless the surrounding object family already uses them or the user explicitly requests them.
- Do not silently use MySQL-specific SQL when the user requested cross-database compatibility; otherwise match the current `hk-system` mapper style.
