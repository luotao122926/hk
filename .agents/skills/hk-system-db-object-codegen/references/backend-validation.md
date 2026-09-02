# 后端生成校验

交付前逐项检查：

- 所有 Java 类型、方法、字段和接口方法具有中文 JavaDoc，DTO 没有重复基础字段、`Serializable` 或 `serialVersionUID`。
- 实体、Mapper、Service、Convert 均位于拥有职责的业务模块；API/Feign 不包含持久化实体或 Convert。
- Mapper namespace、XML 路径、resultMap 类型和 Java 包名一致；列表查询覆盖全部可查询字段并保留完整返回列。
- 每个列表接口只有一个实体或 DTO 查询参数，查询前完成数据库分页；没有内存分页或无条件逐条持久化循环。
- 批量 SQL 是单条多值 INSERT 或单条 CASE UPDATE，并由 `BatchMapper` 默认方法分片调用。
- 生成页面时，SQL 同时包含 `sys_page`、`sys_btn`、`sys_column`；引入菜单时还要包含 `sys_menu` 和 `sys_system_menu`。
- 编译或测试使用项目可用的最窄命令；若依赖或环境阻塞，必须在交付说明中明确原因。
