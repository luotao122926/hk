# HK Flowable 工作流模块、文件与代码结构

> 历史结构清单：本文中的远程审批前校验接口、字段和示例已废弃。当前代码边界与迁移说明见 `hk-workflow-callback-boundary.md`。

> 文档定位：`hk-workflow-module-spi-design.md` 的工程落地清单
>
> 适用范围：首期工作流核心闭环及后续扩展
>
> 包名基线：`com.hk.workflow`
>
> 核心约束：业务模块只显式引入客户端 Starter；工作流服务不依赖业务模块；所有工作流数据进入中心数据库；调用不传 `tenant`

---

## 1. 最终模块结构

只新增三个工作流 Maven 模块，并在现有 `hk-api` 聚合模块中增加一个远程契约模块：

```text
hk/
├── hk-workflow/
│   ├── pom.xml
│   ├── hk-workflow-core/
│   ├── hk-workflow-client-starter/
│   └── hk-workflow-service/
└── hk-api/
    └── hk-api-workflow/
```

| 模块 | 是否被业务模块显式引用 | 职责 |
|---|---:|---|
| `hk-workflow-core` | 否，由 Starter 传递引入 | 公共命令、事件、上下文、结果、错误契约、业务 SPI 和本地注册中心 |
| `hk-workflow-client-starter` | 是 | 自动配置、统一集成服务、提交 Feign 调用、回调入口及 SPI 收集与分发 |
| `hk-workflow-service` | 否，独立部署 | 表单与流程设计、版本、申请、审批、Flowable、持久化、Outbox、通知和查询 |
| `hk-api-workflow` | 否，由 Starter 传递引入 | Feign 接口、内部扩展 HTTP 契约及失败处理 |

不创建以下独立模块：

```text
hk-workflow-api
hk-workflow-spi
hk-workflow-engine-flowable
hk-workflow-server-starter
```

对应能力分别合入 `hk-workflow-core` 或 `hk-workflow-service`，服务内部使用包边界隔离。

### 1.1 依赖关系

```mermaid
flowchart LR
    BUSINESS[业务服务] --> STARTER[hk-workflow-client-starter]
    STARTER --> CORE[hk-workflow-core]
    STARTER --> API[hk-api-workflow]
    API --> CORE

    SERVICE[hk-workflow-service] --> CORE
    SERVICE --> API
    SERVICE --> FLOWABLE[Flowable Process Engine]
    SERVICE --> CENTERDB[(中心工作流数据库)]

    SERVICE -.Feign 回调/审批校验.-> STARTER

    SERVICE -.禁止依赖.-> FORBIDDEN[采购/财务/库存等业务模块]
```

依赖规则：

1. 业务模块生产代码只声明 `hk-workflow-client-starter`。
2. `hk-workflow-core` 不依赖 Spring、Feign、MyBatis-Plus 或 Flowable。
3. `hk-api-workflow` 可以依赖 Core，不依赖 Starter 或工作流服务。
4. Starter 不依赖工作流服务实现。
5. 工作流服务不依赖任何业务模块。
6. Flowable 类型只能出现在 `hk-workflow-service.infrastructure.flowable`。

---

## 2. Maven 与根工程文件

### 2.1 根工程改动

```text
pom.xml
hk-api/pom.xml
hk-workflow/pom.xml
```

根 `pom.xml`：

- `modules` 增加 `hk-workflow`。
- `dependencyManagement` 管理三个工作流模块和 `hk-api-workflow` 的版本。
- 锁定通过准入测试的 Flowable 版本。

`hk-api/pom.xml`：

- `modules` 增加 `hk-api-workflow`。

`hk-workflow/pom.xml`：

```xml
<modules>
    <module>hk-workflow-core</module>
    <module>hk-workflow-client-starter</module>
    <module>hk-workflow-service</module>
</modules>
```

业务模块只增加：

```xml
<dependency>
    <groupId>com.hk</groupId>
    <artifactId>hk-workflow-client-starter</artifactId>
</dependency>
```

---

## 3. `hk-workflow-core` 文件结构

Core 是唯一的公共 Java 契约模块。SPI 已合并到 Core，但审批人规则实现不属于业务 SPI，仍保留在工作流服务内部。

```text
hk-workflow/hk-workflow-core/
├── pom.xml
└── src/
    ├── main/java/com/hk/workflow/core/
    │   ├── command/
    │   ├── context/
    │   ├── enums/
    │   ├── error/
    │   ├── event/
    │   ├── model/
    │   ├── port/
    │   ├── registry/
    │   └── spi/
    └── test/java/com/hk/workflow/core/
        └── registry/
```

### 3.1 命令与上下文类

| 文件 | 类型 | 职责 |
|---|---|---|
| `command/WorkflowSubmitCommand.java` | record/class | 业务侧提交命令，包含业务类型、业务 ID、表单数据、标题和发起人选人结果 |
| `command/WorkflowTaskActionCommand.java` | record/class | 对外统一任务动作命令，包含 `applicationId/taskId/action/actionId/expectedVersion/comment` 及动作专属可选参数 |
| `context/WorkflowValidationContext.java` | record/class | 提交校验上下文 |
| `context/WorkflowApprovalContext.java` | record/class | 审批校验上下文 |
| `context/WorkflowCallbackContext.java` | record/class | 业务回调上下文 |
| `context/WorkflowOperator.java` | record/class | 当前用户、部门和追踪信息，不包含租户或调用服务字段 |

### 3.2 枚举、事件和结果类

| 文件 | 职责 |
|---|---|
| `enums/WorkflowEventType.java` | 启动、任务完成、通过、拒绝、退回、撤回、终止等事件 |
| `enums/WorkflowAction.java` | 所有用户可执行动作编码 |
| `enums/WorkflowApplicationStatus.java` | `DRAFT/APPROVING/RETURNED/APPROVED/...` |
| `enums/WorkflowNodeType.java` | 发起、审批、条件、并行、会签、抄送、结束节点 |
| `enums/ApprovalRuleCode.java` | 工作流核心支持的稳定审批人规则编码 |
| `enums/WorkflowCallbackResultType.java` | `SUCCESS/RETRYABLE_FAILURE/NON_RETRYABLE_FAILURE` |
| `event/WorkflowEvent.java` | 标准跨服务事件，不包含 Bean 名和租户字段 |
| `model/WorkflowSubmitRequest.java` | Starter 根据校验上下文构造的远程提交请求，包含用户、部门、幂等键和 traceId，不携带扩展服务名 |
| `model/SubmissionResult.java` | 提交完成后的最终结果 |
| `model/WorkflowTaskResult.java` | 审批动作完成后的最终结果 |
| `model/WorkflowValidationResult.java` | 校验是否通过及字段错误列表 |
| `model/WorkflowValidationError.java` | `field/code/message` 字段级错误 |
| `model/WorkflowCallbackResult.java` | 业务端点对完整事件的整体处理结果 |
| `model/ApprovalRuleDescriptor.java` | 设计器可读取的规则名称、节点类型和参数 Schema |

申请详情由服务层的 `WorkflowApplicationDetailVO` 返回；分页接口使用现有 `TableDataInfo`，不在 Core 中重复定义返回模型。

### 3.3 SPI 与注册中心

