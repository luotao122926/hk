# 后端生成校验

交付前逐项检查：

- 所有 Java 类型、方法、字段和接口方法具有中文 JavaDoc，DTO 没有重复基础字段、`Serializable` 或 `serialVersionUID`。
- 实体类直接或间接实现 `Serializable` 时，没有显式声明 `serialVersionUID` 字段。
- 实体、Mapper、Service、Convert 均位于拥有职责的业务模块；API/Feign 不包含持久化实体或 Convert。
- 已扫描同领域现有 Mapper、Service、Controller、Feign 及 XML；不存在可合并却另建的重复类、单方法接口或无业务边界的薄层。
- 核对 Service 实现中的私有方法调用关系（含方法引用和重载）：单次调用方法已合并至调用处，多处复用及递归方法保留；返回、异常处理、事务和异步执行边界未改变。
- 检查 Excel 批内唯一性检测是否统一使用父类 `validateBatchUnique` 和统一缓存
  key；子类只提供校验值及提示名称，不重复维护缓存逻辑；验证空值跳过、组合键、重复行号及并发批次隔离行为。
- Mapper namespace、XML 路径、resultMap 类型和 Java 包名一致；列表查询覆盖全部可查询字段并保留完整返回列。
- 每个列表接口只有一个实体或 DTO 查询参数，查询前完成数据库分页；没有内存分页或无条件逐条持久化循环。
- 对象查询均为 POST JSON＋`@RequestBody`，不存在 GET 对象绑定或未限定方法的对象查询；前端、动态选项和 Feign 契约已同步，分页排序 URL 参数及日期/数组条件绑定通过验证。
- 逐项核对 DTO/VO 边界：Controller 接收 DTO 并返回 VO，Service 和 Mapper 的自定义查询使用 DTO 入参、VO 出参；
  ServiceImpl 仅在内部持久化或校验流程中转换实体；Excel 服务通过 Convert 完成模型转换。
- Excel 枚举字段必须核对 `@Excel` 使用 `EnumExcelConverter`，`args` 指向继承 `BaseCodeEnum` 的枚举，
  并确认编码与中文展示值均可正确导入导出。
- 业务类通过适用注解注册为 Spring Bean，依赖字段均通过 `@Resource` 或 `@Autowired` 注入；不存在 `final` Bean 依赖、手写依赖注入构造器、`@RequiredArgsConstructor` 或 `@AllArgsConstructor`，Excel 导入导出策略及其他业务组件同样检查。
- 检查新增或修改的依赖注入字段上没有多余 JavaDoc，避免把 Bean 注册说明误当成业务属性说明。
- 批量 SQL 是单条多值 INSERT 或单条 CASE UPDATE，并由 `BatchMapper` 默认方法分片调用。
- 生成页面时，SQL 同时包含 `sys_page`、`sys_btn`、`sys_column`；引入菜单时还要包含 `sys_menu` 和 `sys_system_menu`。
- SQL 仅修改对应功能的 `DDL.sql`、`DML.sql`，没有新增日期或升级 SQL 文件；最终结构、历史数据修正、初始化入口、文档和校验清单一致。所有 `SOURCE` 指向实际文件，各功能先建表后处理数据。
- 编译或测试使用项目可用的最窄命令；若依赖或环境阻塞，必须在交付说明中明确原因。

## 后端测试清理

- 本次代码生成临时创建的前后端测试类、测试文件及验证脚本，完成验证后必须删除，不作为业务交付文件保留；在已有测试文件中临时加入的用例，仅移除本次新增部分，保留原有测试及用户其他修改。保留测试命令、结果和必要的验证说明；用户明确要求交付或保留测试时按其要求处理。
- 完成交付前检查 Git 差异和新增文件，确认本次生成的测试代码已清理，且业务实现、原有测试及无关修改保持完整。
