# 实体与 DTO 规范

## 数据库实体

- 实体必须放在拥有表持久化职责的业务模块中，包名遵循该模块的 `domain` 约定；不得把带持久化注解的实体放入 API、Feign 或公共模块。
- 通常继承 `BaseEntity`，使用 `@Getter`、`@Setter` 和 `@TableName`。主键使用 `@TableId` 明确数据库列名和 `IdType`。
- 实体类直接实现 `Serializable` 或通过父类继承序列化能力时，不声明 `serialVersionUID` 字段；新增或改造实体时不得为消除序列化提示而补充该字段。
- 实体每个字段都要有独立的中文 JavaDoc。只有业务规则明确要求时才添加校验注解；只有确实涉及导入导出时才添加 `@Excel`。
- Excel 导入导出模型中的枚举字段统一使用 `EnumExcelConverter`，并在 `@Excel.args` 中填写继承
  `BaseCodeEnum` 的枚举全限定类名。枚举必须提供稳定编码、中文展示值和值类型，导出使用展示值，导入兼容编码和展示值。
- 是否生成 `toString()` 按同一对象族的现有风格处理，优先保持局部一致性。

## 数据库实体 DTO

- 只有用户明确要求，或同一对象族已经采用 DTO 转换时才生成 DTO。
- DTO 必须继承 `BaseDTO`，从基类继承 `status` 和 `remark`，不得重复声明这两个字段。
- 只保留 API 契约需要的业务字段，不复制实体技术字段 `createBy`、`createTime`、`updateBy`、`updateTime`、`searchValue` 和
  `params`。
- 不实现 `Serializable`，不声明 `serialVersionUID`，避免无意义的序列化提示。
- DTO 直接声明的每个字段都必须有独立的中文 JavaDoc；时间查询字段按项目约定同步生成 `Start`、`End` 字段时，原始字段保持不变并在
  XML 中直接读取扩展条件。

## VO 与转换

- VO 用于接口返回，不得直接暴露数据库实体；关联对象使用对应 VO 或专用契约模型。
- Convert 属于业务模块内部适配层，与实体、Service、Mapper 放在同一业务模块；API/Feign 模块不得定义或扫描 Convert。
- 只有确实存在关联展示字段时才生成对应 VO，不为没有关联数据的对象虚构 VO。
