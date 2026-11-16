# Common 模块代码分类

公共组件采用适度聚合的分类方式。core 的配置、常量、通用枚举集中归档，工具类按类别放入 `utils`；Excel、Web、MyBatis 等完整功能保留独立分类。权限模型、登录身份契约和安全上下文归入安全模块，通过单向依赖解除与系统 API 的耦合。

## 模块职责

| 模块 | 职责 | 主要分类 |
| --- | --- | --- |
| `common-core` | 通用契约和基础能力 | Excel、校验、编号、Web、MyBatis、JSON、线程池、基础工具 |
| `common-datasource` | 数据源与持久化基础设施 | `audit` 审计填充、`tenant` 租户路由、`mybatis` 框架配置 |
| `common-security` | 安全契约、认证和权限执行 | `auth` 身份契约与 JWT、`context` 安全上下文、`permission` 权限模型及执行、`web` 请求处理、`sensitive` 脱敏 |
| `common-redis` | Redis 连接、序列化和缓存操作 | `config`、`serializer` 历史缓存类型映射、`service` |
| `common-file` | 文件存储与文件操作日志 | `client` 存储客户端、`multipart` 上传适配、`log` 文件日志 |
| `common-log` | 业务操作日志 | 注解、切面、事件 |
| `common-message-core` | 消息契约和消息持久化 | `channel`、`domain`、`persistence` |
| `common-message-spring` | 消息 Spring 集成 | `config`、`aspect`、`consumer`、`publisher` |
| `common-message-channel` | 消息通道实现 | 邮件、短信、Redis、MQ、第三方通道 |
| `common-calculation` | 表达式和计算能力 | 按现有计算领域分类 |
| `common-snapshot` | 数据快照能力 | 按现有快照领域分类 |
| `common-swagger` | API 文档集成 | 文档配置 |

`common-message` 是消息模块的聚合 POM，上表列出其三个实现模块。

字典工具使用系统字典 VO，归入 `api-system` 的 `dictionary.utils`，不再放在安全模块中。

## common-core 分类

下列包均以 `com.hk.common.core` 为前缀。

| 功能包 | 内容与归档规则 |
| --- | --- |
| `config` | 核心组件扫描、JSON、SQL、导入、线程池的统一配置入口 |
| `constant` | 缓存、安全、Web、编号、调度等公共常量 |
| `enums` | 通用枚举契约、编号规则枚举、枚举发现工厂 |
| `excel` | 注解、转换、枚举、POI、导入、导出、处理器 |
| `exception` | 通用、调度异常，以及 `auth`、`user`、`file` 分类异常 |
| `mybatis` | SQL 工具、Mapper 和持久化服务基类 |
| `trace` | 链路上下文与传递 |
| `utils` | 基础工具，以及 `bean`、`codec`、`concurrent`、`file`、`id`、`text` 六类工具 |
| `validation` | 校验注解、校验器、XSS、Bean 校验工具，直接放置类文件 |
| `web` | 通用请求上下文、请求工具、通用接口、Web 基类、分页和响应模型 |

core 顶层目录由 23 个整合为 12 个，安全迁移后进一步减少到以上 10 个。`utils.bean` 同时收纳 Bean 反射工具和 MapStruct 基础转换契约；`utils.id` 同时收纳 UUID、序号和业务编号工具。`web.controller` 放置公共 Controller，`web.service` 放置其通用服务；通用选项响应并入 `web.domain`。

## 安全模块依赖方向

```mermaid
flowchart TD
    API[api-system] --> SECURITY[common-security]
    API --> REDIS[common-redis]
    SECURITY --> CORE[common-core]
    SECURITY --> DATASOURCE[common-datasource]
    SECURITY --> REDIS
    DATASOURCE --> CORE
```

这是编译期主要依赖方向，不包含测试依赖和第三方组件。没有增加 Maven 模块，也没有通过可选依赖或运行时查找隐藏反向引用。