| 文件 | 职责 |
|---|---|
| `spi/WorkflowExtensionHandler.java` | 业务扩展标记接口，声明 `businessType()` 和 `order()` |
| `spi/WorkflowSubmissionValidator.java` | 提交前业务校验 SPI |
| `spi/WorkflowCallback.java` | 事务提交后的业务事件回调 SPI |
| `registry/WorkflowCallbackKey.java` | 回调专用的 `businessType + eventType` 不可变键；提交校验器按 `businessType` 建表 |
| `registry/WorkflowExtensionRegistry.java` | 不可变注册中心，按稳定顺序返回处理器 |
| `registry/WorkflowExtensionRegistryFactory.java` | 根据 Bean 集合构建并校验注册中心，不依赖 Spring API |

### 3.4 Core 测试文件

```text
WorkflowExtensionRegistryTest.java
WorkflowExtensionRegistryDuplicateTest.java
WorkflowExtensionOrderingTest.java
WorkflowCommandValidationTest.java
WorkflowEventSerializationTest.java
```

重点验证业务类型大写化、按 SPI 接口分类、排序稳定、注册结果不可变以及事件中不存在处理器 Bean 名和租户字段。SPI 接口类型本身就是处理类型，不再维护 `WorkflowHandlerType` 二次声明。

---

## 4. `hk-api-workflow` 文件结构

```text
hk-api/hk-api-workflow/
├── pom.xml
└── src/main/java/com/hk/workflow/api/
    └── WorkflowApi.java
```

| 文件 | 职责 |
|---|---|
| `WorkflowApi.java` | 统一定义业务服务向中心提交以及中心向业务服务回调的 HTTP 契约，不直接声明 Feign Bean |

建议接口：

```text
POST /internal/workflow/submit
POST /internal/workflow/callback
```

`WorkflowApi` 同时定义提交与回调方法。业务侧 Starter 使用 Feign Builder 自动创建固定指向中心工作流服务的 `WorkflowApi` Bean，不依赖业务应用的 Feign 接口扫描；`WorkflowIntegrationService` 只暴露回调方法，避免把中心提交路径暴露到业务服务。工作流服务根据冻结的 `extension_service` 使用 Feign Builder 创建或缓存按服务名绑定的同类型客户端，不自行拼接 HTTP。

---

## 5. `hk-workflow-client-starter` 文件结构

```text
hk-workflow/hk-workflow-client-starter/
├── pom.xml
└── src/
    ├── main/java/com/hk/workflow/client/
    │   ├── autoconfigure/
    │   │   └── WorkflowIntegrationAutoConfiguration.java
    │   ├── service/
    │   │   └── WorkflowIntegrationService.java
    │   ├── support/
    │   │   └── WorkflowContextFactory.java
    ├── main/resources/META-INF/spring/
    │   └── org.springframework.boot.autoconfigure.AutoConfiguration.imports
    └── test/java/com/hk/workflow/client/
        └── service/WorkflowIntegrationServiceTest.java
```

### 5.1 类职责

| 类 | 职责 |
|---|---|
| `WorkflowIntegrationAutoConfiguration` | 收集 SPI Bean、构建不可变注册中心并注册统一集成服务 |
| `WorkflowIntegrationService` | 统一承担终态回调接收与本地业务回调分发 |
| `WorkflowContextFactory` | 从登录上下文补充用户、部门、请求 ID 和 traceId，不读取 tenant 或服务名 |

### 5.2 自动配置要求

1. 缺少 SPI Bean 时允许启动，注册为空列表。
2. 同一业务类型允许多个校验器和回调，按 `order()`、Bean 名排序。
3. 注册完成后使用不可变 Map/List。
4. Endpoint 只接受统一 Feign 内部标记，且部署在可信服务网络。
5. 启动日志只打印业务类型、处理类型、事件类型和 Bean 名。

---

## 6. `hk-workflow-service` 总体文件结构

```text
hk-workflow/hk-workflow-service/
├── pom.xml
└── src/
    ├── main/java/com/hk/workflow/
    │   ├── HkWorkflowApplication.java
    │   ├── controller/
    │   ├── service/
    │   ├── convert/
    │   ├── interfaces/
    │   ├── application/
    │   ├── domain/
    │   ├── infrastructure/
    │   │   ├── flowable/
    │   │   ├── persistence/
    │   │   ├── remote/
    │   │   ├── event/
    │   │   └── notification/
    │   └── mapper/
    ├── main/resources/
    │   ├── mapper/workflow/
    │   ├── bootstrap.yml
    │   ├── bootstrap-local.yml
    │   ├── bootstrap-dev.yml
    │   ├── bootstrap-test.yml
    │   ├── bootstrap-prod.yml
    │   ├── logback-spring.xml
    │   ├── banner.txt
    │   └── startup.sh
    └── test/
        ├── java/com/hk/workflow/
        └── resources/
```

启动类：

```java
@EnableCustomConfig
@EnableRyFeignClients
@SpringBootApplication
@MapperScan("com.hk.workflow.mapper")
public class HkWorkflowApplication {
}
```

工作流服务只配置中心数据源。前端和 Feign 正常调用链不得发送 `tenant` 请求头；服务端对误传请求头做防御性忽略，不读取、不传播、不落库，也不注册租户访问或租户数据源切换拦截器。

本节目录树是工作流服务的唯一目录基线。`controller/service/convert/mapper/domain.dto/domain.vo` 专门承载按 `hk-system-db-object-codegen` 生成的数据库对象链；`interfaces/application/domain/infrastructure` 承载工作流编排和技术适配。两组目录职责固定，不把 Skill 生成物迁入 `interfaces`，也不为同一数据库对象重复创建两套 Controller、DTO、VO、Service 或 Convert。

---

## 7. 接口层文件

```text
interfaces/
├── controller/
│   ├── WorkflowFormDesignController.java
│   ├── WorkflowProcessDesignController.java
│   ├── WorkflowApplicationController.java
│   ├── WorkflowTaskController.java
│   └── WorkflowOutboxAdminController.java
├── advice/
│   └── WorkflowExceptionHandler.java
├── internal/
│   └── WorkflowSubmissionEndpoint.java
├── dto/
│   ├── FormDraftSaveDTO.java
│   ├── ProcessDraftSaveDTO.java
│   ├── DesignPackagePublishDTO.java
│   ├── WorkflowTaskActionDTO.java
│   └── WorkflowQueryDTO.java
├── vo/
│   ├── FormVersionDetailVO.java
│   ├── ProcessVersionDetailVO.java
│   ├── WorkflowApplicationDetailVO.java
│   ├── WorkflowTaskListItemVO.java
│   ├── WorkflowTimelineItemVO.java
│   └── ApprovalRuleCatalogVO.java
└── assembler/
    ├── WorkflowDesignAssembler.java
    ├── WorkflowApplicationAssembler.java
    └── WorkflowTaskAssembler.java
```

`wf_business_type` 的数据库对象 Controller 不放在上述编排接口目录，而是按 `hk-system-db-object-codegen` 约定生成到 `com.hk.workflow.controller.WorkflowBusinessTypeController`。其请求和返回分别使用 `WorkflowBusinessTypeDTO` 与 `WorkflowBusinessTypeVO`，不再生成重复的 `BusinessTypeSaveRequest` 或 `BusinessTypeDetailResponse`。

