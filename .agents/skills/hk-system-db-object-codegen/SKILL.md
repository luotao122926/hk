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
   - Entity: `SysConfig`, `SysPost`, or the closest existing object.
   - Controller: matching `SysXxxController`.
   - Service and implementation: `ISysXxxService`, `SysXxxServiceImpl`.
   - Mapper and XML: `SysXxxMapper`, `mapper/system/SysXxxMapper.xml`.
2. Derive names from the table or requested object:
   - Table `sys_demo_item` -> entity `SysDemoItem`.
   - Primary key `demo_item_id` -> Java field `demoItemId`.
   - Request path usually drops the `Sys` prefix and uses a lower-camel segment, such as `/demoItem`.
3. Generate exactly the requested chain unless the user asks for DTO, VO, Convert, Excel import/export, tests, or frontend.
4. Keep changes scoped to `hk-system` and required SQL scripts; do not refactor unrelated mappers or services.
5. Run the narrowest compile check available after code generation, normally `mvn -pl hk-system -DskipTests compile` or a narrower reactor command if dependencies need rebuilding.

## Required Output Shape

Create or update these files for a full backend object:

- `hk-system/src/main/java/com/hk/system/domain/SysXxx.java`
- `hk-system/src/main/java/com/hk/system/controller/SysXxxController.java`
- `hk-system/src/main/java/com/hk/system/service/ISysXxxService.java`
- `hk-system/src/main/java/com/hk/system/service/impl/SysXxxServiceImpl.java`
- `hk-system/src/main/java/com/hk/system/mapper/SysXxxMapper.java`
- `hk-system/src/main/resources/mapper/system/SysXxxMapper.xml`

If the table needs migration SQL, add a dated SQL file under `sql/` rather than changing unrelated historical scripts.

## Guardrails

- Preserve existing package conventions: `com.hk.system.domain`, `controller`, `service`, `service.impl`, `mapper`.
- Use MyBatis-Plus inheritance consistently: entity plus `BaseMapper`, service plus `IService`, implementation plus `ServiceImpl`.
- Use Chinese JavaDoc on classes, methods, fields, and interface methods.
- Use `BaseController`, `AjaxResult`, `TableDataInfo`, `@Log`, `BusinessType`, `SecurityUtils`, and `@Validated @RequestBody` in controllers.
- Use mapper XML for list queries, unique checks, and custom selects; use MyBatis-Plus built-ins for simple `getById`, `save`, `updateById`, and batch delete when that matches the local examples.
- Do not introduce DTO/VO/Convert dependencies unless the surrounding object family already uses them or the user explicitly requests them.
- Do not silently use MySQL-specific SQL when the user requested cross-database compatibility; otherwise match the current `hk-system` mapper style.