- `common-security.auth.model.LoginIdentity`、`UserIdentity` 声明安全组件需要的登录信息；系统 API 的 `LoginUser`、`UserVO` 实现契约。
- `TokenService`、认证助手、租户路由和权限执行器依赖这些接口，不再依赖 `com.hk.system.api` 中的具体类型。
- `common-security.permission.model` 存放权限快照和资源树，包括 `PermissionResource` 及内部节点。系统 API 和 Mapper 映射使用这些共享安全模型。
- `core.web.RequestContext` 是唯一线程上下文存储。core 的导入、SQL、通用 Controller 以及 datasource 的审计和异步查询直接使用它；`SecurityContextHolder` 只是同一存储的安全门面。异步任务继续捕获并恢复映射，不维护第二套登录状态。
- 业务需要完整系统用户时，使用 `SecurityUtils.getLoginUser(LoginUser.class)`；只需身份信息时，使用无参方法获得 `LoginIdentity`。工作流客户端按身份接口读取用户和部门，不依赖系统用户实现。
- 需要真实系统 API 对象的权限、Feign 和字典集成测试放在 `api-system` 测试目录，安全模块自身的测试也不反向依赖系统 API。
- 网关直接依赖安全模块获取 JWT 能力，同时排除 `spring-webmvc` 和 `common-datasource`。Servlet 认证服务、MVC 配置和异常处理器只在 Servlet 应用注册；权限缓存兼容配置可在网关使用。

## 维护规则

1. 优先使用现有大类。core 的配置、常量和公共枚举分别统一放在 `config`、`constant`、`enums`；与 Excel 强绑定的注解、枚举和转换器仍保留在 Excel 内。
2. 只有形成完整功能或同类文件明显增多时才增加子包；一两个类不单独拆出 `utils`、`config`、`factory` 等中间层。校验和 SQL 工具直接放在对应功能包中，安全能力归入安全模块。
3. 同一模块内的 Service 接口和实现分别使用 `service` 与 `service.impl`。仅当功能需要独立依赖或独立发布时，再考虑拆分 Maven 模块。
4. core 框架配置统一放入顶层 `config`；链路自动配置与链路实现保留在 `trace`。其他模块仍使用所属功能的 `config`。同步维护 `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`，统一使用 `config` 命名。
5. Mapper XML 按功能存放。本次导入日志移动到 `mapper/excel/importer`，文件日志移动到 `mapper/file/log`；同步维护 namespace、类型名、Mapper 扫描和显式资源路径。
6. 测试随被测功能迁移；需要访问包内实现时，让测试包与被测类一致。共享适配器跨包使用时，显式提供公开类型和构造器。
7. 调整包名时同步检查 Java 导入、Spring 扫描、MyBatis XML、资源注册、SQL 元数据中的 Java 类型和文档示例。不要只移动文件。

## 迁移示例与兼容性

| 原位置 | 新位置 |
| --- | --- |
| `core.utils.CodeGeneratorUtil` | `core.utils.id.CodeGeneratorUtil` |
| `core.annotation.Excel` | `core.excel.annotation.Excel` |
| `core.utils.poi` | `core.excel.poi` |
| `core.validator` | `core.validation` |
| `core.common.service.CommonServiceImpl` | `core.web.service.impl.CommonServiceImpl` |
| `common.sensitive` | `common.security.sensitive` |
| `security.service.TokenService` | `security.auth.service.TokenService` |
| `datasource.handler` | `datasource.audit.handler` |
| `datasource.model` | `datasource.tenant.model` |
| `redis.configure` | `redis.config` |
| `file.log.FileOperationLogService` | `file.log.service.FileOperationLogService` |
| `core.model` | `common.security.permission.model` |
| `core.security.SecurityContextHolder` | `common.security.context.SecurityContextHolder` |
| `core.security.JwtUtils` | `common.security.auth.JwtUtils` |
| `common.security.dictionary.utils.DictUtils` | `com.hk.system.api.dictionary.utils.DictUtils` |