浏览器接口统一使用 DTO 入参、VO 出参；Core 中的 `WorkflowSubmitCommand`、`WorkflowTaskActionCommand` 以及服务内部的强类型动作命令仍按语义命名，不为了统一后缀把领域命令改成 DTO/VO。`WorkflowTaskActionDTO` 通过 `action` 区分动作，并在进入 `WorkflowActionExecutor` 前完成动作与专属参数的组合校验。

### 7.1 Controller 路径

| Controller | 根路径 | 主要能力 |
|---|---|---|
| `WorkflowBusinessTypeController` | `/business-type` | 业务类型、表单/流程绑定和启停 |
| `WorkflowFormDesignController` | `/form` | 字段能力、草稿、详情和版本列表 |
| `WorkflowProcessDesignController` | `/process-design` | 流程画布、审批规则目录、BPMN 预览和发布 |
| `WorkflowApplicationController` | `/application` | 我的申请、详情和表单渲染数据 |
| `WorkflowTaskController` | `/task` | 待办、已办、同意、拒绝、退回、转办和委派 |
| `WorkflowOutboxAdminController` | `/outbox` | 死信查询、人工重投和投递审计 |
| `WorkflowSubmissionEndpoint` | `/internal/workflow` | 实现 Feign 提交契约，不提供浏览器直提入口 |

---

## 8. 应用层文件

```text
application/
├── submission/
│   ├── WorkflowSubmissionService.java
│   └── WorkflowSubmissionTransaction.java
├── approval/
│   ├── WorkflowApprovalService.java
│   ├── WorkflowActionExecutor.java
│   └── WorkflowNodePolicyService.java
├── assignee/
│   └── WorkflowAssigneeResolutionService.java
├── design/
│   ├── WorkflowFormVersionService.java
│   ├── WorkflowProcessVersionService.java
│   └── WorkflowDesignPackagePublishService.java
├── query/
│   ├── WorkflowApplicationDetailService.java
│   ├── WorkflowApplicationListService.java
│   └── WorkflowTaskQueryService.java
├── event/
│   ├── WorkflowEventOutboxService.java
│   ├── WorkflowOutboxDispatchService.java
│   └── WorkflowOutboxAdminService.java
├── notification/
│   └── WorkflowNotificationPublisher.java
└── support/
    ├── DuplicateActionIdException.java
    ├── DuplicateRequestIdException.java
    └── DuplicateSubmissionRoundException.java
```

`WorkflowErrorCode` 的取值以主设计文档 §7.5 为唯一来源，本结构文档不复制第二份清单。`DuplicateRequestIdException` 保留为事务代理外捕获并回读已提交结果的内部控制信号，不转换成 `IDEMPOTENT_IN_PROGRESS`，也不直接返回给调用方。

数据库对象基础服务单独遵循 HK 生成规范：

```text
service/
├── IWorkflowBusinessTypeService.java
└── impl/
    └── WorkflowBusinessTypeServiceImpl.java

convert/
└── WorkflowBusinessTypeConvert.java
```

`WorkflowDesignPackagePublishService` 依赖 `IWorkflowBusinessTypeService` 完成业务类型读取和版本指针更新，不再创建职责重复的 `WorkflowBusinessTypeService`。

关键边界：

- `WorkflowSubmissionService`：在事务代理外处理提交幂等回读和轮次冲突重试。
- `WorkflowSubmissionTransaction`：在一个事务内创建申请、启动 Flowable、回写实例并写 Outbox。
- `WorkflowApprovalService`：在事务代理外处理审批动作幂等回读，不进行远程业务校验。
- `WorkflowActionExecutor`：统一实现中心通用校验、动作幂等屏障和 Flowable 动作映射。
- `WorkflowDesignPackagePublishService`：表单版本、流程版本、BPMN 部署和当前指针原子切换。
- `WorkflowOutboxDispatchService`：领取事件、按申请序号串行投递、重试和死信。

---

## 9. 领域层文件

```text
domain/
├── WorkflowBusinessType.java
├── WorkflowFormVersion.java
├── WorkflowProcessVersion.java
├── WorkflowApplication.java
├── WorkflowOperationLog.java
├── WorkflowEventOutbox.java
├── WorkflowApplicationIndex.java
├── dto/
│   └── WorkflowBusinessTypeDTO.java
├── vo/
│   └── WorkflowBusinessTypeVO.java
├── command/
│   ├── WorkflowApprovalCommand.java
│   ├── WorkflowRejectCommand.java
│   ├── WorkflowReturnCommand.java
│   ├── WorkflowRevokeCommand.java
│   ├── WorkflowTransferCommand.java
│   ├── WorkflowDelegateCommand.java
│   ├── WorkflowResolveDelegationCommand.java
│   ├── WorkflowSignatureCommand.java
│   └── WorkflowTerminateCommand.java
├── assignee/
│   ├── ApprovalAssigneeRule.java
│   ├── AbstractApprovalAssigneeRule.java
│   ├── ApprovalAssigneeRuleRegistry.java
│   ├── ApprovalRuleContext.java
│   ├── SameDepartmentUsersRule.java
│   ├── DepartmentLeaderRule.java
│   ├── DirectManagerRule.java
│   ├── MultiLevelManagerRule.java
│   ├── StarterSelectedRule.java
│   └── FormFieldUsersRule.java
├── form/
│   ├── WorkflowFormSchema.java
│   ├── WorkflowFormField.java
│   ├── WorkflowFormRule.java
│   ├── WorkflowFormSchemaValidator.java
│   └── WorkflowDisplaySnapshotBuilder.java
├── process/
│   ├── WorkflowProcessModel.java
│   ├── WorkflowProcessNode.java
│   ├── WorkflowProcessEdge.java
│   ├── WorkflowNodePermission.java
│   ├── WorkflowProcessModelValidator.java
│   └── WorkflowStateMachine.java
└── port/
    ├── WorkflowDefinitionPort.java
    ├── WorkflowRuntimePort.java
    ├── WorkflowTaskPort.java
    ├── WorkflowEngineQueryPort.java
    ├── WorkflowTaskQueryPort.java
    ├── OrganizationDirectoryPort.java
    └── WorkflowCallbackInvoker.java
```

领域层不得导入 `org.flowable.*`、Mapper、Feign Client 或 Web 类型。

`domain/command` 中的细粒度动作命令只服务于工作流服务内部端口，保留每种 Flowable 动作的类型约束。对外只暴露 Core 的 `WorkflowTaskActionCommand`；`WorkflowActionExecutor` 校验动作参数后再转换为对应内部命令。因此减少的是公共契约数量，不宣称删除全部内部动作类型。

`WorkflowApplicationIndex` 仅在首期启用动态字段检索时创建；若首期只支持固定列，则该实体、Mapper、XML 和建表 SQL 一并延期，不能只创建空表。

---

## 10. 基础设施层文件

### 10.1 Flowable 适配

```text
infrastructure/flowable/
├── FlowableEngineAdapter.java
├── FlowableTaskAdapter.java
├── FlowableQueryAdapter.java
├── FlowableBpmnGenerator.java
├── FlowableVariableMapper.java
├── FlowableTaskCreateListener.java
├── FlowableExecutionListener.java
└── FlowableConfiguration.java
```

实现要求：

