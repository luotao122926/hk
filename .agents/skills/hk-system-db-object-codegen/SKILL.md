---
name: hk-system-db-object-codegen
description: 根据数据库表或领域对象，按 HK 后端约定生成或改造实体、DTO、VO、Controller、Service、Mapper、MyBatis XML 及必要的资源 SQL。
---

# HK 系统数据库对象生成

本 skill 仅负责后端数据库对象链路和相关资源 SQL。所有规则均位于本目录 `references/` 的中文文档中，不以项目生成源码、README 或其他构建产物作为规范来源。

## 规范引用

按当前任务读取对应后端规则：

- 实体、DTO、VO 和转换边界：阅读 [backend-entity-dto.md](references/backend-entity-dto.md)。
- 交付文件结构、命名和生成顺序：阅读 [backend-generation-layout.md](references/backend-generation-layout.md)。
- Controller、Service 接口和实现：阅读 [backend-controller-service.md](references/backend-controller-service.md)。
- Mapper、XML、列表查询和安全 SQL：阅读 [backend-mapper-xml.md](references/backend-mapper-xml.md)。
- 批量新增、批量修改和树形复制：阅读 [backend-batch-rules.md](references/backend-batch-rules.md)。
- 业务模块、API/Feign 和远程契约边界：阅读 [backend-module-boundaries.md](references/backend-module-boundaries.md)。
- 页面、按钮、列、菜单资源迁移：阅读 [backend-resource-sql.md](references/backend-resource-sql.md)。
- 交付前完整检查：阅读 [backend-validation.md](references/backend-validation.md)。

## 生成流程

1. 从 DDL 或明确的领域对象确认表名、主键、字段类型、唯一约束、关联关系和是否需要页面或远程契约。
   关联其他业务表时，强制按实体规范检查并补齐来源表的 ID、业务编码、名称冗余字段及必要持久化映射，不在基类添加自动回填处理。
2. 确认持久化职责所属业务模块，并先检索同领域已有 Mapper/XML、Service、Controller 和 Feign 契约；已有职责类可以自然承接时，直接扩展原类，再按实体、DTO/VO、Mapper/XML、Service、Controller 的依赖顺序生成或迁移代码。
3. 对象查询使用 POST JSON，Controller/Feign 用 `@RequestBody` 承接，禁止 GET 对象绑定。列表只接收一个实体或 DTO 查询对象；分页、排序保留 URL 参数由公共分页上下文处理，所有有效查询字段必须在 Wrapper 或 XML 中生效，不能以内存分页替代数据库分页。
4. 按批量规范处理多行新增、修改、复制和同步；公共批量接口负责分片，XML 只负责当前分片的一条多值 INSERT 或一条 CASE UPDATE。
5. SQL 统一维护在 `sql/mysql/<数据库>/<功能>/DDL.sql`、`DML.sql`：结构维护 DDL，页面资源与历史数据修正维护 DML 的带日期幂等区段；不再新增日期、升级、临时或独立业务 SQL 文件。只有表结构变更时不虚构页面资源。
6. 必须遵守 `code-documentation-rules` skill 的中文 JavaDoc 规则；业务类中的注册 Bean 不添加无意义注释。
7. 完成 [backend-validation.md](references/backend-validation.md) 的逐项检查，并说明编译或测试命令及结果。 验证结束后，按该清单删除本次生成的临时测试代码，仅保留验证结果。
8. 进行既有代码批量迁移时，先同步 Mapper、Service、ServiceImpl、Controller 和 XML 的方法签名，再处理 Convert 和 Excel
   服务，禁止只修改单层接口造成编译期或运行期类型不一致。
9. 禁止为单个查询、单个远程方法或同一领域的轻量适配创建平行薄层，例如已有 `UserMapper`、`UserService`、
   `UserController`、`RemoteUserService` 时，不再创建 `XxxOrganizationMapper` 或 `RemoteXxxOrganizationService`。
   只有职责、数据源、事务边界或独立演进需求明确不同，才允许新增独立类型。

## 模块边界

- 数据库实体、Service、Mapper 和 Convert 只能位于拥有持久化职责的业务模块。
- `api-*` 或 Feign 模块只承载接口、DTO、VO 和独立响应模型，不放持久化实体或 Convert；Feign 对象入参使用 DTO，返回使用 VO 或专用响应模型。
- DTO 从 `BaseDTO` 继承基础 `status`、`remark`，不重复声明，不实现 `Serializable`，不声明 `serialVersionUID`，并为每个直接字段添加中文 JavaDoc。
- VO 用于接口返回；关联字段使用对应 VO 或中立契约模型，不把实体泄漏到 API 边界。
- 数据库实体、DTO、VO 之间必须通过业务模块内的 Convert 显式转换。Controller 接收 DTO、返回 VO；Service 的自定义查询
  接口使用 DTO 入参和 VO 返回；Mapper 的自定义查询同样使用 DTO 入参和 VO 返回。只有继承 `IService<Xxx>`、
  `BatchMapper<Xxx>` 以及内部新增、修改、删除等持久化流程可以使用数据库实体。
- ServiceImpl 在唯一性校验、关联校验或其他需要实体属性的内部逻辑中，必须将 DTO/VO 转换为实体后再处理，不能把实体重新暴露
  到 Controller、Feign 或查询契约。Excel 导入导出服务也必须通过 Convert 在 Excel 模型、DTO/VO 与实体之间转换。
- 业务类使用注解注册 Spring Bean，依赖采用 `@Resource` 或 `@Autowired` 非 `final` 字段注入，不生成构造器注入或 Lombok 构造器注解；详细要求见 Controller 与 Service 规范。
- 新增或修改的 Spring 依赖注入字段（`@Resource`、`@Autowired`、`@Inject`）不添加 JavaDoc；其他业务字段、常量和模型属性仍
  必须遵守中文注释规范。

## 范围边界

- 创建枚举前必须先检索公共模块和对应业务模块的已有枚举。同类型且语义一致时直接复用，不创建重复枚举；复用时核对业务编码与展示值，不能改变现有数据库、接口及 Excel 的值语义。
- 字符串枚举取值校验复用公共 `@EnumValue`，不重复编写固定值正则；按实际存储语义选择枚举名称、业务编码或展示值，必填约束独立声明。

- 不负责 Vue 页面结构、控件和前端交互规范；前端任务应使用 `hk-system-ui`。
- 不为了兼容旧设计保留无调用的空壳实体、DTO、VO、Convert 或批量接口；迁移时以现行公共契约为准。
