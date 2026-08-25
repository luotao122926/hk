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
- Bind the page to its target menu using `sys_menu_page(menu_id, page_id)`, and bind that menu to the target system
  separately through `sys_system_menu(system_id, menu_id)`. Resolve IDs by stable business keys instead of hard-coding
  generated primary keys.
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

## Module Boundary Rules

- 数据库实体必须创建在拥有该表持久化职责的业务模块中。`hk-system` 表实体放在
  `hk-system/src/main/java/com/hk/system/domain`；其他业务表实体放在对应业务模块的 `domain` 包。
  禁止为了复用而把带 `@TableName`、`@TableId` 或其他持久化映射的实体放入 `hk-api-*`、Feign 或公共模块。
- Convert 属于业务模块内部的模型适配层，必须与实体、Service 和 Mapper 放在同一个业务模块。禁止在
  `hk-api-*` 或 Feign 契约模块中定义、生成或扫描 MapStruct Convert。
- `hk-api-*` 只承载远程调用契约需要的 Feign 接口、DTO、VO 和必要的独立响应模型。远程接口的对象入参使用
  DTO，对象返回值使用 VO；布尔值、数值、字符串和集合等基础契约可直接返回。Feign 接口内部不得执行
  Entity、DTO、VO 转换。
- DTO 和 VO 不得引用或嵌套数据库实体。嵌套对象必须使用对应 DTO、VO 或专用契约模型，避免通过字段类型将
  持久化模型重新泄漏到 API 模块。
- 生成、迁移或审查代码时，检索 API 模块中的实体和 Convert。已被业务持久化代码使用的实体迁移到对应业务
  模块；完全无调用且不属于远程契约的 Entity、DTO、VO 或 Convert 直接删除，不得保留空壳类型。
- 公共模块不得为了使用某个业务实体而反向依赖业务模块。缓存、日志等公共能力应使用泛型、DTO 或自身定义的
  中立模型，由业务模块在边界处完成适配。

## Guardrails

- Preserve existing package conventions: `com.hk.system.domain`, `controller`, `service`, `service.impl`, `mapper`.
- 除 `BatchMapper` 基础接口自身外，项目中所有 MyBatis Mapper 必须直接继承公共 `BatchMapper<T>`，禁止直接继承
  `BaseMapper<T>`。实体 Mapper 使用对应数据库实体作为泛型；只承载联表或聚合投影的 Mapper 使用其明确的映射
  模型作为泛型，但不得调用不具备表映射语义的继承 CRUD 方法。不得重复声明 BaseMapper 已提供的 `selectById`、`selectByIds`、
  `selectList`、`insert`、`updateById`、`deleteById`、`deleteByIds` 等等价单表 CRUD 方法。Service 和 Controller
  直接调用 MyBatis-Plus 原生方法。只有联表投影、权限过滤、树结构、唯一性校验、业务统计或其他无法等价替代
  的查询才允许保留自定义 Mapper 方法，并应使用能够表达业务含义的方法名。
- 批量新增和批量修改必须使用 `BatchMapper<T>` 的默认方法。无分批参数时每批 500 条；调用方明确传入
  `batchSize` 时按传入值切分，非正数必须拒绝。默认方法只负责内存分片，每个分片分别调用 XML 中的
  `executeBatchInsert` 或 `executeBatchUpdate`，不得在业务循环中逐条执行 Mapper CRUD。
- `executeBatchInsert` 必须是一条 `insert into ... values (...), (...)` 多值 SQL；`executeBatchUpdate` 必须是
  一条 `update ... set column = case primary_key ... end where primary_key in (...)` SQL。禁止用分号拼接多条 SQL，
  禁止将 MyBatis/JDBC `ExecutorType.BATCH` 误当成单条多值 SQL。
- Mapper XML 的实体 `resultMap` 下方必须集中定义：完整基础字段 SQL、VO `resultMap`、VO 查询 SQL、
  `batchInsertColumns`、`batchInsertValues` 和 `batchUpdateSet`。全字段实体查询必须通过 `<include>` 复用基础
  字段 SQL；VO 查询必须通过对应 VO SQL 复用字段定义，不得散落复制字段列表。没有对应 VO 的纯关系实体
  不得虚构 VO，可省略 VO 映射和 VO SQL。
- XML 批量映射方法固定命名为 `executeBatchInsert` 和 `executeBatchUpdate`，仅供 `BatchMapper<T>` 默认方法
  分批转发；业务代码固定调用 `batchInsert(entities[, batchSize])` 或 `batchUpdate(entities[, batchSize])`。