- `FlowableEngineAdapter` 同时实现 `WorkflowDefinitionPort` 和 `WorkflowRuntimePort`，集中完成部署、启动和终止等薄适配，但两个端口继续独立定义。
- `FlowableTaskAdapter` 与 `FlowableQueryAdapter` 保持独立，避免任务迁移和复杂查询继续膨胀 `FlowableEngineAdapter`。
- 所有适配器都不得把 Flowable 对象返回应用层。
- 退回只调用一次 `ChangeActivityStateBuilder`，不手工删除或提前完成任务。
- 拒绝结束、撤回和终止使用 BPMN 中建模的结束路径。
- 完整表单 JSON 不写入 Flowable 变量。

### 10.2 持久化

```text
mapper/
├── WorkflowBusinessTypeMapper.java
├── WorkflowFormVersionMapper.java
├── WorkflowProcessVersionMapper.java
├── WorkflowApplicationMapper.java
├── WorkflowOperationLogMapper.java
├── WorkflowEventOutboxMapper.java
├── WorkflowApplicationIndexMapper.java
└── WorkflowTaskQueryMapper.java

infrastructure/persistence/
├── WorkflowTaskQueryRepository.java
└── convert/
    ├── WorkflowDesignPersistenceConverter.java
    └── WorkflowApplicationPersistenceConverter.java
```

简单持久化统一使用项目既有的 `Service + Mapper` 或应用服务直接调用 Mapper，不为 `WorkflowFormVersion`、`WorkflowProcessVersion`、`WorkflowApplication`、`WorkflowOperationLog`、`WorkflowEventOutbox` 再创建只做转调的同义 Repository。`WorkflowTaskQueryRepository` 作为例外保留：它实现 `WorkflowTaskQueryPort`，封装 Flowable 运行/历史表与 HK 申请表的跨表分页和投影，不承担第二套业务 Service 职责。

`WorkflowBusinessType` 使用标准 `Service + Mapper` 链，不额外生成同义的 `WorkflowBusinessTypeRepository`。其 DTO、VO 转换由模块根包下的 `WorkflowBusinessTypeConvert` 完成，基础设施 `convert` 只处理其他内部持久化模型。

Mapper XML：

```text
src/main/resources/mapper/workflow/
├── WorkflowBusinessTypeMapper.xml
├── WorkflowFormVersionMapper.xml
├── WorkflowProcessVersionMapper.xml
├── WorkflowApplicationMapper.xml
├── WorkflowOperationLogMapper.xml
├── WorkflowEventOutboxMapper.xml
├── WorkflowApplicationIndexMapper.xml
└── WorkflowTaskQueryMapper.xml
```

`WorkflowTaskQueryMapper.xml` 负责 Flowable 运行/历史任务表与 `wf_application` 的正确联表分页，禁止先分页再逐条查询申请。

### 10.3 远程回调与组织目录

```text
infrastructure/remote/
├── FeignWorkflowCallbackInvoker.java
└── SystemOrganizationDirectoryAdapter.java
```

| 类 | 职责 |
|---|---|
| `FeignWorkflowCallbackInvoker` | 使用 Feign Builder 按冻结的 `extension_service` 创建并缓存客户端，异步投递完整事件 |
| `SystemOrganizationDirectoryAdapter` | 通过系统服务读取用户、部门、岗位、角色和领导关系 |

### 10.4 Outbox 与通知

```text
application/notification/
└── WorkflowNotificationPublisher.java

infrastructure/event/
├── WorkflowOutboxScheduler.java
├── WorkflowOutboxWorker.java
└── WorkflowOutboxProperties.java
```

`WorkflowNotificationPublisher` 在事务提交后拆分通知出口：站内通知通过 `RemoteMessageService` 幂等写入
系统服务的 `sys_notice`，由 `sys_notice_read` 维护用户已读状态；邮件、短信、企业微信和钉钉等站外通道调用公共
`MessagePublisher`，复用 `hk-common-message` 的发送器和 `sys_message_outbox` 技术重试。工作流模块不维护通知表、
通知查询接口、Router、一级通道或自有通知 Outbox。任一通知出口失败都不得改变流程状态、回滚审批事务或触发业务
回调；`wf_event_outbox` 仅承载工作流向业务服务投递的事件回调。

Outbox 不创建独立 `WorkflowOutboxLeaseRecovery`。Worker 的原子领取 SQL 必须同时领取 `PENDING/RETRY` 到期记录以及租约 `locked_until` 已过期的处理中记录；领取和状态变更使用条件更新或 `SELECT ... FOR UPDATE SKIP LOCKED`，确保多个 Worker 不能同时获得同一事件。若最终 SQL 无法满足该条件，必须恢复独立租约回收组件，不能只删除类而丢失恢复能力。

---

## 11. 数据库与 SQL 文件

```text
sql/workflow/
├── 01_flowable_mysql.sql
├── 02_hk_workflow_tables.sql
├── 03_hk_workflow_indexes.sql
├── 04_hk_workflow_permissions.sql
└── 05_hk_workflow_message_templates.sql
```

`02_hk_workflow_tables.sql` 创建：

```text
wf_business_type
wf_form_version
wf_process_version
wf_application
wf_operation_log
wf_event_outbox
wf_application_index（按需）
```

所有表均不包含 `tenant_id`。关键唯一约束：

```text
wf_form_version(business_type, version_no)
wf_process_version(business_type, version_no)
wf_application(request_id)
wf_application(business_type, business_id, submit_round)
wf_operation_log(application_id, action_id)
wf_event_outbox(event_id)
```

`wf_event_outbox` 只保存业务回调事件，不保存通知事件。站内通知写入系统服务 `sys_notice`，通过
`(source_type, source_id)` 唯一约束实现来源幂等，`receiver_ids_json` 限定接收用户，`target_url` 跳转流程详情，
已读状态复用 `sys_notice_read`。站外消息由 `sys_message_outbox` 记录发送状态并执行技术重试。

`wf_business_type.extension_service` 是扩展服务路由的唯一权威来源。创建申请时必须将其冻结到
`wf_application.extension_service`，后续可选的审批前业务校验和该申请产生的事件都使用冻结值；业务提交请求、
`WorkflowOperator` 不携带服务名。业务类型后续修改扩展服务只影响新申请。

不保存 `tenant_id` 依赖以下承重前提，实施前必须逐项验证：

1. 用户、部门、角色和岗位均来自中心系统库，对应 ID 在整个平台全局唯一。
2. `business_type` 全局唯一；同一 `business_type` 下传入工作流的 `business_id` 也必须跨所有租户业务库全局唯一，才能保证 `(business_type, business_id, submit_round)` 不冲突。
3. 如果租户业务库使用可能重复的本地自增 ID，业务服务必须先转换成稳定的全局业务引用再作为 `business_id` 提交，并在业务服务内部维护该引用到实际业务库和本地主键的映射；不得把租户本地主键直接提交给工作流。
4. 回调目标业务服务必须能够仅凭冻结的 `businessType + businessId` 定位正确业务数据。该定位属于业务服务内部能力，不通过工作流事件传递 `tenantId`。
5. 待办、已办、我的申请和抄送按全局用户 ID 及流程参与关系过滤；平台管理视图使用独立菜单和角色权限，不能把“不做租户过滤”解释为“不做访问控制”。

仅有全局唯一 `application_id` 只能隔离工作流内部子表和 Flowable 实例，不能消除提交前业务单据键冲突，也不能替代业务回调的数据定位能力。以上任一前提不成立时，必须重新评审全局业务引用或归属字段设计，不能继续宣称无租户字段天然安全。

