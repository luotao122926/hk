# Controller 与 Service 规范

## Spring Bean 注册与依赖注入

- 业务实现类通过 `@Service`、`@Component` 等适用注解注册 Spring Bean；Controller、Mapper、Convert 继续使用各自约定的注册注解或扫描机制。
- 业务类的 Spring 依赖统一使用非 `final` 字段，通过 `@Resource` 注入；已有场景需要 `@Autowired` 时可沿用。不得生成以依赖注入为目的的构造器、`@RequiredArgsConstructor` 或 `@AllArgsConstructor`。
- 本规则同样适用于 Excel 导入导出策略、监听器和其他业务组件。公共基类目前要求构造器传入 Bean 依赖时，应先统一调整其初始化契约，在字段注入完成后初始化业务元数据，不再沿用构造器注入模板。
- Excel 策略继承 `AbstractExcelService`，通过字段注入业务 Service、Convert 等依赖；使用 `@PostConstruct` 无参方法调用 `initialize(业务编码, 工作表名称, convert::toDto)`，无 DTO 转换时使用两参数重载。公共基类通过 `@Autowired IService<P>` 按实体泛型定位持久化服务。
- `final` 仍可用于业务常量和不可变数据模型；上述约束针对 Spring Bean 依赖字段。

## Controller

- Controller 放在约定的 `controller` 包中，继承 `BaseController`，使用 `@RestController` 和 `@RequestMapping`。
- 通过 `@Resource` 注入 Service，使用 `AjaxResult`、`TableDataInfo`、`@Log`、`BusinessType`、`SecurityUtils` 和
  `@Validated @RequestBody` 等项目公共能力。
- 对象查询参数（DTO、实体、Map、集合等）统一使用 `@PostMapping` 和 `@RequestBody`，由 JSON 请求体承接；禁止使用
  `@GetMapping`、`@SpringQueryMap`、`@ModelAttribute` 或未限定 HTTP 方法的 `@RequestMapping` 承接业务查询对象。
  无参数、标量参数和路径参数查询可保留 GET；Servlet 请求/响应对象不属于业务查询对象。
- `POST /list` 只能接收一个实体或 DTO 查询对象；调用 `startPage()` 后查询数据库并通过 `getDataTable(...)`
  返回分页结果。`pageNum`、`pageSize`、`orderByColumn`、`isAsc`、`reasonable` 继续作为 URL 参数由公共分页上下文解析，
  不混入业务查询请求体；独立选项页码参数同样保留 URL 参数。
- 修改接口方法时同步前端 API、动态选项请求、Feign 和接口测试的 HTTP 方法、请求体与 Content-Type；检查分页、排序、日期、
  数组和嵌套查询条件绑定，不保留 GET 对象查询兼容入口。
- `GET /{id}` 使用 Service 的单条查询；新增、修改前执行必要的唯一性校验并写入审计字段；删除使用批量删除或业务校验删除方法。
- 列表不得先查全量数据再使用 `subList`、`slice` 或前端分页；树形下拉等全量结构应使用独立接口。
- 关联查询字段已存在于 DTO 时，XML 或 Wrapper 直接读取 DTO 字段，不得复制到实体 `params`。
- 日志标题和错误提示使用中文；破坏性操作必须确认。

## Service 接口

- Service 接口使用 `IXxxService` 命名并继承 `IService<Xxx>`。
- 自定义查询方法的入参不得使用数据库实体，统一使用对应 DTO；自定义查询返回不得直接暴露数据库实体，存在对应 VO 时统一返回
  VO。只有 `IService<Xxx>` 继承泛型和内部持久化保存、更新流程继续使用数据库实体。
- 只声明无法由 MyBatis-Plus 原生方法替代的列表、唯一性、删除校验和选项查询方法。
- 接口及每个方法必须有中文 JavaDoc，完整说明参数、返回值和异常。

## Service 实现

- 实现类使用 `XxxServiceImpl` 命名，继承项目公共 `BaseServiceImpl<M, T, V>` 并实现对应 Service 接口；不得直接继承
  MyBatis-Plus `ServiceImpl`。
- `T` 为数据库实体，`V` 为当前业务查询的 VO；没有查询 VO 的内部持久化服务使用 `Void`，不得为占位创建新 VO。
- 关联数据组装通过重写 `assembleRelatedData(List<V> rows)` 实现，基类默认返回原集合；需要组装的查询方法在主查询结束后显式调用。
  子类负责批量查询关联数据并回填，保留原集合、顺序及分页信息，不在循环中逐条查询，不以组装替代主查询的数据权限过滤。
- 列表方法委托 Mapper；简单的 `getById`、`save`、`updateById` 和批量删除直接使用公共方法。
- 唯一性检查沿用项目已有常量和比较方式；删除前发现引用或保护记录时抛出中文 `ServiceException`。
- 多行新增、复制、迁移和同步先批量查询并在内存收集实体，再按实体类型调用一次批量新增；禁止在集合循环中逐条访问 Mapper。
- Service 业务流程保持直接可读，避免过度拆解：只有一处调用的私有方法直接合并到调用它的业务方法中，只有一处方法引用时也适用；不因实现类未以
  `ServiceImpl` 命名而遗漏检查。
- 多处复用或真正递归的私有方法保留，不为减少方法数量复制重复逻辑，也不合并公共接口或事务代理入口。
- Excel 批内唯一性校验统一由 `AbstractExcelService.validateBatchUnique` 执行，使用同一个批次缓存 key；
  子类仅通过 `getBatchUniqueValue` 提供业务校验值、`getBatchUniqueLabel` 提供提示名称，不重复实现缓存读写、行号记录和错误收集，
  不再添加同名辅助重载。组合唯一键仍由业务定义，关联不明确或不参与校验的数据返回空值。
  缓存必须属于当前导入批次，不能放入单例或静态可变字段；批内唯一性与数据库唯一性校验保持独立。
- 合并前核对真实调用关系及重载，合并时保持参数求值顺序、分支、返回、异常捕获、事务回调、异步执行和批量持久化边界；不得用无必要的
  lambda 或局部类代替原私有方法再包一层。
