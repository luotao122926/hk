# Mapper 与 XML 规范

## Mapper 接口

- Mapper 使用 `XxxMapper` 命名，直接继承公共 `BatchMapper<T>`；除 `BatchMapper` 自身外，不得直接继承 `BaseMapper<T>`。
- 自定义查询方法的入参不得使用数据库实体，查询条件统一使用对应 DTO；自定义查询返回不得直接暴露数据库实体，存在对应 VO 时统一返回
  VO，由 Service 层负责 VO 与实体之间的显式转换。`BatchMapper<T>` 继承泛型仍使用数据库实体，仅用于通用持久化 CRUD。
- 不得重复声明 `selectById`、`selectList`、`insert`、`updateById`、`deleteById` 等价的单表 CRUD 方法；简单 CRUD 由 Service 调用
  MyBatis-Plus 原生方法。
- 只为联表投影、权限过滤、树结构、唯一性校验、统计等无法替代的查询声明自定义方法，并使用表达业务含义的名称。
- Mapper 接口和每个方法都要有中文 JavaDoc。

## XML 结构

- XML 放在模块约定的 Mapper 目录，namespace 必须与 Mapper 全限定名一致，实体映射使用明确的 `resultMap`。
- 在实体 `resultMap` 后集中定义基础字段 SQL、VO 映射与字段 SQL，以及批量新增和批量修改片段；全字段查询必须通过 `<include>`
  复用，禁止散落复制字段清单。
- 有 VO 时定义对应 VO `resultMap` 和查询字段；VO 没有额外字段可以继承实体映射。纯关系对象没有 VO 时不得虚构 VO。
- 实体基础字段按对象实际字段映射 `create_by`、`create_time`、`update_by`、`update_time`、`remark` 等字段。

### 字段 SQL 片段

- 用于复用查询字段的 `<sql>` 必须使用“实体名 + `Columns`”命名，例如 `columnColumns`、`calculationRuleInputColumns`。
- 禁止使用 `selectXxxVo`、`selectXxxVO` 等带查询动作或返回类型的命名。
- 字段 SQL 片段中只能包含字段名或字段表达式及其别名，不得包含 `select`、`from`、`join`、`where`、`order by` 等查询语句。
- `select`、表名、连接和过滤条件必须写在具体的 `<select>` 中；所有引用字段片段的查询都要显式补齐这些查询结构。

## 列表查询

- 列表查询必须覆盖 DTO/查询对象中全部可查询字段，同时保留完整返回列。主键、外键、枚举、布尔值和时间通常精确匹配，名称、编码和描述按业务需要模糊匹配。
- 时间范围扩展字段直接在 XML 中读取 DTO 的 `xxxStart`、`xxxEnd`，不得把原始实体字段替换成扩展字段。
- 名称包含 `List` 的查询不得写死 `order by`；排序由公共分页排序上下文传入。
- 每个 `<if>` 条件都要与 Controller 入参、Convert 后对象和 Mapper 参数逐项核对。不能因为改造查询条件而减少返回字段。
- 不使用客户端 SQL、操作符或嵌套通用条件对象；列表接口只接受一个实体或 DTO 查询对象。

## 唯一性与安全

- 唯一性检查使用稳定的 XML 查询，按业务字段精确匹配并限制返回一条记录。
- 不在 XML 中拼接未经约束的表名、列名、SQL 片段或用户输入；跨数据库要求明确时不得擅自使用特定数据库函数。