Flowable DDL 必须来自最终锁定版本的官方 MySQL 脚本，不手工改写引擎表。

### 11.1 `wf_business_type` Skill 生成要求

`wf_business_type` 必须使用项目内 `hk-system-db-object-codegen` Skill 生成，不允许只手写一个实体类。持久化职责属于 `hk-workflow-service`，完整生成链如下：

```text
src/main/java/com/hk/workflow/
├── domain/
│   ├── WorkflowBusinessType.java
│   ├── dto/WorkflowBusinessTypeDTO.java
│   └── vo/WorkflowBusinessTypeVO.java
├── convert/WorkflowBusinessTypeConvert.java
├── mapper/WorkflowBusinessTypeMapper.java
├── service/IWorkflowBusinessTypeService.java
├── service/impl/WorkflowBusinessTypeServiceImpl.java
└── controller/WorkflowBusinessTypeController.java

src/main/resources/mapper/workflow/
└── WorkflowBusinessTypeMapper.xml

src/test/java/com/hk/workflow/
├── mapper/WorkflowBusinessTypeMapperTest.java
├── service/WorkflowBusinessTypeServiceTest.java
└── controller/WorkflowBusinessTypeControllerTest.java
```

实体字段基线：

| 数据库字段 | Java 字段 | 建议类型 | 写入约束 |
|---|---|---|---|
| `id` | `id` | `Long` | `@TableId`，由统一 ID 策略生成 |
| `business_type` | `businessType` | `String` | 全局唯一、转大写；首次发布后不可修改 |
| `business_name` | `businessName` | `String` | 管理页面展示名称 |
| `form_code` | `formCode` | `String` | 稳定表单身份，首次发布后不可修改 |
| `form_name` | `formName` | `String` | 表单展示名称 |
| `process_code` | `processCode` | `String` | 稳定流程身份，首次发布后不可修改 |
| `process_name` | `processName` | `String` | 流程展示名称 |
| `current_form_version_id` | `currentFormVersionId` | `Long` | Controller DTO 不允许直接修改，只能由联合发布事务更新 |
| `current_process_version_id` | `currentProcessVersionId` | `Long` | Controller DTO 不允许直接修改，只能由联合发布事务更新 |
| `extension_service` | `extensionService` | `String` | 中心配置的稳定业务扩展服务名；创建申请时冻结，用于可选审批前业务校验和事件路由，业务客户端不重复配置 |
| `title_field` | `titleField` | `String` | 可空，必须引用表单 Schema 中存在的字段 |
| `status` | `status` | `String` | `0` 启用、`1` 停用，实体声明；DTO 从 `BaseDTO` 继承 |
| `version` | `version` | `Integer` | `@Version` 乐观锁 |
| `create_by/create_time/update_by/update_time/remark` | 基础字段 | 基类类型 | 实体继承 `BaseEntity`，DTO 不重复技术字段和 `remark` |

生成规则：

1. `WorkflowBusinessType` 继承 `BaseEntity`，使用 `@Getter`、`@Setter`、`@TableName("wf_business_type")`、`@TableId` 和 `@Version`。
2. `WorkflowBusinessTypeDTO` 继承 `BaseDTO`，不实现 `Serializable`，不声明审计字段、`status`、`remark` 或 `serialVersionUID`。
3. `WorkflowBusinessTypeVO` 是 Controller 返回模型，不允许返回持久化实体。
4. `WorkflowBusinessTypeConvert` 显式完成 Entity、DTO、VO 转换，不放入 `hk-api-workflow`。
5. `WorkflowBusinessTypeMapper` 继承 `BatchMapper<WorkflowBusinessType>`，不重复声明 MyBatis-Plus 已有 CRUD。
6. 自定义列表查询使用 `WorkflowBusinessTypeDTO` 入参、`WorkflowBusinessTypeVO` 返回；`GET /list` 先调用 `startPage()`，禁止内存分页。
7. `IWorkflowBusinessTypeService` 继承 `IService<WorkflowBusinessType>`；`WorkflowBusinessTypeServiceImpl` 继承 `BatchServiceImpl<WorkflowBusinessTypeMapper, WorkflowBusinessType>`。
8. Controller 继承 `BaseController`，接收 DTO、返回 VO，并使用 `AjaxResult`、`TableDataInfo`、`@Log` 和 `@Validated`。
9. 不生成物理删除接口。业务类型存在草稿或历史版本后只能停用，不能删除。
10. 所有新增 Java 类型、接口方法、模型字段和常量必须遵守 `code-documentation-rules` 的中文 JavaDoc 规范。

Mapper XML 至少包含：

```text
WorkflowBusinessTypeResult
WorkflowBusinessTypeVOResult
workflowBusinessTypeColumns
selectWorkflowBusinessTypeList(WorkflowBusinessTypeDTO)
selectWorkflowBusinessTypeById(Long)
checkBusinessTypeUnique(String)
```

`WorkflowBusinessTypeVO` 除实体业务字段外，增加当前表单版本号、当前流程版本号和对应版本状态等展示投影；这些字段由 XML 联表查询产生，不写回实体。列表查询支持 `businessType`、`businessName`、`formCode`、`processCode`、`extensionService` 和 `status`；编码字段精确或受控匹配，名称字段模糊匹配。名称包含 `List` 的 SQL 不写死 `order by`，排序交给公共分页排序上下文。

Controller 接口：

| 方法 | 路径 | 说明 |
|---|---|---|
| `GET` | `/business-type/list` | DTO 条件数据库分页，返回 `TableDataInfo` 中的 VO 列表 |
| `GET` | `/business-type/{id}` | 返回单条 `WorkflowBusinessTypeVO` |
| `POST` | `/business-type` | 创建业务类型和初始设计身份，不直接发布版本 |
| `PUT` | `/business-type` | 修改名称、服务绑定、标题字段等允许编辑的基础信息 |
| `PUT` | `/business-type/{id}/status` | 启用或停用；停用不影响已产生的历史事件 |

不生成 `DELETE /business-type/{ids}`。联合发布接口属于 `WorkflowDesignPackagePublishService`，不放入数据库对象的通用修改接口。

唯一约束和索引：

```text
UNIQUE KEY uk_wf_business_type_business_type (business_type)
UNIQUE KEY uk_wf_business_type_form_code (form_code)
UNIQUE KEY uk_wf_business_type_process_code (process_code)
KEY idx_wf_business_type_extension_status (extension_service, status)
```

由于前端存在“流程定义管理”页面，`04_hk_workflow_permissions.sql` 必须按 Skill 生成幂等的 `sys_page`、`sys_btn`、`sys_column` 和菜单关系。页面按钮至少包含新增、修改、启用、停用、表单设计、流程设计、查看版本和联合发布；不登记删除按钮。页面列编码必须与 `WorkflowBusinessTypeVO` 和前端字段一致。

其他工作流持久化对象后续生成时同样执行该 Skill；本节先固定 `wf_business_type` 的完整对象链，不能用通用 Repository 或动态 Map 替代。

实际生成代码后的最窄验收命令：

```powershell
mvn -pl hk-workflow/hk-workflow-service -am test
```

验收时还要逐项检查中文 JavaDoc、DTO 基础字段、Entity/DTO/VO 转换边界、Mapper namespace、XML 查询字段、数据库分页、唯一性校验和资源 SQL 幂等性。