- Use MyBatis-Plus inheritance consistently: Mapper plus `BatchMapper`, service plus `IService`, implementation plus
  the common `BatchServiceImpl`. Every database Service must inherit `BatchServiceImpl<M, T>` so `saveBatch` and
  `updateBatchById` delegate to `BatchMapper.batchInsert` and `BatchMapper.batchUpdate`; do not directly inherit
  MyBatis-Plus `ServiceImpl` in a database Service.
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
- 所有列表接口必须采用以下两种实现之一：使用 MyBatis-Plus `Wrapper` 在 Java 中构造完整查询，或者使用 Mapper XML 根据入参 DTO/查询对象的全部可查询字段动态拼接条件。不得只处理部分入参字段，导致调用方传入的有效查询条件被静默忽略。
- 每个列表接口只能接收一个实体对象或 DTO 查询对象，不得在对象参数之外再声明 `systemId`、`menuId`、关键字、状态、分页等独立查询参数。关联条件必须定义在该查询对象中，并在转换后写入实体查询上下文或直接用于 MyBatis-Plus Wrapper；分页参数统一由公共分页上下文解析，不进入 Controller 方法签名。
- 所有页面列表 `/list` 必须在执行 Mapper 查询前调用 `startPage()`，并通过 `getDataTable(sourceList, voList)` 返回 `rows/total`。禁止先查询全量数据，再由 Controller、Service 或前端使用 `subList`、`slice` 等方式进行内存分页；树形下拉等确需全量结构的数据必须使用独立的树查询接口。
- DTO 已定义的关联查询字段必须由 Mapper XML 或 Wrapper 直接读取，不得转换为实体后再写入 `BaseEntity.params`。`params` 仅允许承载无法进入稳定查询契约的框架内部上下文，不得重复存放 `systemId`、`menuId` 等已有 DTO 字段，也不得保留已失效的数据权限占位参数。
- XML 列表查询必须逐项核对 Controller 入参 DTO、Convert 后实体和 Mapper 参数。除分页、排序、运行时对象、树子节点、计算属性、敏感字段及明确不参与检索的字段外，每个可查询字段都必须有对应的 `<if>` 条件；主键使用精确匹配，名称和描述类文本通常使用模糊匹配，枚举、状态、布尔值、外键和时间值使用精确匹配。
- XML 中名称包含 `List` 的列表查询不得写死默认 `order by`。排序统一由调用方或公共分页排序上下文传入；
  路由树、下拉选项和其他非 List 业务查询确实依赖稳定顺序时，可以保留明确的业务排序。
- 列表查询返回字段不得因查询改造而减少。使用 XML 时必须保留完整 `resultMap` 和基础查询列，覆盖实体数据库字段及接口依赖的关联字段；使用 MyBatis-Plus 时不得以只查询部分列的 `select(...)` 替代原有完整对象返回，除非接口契约明确要求投影 VO。
- 修改实体、DTO、数据库字段或列表接口时，必须同步检查对应 XML/Wrapper 的查询条件和返回字段，禁止出现“字段已支持提交但列表查询不生效”或“改造后返回字段缺失”。
- Do not introduce DTO/VO/Convert dependencies unless the surrounding object family already uses them or the user explicitly requests them.
- Confirm every database entity and Convert is located in its owning business module, and confirm no `hk-api-*` module
  contains persistence entities or Convert definitions.
- Confirm Feign object parameters use DTOs, object responses use VOs or dedicated response models, and nested DTO/VO
  fields do not expose database entities.
- Do not silently use MySQL-specific SQL when the user requested cross-database compatibility; otherwise match the current `hk-system` mapper style.
- Before finishing a generated page, confirm the migration contains explicit `sys_page`, `sys_btn`, and `sys_column`
  SQL. If a menu was introduced, also confirm `sys_menu` and `sys_system_menu` SQL are present.
- Confirm every `sys_btn.btn_name` matches a frontend `data-button-name`, and every `sys_column.column_code` matches an
  actual page DTO/VO or frontend field code.
- Confirm every list endpoint either uses a complete MyBatis-Plus Wrapper or has XML conditions for all queryable request fields, and confirm its selected columns are no fewer than before the change.
- Confirm every list endpoint has exactly one entity/DTO query argument and no additional standalone query arguments.
