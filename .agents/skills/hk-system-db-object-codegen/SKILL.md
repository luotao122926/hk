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

## Mandatory Page Resource SQL

Whenever the generated object includes a frontend page, route, or management screen, also create a dated, idempotent
SQL migration under `sql/`. The page is not complete until the migration defines its permission resources.

- Create or update one concrete `sys_page` row with the exact page name, route path, component, route name, order,
  visibility, status, icon, and audit fields used by the implementation.
- Create or update every concrete `sys_btn` row required by the page. Use `sys_btn.page_id` as ownership, and make
  `btn_name` exactly match the frontend `data-button-name` and normal visible command text. Exclude dialog confirm,
  cancel, close, pagination, tab, dropdown, and other structural controls.
- Create or update every concrete `sys_column` row needed by list, create, edit, and detail surfaces. Use
  `sys_column.page_id` as ownership; make `column_code` match the DTO/VO or frontend field code and set the correct
  `column_name`, `data_type`, `data_source`, `parent_id`, order, and status.
- Bind the page to its target system and menu using the active project relationship, currently
  `sys_menu_page(system_id, menu_id, page_id)`. Resolve IDs by stable business keys instead of hard-coding generated
  primary keys.
- If the request defines a new menu or menu group, also create or update the concrete `sys_menu` row and bind it to
  the target system with `sys_system_menu(system_id, menu_id)` before binding pages.
- Make the migration repeatable with `not exists`, `insert ignore`, or equivalent guarded updates. Do not create
  duplicate pages, buttons, columns, menus, or relations when it is executed more than once.
- Do not automatically grant the new resources to every role unless the request explicitly requires default grants.
  When moving an existing page between menus, migrate its existing role page/button/column context so current grants
  remain valid.
- Include the SQL file path and execution status in the final response. Generating only table DDL or only frontend
  routing does not satisfy this requirement.

## Required Output Shape

Create or update these files for a full backend object:

- `hk-system/src/main/java/com/hk/system/domain/Xxx.java`
- `hk-system/src/main/java/com/hk/system/controller/XxxController.java`
- `hk-system/src/main/java/com/hk/system/service/IXxxService.java`
- `hk-system/src/main/java/com/hk/system/service/impl/XxxServiceImpl.java`
- `hk-system/src/main/java/com/hk/system/mapper/XxxMapper.java`
- `hk-system/src/main/resources/mapper/system/XxxMapper.xml`

If the table needs migration SQL, add a dated SQL file under `sql/` rather than changing unrelated historical scripts.

If a frontend page is generated, the same dated migration must also contain the mandatory page, button, column, menu,
and system relationship SQL described above.

## Database Object DTO Rules

When generating or modifying a DTO that corresponds to a database entity, all of the following rules are mandatory:

- Extend `BaseDTO`.
- Inherit `status` and `remark` from `BaseDTO`; never redeclare either field in the DTO.
- Keep only business fields required by the DTO's API contract. Delete unused fields and do not copy the
  `BaseEntity` technical fields `createBy`, `createTime`, `updateBy`, `updateTime`, `searchValue`, or `params`.
- Do not implement `Serializable` and do not declare `serialVersionUID`; this prevents unnecessary
  `serialVersionUID` inspection warnings.
- Add a separate Chinese JavaDoc comment to every field declared directly by the DTO.

Read the `DTO` section in `references/system-chain-patterns.md` for the corresponding implementation pattern.

## Guardrails

- Preserve existing package conventions: `com.hk.system.domain`, `controller`, `service`, `service.impl`, `mapper`.
- Use MyBatis-Plus inheritance consistently: entity plus `BaseMapper`, service plus `IService`, implementation plus `ServiceImpl`.
- For multi-row create, copy, migration, or synchronization flows, batch-query source rows, collect entity rows before
  persistence, and use one mapper batch insert per entity type. Never call a mapper or repository query, insert, update,
  or delete method from a collection loop.
- When copied tree rows use database-generated IDs, batch-insert all rows with temporary root parent IDs, let MyBatis
  populate generated IDs, rebuild parent IDs in memory, and batch-update the parent relationships. Build dependent
  relation rows only after generated IDs are available, then batch-insert those relations. Keep the whole operation in
  one rollback transaction.
- Use Chinese JavaDoc on classes, methods, fields, and interface methods.
- Follow all mandatory database-object DTO rules above whenever a DTO is in scope.
- Use `BaseController`, `AjaxResult`, `TableDataInfo`, `@Log`, `BusinessType`, `SecurityUtils`, and `@Validated @RequestBody` in controllers.
- Use mapper XML for list queries, unique checks, and custom selects; use MyBatis-Plus built-ins for simple `getById`, `save`, `updateById`, and batch delete when that matches the local examples.
- Do not introduce DTO/VO/Convert dependencies unless the surrounding object family already uses them or the user explicitly requests them.
- Do not silently use MySQL-specific SQL when the user requested cross-database compatibility; otherwise match the current `hk-system` mapper style.
- Before finishing a generated page, confirm the migration contains explicit `sys_page`, `sys_btn`, and `sys_column`
  SQL. If a menu was introduced, also confirm `sys_menu` and `sys_system_menu` SQL are present.
- Confirm every `sys_btn.btn_name` matches a frontend `data-button-name`, and every `sys_column.column_code` matches an
  actual page DTO/VO or frontend field code.