表中 `core`、`security` 等分别指 `com.hk.common` 下的对应包。

权限快照和资源树使用新的包名。`SecurityCacheConfiguration` 提供旧类型到新类型的明确映射，由 Redis 模板在反序列化时处理 JSON 的 `@class` 元数据，覆盖三个权限快照类型及资源树内部节点。普通业务字段中的相同字符串不会被替换；新缓存写入标准的新类型名称。没有保留依赖安全模块的 core 兼容类。

其余迁移类型的全限定类名发生变化。仓库内调用方已同步；仓库外如有使用这些 Java API 的模块，需要更新导入并重新编译。上线应一起发布相关模块，不能将新公共组件 JAR 直接替换到仍按旧包名编译的应用中。

## 结构分析与实施取舍

本次主要问题是同一功能分散在顶层技术目录、模块内包名前缀不统一，以及配置、接口和实现混放。优先采用移动类型和调整包名处理这些问题，集中相关职责，保留原有服务边界和实现逻辑。

| 范围 | 分类风险 | 处理 |
| --- | --- | --- |
| 基础注解、枚举、工具 | 高：业务模块引用广 | 全仓库同步引用并编译调用方 |
| 自动配置、Mapper 和 XML | 高：运行时按字符串加载 | 同步注册文件、扫描包、namespace 和资源位置 |
| 权限序列化模型 | 高：缓存兼容 | 读取旧缓存时映射已登记类型，验证完整会话往返恢复 |
| 消息服务与文件适配器 | 中：存在包内访问关系 | 同步测试包，并验证跨包访问 |
| 已按功能组织的计算、快照、日志等 | 低 | 保留已有功能组织 |

安全模块已移除对系统 API 的依赖；字典工具跟随系统 API 契约归档。core 仍包含 Web、Excel 等框架能力，本次没有进一步拆分 Maven 模块。这里的风险等级针对包迁移，不代表未测量的代码复杂度或运行性能。

## 验证方式

在项目根目录执行 `mvn test`，编译所有模块和测试代码并运行现有测试。分类检查覆盖包声明与文件路径、旧类型引用、自动配置与 Mapper 类型、安全模块不再引用系统 API，以及 core、数据源不再引用安全实现。安全回归还覆盖共享上下文、线程池恢复、身份契约、历史缓存兼容、Servlet 注册和 WebFlux 隔离。

基线回归发现审计填充测试未初始化 MyBatis-Plus ID 生成器，测试在分类前已失败。本次只在该测试的环境配置中补充默认 ID 生成器，生产审计逻辑保持不变。需要外部 Redis 等服务的集成测试仍遵循原有环境变量启用条件。

### 本次验证结果（2026-11-13）

完成首次分类、core 粗粒度整合及安全模块迁移，当前 core 顶层目录为 10 个。

- 全项目 Java 与测试源码编译通过；37 个 Maven 项目的依赖图检查未发现循环。包路径、自动配置和 Mapper 类型引用检查通过。
- 使用本机缓存离线执行干净构建，在补齐新测试环境后执行 `mvn -o -Dmaven.repo.local=C:/Users/PC/.m2/repository -fae test` 完成最终全仓库回归。
- 新增的共享上下文与线程池恢复测试、身份契约与令牌测试、旧会话缓存测试、Servlet 注册与 WebFlux 隔离测试均通过。原有权限资源加载测试 10 项全部通过。
- 全仓库报告共 465 项测试：451 项通过、12 项 Redis 集成测试按原条件跳过、2 项失败。失败均位于 `BasicDataBusinessRegistrationTest`：其一仍硬编码 32 个 Mapper，而当前已有 33 个；其二通用模型解析仍尝试加载旧的 `com.hk.basicdata.domain.Item`。这两项在本次安全迁移前已存在，相关断言和解析实现未调整。
- `git diff --check` 通过。本次未验证部署环境的应用启动和外部服务集成。