---

## 12. 工作流服务测试文件

```text
src/test/java/com/hk/workflow/
├── architecture/
│   └── WorkflowArchitectureTest.java
├── application/
│   ├── WorkflowSubmissionServiceTest.java
│   ├── WorkflowApprovalServiceTest.java
│   ├── WorkflowDesignPackagePublishServiceTest.java
│   └── WorkflowOutboxDispatchServiceTest.java
├── domain/
│   ├── WorkflowFormSchemaValidatorTest.java
│   ├── WorkflowProcessModelValidatorTest.java
│   ├── WorkflowStateMachineTest.java
│   └── ApprovalAssigneeRuleRegistryTest.java
├── infrastructure/
│   ├── FlowableCompatibilityIntegrationTest.java
│   ├── FlowableReturnIntegrationTest.java
│   ├── WorkflowTaskQueryRepositoryTest.java
│   └── WorkflowOutboxConcurrencyTest.java
└── interfaces/
    ├── WorkflowApplicationControllerTest.java
    └── WorkflowTaskControllerTest.java
```

`WorkflowArchitectureTest` 使用 ArchUnit 固化：

1. 业务模块不得被任何工作流模块依赖。
2. `domain` 不得依赖 `interfaces`、`infrastructure`、Flowable 或 MyBatis。
3. `application` 可以依赖中心库 Mapper 或领域 Port，但不得依赖 Flowable、Feign Client、Servlet/Web 类型或租户数据源路由 API。
4. Flowable 类型只能位于 `infrastructure.flowable`。
5. `ApprovalAssigneeRule` 只能在工作流服务内部实现。

测试分层与数据库来源：

- 单元测试和 ArchUnit 测试不依赖数据库，默认由 `mvn test` 执行。
- Flowable、Mapper、Outbox 并发类测试统一标记 `@Tag("integration")`，默认测试阶段排除。
- `hk-workflow-service` 提供 `workflow-integration` Maven Profile，使用 Testcontainers MySQL 初始化 Flowable 官方 DDL 与 HK 工作流 SQL；本地显式数据库只能通过该 Profile 的测试配置覆盖，不能读取开发或生产数据源。
- CI 的普通构建执行单元测试；合并前或发布流水线执行 `mvn -pl hk-workflow/hk-workflow-service -am -Pworkflow-integration verify`。测试失败不能通过删除集成测试或改成 Mock Flowable 规避。

---

## 13. 前端模块与文件结构

新增独立工作区应用 `apps/workflow`，共享请求模型放在 `packages/core`，保持与 System、Basic Data、Job 应用一致。

```text
hk-ui-next/
├── apps/workflow/
│   ├── package.json
│   ├── vite.config.ts
│   ├── index.html
│   └── src/
│       ├── main.ts
│       ├── App.vue
│       ├── assets/workflow-ui.css
│       ├── router/index.ts
│       ├── pages/
│       ├── components/
│       ├── composables/
│       ├── types/
│       └── utils/
└── packages/core/src/
    ├── workflow-api.ts
    └── workflow-model.ts
```

### 13.1 页面文件

```text
pages/
├── WorkflowBusinessTypesPage.vue
├── WorkflowFormDesignerPage.vue
├── WorkflowProcessDesignerPage.vue
├── WorkflowStartPage.vue
├── WorkflowMyApplicationsPage.vue
├── WorkflowTaskCenterPage.vue
├── WorkflowApplicationDetailPage.vue
└── WorkflowOutboxAdminPage.vue
```

`WorkflowTaskCenterPage` 使用固定 Tab 展示待办和已办，复用同一套筛选、分页和列表组件，只切换查询类型。抄送和流程结果通过系统消息提示展示，点击 `targetUrl` 进入流程详情，已读状态由系统通知能力统一处理。

### 13.2 表单设计与渲染组件

```text
components/form/
├── WorkflowFormDesigner.vue
├── WorkflowFieldPalette.vue
├── WorkflowFormCanvas.vue
├── WorkflowFieldPropertyPanel.vue
├── WorkflowFormLayoutEditor.vue
├── WorkflowRuleEditor.vue
├── WorkflowDynamicForm.vue
├── WorkflowFormDetail.vue
├── WorkflowFieldRenderer.vue
└── fields/
    ├── WorkflowTextField.vue
    ├── WorkflowNumberField.vue
    ├── WorkflowDateField.vue
    ├── WorkflowSelectField.vue
    ├── WorkflowUserField.vue
    ├── WorkflowDeptField.vue
    ├── WorkflowFileField.vue
    └── WorkflowSubTableField.vue
```

字段元数据复用 `sys_column` 已有的数据类型、数据源编码和参数结构，但表单版本保存完整冻结 Schema，不能在历史详情页重新读取最新列定义。

### 13.3 流程设计组件

```text
components/process/
├── WorkflowProcessDesigner.vue
├── WorkflowNodePalette.vue
├── WorkflowProcessCanvas.vue
├── WorkflowNodePropertyPanel.vue
├── WorkflowApprovalRuleEditor.vue
├── WorkflowNodePermissionEditor.vue
├── WorkflowConditionEditor.vue
├── WorkflowStarterSelectionEditor.vue
└── nodes/
    ├── StartNode.vue
    ├── ApprovalNode.vue
    ├── ConditionNode.vue
    ├── ParallelNode.vue
    ├── CountersignNode.vue
    ├── CcNode.vue
    └── EndNode.vue
```

审批与会签节点属性面板提供“审批前业务校验”开关，对应设计模型字段
`businessApprovalValidation`。该字段默认 `false`，只有 `APPROVAL`、`COUNTERSIGN` 节点允许配置；
开启后中心服务才会按申请冻结的 `extension_service` 调用业务侧 `WorkflowApprovalValidator`。

### 13.4 审批与详情组件

```text
components/application/
├── WorkflowApplicationHeader.vue
├── WorkflowStatusBadge.vue
├── WorkflowTimeline.vue
├── WorkflowDiagramViewer.vue
├── WorkflowTaskActionBar.vue
├── WorkflowApprovalDialog.vue
├── WorkflowReturnDialog.vue
├── WorkflowTransferDialog.vue
└── WorkflowCommentAttachments.vue
```

### 13.5 Composable 与类型文件

```text
composables/
├── useWorkflowBusinessTypes.ts
├── useWorkflowFormDesigner.ts
├── useWorkflowProcessDesigner.ts
├── useWorkflowApplications.ts
├── useWorkflowTasks.ts
└── useWorkflowOutbox.ts

types/
├── workflowForm.ts
├── workflowProcess.ts
├── workflowApplication.ts
└── workflowTask.ts

utils/
├── workflowSchemaValidator.ts
├── workflowDisplayFormatter.ts
└── workflowGraphLayout.ts
```

前端只提交稳定字段编码、规则编码和参数，不提交 Java 类名、Bean 名、校验器编码、回调编码或任意数据源 URL。

---

## 14. 平台接入文件

| 文件 | 改动 |
|---|---|
| `hk-common/hk-common-core/.../ServiceNameConstants.java` | 增加 `WORKFLOW_SERVICE = "workflow"` |
| `hk-gateway/src/main/resources/application.yml` | 增加 `id: workflow`、`uri: lb://workflow`、`Path=/workflow/**` 和 `StripPrefix=1` |
| `hk-ui-next/package.json` | `workspaces` 已覆盖 `apps/*`，无需新增 `pnpm-workspace.yaml`；按现有脚本约定补工作流入口 |
| `hk-ui-next/packages/config/src/runtime.ts` | 在 `ServiceKey`、`runtimeEnv.prefixes` 和 `services` 中登记 `workflow` |
| `hk-ui-next/scripts/dev-all.mjs` | `availableApps` 增加 `['workflow', '@hk/workflow']` |
| `hk-ui-next/scripts/build-all.mjs` | 构建清单增加 `@hk/workflow` |
| `hk-ui-next/vite.shared.ts` | `workspaceAppProxies` 增加 `/hk/workflow` 到工作流前端端口的代理 |
| `hk-ui-next/apps/shared/pageComponentRegistry.ts` | 注册 `hk-workflow/<route>/index` 页面映射 |
| `hk-ui-next/.env.local`、`.env.dev`、`.env.test`、`.env.prod` | 增加 `VITE_WORKFLOW_PREFIX=/workflow` |
| `hk-ui-next/packages/core/src/request.ts` | 把 `workflow` 加入中心服务集合，浏览器请求不注入 `tenant` |
| `hk-common-security` Feign 请求拦截器 | 识别目标服务 `workflow` 并禁止透传 `tenant`；其他服务维持原行为 |
| `sql/workflow/04_hk_workflow_permissions.sql` | 菜单、页面、按钮和列权限资源 |

前端或后端调用工作流接口时均不传 `tenant`。浏览器请求使用登录 Token；服务间请求使用统一 Feign 内部标记。工作流服务仍需防御性忽略误传的 `tenant`，并增加“有无该请求头行为完全一致”的回归测试。

---

## 15. 关键代码调用结构

### 15.1 提交流程

```mermaid
sequenceDiagram
    participant BC as 业务 Controller
    participant C as 业务提交组件
    participant R as WorkflowExtensionRegistry
    participant F as WorkflowApi
    participant S as WorkflowSubmissionService
    participant DB as 中心数据库
    participant E as FlowableEngineAdapter

    BC->>C: 组装提交上下文
    C->>R: 通用校验器 + 业务校验器
    C->>F: Feign submit(request)
    F->>S: submit(request)
    S->>DB: 中心事务开始
    S->>DB: 锁定最新申请并计算 submitRound
    S->>DB: 写 wf_application
    S->>E: start(applicationId)
    E->>DB: 写 Flowable 运行表
    S->>DB: 回写实例并写 Outbox
    DB-->>S: 提交
    S-->>BC: 最终 SubmissionResult
```

同一个 `businessType + businessId` 默认允许发起多次审批。每次发起生成独立的 `applicationId`，并通过
`rootApplicationId + previousApplicationId + submitRound` 串联历史轮次；中心服务不根据上一轮处于
`APPROVING/RETURNED/APPROVED` 等状态直接拒绝新申请。`requestId` 只负责同一次提交请求的幂等，不能用来判断
同一业务是否允许再次审批。

是否允许重复审批属于业务规则，由 `WorkflowSubmissionValidator` 按 `businessType` 扩展实现。校验失败时
业务提交组件在调用 Feign 前直接抛出统一校验异常。通用校验器可以处理所有业务一致的规则，
业务校验器可以依据业务状态、数据版本或审批历史决定是否允许再次发起，调用方不传校验器编码。

业务侧校验属于发起前检查，不天然提供跨请求并发互斥。若某个业务要求严格保证同一时刻只有一条有效申请，
业务模块必须使用自身的原子状态变更、唯一约束或等价并发控制完成最终兜底；工作流核心不设置全局活动申请唯一约束。

### 15.2 审批流程

```mermaid
sequenceDiagram
    participant UI as 前端
    participant A as WorkflowApprovalService
    participant X as FeignWorkflowCallbackInvoker
    participant B as 业务扩展 Endpoint
    participant E as FlowableTaskAdapter
    participant DB as 中心数据库

    UI->>A: actionId + taskId + expectedVersion
    A->>A: 归属、权限、任务状态、动作策略等中心通用校验
    alt 节点 businessApprovalValidation = true
        A->>X: validateApproval(application.extensionService)
        X->>B: Feign 同步调用业务校验器
        B-->>A: WorkflowValidationResult
    else 未开启
        A->>A: 跳过业务远程校验
    end
    A->>DB: 中心事务 + actionId 唯一屏障
    A->>E: 执行一次 Flowable 动作
    A->>DB: 更新投影、日志、Outbox
    DB-->>UI: 已提交最终结果
```

审批前业务校验是节点级可选能力，不是所有审批动作的固定远程依赖。开关关闭时审批完全由工作流服务完成；
开关开启时，目标服务只取自申请创建时冻结的 `extension_service`，不从审批请求或客户端配置推导。

### 15.3 回调流程

```mermaid
sequenceDiagram
    participant W as WorkflowOutboxWorker
    participant X as FeignWorkflowCallbackInvoker
    participant B as WorkflowIntegrationService
    participant R as WorkflowExtensionRegistry
    participant C as 业务 Callback SPI

    W->>X: 完整 WorkflowEvent
    X->>B: Feign handleCallback
    B->>R: businessType + eventType
    R->>C: 按稳定顺序执行
    C-->>B: 业务侧 eventId 幂等结果
    B-->>W: 整体成功/可重试/不可重试
```

回调失败只改变 Outbox 投递状态，不回滚或改变已经完成的流程节点。

---

## 16. 关键类代码骨架

以下代码只固定职责和调用方向，字段细节以主设计文档和实际接口契约为准。

### 16.1 Core SPI

```java
public interface WorkflowExtensionHandler {

    Set<String> businessTypes();

    default int order() {
        return 0;
    }
}

public interface WorkflowSubmissionValidator
        extends WorkflowExtensionHandler {

    WorkflowValidationResult validate(
            WorkflowValidationContext context);
}

public interface WorkflowApprovalValidator
        extends WorkflowExtensionHandler {

    WorkflowValidationResult validate(
            WorkflowApprovalContext context);
}

public interface WorkflowCallback
        extends WorkflowExtensionHandler {

    Set<WorkflowEventType> eventTypes();

    WorkflowCallbackResult handle(
            WorkflowCallbackContext context);
}
```

业务类型和顺序来自接口方法，不使用类注解或反射读取注册元数据。

### 16.2 提交远程契约

```java
public interface WorkflowApi {

    @PostMapping("/internal/workflow/submit")
    SubmissionResult submit(WorkflowSubmitRequest request);

    @PostMapping("/internal/workflow/callback")
    WorkflowCallbackResult handleCallback(WorkflowEvent event);
}
```

提交契约位于 `hk-api-workflow`。Starter 自动配置通过 `FeignClientBuilder` 创建 `WorkflowApi` Bean，业务服务可以直接注入该契约，不再增加只做一行转发的 `WorkflowClient` 和 `FeignWorkflowClient`。

对外任务动作统一使用一个命令：

```java
public record WorkflowTaskActionCommand(
        String applicationId,
        String taskId,
        WorkflowAction action,
        String actionId,
        Integer expectedVersion,
        String comment,
        String targetNodeCode,
        List<String> targetUserIds,
        String reason) {
}
```

Controller DTO、Feign 契约和 Core 不再为每个动作增加一套公共类型。`WorkflowActionExecutor` 必须按 `action` 校验专属参数，然后映射为 `domain.command` 下的强类型内部命令；新增动作仍需补齐权限、状态机、Flowable 映射和集成测试，不能仅增加枚举值。

### 16.3 业务侧统一集成服务

```java
@RestController
public class WorkflowIntegrationService {

    private final WorkflowExtensionRegistry registry;

    @PostMapping("/internal/workflow/callback")
    public WorkflowCallbackResult handleCallback(WorkflowEvent event) {
        // 根据 businessType + eventType 执行本地注册的回调。
    }
}
```

调用方不传校验器编码、回调编码或 `tenant`。注册中心根据 `businessType` 自动合并通用与业务校验器。

重复审批规则直接复用提交校验 SPI，不增加专用处理器类型：

```java
@Component
public class PurchaseDuplicateApprovalValidator
        implements WorkflowSubmissionValidator {

    private final PurchaseApprovalQuery approvalQuery;

    @Override
    public Set<String> businessTypes() {
        return Set.of("PURCHASE");
    }

    @Override
    public WorkflowValidationResult validate(
            WorkflowValidationContext context) {
        if (approvalQuery.isRepeatApprovalAllowed(
                context.businessId(), context.formData())) {
            return WorkflowValidationResult.success();
        }
        return WorkflowValidationResult.failure(List.of(
                new WorkflowValidationError(
                        null,
                        "DUPLICATE_APPROVAL",
                        "当前采购单不允许重复发起审批")));
    }
}
```

该实现位于采购等业务模块中，可以依赖业务模块自己的 Service 或 Repository；工作流服务不引用该实现，也不依赖任何业务模块。

### 16.4 服务端事务边界

```java
@Service
public class WorkflowSubmissionService {

    private final WorkflowSubmissionTransaction transaction;
    private final IWorkflowApplicationService applicationService;

    public SubmissionResult submit(WorkflowSubmitRequest request) {
        try {
            return transaction.execute(request);
        } catch (DuplicateRequestIdException exception) {
            WorkflowApplication application =
                    applicationService.getByRequestId(request.requestId());
            // 将已提交申请转换为幂等命中的 SubmissionResult。
        }
    }
}

@Service
public class WorkflowSubmissionTransaction {

    @Transactional
    public SubmissionResult execute(WorkflowSubmitRequest request) {
        WorkflowApplication latest =
                applicationMapper.selectLatestForUpdate(
                        request.businessType(), request.businessId());
        int submitRound = latest == null
                ? 1 : latest.getSubmitRound() + 1;
        // 创建独立申请、启动 Flowable、回写实例、写操作日志和 Outbox。
    }
}
```

重复请求异常在事务代理之外处理，回读的是首个事务已经提交的最终结果；接口不返回 `IN_PROGRESS`。
`WorkflowSubmissionTransaction` 只保证本轮中心数据的一致性和轮次递增，不承担重复审批业务策略。
不同 `requestId` 的并发请求竞争相同 `submitRound` 时，由 `WorkflowSubmissionService` 在事务代理外重新调用事务，
重新锁定最新申请并分配下一轮；不能把另一个请求的申请结果当作本次请求的幂等结果。

### 16.5 业务侧回调入口

回调 HTTP 入口已经合并到 `WorkflowIntegrationService`，不再单独维护 Endpoint 和 Dispatcher。该方法返回完整事件的整体结果；工作流服务不保存业务 Bean 名，也不按单个处理器重试。

### 16.6 Flowable 端口与适配器

```java
public interface WorkflowTaskPort {

    void approve(String taskId, Map<String, Object> variables);

    void returnTo(String processInstanceId, String targetNodeCode);

    void transfer(String taskId, String targetUserId);

    void delegate(String taskId, String targetUserId);

    void resolveDelegation(String taskId, Map<String, Object> variables);
}

@Component
public class FlowableTaskAdapter implements WorkflowTaskPort {

    private final TaskService taskService;
    private final RuntimeService runtimeService;

    // 只通过 Flowable Service API 执行状态变化。
}
```

接口和应用层只使用 HK 模型。`TaskService`、`RuntimeService` 等 Flowable 类型不得越过基础设施包边界。

---

## 17. 建议生成顺序

### 阶段一：工程骨架

1. 修改根 POM 和 `hk-api/pom.xml`。
2. 创建四个模块目录及 POM。
3. 创建启动类、基础配置和 AutoConfiguration imports。
4. 建立 ArchUnit 依赖规则。

### 阶段二：公共契约与 Starter

1. 生成 Core 命令、事件、结果、枚举和 SPI。
2. 实现不可变注册中心。
3. 生成 Feign 契约。
4. 实现客户端 Starter、提交模板和扩展 Endpoint。

### 阶段三：中心表与基础服务

1. 初始化 Flowable 官方 DDL。
2. 创建 HK 工作流表、实体、Mapper、XML，以及确有跨表查询职责的 `WorkflowTaskQueryRepository`。
3. 实现业务类型、表单版本和流程版本管理。
4. 实现中心事务提交闭环。

### 阶段四：Flowable 与审批

1. 实现 BPMN 生成与发布。
2. 实现审批人规则目录和任务监听器。
3. 实现审批动作、权限、幂等和时间线。
4. 通过启动、同意、退回、拒绝和结束集成测试。

### 阶段五：Outbox 与前端

1. 实现事件领取、租约、重试、死信和人工重投。
2. 实现系统站内通知写入和站外消息发布。
3. 创建工作流前端应用、表单设计器和流程设计器。
4. 创建发起、任务中心、详情和管理页面；任务中心只包含待办、已办 Tab，抄送从系统消息入口查看。
5. 完成权限 SQL、网关 `application.yml`、前端运行时/代理/构建脚本和页面注册。

---

## 18. 首期生成清单汇总

| 类别 | 必须生成 |
|---|---:|
| Maven 模块 | 4 个，其中 3 个位于 `hk-workflow`，1 个位于 `hk-api` |
| Core 公共 Java 文件 | 约 27 个，对外动作命令收敛后减少约 8 个 |
| 客户端 Starter Java/资源文件 | 约 12 个 |
| 工作流服务 Java 文件 | 约 90 个，按接口、应用、领域和基础设施分层 |
| Mapper XML | 8 个，动态索引延期时为 7 个 |
| SQL 文件 | 5 个 |
| 后端测试类 | 不少于 20 个 |
| Vue 页面 | 9 个，待办、已办和抄送合并为任务中心 |
| Vue 组件 | 30 个以上 |
| 前端 API/类型/Composable | 15 个以上 |

数量用于估算工作量，不作为强制凑数目标。实际生成时应以本文件列出的职责为边界，禁止通过新增 Maven 模块解决普通包分层问题。

---

## 19. 明确不生成的内容

- 不生成独立 SPI、API、Flowable Adapter 或服务端 Starter 模块。
- 不生成租户拦截器、租户数据源路由、`tenant_id` 或 `owner_tenant_id` 字段。
- 不生成业务模块到工作流服务的反向 Maven 依赖。
- 不生成由请求指定校验器、回调或审批人解析器的接口。
- 不生成逐处理器回调投递表。
- 不生成手工删除 Flowable 任务、执行或历史数据的代码。
- 不生成直接修改已发布表单或流程版本的接口。

该清单是后续代码生成、任务拆分和代码审查的统一基线。
