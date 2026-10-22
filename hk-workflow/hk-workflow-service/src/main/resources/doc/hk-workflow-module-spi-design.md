# HK Flowable 工作流模块化与 SPI 扩展设计方案

> 历史设计稿：本文中关于 `WorkflowApprovalValidator`、`businessApprovalValidation`、`validateApproval`
> 、同步远程审批前校验、撤回、终止、取消和退回次数上限的描述已废弃。当前实现以
`docs/workflow/hk-workflow-module-and-code-structure.md` 与实际代码为准；不得据此恢复未实现能力。

> 文档状态：实施设计基线
>
> 适用范围：HK 工作流核心模块、中心工作流服务及引用工作流能力的业务模块
>
> 核心约束：工作流模块不得引用任何业务模块，依赖方向只能由业务模块指向工作流模块
> 引擎决策：生产环境固定使用 Flowable；工作流数据全部存储在中心工作流数据库

> 当前实现边界（2026-10-12）：仅保留流程设计画布作为字段契约来源，字段定义随
> `wf_process_version.model_json` 固化；申请字段值和展示值按字段行树快照写入
> `wf_application_data`。不再使用独立表单设计器、`wf_form_version`、`formVersionId`
> 或 `formVersionNo`。本文早期章节中的表单版本示例仅作为历史设计记录，不得据此
> 新增接口、页面或数据库对象；Flowable 的 `ACT_*`、`FLW_*` 引擎表不做任何改动。

---

## 1. 设计目标

本方案解决以下问题：

1. 工作流能力以公共模块形式提供，采购、财务、库存等业务模块只需引入工作流客户端 Starter。
2. 业务模块通过 Spring Bean SPI 注册业务校验器和流程回调；审批人规则由工作流核心统一提供，流程设计时通过稳定规则编码选择。
3. 工作流核心根据“业务类型 + 处理类型”自动查找扩展，不由提交请求指定处理器编码。
4. 表单版本、流程版本、申请数据和流程实例统一由中心工作流服务管理。
5. 本地提交校验可以阻止发起；节点显式开启的业务审批前校验可以阻止本次审批；通知和业务回调在事务提交后异步执行。
6. 工作流核心不依赖具体业务代码，也不直接访问采购、财务等业务数据库。
7. 流程引擎固定使用 Flowable，并通过 `infrastructure.flowable` 下的 Engine、Task、Query 适配器隔离 Flowable
   API，业务代码不直接依赖引擎对象。

### 1.1 非目标

- 不允许工作流服务通过 Maven 依赖引入采购、财务等业务模块。
- 不允许提交方传入 `validatorCodes`、`callbackCodes` 或 Java 类名。
- 不允许将完整表单数据存入流程引擎变量。
- 不允许在流程事务提交前调用邮件、MQ、企业微信或外部业务回调。
- 不在 SPI 中暴露具体流程引擎的实体、任务或上下文类型。

---

## 2. 核心设计决策

| 决策       | 结论                                                                                                                |
|----------|-------------------------------------------------------------------------------------------------------------------|
| 模块依赖     | 业务模块依赖工作流模块，工作流模块不依赖业务模块                                                                                          |
| 模块粒度     | 只保留 Core、客户端 Starter、中心服务三个工作流模块；远程接口复用 `hk-api-workflow`，其余通过包分层而非 Maven 子模块隔离                                   |
| 业务扩展路由键  | `businessType + SPI 接口类型`；提交请求不携带处理器编码                                                                            |
| 审批人规则路由键 | 流程节点配置的 `assigneeRuleCode`；只允许选择工作流核心公布的规则                                                                        |
| 请求协议     | 调用方提交业务类型、业务标识、表单数据，以及可选标题和发起人选人结果；不提交处理器编码                                                                       |
| 注册方式     | 按 SPI 接口直接注册 Spring Bean，接口方法声明业务类型与顺序，不读取类注解                                                                     |
| 通用校验     | 注册到通配业务类型 `*`，与业务专用校验器合并执行                                                                                        |
| 表单流程绑定   | 根据全局唯一 `businessType` 查询当前生效业务表单和流程版本                                                                             |
| 版本处理     | 提交时发布表单版本和流程定义版本，已运行实例不跟随新版本变化                                                                                    |
| 同步处理     | 业务侧本地提交校验、中心通用审批校验、节点显式开启的业务审批前校验、核心审批人规则解析                                                                       |
| 异步处理     | 流程事件回调、消息通知、指标和外部系统同步                                                                                             |
| 跨 JVM 扩展 | 业务侧 Starter 自动暴露统一内部扩展端点；工作流服务按绑定的 `extension_service` 调用                                                         |
| 服务调用边界   | 服务间调用统一使用 Feign 并携带 `from-source: inner`；同时依赖网关剥离外部同名头和可信服务网络，不把请求头单独当作调用方身份证明                                    |
| 提交与审批幂等  | 申请、Flowable 操作、状态投影、操作日志和 Outbox 在中心数据库同一事务内提交；重复请求等待唯一键竞争结束后只读取已提交最终结果，不暴露 `IN_PROGRESS`                         |
| 回调语义     | 每个节点完成只创建一个逻辑事件；回调结果不反向改变流程状态，失败时使用同一 `eventId` 重投，业务侧 SPI 负责业务副作用幂等                                              |
| 引擎状态变更   | 只通过 Flowable 服务 API 或受控状态迁移驱动，业务代码不手工删除任务、执行、IdentityLink 或历史数据                                                   |
| 引擎实现     | 固定使用 Flowable，部署/运行、任务操作、引擎查询分别通过 `FlowableEngineAdapter`、注册的 `WorkflowTaskActionStrategy`、`FlowableQueryAdapter` |
| 数据源      | 表单、申请、流程定义、运行实例、任务、历史和事件全部存储在中心工作流数据库                                                                             |
| 数据定位     | `application_id` 全局唯一，并作为 Flowable `businessKey`；`process_instance_id` 保存引擎实例引用                                   |
| 数据访问     | 工作流服务只使用中心数据源；调用方不传 `tenant`，工作流表不保存 `tenant_id`，也不使用 Flowable Tenant API                                         |

---

## 3. 总体设计架构

```mermaid
flowchart TB
    subgraph BUSINESS["业务服务：采购 / 财务 / 库存"]
        BC["业务 Controller / Service"]
        TEMPLATE["WorkflowIntegrationService"]
        LOCALREG["本地扩展注册中心"]
        VALIDATOR["业务校验 SPI"]
        CALLBACK["业务回调 SPI"]
        EVENTCONSUMER["工作流事件消费者"]
        EXTENSIONAPI["内部扩展端点"]
    end

    subgraph FRONTEND["前端业务表单与流程设计器"]
        FORMDESIGN["表单设计器：字段 / 属性 / 数据源"]
        FLOWDESIGN["流程画布：节点 / 连线 / 审批人"]
        FORMRENDER["动态表单填写与详情渲染"]
    end

    subgraph CLIENT["hk-workflow-client-starter"]
        SCAN["SPI Bean 收集与注册"]
        CLIENTAPI["WorkflowApi"]
        ENDPOINT["WorkflowIntegrationService.handleCallback"]
    end

    subgraph SERVER["hk-workflow-service"]
        CONTROLLER["统一提交 / 审批 API"]
        CORE["提交与审批编排"]
        INTERCEPTOR["用户权限 / 幂等拦截器链"]
        BINDING["业务绑定与版本解析"]
        ENGINEPORT["Definition / Runtime / Task / Query Ports"]
        OUTBOX["Workflow Event Outbox"]
        INVOKER["WorkflowCallbackInvoker"]
        RULES["核心审批规则目录 / 注册表"]
    end

    subgraph ENGINE["hk-workflow-service / infrastructure.flowable"]
        FLOWABLE["FlowableEngineAdapter / TaskAdapter / QueryAdapter"]
        SERVICES["RepositoryService / RuntimeService<br/>TaskService / HistoryService"]
    end

    subgraph CENTERDB["中心工作流数据库"]
        HKDATA["业务类型 / 申请 / Outbox / 操作日志"]
        ENGINEDATA["流程定义 / 实例 / 任务 / 历史"]
    end

    BC --> TEMPLATE
    FORMDESIGN --> CONTROLLER
    FLOWDESIGN --> CONTROLLER
    FORMRENDER --> CONTROLLER
    FORMDESIGN -.字段协议.-> FLOWDESIGN
    TEMPLATE --> LOCALREG
    VALIDATOR --> LOCALREG
    SCAN --> LOCALREG
    ENDPOINT --> LOCALREG
    EXTENSIONAPI --> ENDPOINT
    TEMPLATE --> CLIENTAPI --> CONTROLLER
    CONTROLLER --> INTERCEPTOR --> CORE
    CORE --> BINDING
    CORE --> ENGINEPORT
    ENGINEPORT --> FLOWABLE --> SERVICES --> ENGINEDATA
    FLOWABLE --> RULES
    CORE --> HKDATA
    CORE --> INVOKER --> EXTENSIONAPI
    CORE --> OUTBOX --> HKDATA
    OUTBOX -.可靠投递.-> INVOKER
    INVOKER --> ENDPOINT --> LOCALREG --> CALLBACK
```

### 3.1 依赖方向

```text
hk-purchase ─────┐
hk-finance ──────┼──> hk-workflow-client-starter
hk-inventory ────┘              │
                                ├──> hk-workflow-core
                                └──> hk-api-workflow

hk-workflow-service
├── hk-workflow-core
├── hk-api-workflow
└── Flowable Process Engine 依赖

禁止：
hk-workflow-* ──X──> hk-purchase / hk-finance / hk-inventory
```

### 3.2 运行边界

Spring Bean SPI 注册只在当前 Spring 容器内有效。业务模块中的校验器不会自动出现在独立部署的 `hk-workflow-service` 中。

因此采用以下边界：

- 业务模块的提交校验在业务服务本地执行。
- 工作流服务执行登录用户权限、幂等、表单 Schema、流程状态等核心校验。
- 审批校验器仍注册在业务服务，由客户端 Starter 暴露统一内部端点；只有审批或会签节点显式配置
  `businessApprovalValidation=true` 时，工作流服务才同步调用该端点。
- 审批人规则属于工作流核心能力，流程设计时通过 `assigneeRuleCode` 选择核心支持的规则，业务模块不得注册或定义审批人解析器。
- 工作流服务产生标准事件，Outbox 投递器调用业务服务内部回调端点，再由本地注册中心执行回调。
- `wf_business_definition.extension_service` 是稳定业务扩展服务契约名的唯一权威来源，创建申请时发布到
  `wf_application.extension_service`；业务方不在客户端配置或提交请求中重复声明服务名。
- 所有表单都是业务表单，必须经过所属业务服务的提交校验，不存在绕过业务模块的中心直提入口。
- 所有服务间接口统一通过 Feign 调用，并由 Feign 拦截器写入 `from-source: inner`；业务服务不向工作流服务暴露任意类名或方法名。
- 工作流服务只依赖 `hk-workflow-core` 的公共模型和 `hk-api-workflow` 的远程契约，不依赖业务实现类。

---

## 4. 运行流程

### 4.1 业务流程提交

```mermaid
sequenceDiagram
    actor User as 用户
    participant Biz as 业务服务
    participant Template as WorkflowIntegrationService
    participant Registry as 本地扩展注册中心
    participant Workflow as 工作流服务
    participant Engine as 流程引擎适配器
    participant DB as 中心工作流库

    User->>Biz: 提交业务表单
    Biz->>Template: submit(command)
    Template->>Registry: 查找 */SUBMIT_VALIDATOR
    Registry-->>Template: 通用校验器列表
    Template->>Registry: 查找 PURCHASE/SUBMIT_VALIDATOR
    Registry-->>Template: 业务校验器列表
    Template->>Template: 按 order 合并并执行
    Template->>Workflow: 提交标准 WorkflowSubmitRequest
    Workflow->>Workflow: 用户权限、幂等和 Schema 校验
    Workflow->>DB: 查询业务绑定并发布版本
    Workflow->>DB: 保存 wf_application
    Workflow->>Engine: 启动流程实例
    Engine->>DB: 保存实例和任务
    Workflow->>DB: 回写实例并写入 Outbox
    Workflow-->>Template: 返回 applicationId / instanceId
    Template-->>Biz: 返回提交结果
```

### 4.2 审批与事件回调

```mermaid
sequenceDiagram
    actor Approver as 审批人
    participant Workflow as 工作流服务
    participant Engine as 流程引擎适配器
    participant Outbox as wf_event_outbox
    participant Dispatcher as Outbox投递器
    participant Starter as 业务侧扩展端点
    participant Registry as 本地扩展注册中心
    participant Callback as 业务回调处理器

    Approver->>Workflow: 同意 / 拒绝 / 转办 / 加签
    Workflow->>Workflow: 归属、权限、任务状态和幂等校验
    alt 节点 businessApprovalValidation = true
        Workflow->>Starter: 按申请发布的 extensionService 同步校验
        Starter->>Registry: businessType + APPROVAL_VALIDATOR
        Registry-->>Starter: 有序校验器列表
        Starter-->>Workflow: 校验结果
    else 节点未开启
        Workflow->>Workflow: 仅执行中心通用校验
    end
    Workflow->>Engine: 执行审批动作
    Engine-->>Workflow: 当前节点或最终状态
    Workflow->>Outbox: 写入标准 WorkflowEvent
    Workflow-->>Approver: 返回审批结果
    Outbox->>Dispatcher: 事务提交后扫描待投递事件
    Dispatcher->>Starter: 调用内部回调端点
    Starter->>Registry: businessType + eventType
    Registry-->>Starter: 有序回调处理器列表
    Starter->>Callback: 幂等执行回调
    Callback-->>Starter: 每个处理器的执行结果
    Starter-->>Dispatcher: 回调投递结果
```

### 4.3 业务表单统一提交边界

工作流平台不提供“纯通用表单”类型。每个表单都必须归属一个稳定的 `businessType`
，由前端设计器完成字段、表单布局、审批节点和流程连线设计，并绑定一个业务服务扩展边界。工作流服务只负责中心库中的表单快照、流程实例和审批编排，不反向依赖业务实体。

提交只保留一条路径：

```text
前端动态表单
    → 所属业务服务 Controller
    → WorkflowIntegrationService（本地业务校验）
    → 工作流服务（中心校验、持久化和 Flowable 启动）
```

业务服务发起的请求必须使用统一 Feign 客户端并携带 `from-source: inner`。本方案把“Feign 内部标记 +
网关剥离外部同名请求头 + 业务服务端口只在受信服务网络开放”作为首期内部调用边界；业务代码不能自行拼接 HTTP
请求绕过客户端。节点显式开启的审批前业务校验和异步回调通过业务侧内部扩展端点执行，但不形成第二条提交路径。该边界依赖网络与网关配置，不把
`from-source` 单独解释为密码学身份凭证。

---

## 5. 代码架构

### 5.1 Maven 模块

```text
hk-workflow/
├── hk-workflow-core
│   ├── command       提交、审批命令
│   ├── event         标准流程事件
│   ├── model         公共上下文、结果模型和错误契约
│   ├── spi           业务类型、顺序、提交/审批校验与回调 SPI
│   ├── registry      本地业务扩展注册中心
│   └── registry      不可变 SPI 注册中心
├── hk-workflow-client-starter
│   ├── autoconfigure 业务侧自动配置
│   ├── service       WorkflowIntegrationService
│   ├── support       工作流上下文构造
│   └── autoconfigure SPI 注册与集成服务自动配置
└── hk-workflow-service
    ├── interfaces    Controller 和远程契约实现
    ├── application   提交、审批、版本、通知和 Outbox 编排
    ├── domain        核心审批人规则、状态机和领域规则
    ├── infrastructure
    │   ├── flowable  Engine / Task / Query 适配器
    │   ├── persistence  Mapper、转换器和跨表查询适配器
    │   └── event     Outbox 投递、重试和死信
    └── resources

hk-api/
└── hk-api-workflow   Feign 接口、Fallback 和跨服务 DTO/VO
```

不再建立 `hk-workflow-api`、`hk-workflow-spi`、`hk-workflow-engine-flowable` 和 `hk-workflow-server-starter` 四个独立模块：公共模型与
SPI 合入 `hk-workflow-core`，Flowable 适配、持久化、Outbox 等服务端实现直接放入 `hk-workflow-service`。保留
`infrastructure.flowable` 包边界是为了避免 Flowable 类型进入应用层和领域层，不作为拆分 Maven 模块或运行时切换多引擎的理由。

生产业务模块只需显式引入 `hk-workflow-client-starter`；该 Starter 传递依赖 `hk-workflow-core` 和 `hk-api-workflow`。只有不使用
Spring Boot 自动配置的基础库或单元测试，才允许直接依赖 `hk-workflow-core`。中心工作流服务直接依赖 `hk-workflow-core`、
`hk-api-workflow` 和 Flowable Process Engine，不再通过服务端 Starter 二次封装自身能力。

业务模块的 POM 只声明一个工作流依赖：

```xml
<dependency>
    <groupId>com.hk</groupId>
    <artifactId>hk-workflow-client-starter</artifactId>
</dependency>
```

### 5.2 包依赖约束

```text
interfaces/application/domain
            │
            ▼
  按能力拆分的引擎端口
            │
            ▼
infrastructure.flowable
```

必须满足：

- `domain` 和 `application` 不得导入流程引擎包。
- `hk-workflow-core` 同时承载公共模型和 SPI 契约，但不得依赖 Spring Boot、Spring Context、MyBatis-Plus、Feign 或流程引擎。
- `hk-api-workflow` 只定义远程接口、Fallback 和传输模型；可以依赖 `hk-workflow-core` 复用稳定模型，不得依赖
  `hk-workflow-service`。
- `hk-workflow-client-starter` 可以依赖 Spring、Feign、`hk-workflow-core` 和 `hk-api-workflow`，不得依赖工作流服务实现。
- 生产业务模块只显式依赖客户端 Starter，不分别声明 Core 或 Feign 契约依赖。
- `hk-workflow-service` 内部用包边界隔离 application/domain 与 infrastructure.flowable，不为每个内部技术层建立 Maven 模块。
- 业务实体、Mapper、Service 不得出现在工作流模块中。

---

## 6. SPI 注册设计

### 6.1 业务扩展标识

业务类型必须是稳定编码，例如：

```text
PURCHASE
EXPENSE
LEAVE
CONTRACT
*
```

其中 `*` 表示适用于所有业务类型的通用处理器。

业务扩展直接通过 SPI 接口注册，接口类型本身就是处理类型，不再使用注解中的 `handlerType` 做二次声明。

### 6.2 流程事件类型

```java
public enum WorkflowEventType {
    PROCESS_STARTED,
    TASK_CREATED,
    TASK_COMPLETED,
    PROCESS_APPROVED,
    PROCESS_REJECTED,
    PROCESS_RETURNED,
    PROCESS_REVOKED,
    PROCESS_TERMINATED,
    PROCESS_CANCELLED
}
```

### 6.3 SPI 接口

```java
public interface WorkflowBusinessExtension {

    Set<String> businessTypes();

    default int order() {
        return 100;
    }
}

public interface WorkflowSubmissionValidator
        extends WorkflowBusinessExtension {

    WorkflowValidationResult validate(WorkflowSubmitRequest request);
}

public interface WorkflowApprovalValidator
        extends WorkflowBusinessExtension {

    void validate(WorkflowApprovalContext context);
}

public interface WorkflowCallbackHandler
        extends WorkflowBusinessExtension {

    Set<WorkflowEventType> eventTypes();

    void handle(WorkflowEventContext context);
}
```

业务实现可以直接实现接口；需要复用公共逻辑时可以提供可选抽象基类，但不能强制继承，因为 Java 只支持单继承。`@Component` 或
`@Bean` 只负责把实现交给 Spring，不再保存业务注册元数据。

### 6.4 业务扩展注册中心

```java
public final class WorkflowExtensionRegistry {

    private final Map<String, List<WorkflowSubmissionValidator>>
            submissionValidators;
    private final Map<String, List<WorkflowApprovalValidator>>
            approvalValidators;
    private final Map<WorkflowCallbackKey, List<WorkflowCallbackHandler>>
            callbacks;

    public WorkflowExtensionRegistry(
            Map<String, WorkflowSubmissionValidator> submissionBeans,
            Map<String, WorkflowApprovalValidator> approvalBeans,
            Map<String, WorkflowCallbackHandler> callbackBeans) {
        this.submissionValidators = registerSubmission(submissionBeans);
        this.approvalValidators = registerApproval(approvalBeans);
        this.callbacks = registerCallbacks(callbackBeans);
    }
}
```

注册阶段必须完成以下校验：

1. `businessTypes()` 不能为空；每个编码去空白、统一转为大写稳定编码并去重。
2. `*` 只能单独声明，不得与具体业务编码混用；一个实现可以服务多个明确业务类型。
3. `order()` 必须处于 `0–999`：公共前置处理器使用 `0–99`，业务处理器使用 `100–899`，后置审计处理器使用 `900–999`；同一顺序按
   Spring Bean 名稳定排序。
4. 回调的 `eventTypes()` 不能为空，且不能包含空值。
5. 校验器和回调允许同一个业务键注册多个实现。
6. 注册完成后转换为不可变 Map 和不可变 List，运行期不得动态修改。
7. 启动日志只输出业务类型、接口类型、事件类型和 Bean 名，不输出表单业务数据。

因为注册元数据来自接口方法，不再读取类注解，所以不需要 `AopUtils.getTargetClass()`，Spring AOP 代理也不影响注册。

### 6.5 通用处理器合并规则

提交时按照以下规则获取处理器：

```text
* 的 WorkflowSubmissionValidator
        +
PURCHASE 的 WorkflowSubmissionValidator
        ↓
按 order、Bean 名稳定排序
        ↓
顺序执行，任一失败立即终止
```

回调处理器同样合并通用和业务处理器。业务侧注册中心负责执行本地处理器并汇总为整体成功、可重试失败或不可重试失败；任一处理器失败都不反向改变流程状态。工作流侧只重投带有相同
`eventId` 的完整事件，不为单个处理器建立独立重试队列，因此已经成功的处理器也必须以 `eventId` 保证重复执行不产生第二次业务副作用。

处理器执行位置：

| 处理器                  | 注册位置 | 调用方                          | 执行方式        |
|----------------------|------|------------------------------|-------------|
| `SUBMIT_VALIDATOR`   | 业务服务 | `WorkflowIntegrationService` | 提交前本地同步执行   |
| `APPROVAL_VALIDATOR` | 业务服务 | 工作流服务调用内部扩展端点                | 审批动作前远程同步执行 |
| `*_CALLBACK`         | 业务服务 | 工作流 Outbox 投递器调用内部扩展端点       | 事务提交后异步执行   |

审批人解析不属于业务扩展注册中心，由核心的 `ApprovalAssigneeRuleRegistry` 独立管理：

```text
nodeId + assigneeRuleCode + ruleParams
```

`assigneeRuleCode` 是流程节点引用核心规则的稳定编码，不是业务 SPI 注册键，也不允许提交请求临时传入。规则实现通过强类型接口直接注入核心注册表，不扫描业务模块注解，也不按
`businessType` 区分。规则解析所需的用户、部门、岗位和角色数据通过工作流核心的 `OrganizationDirectoryPort` 查询，其基础设施实现调用
HK 系统服务，不依赖采购、财务等业务模块。

排序只采用一套规则：读取接口 `order()`，相同顺序再按 Spring Bean 名升序。Spring 直接注入 `Map<String, SPI>`，键为 Bean
名，因此不需要反射原始类型。

### 6.6 核心审批人规则

审批人规则不属于业务 SPI，由工作流核心定义固定编码：

```java
public enum ApprovalRuleCode {
    SPECIFIED_USERS,
    ROLE_USERS,
    POST_USERS,
    SAME_DEPARTMENT_USERS,
    DEPARTMENT_LEADER,
    DIRECT_MANAGER,
    MULTI_LEVEL_MANAGER,
    STARTER_SELECTED,
    FORM_FIELD_USERS
}
```

| 规则编码                    | 设计器名称  | 主要参数                                 | 处理含义                            |
|-------------------------|--------|--------------------------------------|---------------------------------|
| `SPECIFIED_USERS`       | 指定人员   | `userIds`                            | 固定选择一个或多个人员                     |
| `ROLE_USERS`            | 指定角色   | `roleIds`、`departmentScope`          | 查找指定角色下的有效人员                    |
| `POST_USERS`            | 指定岗位   | `postIds`、`departmentScope`          | 查找指定岗位下的有效人员                    |
| `SAME_DEPARTMENT_USERS` | 同部门人员  | `source`、`roleIds`、`postIds`         | 以发起人或表单部门为基准，在同一部门内按可选角色或岗位筛选人员 |
| `DEPARTMENT_LEADER`     | 部门负责人  | `source`、`leaderLevel`               | 查找发起人部门或表单指定部门的负责人              |
| `DIRECT_MANAGER`        | 直接上级   | `source`、`emptyStrategy`             | 查找发起人或表单指定人员的直接上级领导             |
| `MULTI_LEVEL_MANAGER`   | 多级上级   | `levels`、`includeDirectManager`      | 按组织链查找连续多级领导                    |
| `STARTER_SELECTED`      | 发起人自选  | `selectionKey`、`minCount`、`maxCount` | 使用提交时发布的选人结果                    |
| `FORM_FIELD_USERS`      | 表单字段人员 | `fieldKey`                           | 从人员或部门类型表单字段解析办理人               |

所有规则统一执行以下公共约束：人员必须有效、位于规则允许的组织或选人范围、结果去重并保持确定顺序。首期 `emptyStrategy` 只允许
`FAIL`，解析为空或组织服务不可用时必须失败关闭，禁止静默创建无办理人任务。若后续确需“无人时跳过”，必须由 BPMN
生成器把该语义编译为任务前的显式条件网关并经过发布校验，不能在 TaskListener 创建任务后迁移执行状态。
`SAME_DEPARTMENT_USERS` 不等于默认选择部门全部人员，设计器必须要求至少配置角色、岗位或明确的全员策略，避免误生成大批候选人。

核心规则接口：

```java
record ApprovalRuleDescriptor(
        ApprovalRuleCode code,
        String displayName,
        Set<WorkflowNodeType> supportedNodeTypes,
        JsonNode parameterSchema) {
}

interface ApprovalAssigneeRule {

    ApprovalRuleCode code();

    ApprovalRuleDescriptor descriptor();

    void validateConfig(
            JsonNode ruleParams,
            ProcessPublishContext context);

    List<String> resolve(WorkflowApplication application,
                         Map<String, Object> formData,
                         Map<String, List<String>> starterSelections,
                         Map<String, Object> parameters);
}
```

`ApprovalAssigneeRule` 位于 `hk-workflow-service` 的 `domain.assignee` 内部包，不放入 `hk-workflow-core.spi`，也不作为客户端
Starter 的公开扩展接口。核心实现与注册配置放在同一服务端包；对外只通过 `hk-workflow-core` 返回不可执行的
`ApprovalRuleDescriptor` DTO。业务模块没有对 `hk-workflow-service` 的依赖，因此编译期无法引用审批人规则实现；同时使用
ArchUnit 阻止 `domain.assignee` 反向依赖业务包。

注册以接口为主，不需要反射。可以提供 `AbstractApprovalAssigneeRule`
复用人员有效性、组织范围、去重和空结果处理，但抽象基类只承载公共算法，不承载业务注册元数据，也不作为业务扩展入口。

`descriptor()` 提供设计器名称、适用节点、参数 Schema 和选项数据源；`validateConfig(...)` 在流程发布时执行规则专属校验。注册中心直接收集核心实现，无注解反射：

```java
public final class ApprovalAssigneeRuleRegistry {

    private final Map<ApprovalRuleCode, ApprovalAssigneeRule> rules;

    public ApprovalAssigneeRuleRegistry(
            Map<String, ApprovalAssigneeRule> ruleBeans) {
        EnumMap<ApprovalRuleCode, ApprovalAssigneeRule> registered =
                new EnumMap<>(ApprovalRuleCode.class);
        ruleBeans.forEach((beanName, rule) -> {
            if (rule.code() == null) {
                throw new IllegalStateException(
                        "审批人规则编码不能为空: " + beanName);
            }
            if (registered.putIfAbsent(rule.code(), rule) != null) {
                throw new IllegalStateException(
                        "审批人规则重复注册: " + rule.code());
            }
            if (rule.descriptor() == null
                    || rule.descriptor().code() != rule.code()) {
                throw new IllegalStateException(
                        "审批人规则目录与实现编码不一致: " + beanName);
            }
        });
        this.rules = Map.copyOf(registered);
    }
}
```

流程节点配置示例：

```json
{
  "nodeId": "managerApproval",
  "assigneeRuleCode": "DIRECT_MANAGER",
  "ruleParams": {
    "source": "APPLICANT",
    "emptyStrategy": "FAIL"
  }
}
```

“同部门人员”节点示例：

```json
{
  "nodeId": "departmentReview",
  "assigneeRuleCode": "SAME_DEPARTMENT_USERS",
  "ruleParams": {
    "source": "APPLICANT_DEPARTMENT",
    "roleIds": ["DEPARTMENT_AUDITOR"],
    "postIds": [],
    "emptyStrategy": "FAIL"
  }
}
```

流程设计器通过 `GET /workflow/process-design/approval-rules` 读取核心规则目录，以 `code` 作为保存值，展示名称只用于界面。保存草稿时保留
`assigneeRuleCode + ruleParams`；运行时 Flowable TaskListener 调用核心注册表计算办理人。业务模块不能增加新的规则编码。新增规则必须修改工作流核心枚举、规则实现、参数
Schema、设计器协议和测试。

```mermaid
flowchart LR
    DESIGNER["流程设计器"] -->|读取规则目录| CATALOG["核心规则目录 API"]
    CATALOG --> REGISTRY["ApprovalAssigneeRuleRegistry"]
    DESIGNER -->|保存 code + params| MODEL["wf_process_version.model_json"]
    MODEL --> PUBLISH["流程发布服务"]
    PUBLISH -->|validateConfig| REGISTRY
    PUBLISH -->|生成扩展属性| BPMN["Flowable BPMN"]
    BPMN --> LISTENER["任务创建监听器"]
    LISTENER -->|按 code 查找| REGISTRY
    REGISTRY --> RULE["核心规则实现"]
    RULE --> ORG["OrganizationDirectoryPort"]
```

流程发布必须执行以下服务端校验，不能只依赖前端：

1. 审批节点必须填写 `assigneeRuleCode`，并且编码存在于核心注册表。
2. `ruleParams` 必须符合该规则 `descriptor()` 公布的参数 Schema，并通过 `validateConfig(...)`。
3. `FORM_FIELD_USERS`、表单部门来源等引用字段必须存在于绑定的已发布表单版本，且字段类型匹配。
4. 指定人员、角色、岗位和部门必须存在、有效并位于规则允许的组织范围。
5. `STARTER_SELECTED` 必须配置唯一 `selectionKey` 和合法人数范围，提交时缺少选择结果直接拒绝启动。
6. 首期 `emptyStrategy` 必须为 `FAIL`；出现其他值时发布直接失败。后续跳过语义只能通过显式条件网关建模。
7. 会签、或签、候选人数和规则返回类型必须兼容，避免运行时产生零实例或无候选任务。

---

## 7. 核心提交与回调设计

### 7.1 业务侧提交 API

业务代码只调用：

```java
SubmissionResult result = workflowSubmissionTemplate.submit(
        "PURCHASE",
        purchaseId,
        formData
);
```

需要自定义标题或发起人选人时使用完整命令：

```java
SubmissionResult result = workflowSubmissionTemplate.submit(
        WorkflowSubmitCommand.builder()
                .businessType("PURCHASE")
                .businessId(purchaseId)
                .formData(formData)
                .title("采购申请-华东仓")
                .starterSelections(Map.of(
                        "purchase.manager.reviewer",
                        List.of(managerUserId)))
                .build());
```

三参数方法只是便捷重载：标题为空时根据 `wf_business_definition.title_field` 从表单数据提取；没有发起人选人节点时
`starterSelections` 为空。发起人选人结果统一以流程节点配置的稳定 `selectionKey`（例如 `purchase.manager.reviewer`
）为键，不能使用易随版本变化的 `nodeId`；发布时校验同一流程版本内 `selectionKey` 唯一，提交时要求传入键集合与所有
`STARTER_SELECTED` 节点要求的键集合完全一致，多传或少传都拒绝。调用方仍然不能传入校验器、解析器或回调编码。

`WorkflowIntegrationService` 自动补充：

- 当前用户和部门。
- 请求幂等键。
- 链路追踪标识。

处理器编码和扩展服务名都不出现在提交参数中。扩展服务只由中心配置的
`wf_business_definition.extension_service` 决定，并在创建申请时发布。

### 7.2 业务侧提交客户端与回调入口

`WorkflowSubmitRequestFactory` 直接构造 `WorkflowSubmitRequest`，本地校验器与远程提交接口使用同一个请求对象。回调入口
`WorkflowIntegrationService` 将收到的 `WorkflowEvent` 直接传给 `WorkflowCallback.handle(event)`
。不为已有请求或事件额外创建仅用于传参的上下文包装类。

```java
public class WorkflowSubmissionClient {

    private final WorkflowExtensionRegistry registry;
    private final WorkflowApi workflowApi;
    private final WorkflowSubmitRequestFactory requestFactory;

    public SubmissionResult submit(
            WorkflowSubmitCommand<?> command) {
        WorkflowSubmitRequest request = requestFactory.create(command);
        for (WorkflowSubmissionValidator validator : registry.submissionValidators(request.businessType())) {
            WorkflowValidationResult result = validator.validate(request);
            if (result == null || !result.valid()) {
                String message = result == null ? "业务工作流校验未返回结果"
                        : String.join("；", result.errors().stream().map(WorkflowValidationError::message).toList());
                throw new ServiceException(message);
            }
        }
        return workflowApi.submit(request);
    }
}
```

### 7.3 服务端提交编排

```java
public SubmissionResult submit(WorkflowSubmitRequest request) {
    workflowInterceptorChain.check(request);

    WorkflowBinding binding = bindingService.resolve(
            request.businessType());

    formSchemaValidator.validate(binding.formVersionId(), request.formData());

    try {
        return transactionTemplate.execute(status -> {
            WorkflowApplication application =
                    applicationService.create(request, binding);

            WorkflowInstance instance = flowableEngineAdapter.start(
                    WorkflowStartCommand.from(application, binding));

            applicationService.bindInstance(application.id(), instance);
            workflowEventOutbox.append(
                    WorkflowEvent.processStarted(application, instance),
                    binding.extensionService());

            return SubmissionResult.from(application, instance);
        });
    } catch (DuplicateRequestIdException exception) {
        return applicationService.requireCommittedResult(
                request.requestId());
    }
}
```

`wf_application.request_id` 唯一约束是提交幂等屏障。首个请求在一个中心数据库事务中完成申请创建、Flowable 启动、实例回写和
Outbox 写入；并发重复请求在唯一键处等待首个事务结束。首个事务提交后，重复请求回读并返回最终结果；首个事务回滚时，其占位和流程数据一并回滚，后续请求可以继续创建。接口不暴露中间
`PROCESSING` 状态。

### 7.4 回调路由

```java
public void dispatch(WorkflowEventOutboxRecord record) {
    remoteExtensionInvoker.dispatchCallback(
            record.targetService(), record.event());
}
```

Outbox 写入时必须发布 `target_service`、事件版本和顺序号；投递器不得根据当前 `wf_business_definition`
重新解析服务。业务类型停用或服务契约升级只影响新提交，不能阻断已经产生的事件。事件领取使用原子条件更新或
`SELECT ... FOR UPDATE SKIP LOCKED`，租约到期后可重新领取；同一 `application_id` 按 `seq` 串行投递，避免状态事件倒序。

每个流程节点完成只生成一个逻辑回调事件，幂等键为：

```text
eventId
```

工作流服务不感知业务服务内部存在多少个 SPI 处理器，也不保存逐处理器执行状态。业务服务收到事件后按
`businessType + eventType` 查找本地 SPI 并执行；各业务处理器必须以 `eventId` 保证业务副作用幂等。

`WorkflowEvent` 必须携带业务服务无法从中心库自行查询的最小上下文：

```text
eventId
eventType
occurredAt
seq
applicationId
businessType
businessId
formVersionId
processInstanceId
taskId
operatorId
action
payload
```

Outbox 投递器扫描 `PENDING/RETRY` 记录，只使用事件写入时发布的 `target_service`
调用业务侧内部回调端点，不再查询当前业务类型绑定。领取必须采用带状态和租约条件的原子更新，或
`SELECT ... FOR UPDATE SKIP LOCKED`；执行器异常后由 `locked_until` 超时回收。同一 `application_id` 的事件必须按 `seq`
串行，前序事件未完成时不得投递后序事件。

租约恢复直接并入 Worker 的领取语句，不单独创建 LeaseRecovery 调度器。领取条件必须覆盖租约已过期的处理中记录，并用条件更新保证单条事件只被一个
Worker 获得；如果最终 SQL 无法原子完成该语义，则必须恢复独立恢复组件，不能以精简类数量为由删除故障恢复能力。

回调发生在流程事务提交之后，业务回调成功或失败都不反向改变流程状态。业务端点成功响应时 Outbox 标记 `COMPLETED`
；网络异常、超时或业务端点明确返回可重试失败时标记 `RETRY`，按 `next_retry_at` 指数退避；超过最大次数进入 `DEAD`，可由人工补偿重发同一个
`eventId`。

保留重试意味着远程端点可能被物理调用多次，因此本方案保证的是“每个节点完成只产生一个事件、业务效果只生效一次”，不承诺 HTTP
恰好调用一次。重试始终投递完整事件，由业务服务负责本地 SPI 的幂等和失败处理；工作流服务不按 Bean 名定向重试。本流程不经过现有消息模块的消费门禁。

### 7.5 错误契约

```java
public record WorkflowValidationError(
        String field,
        String code,
        String message) {
}

public record WorkflowValidationResult(
        boolean valid,
        List<WorkflowValidationError> errors) {
}
```

返回结果需要区分：

```text
LOCAL_VALIDATION_FAILED     业务服务本地 SPI 校验失败
REMOTE_VALIDATION_FAILED    工作流服务或远程扩展校验失败
IDEMPOTENT_HIT              requestId 已成功处理，返回原提交结果
EXTENSION_UNAVAILABLE       远程扩展服务不可用，提交或审批失败关闭
FLOWABLE_OPERATION_FAILED   Flowable 操作失败且中心事务回滚
VERSION_CONFLICT            草稿、业务类型或申请版本已被其他请求修改
PROCESS_ALREADY_FINISHED    对终态申请继续执行审批动作
RETURN_LIMIT_EXCEEDED       退回次数已达 maxReturnCount，拒绝继续退回
RETURN_TARGET_INVALID       退回目标节点非法（不存在、跨定义、并行/会签子活动内）
```

字段错误使用表单字段 `key`，前端可以直接定位控件。远程扩展超时不能降级为跳过校验。

### 7.6 统一任务动作契约

浏览器接口、Feign 契约和 Core 对外只定义一个任务动作命令：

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

`WorkflowActionExecutor` 按 `action` 从 `WorkflowTaskActionFactory` 获取策略，先调用 `validate(command)`
校验专属参数，再执行申请锁定、版本、办理资格、节点策略和幂等屏障校验，最后直接调用 `execute(command, processInstanceId)`
，无需创建额外的上下文包装对象。流程实例标识取自申请记录，不能由前端另行指定。策略只执行对应引擎操作，申请状态、操作日志和终态回调继续由执行器在同一事务内处理。

新增任务动作时，实现 `WorkflowTaskActionStrategy`，在 `supportedActions()` 中声明动作并通过 `@Component` 注册即可。注册中心通过
Spring 注入的策略集合构建不可变动作映射；动作重复或未声明时启动失败，调用未注册动作时明确报错。无需在执行器中增加新的引擎操作分支；新增业务状态语义时仍需显式调整状态处理和相应测试。

---

## 8. 中心数据设计

### 8.1 中心库数据边界

```text
中心工作流数据库
├── Flowable 原生表
│   ├── ACT_RE_*      流程定义和部署
│   ├── ACT_RU_*      流程实例、任务和变量
│   ├── ACT_HI_*      历史实例、任务和变量
│   └── ACT_GE_*      通用资源和属性
└── HK 工作流扩展表
    ├── wf_business_definition
    ├── wf_form_version
    ├── wf_process_version
    ├── wf_application
    ├── wf_operation_log
    └── wf_event_outbox
```

### 8.2 最小扩展表

| 表                        | 作用                             | 关键字段                                                                                                                                                                                                                                                                                                 |
|--------------------------|--------------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `wf_business_definition` | 业务类型、表单/流程身份、当前成对版本和业务服务注册     | `business_type`、`form_code`、`process_code`、`current_form_version_id`、`current_process_version_id`、`extension_service`                                                                                                                                                                                |
| `wf_form_version`        | 不可变的字段、规则和填写/详情布局版本            | `business_type`、`version_no`、`version_status`、`form_schema_json`、`layout_json`、`version`                                                                                                                                                                                                             |
| `wf_process_version`     | 节点设计稿、BPMN XML 与 Flowable 部署引用 | `business_type`、`version_no`、`model_json`、`bpmn_xml`、`deployment_id`、`process_definition_id`、`version_status`、`version`                                                                                                                                                                              |
| `wf_application`         | 一次独立申请的状态投影                    | `id`、`business_type`、`business_id`、`extension_service`、`title`、`status`、`applicant_id`、`applicant_dept_id`、`submitted_at`、`finished_at`、`return_count`、`return_target_node`、`process_version_id`、`process_definition_id`、`process_instance_id`、`request_id`、`version`；详情字段快照存于 `wf_application_data` |
| `wf_operation_log`       | 审批时间线、动作幂等、意见、字段变更和审批附件        | `application_id`、`action_id`、`task_id`、`node_code`、`action`、`result_json`、`comment`、`file_ids_json`、`field_changes_json`、`operator_id`、`operator_name`、`occurred_at`                                                                                                                                 |
| `wf_event_outbox`        | 有序可靠事件与回调投递状态                  | `application_id`、`event_id`、`event_type`、`seq`、`target_service`、`payload_json`、`status`、`retry_count`、`next_retry_at`、`locked_until`、`last_error`、`delivered_at`                                                                                                                                     |

数据量较大或需要按动态字段检索时，可以增加：

| 表                      | 作用                       |
|------------------------|--------------------------|
| `wf_application_index` | 将允许检索、排序和统计的动态字段投影为结构化数据 |

约束基线：

- `wf_form_version(business_type, version_no)` 和 `wf_process_version(business_type, version_no)` 分别唯一，并通过
  `business_type` 外键引用 `wf_business_definition.business_type`。
- 三张可编辑设计表统一使用 MyBatis-Plus `@Version`：`wf_business_definition.version`、表单草稿 `version`、流程草稿
  `version`。
- `wf_operation_log(application_id, action_id)` 唯一，作为审批动作幂等屏障。
- 系统通知使用 `sys_notice(source_type, source_id)` 唯一约束，避免监听器或任务重试产生重复站内通知。
- `wf_application(business_type, business_id)` 使用普通索引，允许同一业务有多个独立申请；同一实例内的"退回/拒绝退回"只递增
  `return_count`。

### 8.3 表单定义与版本模型

`wf_business_definition` 合并原表单定义、流程定义和业务绑定的稳定信息。一个业务类型对应一个表单身份、一套流程身份和一对当前生效版本；同一业务流程需要不同入口时，使用不同业务类型编码：

```text
id
business_type           业务类型，稳定大写编码
business_name
form_code / form_name
process_code / process_name
current_form_version_id
current_process_version_id
extension_service       稳定业务服务契约名
title_field
status                  0 启用 / 1 停用，沿用 HK 通用状态编码
version                 乐观锁
create_by / create_time / update_by / update_time
```

表单和流程定义采用全局业务模板，不提供按租户覆盖。`current_form_version_id` 与 `current_process_version_id`
必须由业务设计包发布事务在同一行一次更新，禁止单独切换任一指针。发布命令必须同时携带业务类型行、表单草稿和流程草稿的
`expectedVersion`；事务内重新检查三个版本号及两个当前指针均未变化，再使用同一中心数据源和 Spring 事务完成 BPMN
部署、两个版本发布和指针切换。任一更新行数为零、部署失败或指针切换失败都整体回滚并返回对应错误。若实际 Flowable
配置无法加入同一事务管理器，则准入门禁不通过，不能以补偿事务替代首期原子发布。工作流定义、版本和运行申请均不保存
`tenant_id`。

`wf_form_version` 保存每个版本完整且可独立渲染的内容：

```text
id
business_type             不可修改的稳定业务编码
version_no
version_status          DRAFT / PUBLISHED / DISABLED
form_schema_json        fields + 受控 rules
layout_json             fill + detail 两种布局
schema_hash             发布内容摘要
published_by
published_at
version                 乐观锁
```

版本状态机：

```mermaid
stateDiagram-v2
    [*] --> DRAFT: 新建表单
    DRAFT --> DRAFT: 保存设计稿
    DRAFT --> PUBLISHED: 校验并发布
    PUBLISHED --> DRAFT: 复制为 V(n+1)
    PUBLISHED --> DISABLED: 停用版本
    DRAFT --> [*]: 删除未发布草稿
```

版本规则：

- 草稿版本允许编辑字段、布局、校验和详情展示配置。
- 已发布版本禁止原地修改，编辑操作必须复制为新的草稿版本。
- 新版本发布后，只影响后续新建的申请，不影响历史申请。
- `wf_business_definition` 的两个当前版本指针只能指向本业务类型下已发布的表单版本和流程版本。
- 业务服务注册返回的 `businessType` 必须与 `wf_business_definition.business_type` 一致。
- 业务表单发布必须同时具备已发布表单版本、已发布流程版本和有效业务服务绑定，不能单独发布一个脱离流程的表单。
- `wf_application` 在提交时发布 `form_version_id`、`process_version_id`、`process_definition_id` 和 `extension_service`
  ；业务类型后续修改扩展服务只影响新申请。
- 已被申请引用的版本禁止物理删除，只能停用。
- 发布时校验字段编码唯一、引用字段存在、组件类型有效、校验表达式合法。
- 保存草稿和发布都使用乐观锁，防止多人设计时互相覆盖。

### 8.4 表单 Schema 与设计协议

表单版本只保存两份 JSON，内部按稳定结构分区：

| 数据                 | 用途                                               |
|--------------------|--------------------------------------------------|
| `form_schema_json` | `fields` 保存字段定义；`rules` 保存条件必填、条件显示和跨字段校验的受控 AST |
| `layout_json`      | `fill` 保存填写布局；`detail` 保存详情分组、顺序、格式化和空值策略        |

字段 `dataType`、`dataSource`、`dataSourceParams` 和排序语义对齐 `sys_column`，直接复用 HK `ColumnDataType`
值域。每个字段对象都必须具备这组数据源元数据；不需要外部选项的基础类型将 `dataSource/dataSourceParams`
规范化为空，需要选项的类型则按规则必填。所有字段都由前端设计器配置，服务端按类型规范化后保存到表单版本快照：

| `dataType`      | 表单用途示例             |
|-----------------|--------------------|
| `STRING`        | 单行文本、多行文本、说明文本     |
| `NUMBER`        | 整数、小数、金额、百分比       |
| `ENUM`          | 后端枚举的单选或下拉         |
| `ARRAY`         | 静态选项的单选、多选或复选框     |
| `API`           | 用户、部门、供应商等接口数据源选择器 |
| `BOOLEAN`       | 开关、是/否             |
| `DATE`          | 日期                 |
| `DATA_INTERVAL` | 日期或时间区间            |
| `DATETIME`      | 日期时间               |

`component` 只决定前端控件外观，不重新定义数据类型。`ENUM`、`ARRAY` 和 `API` 沿用列管理现有 `data_source` 与
`data_source_params` 契约，避免重复实现枚举缓存、固定选项和 API 参数映射。

字段配置必须遵循以下约束：

- `key` 对应业务表单数据 JSON 的稳定路径；`label`、`orderNum`、分组和布局只影响设计器与展示。
- 每个字段统一包含 `key`、`label`、`dataType`、`component`、`dataSource`、`dataSourceParams`、`orderNum`
  、校验规则和展示规则；前端不能为不同组件定义互不兼容的私有数据源结构。
- `STRING/NUMBER/BOOLEAN/DATE/DATA_INTERVAL/DATETIME` 默认不需要选项数据源，保存时将无意义的数据源配置清空；如组件确实需要远程建议值，应使用明确支持远程选项的
  `API` 字段类型。
- `ENUM` 的 `dataSource` 是枚举缓存键；`ARRAY` 的 `dataSource` 是静态选项 JSON；`API` 的 `dataSource` 沿用 `sys_column`
  约定，保存网关相对路径。
- `API.dataSourceParams` 沿用现有参数数组协议，参数来源只允许 `FIXED/QUERY_FIELD/FORM_FIELD/CONTEXT/ROUTE`，不得覆盖
  `pageNum/pageSize` 等公共参数。
- `API` 数据源不得接受协议 URL、`//`、`..`、类名、SQL 或方法名；除路径形态校验外，还必须匹配工作流允许列表或所属业务服务内部端点公布的数据源清单。
- 数据源返回值必须统一转换为 `value/label` 选项，提交时保存稳定值，提交后把当时的显示文本写入 `display_data_json`。
- 人员、部门、角色、岗位、供应商等选择器也必须通过同一数据源协议配置，不由某个业务模块在表单 JSON 中嵌入 Java 类型。
- 数据源配置属于表单版本的一部分；已发布版本不能修改数据源路径、参数和返回映射，避免历史表单无法重新渲染。
- 数据源响应统一使用 HK `LabelValuePage` 或 `label/value`
  契约，不允许表单配置任意响应字段表达式。当前用户和数据权限由服务端根据认证上下文强制注入；申请人部门或表单字段范围可以声明参数来源，但不能覆盖服务端权限过滤。
- 数据源网关相对路径是已发布表单的稳定契约；业务服务改路径必须保留兼容端点或发布新的表单版本。业务数据源仍由所属业务服务提供，工作流模块不引用业务实现。

示例：

```json
{
  "schemaVersion": "1.0",
  "fields": [
    {
      "key": "reason",
      "label": "采购原因",
      "dataType": "STRING",
      "component": "textarea",
      "required": true,
      "orderNum": 10,
      "dataSource": null,
      "dataSourceParams": null,
      "props": {
        "maxLength": 500
      }
    },
    {
      "key": "amount",
      "label": "采购金额",
      "dataType": "NUMBER",
      "component": "number",
      "required": true,
      "orderNum": 20,
      "dataSource": null,
      "dataSourceParams": null,
      "props": {
        "scale": 2,
        "min": 0
      },
      "display": {
        "formatter": "currency"
      }
    },
    {
      "key": "applicantDept",
      "label": "申请部门",
      "dataType": "API",
      "component": "department-select",
      "required": true,
      "orderNum": 30,
      "dataSource": "/system/dept/options",
      "dataSourceParams": [
        {
          "name": "status",
          "source": "FIXED",
          "value": "NORMAL",
          "required": true
        }
      ]
    }
  ]
}
```

字段 `key` 一经发布不得在原版本中修改。新版本需要重命名字段时，应配置迁移映射，而不是直接覆盖历史数据。

### 8.5 前端渲染模式

同一个表单版本需要支持四种渲染模式：

| 模式         | 作用                  | 是否可编辑    |
|------------|---------------------|----------|
| `DESIGN`   | 拖拽、增加、删除和配置表单字段     | 仅草稿版本可编辑 |
| `FILL`     | 发起人填写或保存草稿          | 根据表单规则编辑 |
| `DETAIL`   | 我的申请、已办、流程历史详情      | 只读       |
| `APPROVAL` | 审批时查看表单并编辑节点允许修改的字段 | 按节点权限决定  |

前端建立字段组件注册表：

```ts
interface WorkflowFieldComponent {
  component: string;
  supportedDataTypes: ColumnDataType[];
  designComponent: Component;
  inputComponent: Component;
  detailComponent: Component;
  validate(value: unknown, field: FormFieldSchema): string[];
  format(value: unknown, field: FormFieldSchema): string;
}
```

首期组件建议包括：

```text
text / textarea / number / currency / date / datetime
radio / checkbox / select / switch
user / users / department / departments
attachment / image / table / description
```

`form_schema_json.rules` 不允许任意 JavaScript、SpEL、UEL、类名或方法调用。字段 `required` 只表达无条件必填；条件必填、条件显示和跨字段校验统一进入受控
AST。服务端按“字段类型与固定规则 → 条件规则 → 跨字段规则”执行权威校验，前端使用相同协议即时反馈。Flowable UEL
只允许由后端根据已校验的条件模型生成，不直接接收用户表达式。

审批节点的字段权限采用覆盖规则：

```text
表单版本基础规则
        ↓
流程节点字段权限覆盖
        ↓
当前用户权限过滤
        ↓
VISIBLE / EDITABLE / REQUIRED / HIDDEN
```

节点字段权限只保存在 `wf_process_version.model_json` 并生成到 BPMN
扩展属性中。调整字段权限必须发布新的流程版本；已经运行的实例继续使用启动时发布的旧流程版本，不提供运行期覆盖表。

### 8.6 表单数据存储与历史展示

`wf_application` 必须保存：

```text
form_version_id         提交时发布的表单版本
process_version_id      提交时发布的流程版本
data_json               原始业务值
display_data_json       提交时的人类可读文本快照
version                 申请投影乐观锁
```

例如选择用户、部门、字典和 API 数据源时：

```json
{
  "data": {
    "applicantDept": "10023",
    "supplier": "S0008",
    "amount": 12800.50
  },
  "displayData": {
    "applicantDept": "华东采购部",
    "supplier": "上海示例供应商",
    "amount": "￥12,800.50"
  }
}
```

详情展示优先使用表单版本中的格式化规则和 `display_data_json`。这样即使用户名称、部门名称、字典标签或外部 API
数据发生变化，历史申请仍能还原提交时的内容。

附件字段在 `data_json` 中只保存文件标识和必要元数据，审批动作附件保存在 `wf_operation_log.file_ids_json`
，文件内容继续由文件模块管理。前端不得凭 `fileId` 直接访问文件服务；必须调用
`GET /application/{applicationId}/files/{fileId}`，由工作流服务先校验申请归属、字段可见性或操作日志可见性，再代理下载或签发短时一次性凭证。

### 8.7 申请详情聚合接口

详情页使用一个聚合接口，避免前端分别拼装表单、流程和审批记录：

```http
GET /application/{applicationId}/detail
```

响应结构：

```json
{
  "application": {
    "applicationId": "10001",
    "businessType": "PURCHASE",
    "businessId": "P20260920001",
    "status": "APPROVING",
    "title": "采购申请"
  },
  "form": {
    "formVersionId": "35",
    "version": 3,
    "formSchema": {},
    "layout": {
      "detail": {}
    }
  },
  "data": {},
  "displayData": {},
  "fieldPermissions": {},
  "currentTasks": [],
  "timeline": [],
  "availableActions": []
}
```

详情页面至少展示：

- 申请标题、发起人、部门、发起时间和当前状态。
- 按 `layout_json.detail` 分组展示全部可见表单字段。
- 附件、图片和子表数据。
- 当前审批节点和当前审批人。
- 完整审批时间线、审批意见和操作记录。
- 当前用户允许执行的审批动作。
- 当前申请使用的表单版本和流程版本。

`timeline` 的权威来源是 `wf_operation_log`：每次提交、审批、退回、转办、委派、撤回、终止和系统状态迁移都在中心事务内同步写入一条不可变日志。Flowable
历史只用于运行中补充、异常对账和运维诊断，不作为历史详情的长期依赖；归档 `ACT_HI_*` 前必须校验对应申请的 HK 时间线已经完整。

### 8.8 表单管理 API

| API                                                  | 作用                                                                     |
|------------------------------------------------------|------------------------------------------------------------------------|
| `POST /business-type`                                | 创建业务类型以及首个表单、流程草稿                                                      |
| `GET /business-type/{businessType}`                  | 查询业务类型和表单、流程版本列表                                                       |
| `POST /business-type/{businessType}/form-version`    | 从已发布表单版本复制新草稿                                                          |
| `GET /form/version/{versionId}`                      | 获取设计器完整数据                                                              |
| `PUT /form/version/{versionId}`                      | 保存草稿设计，拒绝修改已发布版本                                                       |
| `POST /form/version/{versionId}/validate`            | 发布前校验                                                                  |
| `POST /form/version/{versionId}/disable`             | 停用版本                                                                   |
| `GET /form/business/{businessType}/active`           | 获取当前业务类型用于填写的表单版本                                                      |
| `GET /form/data-sources/catalog`                     | 获取 `sys_column` 兼容的数据源目录和字段映射配置                                        |
| `GET /business-type/{businessType}/process-versions` | 查询该业务类型的流程版本                                                           |
| `POST /business-type/{businessType}/process-version` | 从已发布流程版本复制新草稿                                                          |
| `GET /process/version/{versionId}`                   | 获取表单字段、流程图节点和审批配置的完整设计数据                                               |
| `PUT /process/version/{versionId}`                   | 保存流程图草稿，包含节点、连线、审批人规则和字段权限                                             |
| `POST /process/version/{versionId}/validate`         | 校验表单、数据源、流程图和审批配置                                                      |
| `POST /design-package/{businessType}/validate`       | 联合校验表单版本、数据源、流程版本、审批规则和业务绑定                                            |
| `POST /design-package/{businessType}/publish`        | 原子发布业务设计包，发布表单与流程版本、部署 Flowable 并切换生效绑定                                |
| `GET /process-design/approval-rules`                 | 获取核心审批人规则目录和参数 Schema                                                  |
| `GET /application/{applicationId}/detail`            | 获取历史申请的完整详情模型                                                          |
| `GET /application/{applicationId}/available-actions` | 获取当前用户在当前节点允许执行的动作、拒绝语义选项与退回目标节点候选列表（`returnTargetMode=SPECIFIED` 时使用） |
| `GET /application/{applicationId}/files/{fileId}`    | 代理下载或签发短时凭证；先校验申请归属与字段/日志可见性，前端不得凭 `fileId` 直连文件服务                     |

### 8.9 动态字段查询

`data_json` 适合保存和按申请读取，不适合直接承担所有列表筛选与统计。

表单字段增加以下配置：

```text
searchable
sortable
listVisible
indexType
```

发布表单时提取这些字段的索引定义，提交申请时同步写入 `wf_application_index`。只有明确配置的字段才能进入索引表，避免任意
JSON 路径查询拖慢中心库。

### 8.10 中心数据库、唯一标识与访问权限

工作流服务只配置中心工作流数据库，表单、申请、Flowable 定义、实例、任务、历史、事件和回调投递全部写入该数据库。

标识关系：

```text
wf_application.id                全局唯一申请 ID（Snowflake 或 UUID）
        │
        ├── Flowable businessKey = applicationId
        ├── wf_event_outbox.application_id
        ├── wf_application_index.application_id（按需）
        └── wf_operation_log.application_id

wf_application.process_instance_id
        └── Flowable processInstanceId
```

规则：

- `application_id` 是 HK 工作流数据的根关联键，`process_instance_id` 是 Flowable 实例引用。
- 先生成 `application_id` 并保存申请，再以它作为 `businessKey` 启动 Flowable；流程启动成功后回写 `process_instance_id`。
- 不直接使用 `process_instance_id` 作为申请主键，因为草稿和启动失败记录尚不存在 Flowable 实例。
- Flowable `businessKey` 必须设置为 `application_id`，不得使用可能重复的业务单号。
- `wf_business_definition.business_type` 在全系统范围内唯一，解析当前设计包不附加租户条件。
- 子表统一通过 `application_id` 关联，所有工作流表均不保存 `tenant_id`。
- 调用工作流接口时不传 `tenant` 请求头；工作流服务不读取或传播租户上下文。
- Flowable 的 `tenantId` 不参与流程定义部署、实例启动、流程定位或表关联，本方案不使用 Flowable Tenant API。
- 工作流服务只配置中心数据源，不启用租户业务数据源切换，也不调用 `DynamicDataSourceContextHolder.push(...)`。
- 中心库事件记录以 `application_id` 为根关联键；跨服务投递载荷只携带 §7.4 定义的申请、业务和操作上下文。
- 业务侧 SPI 可以在所属业务服务中读取业务数据完成校验，但工作流服务的数据处理层始终只访问中心工作流数据库。

不保存 `tenant_id` 不是仅靠 `application_id` 就能自动成立，它依赖以下承重前提：

1. 用户、部门、角色和岗位由中心系统库统一维护，对应 ID 在整个平台全局唯一。
2. `business_type` 全局唯一；同一 `business_type` 下提交的 `business_id` 必须跨所有租户业务库全局唯一，保证业务回调可以准确定位单据。
3. 如果业务库使用可能重复的本地自增主键，所属业务服务必须先生成或解析稳定的全局业务引用，并把该引用作为 `businessId`
   提交；业务服务在自身边界内维护全局引用到实际业务库和本地主键的映射。
4. Outbox 回调目标服务必须能仅凭发布的 `businessType + businessId` 定位正确业务数据，不能要求工作流服务补传 `tenantId`
   才能完成回调。
5. 平台管理视图通过独立菜单和角色权限控制；待办、已办、我的申请和抄送通过全局用户 ID 与流程参与关系过滤。“不做租户过滤”不等于取消用户和管理权限。

`application_id` 只负责工作流内部数据和 Flowable
实例的唯一关联，不能替代提交前业务单据唯一性，也不能自动解决业务回调的数据源定位。上述前提任何一项不成立时，必须重新设计全局业务引用或归属字段，不能继续使用当前无租户字段方案。

全局唯一 ID 用于数据定位和实例区分，不替代登录用户权限。工作流服务不做租户授权，但仍执行以下工作流权限：

1. 申请详情校验当前用户是否为发起人、流程参与人或具有工作流管理权限。
2. 审批动作校验当前用户是否为任务办理人、候选人或被授权的管理员，然后才能使用 `process_instance_id` 操作 Flowable。
3. 待办、已办和抄送列表按当前用户与任务、操作日志、通知的关系查询，不能直接暴露无用户条件的 Flowable 运行表或历史表。
4. 管理查询使用独立权限资源；业务服务自身的租户或数据权限应在进入 `WorkflowIntegrationService` 前完成，不传递给工作流服务。

一次 `wf_application` 只对应一个 Flowable 流程实例。`RETURNED`（含"退回"与"拒绝并退回"）状态下的修改和重提是原实例上的流程动作，继续使用当前申请与实例。通过
`WorkflowIntegrationService.submit(...)` 发起的是一次新的独立审批申请，业务方在提交前判断是否允许再次申请，工作流服务不管理申请轮次或前后申请链：

```text
application_id          每次独立申请的唯一标识
process_instance_id     每次独立申请对应一个实例，同实例内退回不变化
request_id              新申请使用新的全局 UUID，同一次请求重试复用原值
```

**提交准入规则**

| 提交情况     | 提交的行为         | 申请/实例处理   |
|----------|---------------|-----------|
| 新请求标识    | 业务方通过提交前检查后受理 | 新建独立申请与实例 |
| 相同请求标识重试 | 幂等返回原结果       | 复用原申请与实例  |

规则要点：

- `request_id` 只保证同一次提交请求幂等；不同 `request_id` 代表两次独立发起，工作流服务不查询或锁定同一业务的历史申请。
- 是否允许同一业务重复审批由业务模块的 `WorkflowSubmissionValidator` 决定。注册中心按 `businessType`
  自动执行通用和业务校验器，调用方不传校验器编码。
- `REJECTED` 是"拒绝并结束"的终态；若节点允许"拒绝并退回"（见 §8.16），则拒绝走 `RETURNED`
  分支，后续重提仍通过原申请的流程动作完成，而不是再次调用新发起接口。
- 创建独立申请时读取当前业务类型已发布的流程版本，并保存该版本及字段数据快照；历史申请保持原版本引用。
- 相同 `request_id` 的并发重试在提交事务回滚后回读并返回原 `applicationId`；不同 `request_id` 的并发请求属于不同申请。
- 业务侧校验是发起前检查。若业务要求严格禁止并发重复审批，业务模块仍需使用自身的原子状态、唯一约束或等价并发控制兜底。

建议唯一约束：

```text
wf_application.id                              PRIMARY KEY
wf_application.process_instance_id             UNIQUE
wf_application.request_id                      UNIQUE
wf_application(business_type, business_id)           INDEX
wf_operation_log(application_id, action_id)          UNIQUE
wf_event_outbox.event_id                        UNIQUE
```

### 8.11 表单与流程变量

- `wf_application.data_json` 保存完整原始表单快照。
- `wf_application.display_data_json` 保存用户、部门、字典和外部选项的显示文本快照。
- Flowable 变量只保存 `applicationId`、`businessType` 以及条件判断和审批人解析需要的少量字段。
- 发布后的表单版本和流程版本不可修改。
- 申请记录必须发布提交时的表单版本和 Flowable 流程定义 ID。

### 8.12 Flowable 对象映射

| HK 对象                | Flowable 对象            | 关联方式                                                                      |
|----------------------|------------------------|---------------------------------------------------------------------------|
| `wf_process_version` | `ProcessDefinition`    | 保存 `deployment_id`、`process_definition_id`、`process_definition_key` 和引擎版本 |
| `wf_application`     | `ProcessInstance`      | `businessKey = application_id`，回写 `process_instance_id`                   |
| 当前审批任务               | `Task`                 | 保存或查询 `task_id`，通过 `process_instance_id` 归属到申请                            |
| 运维历史                 | `HistoricTaskInstance` | 通过 `process_instance_id` 查询，用于运行补充和对账；业务时间线以 `wf_operation_log` 为准        |
| 少量路由数据               | `VariableInstance`     | 只保存条件、审批人和 `applicationId`，不保存完整表单 JSON                                   |

流程定义发布：

```text
BPMN 设计模型
    ↓ 校验节点、连线、表达式、assigneeRuleCode 和 ruleParams
生成 BPMN XML
    ↓ RepositoryService.createDeployment()
部署到中心数据库 ACT_RE_*
    ↓
查询并保存 processDefinitionId
    ↓
在同一事务中发布两个版本并更新 wf_business_definition 当前版本指针
```

流程启动：

```java
ProcessInstance processInstance = runtimeService
        .createProcessInstanceBuilder()
        .processDefinitionId(binding.processDefinitionId())
        .businessKey(String.valueOf(application.id()))
        .variables(routingVariables)
        .start();

application.bindProcessInstance(processInstance.getId());
```

任务操作前必须先由 `application_id` 或任务关联的 `process_instance_id` 找到申请根记录并完成归属、候选人和状态校验，然后才能调用：

```text
TaskService.complete
TaskService.setAssignee
RuntimeService.createChangeActivityStateBuilder
HistoryService.createHistoricTaskInstanceQuery
```

所有状态变化都必须通过 Flowable 服务 API 驱动执行流，不允许业务代码直接删除任务、执行实例、IdentityLink
或历史表记录。运行态记录由引擎在迁移时自行维护；已完成或失效节点必须保留 Flowable 历史，并同步保留 `wf_operation_log` 审计记录。

Flowable 事件监听器只负责把需要业务回调的任务创建、任务完成、实例结束等事件转换为 HK 标准事件并写入
`wf_event_outbox`，工作流 Outbox 投递器只调用业务内部扩展端点。通知不写入 `wf_event_outbox`：工作流模块在事务
提交后将站内通知通过系统 Feign 契约写入 `sys_notice`，将邮件、短信等站外通知交给公共 `MessagePublisher`，由
`hk-common-message` 完成站外通道选择、发送状态和技术重发；通知异常只记录日志，不得影响流程状态、审批事务或业务回调。

### 8.13 Flowable 准入门禁与运行配置

Flowable 版本在编码前必须完成最小兼容性验证，并锁定到根 `dependencyManagement`。门禁包括：

1. Maven 依赖可以从当前仓库源解析。
2. `mvn dependency:tree` 核对 Flowable MyBatis、MyBatis-Plus 3.5.16、Jackson 2/3 和事务管理器冲突。
3. Spring Boot 4.0.6 应用可注入 `RepositoryService`、`RuntimeService`、`TaskService`、`HistoryService` 和
   `ManagementService`。
4. 在测试数据库用手工 DDL 初始化 Flowable 表。
5. 部署两节点 BPMN，跑通启动、完成任务、历史查询和 `businessKey` 查询。
6. 验证中心库只创建所需的 `ACT_RE_* / ACT_RU_* / ACT_HI_* / ACT_GE_*` 表。

未通过该门禁时不得开始工作流业务代码开发。验证报告需记录实际 Flowable 版本、依赖树、数据库方言、启动日志和闭环测试结果。

生产配置基线：

```yaml
flowable:
  database-schema-update: false
  check-process-definitions: false
  history-level: audit
  process:
    async-executor-activate: false
```

- 生产环境禁止 Flowable 自动建表，DDL 作为版本化 SQL 脚本管理。
- HK 自建表单、文件、用户和 API，不引入 Flowable Form、Content、IDM 和 REST 模块。
- 首期没有定时器和异步 ServiceTask 时关闭 Flowable Async Executor；启用后必须采用 Flowable 集群作业锁机制，并验证多实例抢占。
- `history-level=audit` 满足实例和任务时间线；若确需历史变量，优先写 HK 快照，不默认提升为 `full`。
- 定期归档已结束实例的 `ACT_HI_*`，监控 `ACT_GE_BYTEARRAY` 中部署资源增长；清理前确保申请详情不依赖被删除的引擎历史。

### 8.14 HK 状态机与 Flowable 事件映射

`wf_application.status` 是业务权威状态，Flowable 不提供可直接复用的统一流程状态字段。

```text
DRAFT
  └── SUBMIT → APPROVING
APPROVING
  ├── APPROVE_END      → APPROVED    终态
  ├── RETURN_TO_STARTER→ RETURNED    同一实例，可循环
  ├── RETURN_TO_NODE   → RETURNED    同一实例，可循环（"拒绝并退回"走此路径）
  ├── REJECT_END       → REJECTED    终态，仅节点允许"拒绝并结束"时可用
  ├── REVOKE           → REVOKED     终态，业务方可判断是否再次发起独立申请
  ├── TERMINATE        → TERMINATED  终态
  └── CANCEL           → CANCELLED   终态
RETURNED
  ├── RESUBMIT         → APPROVING   沿用同一申请与实例
  └── CANCEL           → CANCELLED
```

**终态只有五个**：`APPROVED`、`REJECTED`、`REVOKED`、`TERMINATED`、`CANCELLED`
。终态申请本身不再接受任务动作，但不阻止同一业务通过新请求创建下一轮申请；是否允许创建由提交校验 SPI 决定。

`RETURNED` 是**可循环的非终态**：它同时承载"退回修改"（回到发起人节点）与"拒绝并退回"（回到审批人指定的目标节点）两种业务语义，实现上都使用
`createChangeActivityStateBuilder().moveActivityIdTo(...)`，区别只在目标节点与前端文案。因此**不为"拒绝并退回"单独引入状态
**，避免两套几乎相同的流转逻辑。

| Flowable 信号或 HK 命令                  | HK 状态/事件                                                                    |
|-------------------------------------|-----------------------------------------------------------------------------|
| 流程实例启动                              | `APPROVING` / `PROCESS_STARTED`                                             |
| Task create                         | 状态不变 / `TASK_CREATED`                                                       |
| Task complete 且还有活动节点               | 状态不变 / `TASK_COMPLETED`                                                     |
| 正常到达通过结束事件                          | `APPROVED` / `PROCESS_APPROVED`                                             |
| 到达拒绝结束事件                            | `REJECTED` / `PROCESS_REJECTED`                                             |
| ChangeActivityState 回到发起人节点（退回）     | `RETURNED` / `PROCESS_RETURNED`                                             |
| ChangeActivityState 回到指定审批节点（拒绝并退回） | `RETURNED` / `PROCESS_RETURNED`（`payload.returnKind=REJECT_RETURN`）         |
| 发起人撤回                               | `REVOKED` / `PROCESS_REVOKED`                                               |
| 管理员或规则终止                            | `TERMINATED` / `PROCESS_TERMINATED`                                         |
| 业务作废                                | `CANCELLED` / `PROCESS_CANCELLED`                                           |
| 退回次数超限自动结束                          | `TERMINATED` / `PROCESS_TERMINATED`（`payload.reason=RETURN_LIMIT_EXCEEDED`） |

状态投影与 Flowable 操作必须在同一中心数据库事务中更新并写入 Outbox。监听器收到重复事件时以 `event_id` 和状态迁移前置条件保证幂等。
`RETURNED → APPROVING` 的重提必须校验 `return_count < maxReturnCount`（见 §8.15、§8.16）。

### 8.15 审批动作与 Flowable API 映射

所有审批命令必须携带调用方生成的全局唯一 `actionId` 和读取申请时获得的 `expectedVersion`。处理顺序固定为：

1. 在中心事务之外加载最小审批上下文并执行中心通用校验。
2. 读取发布流程节点的 `businessApprovalValidation`；仅当值为 `true` 时，按申请发布的 `extension_service` 调用业务侧远程审批校验器。
3. 已启用的远程校验器必须只读、幂等并设置短超时；超时、不可用或返回不确定结果时失败关闭。业务内部端点禁止在校验过程中反向调用工作流服务，避免环路和分布式死锁。
4. 校验通过后进入中心事务，按 `application_id` 和 `task_id` 重新校验申请版本、任务存活状态、办理人/候选人资格及允许动作，降低校验与执行之间的
   TOCTOU 风险。
5. 在调用 Flowable 前插入带 `action_id` 的操作日志行作为唯一键屏障，并在同一中心事务内完成引擎操作、申请投影、`result_json`
   和 Outbox。该行在事务提交前对其他请求不可见；并发重复动作在唯一键处等待，原事务提交后回读最终 `result_json`
   ，原事务回滚后可继续执行。接口不返回动作处理中状态。
6. 浏览器双击、网关重试或客户端超时重试必须复用同一 `actionId`；新业务动作必须生成新的 `actionId`。

| 业务动作            | Flowable 实现                                                | 约束                                                                             |
|-----------------|------------------------------------------------------------|--------------------------------------------------------------------------------|
| 同意              | `TaskService.complete`                                     | 先校验候选人、字段权限、中心规则及节点显式启用的业务校验器                                                  |
| 退回修改（回到发起人）     | `createChangeActivityStateBuilder().moveActivityIdTo(...)` | `returnTargetMode=STARTER`；同一实例，状态 → `RETURNED`                                |
| 拒绝并退回（回到指定审批节点） | 同 `moveActivityIdTo(...)`                                  | `allowedActions` 含 `REJECT_RETURN`；目标节点由 `returnTargetMode` 解析；状态 → `RETURNED` |
| 拒绝并结束           | `TaskService.complete` 后经受控条件网关进入 BPMN 拒绝结束事件              | `allowedActions` 含 `REJECT_END`；终态 `REJECTED`，不得直接删除实例                         |
| 撤回              | 引擎适配器迁移到流程模型中的撤回结束路径                                       | 仅允许发起人在后继任务未处理时执行；终态 `REVOKED`，保留历史节点                                          |
| 转办              | `TaskService.setAssignee`                                  | 记录原办理人与新办理人                                                                    |
| 委派              | `delegateTask` / `resolveTask`                             | 与转办使用不同命令和状态                                                                   |
| 加签              | 首期只支持顺序加签队列；多实例动态加签单独预研                                    | 不使用候选人增减冒充加签                                                                   |
| 减签              | 由引擎适配器取消尚未处理的加签执行                                          | 已处理任务不可移除，不直接删除数据库任务行，保留操作历史                                                   |
| 终止              | 引擎适配器迁移到流程模型中的终止结束路径                                       | 更新 HK 状态并写终止事件，保留全部历史节点                                                        |

**退回/拒绝退回的实现细则（`moveActivityIdTo` 的五个必须项）**

退回是"同一实例上的可循环流转"，最容易踩坑，实现时必须满足：

1. **只执行一次受控状态迁移**：直接通过 `ChangeActivityStateBuilder` 从当前活动迁移到目标活动，不在迁移前手工完成或删除当前任务，也不直接删除
   IdentityLink。迁移后校验原任务已不再处于运行态、目标任务唯一生成且历史节点完整；若选定 Flowable
   版本不能自动正确维护这些数据，则该退回能力不得上线。
2. **目标节点校验**：必须是同一流程定义内的有效 `userTask`；**不允许退回到并行分支或会签多实例子活动内部**（多实例回退语义不可控）；
   `SPECIFIED` 模式下审批人只能从服务端给出的合法目标节点列表中选择，不接受任意节点 ID。
3. **变量必须全量重算**：回退后 `ACT_RU_VARIABLE` 中的旧值仍然存在，而发起人会重新提交表单 → 规定"*
   *重提时按当前发布表单版本全量重算条件变量并覆盖**"，禁止增量合并，否则条件分支会用上一次的旧值走错分支。
4. **表单数据可修改**：`RETURNED` 状态下允许更新 `wf_application.data_json` 与 `display_data_json`，字段变更写入
   `wf_operation_log.field_changes_json`，并保留修改前后值。
5. **循环上限**：每次退回（含拒绝并退回）在中心事务内递增 `wf_application.return_count` 并记录 `return_target_node`；
   `return_count >= maxReturnCount` 时拒绝退回并返回明确错误码，或按配置自动转 `TERMINATED`。禁止无上限循环。

`wf_operation_log` 中记录每次退回的 `action`（`RETURN_TO_STARTER` / `RETURN_TO_NODE`）、`node_code`、`return_target_node`
与当时的 `return_count`，用于前端显示"第 N 次退回"并驱动时间线折叠。

撤回、退回和动态加减签不是 Flowable 的统一原生业务语义。每项功能实施前必须有独立集成测试；未验证的动作不得在 API 或前端显示为可用。

### 8.16 流程设计与 BPMN 生成

第一阶段采用前端可视化流程图设计器。首期可以使用受控节点画布（不要求直接编辑原始
BPMN），但表单、审批人、节点权限和流程连线都必须在同一流程设计上下文中可见和可配置，支持：

```text
发起节点 / 审批节点 / 条件分支 / 并行分支
会签节点 / 抄送节点 / 结束节点
```

`wf_process_version.model_json` 保存 HK 设计模型，服务端发布时校验并生成 BPMN XML；生成结果保存到 `bpmn_xml` 并通过
`RepositoryService` 部署。设计器左侧展示当前业务表单字段和数据源，画布节点直接展示审批规则名称、候选人来源和字段权限摘要；设计模型中的节点扩展属性包括：

```text
nodeId
nodeType
formFieldBindings
assigneeRuleCode
assigneeRuleParams
assigneeDisplay
starterSelectable
multiInstanceMode
approvalMode
fieldPermissions
allowedActions
businessApprovalValidation
returnTargetMode
maxReturnCount
returnOverflowAction
notificationPolicy
```

各扩展属性的运行期含义：

- `allowedActions`：该节点允许的审批动作集合。**拒绝相关必须显式二选一或都允许**：`REJECT_RETURN`（拒绝并退回到目标节点，走
  `RETURNED`）与 `REJECT_END`（拒绝并结束，走终态 `REJECTED`）。未配置时默认只允许 `REJECT_RETURN`，避免误把可继续的流程做成不可恢复的终态。
- `businessApprovalValidation`：是否在中心通用校验通过后调用业务侧 `WorkflowApprovalValidator`，默认 `false`；只允许
  `APPROVAL`、`COUNTERSIGN` 节点配置。开启时目标服务取自申请发布的 `extension_service`，校验失败或远程调用失败时审批失败关闭；关闭时不得发起该远程调用。
- `returnTargetMode`：退回目标节点的解析方式，取 `STARTER`（回到发起节点，默认）、`PREVIOUS`（回到上一个已完成的审批节点）、
  `SPECIFIED`（由审批人在界面选择目标节点，仅当节点允许时）。
- `maxReturnCount` / `returnOverflowAction`：**流程版本级**配置（节点上可覆盖默认值）。`maxReturnCount` 是**同一实例内累计**
  退回次数上限（含退回与拒绝并退回，默认 3）；`returnOverflowAction` 取 `REJECT`（超限时拒绝本次退回并返回
  `RETURN_LIMIT_EXCEEDED`，默认）或 `TERMINATE`（超限时自动终止实例并置 `TERMINATED`）。

流程设计模型示例：

```json
{
  "businessType": "PURCHASE",
  "formVersionId": 35,
  "nodes": [
    {
      "nodeId": "start",
      "nodeType": "START",
      "label": "提交采购申请",
      "formFieldBindings": ["reason", "amount", "applicantDept"]
    },
    {
      "nodeId": "managerApproval",
      "nodeType": "APPROVAL",
      "label": "部门负责人审批",
      "businessApprovalValidation": true,
      "assigneeRuleCode": "DEPARTMENT_LEADER",
      "assigneeRuleParams": {
        "source": "APPLICANT_DEPARTMENT",
        "emptyStrategy": "FAIL"
      },
      "assigneeDisplay": "部门负责人",
      "fieldPermissions": {
        "amount": "READONLY",
        "reason": "EDITABLE"
      }
    }
  ],
  "edges": [
    {"source": "start", "target": "managerApproval"}
  ]
}
```

前端画布上的审批节点必须展示 `assigneeDisplay` 和规则参数摘要，但不可把展示文本当作运行依据；发布和运行始终使用发布的
`assigneeRuleCode`、`assigneeRuleParams` 与表单版本字段定义。

后端将这些属性写入 BPMN `extensionElements` 的 HK 自定义命名空间。Flowable TaskListener 在任务创建时解析
`assigneeRuleCode`，通过 `ApprovalAssigneeRuleRegistry` 查找核心规则，结合申请快照和 `OrganizationDirectoryPort`
计算办理人。该过程不调用业务扩展端点。第三阶段如引入 `bpmn-js`，仍需生成相同的 HK 扩展属性协议，避免运行层变化。

抄送节点是核心内部通知节点，不生成 `userTask`，因此不会进入待办。BPMN 生成器将其编译为同步 service task 或
execution listener：进入节点时按核心审批人规则解析接收人并生成稳定 `event_id`，注册事务提交后的尽力通知。
`WorkflowNotificationPublisher` 先通过系统 `RemoteMessageService` Feign 契约幂等写入 `sys_notice`，接收人存入
`receiver_ids_json`，流程详情地址存入 `target_url`，用户已读状态继续由 `sys_notice_read` 维护。节点策略配置的邮件、
短信等站外通道再由组织目录解析实际联系方式，并交给公共 `MessagePublisher`。工作流服务不提供独立抄送收件箱或已读接口。

---

## 9. 项目改动点

### 9.1 后端模块

| 改动位置                         | 改动内容                                                                                         |
|------------------------------|----------------------------------------------------------------------------------------------|
| 根 `pom.xml`                  | 增加 `hk-workflow` 聚合模块和依赖管理                                                                   |
| `hk-api/pom.xml`             | 增加 `hk-api-workflow`                                                                         |
| `hk-workflow-core`           | 公共命令、事件、上下文、结果、错误契约、业务校验/回调 SPI 和本地注册中心；保持框架无关                                               |
| `hk-api-workflow`            | 统一远程契约 `WorkflowApi`，同时定义提交与回调方法；复用 Core 稳定模型                                                |
| `hk-workflow-client-starter` | 新增业务侧自动配置和统一的 `WorkflowIntegrationService`，集中处理提交与回调 SPI 路由                                  |
| `hk-workflow-service`        | 独立启动服务；直接包含 Controller、应用编排、核心审批人规则、Flowable 适配、Mapper、Outbox 和中心数据库配置，不再拆服务端 Starter 与引擎子模块 |
| `hk-gateway`                 | 增加工作流服务路由                                                                                    |
| 业务模块                         | 只显式引入客户端 Starter，并按需实现 Core 中的业务校验和回调 SPI Bean                                               |

### 9.2 数据库

- 初始化 Flowable 原生 `ACT_RE_*`、`ACT_RU_*`、`ACT_HI_*` 和 `ACT_GE_*` 表。
- 新增 `wf_business_definition`，保存稳定业务编码、表单/流程身份、业务服务契约和当前成对版本指针。
- 新增 `wf_form_version`。
- 新增 `wf_process_version`。
- 新增 `wf_application`。
- 新增 `wf_operation_log`。
- 新增 `wf_event_outbox`，仅用于工作流业务回调的可靠投递。
- 扩展系统 `sys_notice` 的来源幂等、定向接收和跳转字段，工作流模块不新增通知表。
- 按查询需求增加 `wf_application_index`，首期不需要检索动态字段时可暂缓。
- 附件仅保存文件引用：表单附件进入 `wf_application.data_json`，审批附件进入 `wf_operation_log.file_ids_json`，不单独建附件表。
- 建立 §8.2 规定的外键、版本唯一键、请求/动作/事件幂等唯一键；§8.2 是扩展表及字段范围的唯一基线，本节不再定义第二套表模型。
- 为申请根记录的业务类型、业务标识、实例标识和事件状态建立索引；子表按 `application_id` 建立关联索引。
- 第一阶段列表只支持固定字段筛选：状态、发起时间、发起人、标题、业务类型；启用动态字段筛选时同步启用 `wf_application_index`。

### 9.3 前端

- 新增表单设计器，支持字段添加、删除、排序、分组、组件属性和校验配置。
- 新增表单版本管理页面，区分草稿、已发布和已停用版本。
- 新增表单预览页面，可切换填写、详情和审批三种预览模式。
- 新增统一动态表单渲染器和字段组件注册表。
- 新增前端可视化流程图设计器，流程图节点直接展示审批人规则、候选人来源、可编辑字段和操作权限，由后端生成 BPMN XML。
- 流程设计器从表单版本加载字段和数据源目录，审批节点配置只能引用当前表单已发布版本中的字段。
- 新增业务类型与表单/流程绑定页面。
- 新增发起申请、我的申请、任务中心和审批详情页面；任务中心使用待办、已办两个 Tab，抄送和结果通知通过系统消息入口展示并跳转流程详情。
- 申请详情页按照申请发布的表单版本展示字段、附件、子表和审批时间线。
- 已发布版本只能复制为新草稿，前端不提供原地编辑入口。
- 所有业务表单都先提交到所属业务服务 Controller，再由该服务调用 `WorkflowIntegrationService`；同一服务同时承载中心工作流服务投递的终态回调。
- 前端不提交任意 `dataSource` URL、Java 类名、校验器编码、回调编码或审批规则实现类，只提交设计器协议中的稳定编码和参数。

### 9.4 现有公共能力

- 复用现有登录用户、权限资源和内部调用请求头约定；浏览器与 Feign 的工作流调用链必须主动移除 `tenant` 请求头，服务端对误传值做防御性忽略。
- 复用 `MessagePublisher` 的模板渲染和已实现通道能力；中心库必须初始化消息模板、发送记录和消费记录相关表。
- 工作流业务回调使用独立 `wf_event_outbox`；通知不写入该表，也不参与业务回调调度。
- 通知在流程事务提交后拆分处理：站内通知写入系统 `sys_notice`，站外通知调用公共 `MessagePublisher`；公共消息模块只负责站外通道路由、
  `sys_message_outbox` 状态和技术重发。
- 工作流通知发布器捕获消息发送异常并只记录事件标识摘要，通知成功或失败均不改变流程状态。
- 流程回调不经过现有消息消费门禁，由工作流 Outbox 投递器直接调用业务内部扩展端点。
- 站内通知使用 `sys_notice` 展示并由 `sys_notice_read` 记录已读；短信、邮件等站外通道只有存在实际消息发送器时才允许配置。
- 消息模板变量由工作流事件显式提供，工作流事件和消息参数均不携带租户字段。

### 9.5 服务与平台接入

- 服务名：`workflow`；默认端口：`8208`。
- 启动类使用 `@EnableCustomConfig`、`@EnableRyFeignClients`、`@MapperScan("com.hk.workflow.mapper")`。
- 在 `ServiceNameConstants` 增加 `WORKFLOW_SERVICE = "workflow"`。
- 网关显式路由使用 `Path=/workflow/**` 和 `StripPrefix=1`；Controller 映射保持 `/form`、`/application`、`/task` 等服务根路径。
- 增加各环境 `bootstrap-*.yml`、Nacos 配置导入、`logback-spring.xml` 和启动脚本，遵循现有服务约定。
- 前端增加 `VITE_WORKFLOW_PREFIX=/workflow`、运行时服务配置、工作区构建脚本和开发代理。
- 在 `apps/shared/pageComponentRegistry.ts` 注册 `hk-workflow/<route>/index`，并保证 `sys_page.component` 完全一致。
- 权限资源使用独立幂等 `ry_*` SQL 登记菜单、页面、按钮和列资源；模块表 SQL 与 Flowable DDL 放在工作流服务资源目录。

### 9.6 中心单数据源

前端请求层把 `workflow` 识别为中心服务，不注入 `tenant`；Feign 请求拦截器按目标服务识别 `workflow`，不向其透传 `tenant`
。工作流服务不使用 `tenant` 请求头，不注册 `TenantAccessInterceptor`，也不注册或调用 `TenantBusinessDataSourceInterceptor`
；即使调用方误传，也必须忽略且不能传播、落库或参与权限判断。前端调用、业务服务 Feign 提交、审批校验和回调投递都不传递租户标识。

服务只配置中心工作流数据库，并由同一个事务管理器管理 HK 工作流表与 Flowable
表。业务服务中的租户路由和业务数据权限在业务服务内部完成，不进入工作流服务的数据处理链。工作流服务只根据当前登录用户、任务候选关系和权限资源执行工作流操作授权。

---

## 10. 风险点

本轮仅将已经定案的高优先级风险转为强制设计约束；其他中等风险暂不作为当前阶段的设计阻断项，后续按专项评审结论再纳入实施范围。

| 风险                             | 影响                      | 控制措施                                                                                     |
|--------------------------------|-------------------------|------------------------------------------------------------------------------------------|
| 跨 JVM Bean 不可见                 | 中心服务无法发现业务 SPI Bean     | 业务扩展在业务服务本地执行；跨服务只传标准命令和事件                                                               |
| 审批校验器没有执行位置                    | 节点启用业务校验后运行期不生效         | Starter 暴露内部扩展端点；仅当审批/会签节点显式开启时，中心服务按申请发布的 `extension_service` 同步调用                      |
| 核心审批人规则配置错误                    | 任务无法产生合法办理人             | 发布时校验 `assigneeRuleCode/ruleParams`，任务创建失败时回滚事务                                          |
| 绕过业务服务直接提交                     | 业务校验可能未执行               | 只保留“前端 → 所属业务服务 → 提交模板 → 工作流服务”单一路径；提交固定路由到中心工作流服务，统一使用 Feign 内部标记，网关剥离外部同名头并限制为可信服务网络访问 |
| 业务扩展顺序不稳定                      | 相同校验器执行顺序在重启后变化         | 按接口 `order()` 后按 Bean 名稳定排序并发布注册结果                                                       |
| 核心规则编码重复                       | 同一配置可能命中不同实现            | 核心注册表启动时按 `ApprovalRuleCode` 检查，重复直接启动失败                                                 |
| 前后端规则目录不一致                     | 设计器可选项无法发布或运行           | 设计器从后端规则目录接口读取，不在前端硬编码规则全集                                                               |
| 回调重复执行                         | 业务状态重复更新                | 工作流侧按 `event_id` 保持同一逻辑事件；业务侧处理器按 `eventId` 保证业务副作用幂等                                    |
| 回调永久失败                         | 流程结束但业务状态未同步            | 指数退避、最大重试、死信和人工补偿入口                                                                      |
| 现有消息消费门禁跳过跨服务回调                | 业务回调永远不执行               | 回调使用独立 Outbox 投递器和内部扩展端点                                                                 |
| Outbox 卡在处理中                   | 事件永久不再投递                | 处理租约、超时回收、`next_retry_at` 和人工重发                                                          |
| 系统通知缺少定向接收                     | 工作流通知可能被无关用户看到          | `sys_notice.receiver_ids_json` 限定接收用户，顶部通知与未读统计统一按当前用户过滤                                 |
| 消息先于事务提交                       | 消费方读取不到申请数据             | 工作流事务只注册提交后动作，提交成功后再通过公共消息模块发布                                                           |
| 通知发送失败影响流程                     | 审批已经完成但接口返回失败或流程事务回滚    | 通知使用独立新事务并捕获异常；失败只进入消息发送状态和技术重发，不回写流程状态                                                  |
| 把唯一流程 ID 当成授权凭证                | 知道 ID 的用户可能读取或操作无权访问的流程 | 详情按发起人/参与人/管理权限校验，审批按任务办理人或候选人校验，再操作 Flowable                                            |
| 多服务共享引擎库                       | 锁竞争和异步任务重复获取            | 只允许中心工作流服务持有引擎写权限                                                                        |
| Flowable 与 Spring Boot 4 依赖不兼容 | 编译通过但自动配置或运行期失败         | 实施前锁定 Flowable 版本，执行依赖树、启动和流程闭环兼容性测试                                                     |
| Flowable 构件尚未验证                | 方案无法进入开发                | 将依赖解析和两节点流程验证作为第一阶段准入门禁                                                                  |
| Flowable 非必要模块被引入              | 出现重复表和未授权 REST 端点       | 只引入 Process Engine，禁用 Form、Content、IDM 和 REST                                            |
| Flowable 非原生审批动作被低估            | 撤回、退回、加签上线后返工           | 按动作技术预研和集成测试，未验证能力不暴露                                                                    |
| Flowable 历史表持续增长               | 中心库膨胀和查询变慢              | 设历史级别、监控容量并制定归档清理策略                                                                      |
| 表单数据过大                         | 查询和历史页面变慢               | JSON 大小限制、附件外置、列表字段投影                                                                    |
| 已发布表单被修改                       | 历史申请展示和校验结果变化           | 发布版本不可变，编辑时复制新草稿                                                                         |
| 表单字段编码变更                       | 历史数据无法匹配字段              | 发布后字段编码发布，新版本重命名必须配置迁移映射                                                                 |
| 字典或人员名称变化                      | 历史详情显示内容失真              | 保存 `display_data_json` 显示文本快照                                                            |
| 表单设计多人覆盖                       | 草稿内容丢失                  | 草稿保存使用乐观锁并提示版本冲突                                                                         |
| 动态 JSON 全表查询                   | 列表和统计性能下降               | 只将声明为 searchable 的字段写入索引投影表                                                              |
| 未知前端字段组件                       | 表单无法渲染                  | 发布前验证组件注册表和 Schema 协议版本                                                                  |
| 任意表达式执行                        | 表单规则或流程条件导致代码执行         | 只接受受控 JSON AST，服务端发布和提交时权威校验                                                             |
| 流程版本漂移                         | 运行实例行为变化                | 发布版本不可变，申请发布版本 ID                                                                        |
| 业务回调强依赖 Flowable 对象            | Flowable 升级和内部重构困难      | 回调只接收 HK 标准 `WorkflowEventContext`                                                       |
| 远程同步校验不稳定                      | 启用业务审批前校验的节点被业务服务故障阻塞   | 节点默认关闭业务远程校验；开启后设置超时、熔断并失败关闭                                                             |
| 退回/拒绝退回无限循环                    | 流程永不结束，引擎历史与时间线膨胀       | `return_count` 计数 + `maxReturnCount` 上限，超限拒绝或自动终止                                        |
| 拒绝语义被误配为终态                     | 本可继续的流程变成不可恢复           | 节点未配置 `allowedActions` 时默认只允许 `REJECT_RETURN`；`REJECT_END` 必须显式开启                        |
| 退回后条件变量未重算                     | 条件分支用旧值走错路径             | 重提时按发布表单版本全量重算变量并覆盖，禁止增量合并                                                               |
| 退回目标节点非法                       | 流程悬停或落到多实例子活动内          | 服务端校验目标节点属于当前定义且为合法 `userTask`；`SPECIFIED` 只接受候选列表                                       |
| 敏感表单进入日志                       | 数据泄露                    | 日志只记录 ID、类型和状态，不记录完整 `formData`                                                          |

---

## 11. 可扩展点

### 11.1 校验扩展

- 通用必填、类型和 Schema 校验。
- 提交前业务状态校验。
- 审批动作校验。
- 撤回、转办、加签和终止校验。
- 基于表单版本或流程节点的 `supports(context)` 条件判断。

### 11.2 核心审批人规则

- 指定用户。
- 角色、岗位和用户组。
- 部门负责人。
- 连续多级上级。
- 发起人自选审批人。
- 表单字段指定人员。
- 同部门人员和指定岗位人员。

这些规则由工作流核心统一维护，不作为业务 SPI 扩展点。新增类型属于核心版本升级，需要同步后端规则实现、流程设计器、BPMN
扩展属性和兼容性测试。

### 11.3 回调扩展

- 流程发起回调。
- 任务创建和完成回调。
- 流程通过、拒绝、撤回、终止回调。
- 业务状态更新。
- 外部 Webhook。
- 审计、统计和指标采集。

### 11.4 消息扩展

- 站内信。
- 邮件和短信。
- 企业微信和钉钉。
- MQ 和 Redis 通知。
- 按业务类型和事件类型配置通知策略。

### 11.5 Flowable 集成边界

工作流服务的协议值统一按职责维护在 `com.hk.workflow.constant`：`WorkflowModelConstants` 管理画布字段键、编排值及编码约束，
`WorkflowAssigneeConstants` 管理人员规则参数及参数类型，`WorkflowRuntimeConstants` 管理引擎变量、表达式 Bean 和集成标识，
`WorkflowNotificationConstants` 管理通知类型及消息标识，`WorkflowPersistenceConstants` 管理数据量、字段长度、初始版本及回调协议版本。枚举值使用
`domain.enums` 中的 `WorkflowApprovalDecision`、`WorkflowOrganizationQueryType`、`WorkflowFieldPermission` 和
`WorkflowBranchOperator`；已有启停状态、节点类型、字段数据类型、数据来源类型和公共消息通道继续复用现有枚举。固定协议值保持原有编码，存储长度上限与数据库字段约束同步维护。

流程发布和申请提交服务直接注入 `FlowableEngineAdapter`，分别调用 `deploy` 和 `start`。部署结果由该类中的
`WorkflowDeployment` 记录承载，事务继续由调用方管理。

任务动作执行器注入 `WorkflowTaskActionFactory` 和 `FlowableQueryAdapter`，任务操作通过注册策略执行。申请详情聚合查询统一由
`WorkflowApplicationServiceImpl.detail` 实现，直接调用 `FlowableQueryAdapter`，Controller 通过
`IWorkflowApplicationService` 调用详情方法，不再注入独立详情服务。任务快照、任务列表快照和分页结果由 `FlowableQueryAdapter`
中的记录承载。

会签多实例集合表达式直接调用
`workflowAssigneeResolutionService.resolve(execution.getVariable('applicationId'), nodeCode)`
，按申请发布版本解析审批人。不再提供单独的会签表达式转发类或旧表达式兼容入口。

发件箱事件创建、查询、保存、投递、人工重投和状态更新统一由 `WorkflowEventOutboxServiceImpl` 实现。审批与管理入口通过
`IWorkflowEventOutboxService` 调用业务方法，管理接口直接复用 `selectList` 查询和 `retry`
人工重投，不再保留独立管理服务。实现类内部直接调用本类的保存、投递、抢占和完成/失败状态更新方法，不再通过独立的事件创建或投递服务相互注入。事件在申请事务内保存，只有事务提交后才投递；无事务同步上下文时直接投递。业务回调仍使用事件中发布的目标服务，保留原有重试配置和失败处理规则。

生产环境按以下职责划分引擎集成：

- `FlowableEngineAdapter` 直接封装流程定义部署和流程实例启动，供流程版本服务和申请提交事务服务调用。
- `FlowableCompleteTaskStrategy` 处理同意和拒绝结束，分别提交 `APPROVE` 和 `REJECT` 决策变量。
- `FlowableReturnTaskStrategy` 处理退回发起人、退回节点和拒绝退回，保留受控活动迁移逻辑。
- `FlowableTransferTaskStrategy`、`FlowableDelegateTaskStrategy`、`FlowableResolveDelegationStrategy` 分别处理转办、委派及委派处理完成。
- `FlowableQueryAdapter` 直接封装活动任务、历史任务、实例运行状态和任务办理资格查询。

部署、启动和引擎查询直接使用具体适配器，任务操作由策略实现直接调用 `TaskService`、`RuntimeService`
，不再保留集中封装全部动作的任务适配器。业务事务仍由调用方管理。候选人和候选组通过 `TaskService` 的 identity-link
操作管理，不存在单独的 `IdentityLinkService`。引擎适配器只返回引擎快照或 ID，不承担 HK 业务列表分页。

待办、已办业务列表由 `WorkflowTaskQueryService` 调用 `WorkflowApplicationMapper` 提供。数据访问层封装
`ACT_RU_TASK / ACT_HI_TASKINST / ACT_RU_IDENTITYLINK + wf_application`
查询投影，实现分页、标题/业务类型/状态筛选，以及当前用户的办理人、候选人和参与关系匹配；应用层只接收 HK 列表 DTO。不得让引擎适配器查询
`wf_application`，也不得先分页 Flowable 再逐条回表造成分页失真和 N+1。

---

## 12. 开发样例

### 12.1 提交校验器

```java
@Component
public class PurchaseSubmitValidator
        implements WorkflowSubmissionValidator {

    private final PurchaseService purchaseService;

    public PurchaseSubmitValidator(PurchaseService purchaseService) {
        this.purchaseService = purchaseService;
    }

    @Override
    public Set<String> businessTypes() {
        return Set.of("PURCHASE");
    }

    @Override
    public int order() {
        return 100;
    }

    @Override
    public WorkflowValidationResult validate(WorkflowSubmitRequest request) {
        Purchase purchase = purchaseService.requireById(
                request.businessId());

        if (!purchase.canSubmit()) {
            return WorkflowValidationResult.failure(List.of(
                    new WorkflowValidationError(null, "INVALID_STATE", "当前采购单状态不允许提交审批")));
        }
        return WorkflowValidationResult.success();
    }
}
```

### 12.2 审批校验器

审批校验器注册在业务服务本地。只有流程设计器中的审批或会签节点开启
`businessApprovalValidation` 后，中心服务才会调用该实现；未开启节点不会产生远程调用。

```java
@Component
public class PurchaseApprovalValidator
        implements WorkflowApprovalValidator {

    @Override
    public Set<String> businessTypes() {
        return Set.of("PURCHASE");
    }

    @Override
    public int order() {
        return 100;
    }

    @Override
    public void validate(WorkflowApprovalContext context) {
        if (context.commentRequired()
                && context.comment().isBlank()) {
            throw new WorkflowValidationException("审批意见不能为空");
        }
    }
}
```

### 12.3 核心审批人规则

```java
@Component
public class DirectManagerAssigneeRule
        implements ApprovalAssigneeRule {

    private final OrganizationDirectoryPort organizationDirectory;

    public DirectManagerAssigneeRule(
            OrganizationDirectoryPort organizationDirectory) {
        this.organizationDirectory = organizationDirectory;
    }

    @Override
    public ApprovalRuleCode code() {
        return ApprovalRuleCode.DIRECT_MANAGER;
    }

    @Override
    public ApprovalRuleDescriptor descriptor() {
        return new ApprovalRuleDescriptor(
                code(),
                "直接上级",
                Set.of(WorkflowNodeType.APPROVAL),
                DirectManagerRuleParams.schema());
    }

    @Override
    public void validateConfig(
            JsonNode ruleParams,
            ProcessPublishContext context) {
        DirectManagerRuleParams.parseAndValidate(ruleParams, context);
    }

    @Override
    public List<String> resolve(WorkflowApplication application,
                                Map<String, Object> formData,
                                Map<String, List<String>> starterSelections,
                                Map<String, Object> parameters) {
        return List.of(organizationDirectory.requireDirectManager(
                application.getApplicantId()));
    }
}
```

该实现属于工作流核心模块。业务模块只能在流程设计器中选择 `DIRECT_MANAGER` 并配置允许的参数，不能覆盖或新增该规则。
`@Component` 仅用于交给 Spring 管理，规则编码来自 `code()`，注册过程不读取注解元数据或代理目标类。

### 12.4 流程通过回调

```java
@Component
public class PurchaseApprovedCallback
        implements WorkflowCallbackHandler {

    private final PurchaseService purchaseService;

    public PurchaseApprovedCallback(PurchaseService purchaseService) {
        this.purchaseService = purchaseService;
    }

    @Override
    public Set<String> businessTypes() {
        return Set.of("PURCHASE");
    }

    @Override
    public int order() {
        return 100;
    }

    @Override
    public Set<WorkflowEventType> eventTypes() {
        return Set.of(WorkflowEventType.PROCESS_APPROVED);
    }

    @Override
    public void handle(WorkflowEventContext context) {
        purchaseService.markApproved(
                context.businessId(),
                context.eventId());
    }
}
```

`markApproved` 必须以 `eventId` 做幂等控制。

### 12.5 业务模块提交

```java
@Service
public class PurchaseWorkflowService {

    private final WorkflowIntegrationService workflowIntegrationService;

    public PurchaseWorkflowService(
            WorkflowIntegrationService workflowIntegrationService) {
        this.workflowIntegrationService = workflowIntegrationService;
    }

    public SubmissionResult submit(
            Long purchaseId,
            PurchaseFormData formData) {
        return workflowIntegrationService.submit(
                "PURCHASE",
                String.valueOf(purchaseId),
                formData);
    }
}
```

业务代码不需要知道表单版本、流程定义 ID、校验器编码和回调编码。

### 12.6 客户端自动配置

```java
@AutoConfiguration
public class WorkflowIntegrationAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public WorkflowExtensionRegistry workflowExtensionRegistry(
            Map<String, WorkflowSubmissionValidator> submissionValidators,
            Map<String, WorkflowApprovalValidator> approvalValidators,
            Map<String, WorkflowCallbackHandler> callbackHandlers) {
        return new WorkflowExtensionRegistry(
                submissionValidators,
                approvalValidators,
                callbackHandlers);
    }

    @Bean
    @ConditionalOnMissingBean
    public WorkflowSubmissionClient workflowSubmissionClient(
            WorkflowExtensionRegistry registry,
            WorkflowApi workflowApi,
            WorkflowSubmitRequestFactory requestFactory) {
        return new WorkflowSubmissionClient(requestFactory, registry, workflowApi);
    }
}
```

注册中心内部统一按照接口 `order()` 和 Bean 名排序，不依赖反射或 Spring `Ordered` 顺序。

### 12.7 业务侧统一回调入口

客户端 Starter 通过统一集成服务暴露回调入口，业务模块无需为每个处理器编写 Controller：

```java
@RestController
public class WorkflowIntegrationService {

    private final WorkflowExtensionRegistry registry;

    @PostMapping("/internal/workflow/callback")
    public WorkflowCallbackResult handleCallback(WorkflowEvent event) {
        return registry.dispatchEvent(event);
    }
}
```

该端点只接受统一 Feign 客户端携带的内部调用标记。注册中心根据事件的 `businessType + eventType` 执行本地
SPI，并返回整体成功、可重试失败或不可重试失败。工作流服务只更新事件级 Outbox 状态，不解析业务 Bean 名和逐处理器结果。

### 12.8 表单版本服务

```java
@Service
public class WorkflowFormVersionService {

    private final WorkflowFormVersionMapper mapper;
    private final WorkflowFormSchemaValidator schemaValidator;

    @Transactional
    public void saveDraft(SaveFormDraftCommand command) {
        WorkflowFormVersion version =
                requireById(command.versionId());

        version.requireDraft();
        schemaValidator.validateDraft(
                command.formSchema(), command.layout());
        version.updateDraft(
                command.formSchema(),
                command.layout(),
                command.expectedVersion());
        if (mapper.updateById(version) != 1) {
            throw new WorkflowException(VERSION_CONFLICT);
        }
    }

    @Transactional
    public Long createNextDraft(Long publishedVersionId) {
        WorkflowFormVersion published =
                requirePublished(publishedVersionId);
        WorkflowFormVersion draft = published.copyAsNextDraft();
        mapper.insert(draft);
        return draft.id();
    }

}
```

`requireById` 和 `requirePublished` 是应用服务内部的 Mapper 查询与状态断言，不额外创建只转调 Mapper 的同义
Repository。保存草稿只更新草稿行；`createNextDraft` 复制已发布版本形成新行；任何接口都不得修改已发布行中的
JSON。表单版本服务不提供独立公开发布方法，发布只能由业务设计包服务在同一事务中联合校验表单草稿、流程草稿和业务类型版本后完成。

---

## 13. 测试与验收

### 13.1 表单设计与版本测试

- 草稿版本可以反复保存，并使用乐观锁阻止并发覆盖。
- 已发布版本不能修改或物理删除。
- 编辑已发布表单时自动创建版本号递增的新草稿。
- 新版本发布后，新申请使用新版本，历史申请继续使用原版本。
- 发布时拒绝重复字段编码、未知组件和非法校验表达式。
- 发布时拒绝未知数据源、非法 `dataSourceParams`、未授权 API 路径和不匹配的 `valueField/labelField`。
- 业务表单必须绑定 `businessType`、已发布表单版本、已发布流程版本和业务服务；不存在脱离流程的通用表单发布路径。
- `DESIGN`、`FILL`、`DETAIL` 和 `APPROVAL` 模式使用同一字段协议，字段数据源和审批节点权限在前端预览中保持一致。
- 详情页可以展示普通字段、人员、部门、附件、子表和格式化金额。
- 字典和人员名称变化后，历史申请仍能使用显示快照还原提交内容。
- 节点字段权限可以正确覆盖可见、可编辑、必填和隐藏状态。
- 流程画布能展示每个审批节点的规则名称、候选人来源、表单字段权限和前后连线。
- 表单字段版本与流程节点版本在同一个业务发布单元中校验、绑定并发布；申请同时保存 `form_version_id` 和 `process_version_id`
  ，历史数据不随任一新版本变化。

### 13.2 注册中心测试

- 能注册同一业务类型下的多个有序校验器。
- 通用校验器与业务校验器可以合并并稳定排序。
- 核心审批人规则的 `ApprovalRuleCode` 重复注册导致应用启动失败。
- 业务扩展的 `businessTypes()`、`order()` 和回调事件集合在启动时完成校验；`*` 与具体业务编码混用时启动失败。
- Spring AOP 代理后的 Bean 可以直接通过 SPI 方法完成注册，不需要读取目标类注解。
- 核心审批规则 Bean 直接按接口 `code()` 注册，业务模块中的同类 Bean 不进入工作流服务进程。

### 13.3 提交测试

- 提交请求中不存在校验器和回调编码字段。
- 业务校验失败时不调用中心工作流服务。
- 相同幂等请求只创建一条申请和一个流程实例。
- 并发提交相同 `request_id` 时由数据库唯一键串行化；重复请求等待原事务结束后返回最终结果，不暴露中间状态或唯一键异常。
- 完整命令中的标题和发起人选人结果被正确发布；便捷重载能从 `title_field` 提取标题。
- 提交后发布正确的表单版本和流程定义版本。
- 完整表单 JSON 不进入流程引擎变量。
- 申请详情接口返回发布版本的 Schema、展示配置、原始数据和显示快照。

### 13.4 回调测试

- 相同 `eventId` 被重复投递时，各业务回调通过业务侧幂等控制只产生一次业务效果。
- 回调失败不回滚或改变已经完成的流程节点，重试只影响 Outbox 投递状态。
- 回调失败可以使用同一个 `eventId` 重试并最终进入死信状态。
- 回调事件显式携带申请、业务类型、业务标识和操作上下文，业务服务不读取中心库。
- 卡在投递中的记录超过租约后能够恢复为重试状态。
- 投递始终使用 Outbox 发布的 `target_service`，业务类型停用或服务绑定变更不影响历史事件。
- 同一申请按 `seq` 串行投递，事件状态正确进入 `COMPLETED/RETRY/DEAD`。

### 13.5 跨 JVM 扩展测试

- 未配置 `businessApprovalValidation` 或配置为 `false` 时，审批只执行中心通用校验且不调用业务扩展端点。
- 审批或会签节点配置 `businessApprovalValidation=true` 时，工作流服务通过申请发布的 `extension_service` 调用业务侧审批校验器。
- 非审批、非会签节点配置 `businessApprovalValidation` 时发布失败。
- 设计器从后端规则目录读取“同部门人员、部门负责人、直接上级”等可选项。
- 流程发布拒绝未知 `assigneeRuleCode`、非法 `ruleParams`、错误字段引用和不安全的空办理人策略。
- Flowable 创建任务时能按节点 `assigneeRuleCode` 调用核心规则并设置办理人。
- 已启用业务审批前校验时，远程扩展超时或返回失败会使本次审批失败关闭；未启用节点不受业务扩展服务可用性影响。
- 网关会剥离外部请求伪造的 `from-source`，统一 Feign 客户端会写入 `from-source: inner`
  ，内部扩展端点只暴露在可信服务网络；测试不把该请求头单独视为可证明调用方身份的凭证。
- 所有提交只接受经统一 Feign 客户端、网关请求头治理和可信服务网络到达的内部请求，不存在第二种提交模式或中心直提入口。

### 13.6 中心数据库与访问权限测试

- 前端和业务服务不传 `tenant` 请求头也能完成提交、查询、审批和回调闭环。
- 人为携带 `tenant` 请求头调用工作流接口时，结果与不携带完全一致，且数据源上下文、工作流表和事件载荷中均不存在该值。
- 所有表单、申请、Flowable 和事件数据都写入中心工作流数据库。
- 工作流服务不会切换到租户业务数据源。
- 所有工作流表不包含 `tenant_id`，子表通过 `application_id` 关联。
- 构造两个租户业务库中相同的本地主键，验证直接作为 `businessId` 提交会被设计门禁拒绝；转换为不同的全局业务引用后可以正确提交并由回调目标服务定位原业务数据。
- 非发起人、非参与人且无管理权限的用户不能直接访问申请详情或历史。
- 非办理人、非候选人且无管理权限的用户不能凭 `taskId` 执行审批动作。
- 附件下载必须同时携带 `application_id`，越权文件标识不能绕过当前用户权限和字段/日志可见性校验。

### 13.7 Flowable 集成测试

单元测试和 ArchUnit 测试不依赖数据库并由默认 `mvn test` 执行。Flowable、Mapper 和 Outbox 并发测试统一标记
`@Tag("integration")`；`hk-workflow-service` 提供 `workflow-integration` Maven Profile，默认使用 Testcontainers MySQL
初始化锁定版本的 Flowable 官方 DDL 和 HK 工作流 SQL，本地显式数据库只能通过该 Profile 的测试配置覆盖，禁止读取开发或生产数据源。CI
普通构建执行单元测试，合并前和发布流水线执行：

```powershell
mvn -pl hk-workflow/hk-workflow-service -am -Pworkflow-integration verify
```

- 每次启动前生成全局唯一 `application_id`，Flowable `businessKey` 与其一致。
- 流程启动后正确回写唯一 `process_instance_id`。
- 相同 `request_id` 重试不会产生第二个 Flowable 实例。
- 相同 `action_id` 的审批双击或重试只执行一次 Flowable 动作并返回原动作结果。
- 统一 `WorkflowTaskActionCommand` 对每个动作执行参数矩阵校验，并正确映射为对应的内部强类型命令；缺少目标节点、目标用户或终止原因时不得进入
  Flowable。
- 节点显式启用时，远程审批校验在中心事务外只读执行；进入事务后重新校验任务、候选人和申请版本。未启用节点不发生远程校验。
- 任务完成、拒绝、转办和终止后，申请状态投影与 Flowable 状态一致。
- Flowable 事件监听器只写 Outbox，不在引擎事务内调用外部系统。
- 完整表单 JSON 不写入 `ACT_RU_VARIABLE` 或历史变量表。
- 退回、撤回、转办、委派和终止逐项验证状态、任务和历史记录。
- 同一业务单据重新发起时创建独立申请和新实例，旧实例引用仍可查询，是否允许发起由业务方控制。
- `RETURNED` 状态的原流程重提沿用当前申请和实例；新发起接口使用当前已发布流程版本，相同请求标识保持幂等。
- 抄送节点不产生 Flowable 待办，重复进入节点只生成一条来源幂等的系统通知，并从系统消息入口跳转流程详情。
- 归档 Flowable 历史后，申请详情仍能从 `wf_operation_log` 完整展示时间线。

提交扩展与退回循环：

- 上一轮处于任意状态时使用新的 `request_id` 提交：核心默认新建 round+1 与新实例，旧实例引用仍可查询。
- 业务提交校验器可以按业务状态、数据版本或审批历史拒绝重复审批；校验失败时不得调用中心提交 Feign。
- 相同 `request_id` 的并发重试等待原事务完成后返回原申请最终结果，不产生第二个实例。
- 拒绝并退回后重新提交：使用同一 `applicationId` 与 `processInstanceId`。
- 拒绝并结束与拒绝并退回按节点 `allowedActions` 正确区分，且未配置时默认只允许拒绝并退回。
- 退回目标节点校验：非法目标节点、并行/会签子活动内部节点一律拒绝；`SPECIFIED` 模式只接受服务端给出的候选节点。
- 退回后重新提交：条件变量按当前表单数据**全量重算**，不复用 `ACT_RU_VARIABLE` 中的旧值；用旧值能走错分支的场景必须有对应用例。
- 退回只执行一次 `ChangeActivityStateBuilder` 状态迁移，业务代码不手工删除或完成当前任务，也不直接删除 identity
  link；迁移后原活动无残留运行态任务，目标任务唯一生成且历史记录完整。
- 连续退回 `return_count` 正确递增并记录目标节点；达到 `maxReturnCount` 后拒绝继续退回或按配置转 `TERMINATED`。
- `RETURNED` 状态下修改表单数据：`data_json`/`display_data_json` 更新，字段前后值进入
  `wf_operation_log.field_changes_json`。
- 节点启用业务审批前校验时，退回前的远程校验超时或不可用会失败关闭且不执行退回动作；未启用节点不调用远程校验。

---

## 14. 分阶段实施建议

### 准入阶段：Flowable 最小验证

- 解析并锁定 Flowable 版本。
- 核对 MyBatis、Jackson 和事务依赖树。
- 注入五个核心 Service，并用手工 DDL 初始化中心测试库。
- 部署两节点 BPMN，跑通启动、审批、结束和历史查询。
- 确认未引入 Form、Content、IDM 和 REST 表及端点。
- 门禁未通过时停止后续开发并记录阻塞原因。

### 第一阶段：核心闭环

- 建立 `hk-workflow-core`、`hk-workflow-client-starter`、`hk-workflow-service` 和 `hk-api-workflow`；不创建独立
  API、SPI、引擎或服务端 Starter 模块。
- 实现 `wf_business_definition`、表单/流程版本、申请、操作日志和 Outbox；站内通知复用系统 `sys_notice/sys_notice_read`
  ，动态索引表按需启用。
- 实现基础表单设计器、动态填写渲染器和申请详情渲染器。
- 实现草稿保存、发布、复制新版本、停用和版本发布。
- 实现前端可视化流程图设计器、BPMN 生成、部署和版本发布；画布节点展示表单字段绑定、审批人规则和节点权限。
- 实现提交、待办、已办、抄送、审批、通过、拒绝、退回与拒绝并退回，并完成动作幂等、时间线与附件鉴权。
- 实现提交准入表（§8.10）与退回次数上限（`return_count` / `maxReturnCount`）。
- 实现本地校验器注册、节点可选的远程审批校验、核心审批人规则和可靠流程回调。
- 完成中心单数据源、用户/任务权限和幂等测试。

### 第二阶段：企业审批能力

- 增加转办、委派、加签、减签、撤回和终止。
- 增加转办等高级动作的审批意见与附件能力；抄送和节点字段权限已纳入第一阶段核心闭环。
- 增加子表、高级联动、条件显示和表单详情布局设计。
- 增加消息策略和企业微信、钉钉通知。
- 增加回调重试、死信和人工补偿页面。

### 第三阶段：平台化能力

- 增加表单模板市场、版本差异对比和数据迁移工具。
- 评估引入 `bpmn-js` 的完整 BPMN 设计模式。
- 增加业务绑定的定时生效和版本回滚；全局模板不承诺租户级灰度。
- 增加流程监控、耗时统计和异常实例处理。
- 根据需求评估 Flowable 高级事件能力。

---

## 15. 最终边界总结

```text
工作流模块负责：
业务类型、表单/流程版本及联合发布、申请数据、流程实例、任务、
核心校验、内置审批人规则、引擎调用、事件发布、通知编排和扩展协议。

业务模块负责：
业务实体和数据、业务校验器、业务审批校验和流程结果回调、
业务状态更新；不定义、不注册审批人规则。

双方只通过：
WorkflowIntegrationService
WorkflowApi
WorkflowSubmitRequest
WorkflowEvent
WorkflowExtension SPI
```

调用方只声明业务类型和业务数据，不声明扩展服务名；工作流核心根据业务类型执行本地提交 SPI，根据流程节点的 `assigneeRuleCode`
选择内置审批人规则，并仅在节点显式开启时按申请发布的 `extension_service` 调用业务审批校验
SPI。该边界既保证业务接入简单，也保证工作流模块不反向依赖业务代码。

---

## 16. Flowable 评审结论闭环

本节对应 `hk-workflow-spi-design-review-flowable.md` 的结论摘要。

| 评审项                  | 处理结论                                                               | 设计落点                  |
|----------------------|--------------------------------------------------------------------|-----------------------|
| R-38 Flowable 未验证    | 保留为开发前阻塞门禁，不虚构版本兼容结论                                               | §8.13、§14 准入阶段        |
| R-01 审批校验器无执行位置      | 业务 Starter 暴露内部端点；审批/会签节点显式开启后，工作流服务按申请发布的扩展服务同步调用                 | §3.2、§4.2、§8.16、§12.7 |
| R-02 跨 JVM 回调未闭环     | 独立 Outbox 投递器调用业务内部端点，不经过消息消费门禁                                    | §4.2、§7.4、§9.4        |
| R-30 审批人解析器无执行位置     | 审批人规则收归核心，Flowable TaskListener 按节点 `assigneeRuleCode` 调用核心注册表     | §6.6、§8.16            |
| R-03 解析器只能有一个        | 不再开放业务解析器；多个内置规则按 `ApprovalRuleCode` 并存，每个编码只对应一个核心实现              | §6.6                  |
| R-09 租户路由与授权耦合       | 工作流服务不接收租户上下文、不注册租户拦截器，只保留中心数据源和用户/任务权限校验                          | §8.10、§9.6            |
| R-35 非原生审批动作         | 明确逐动作 Flowable 实现、限制和验证要求                                          | §8.15、§11.5           |
| R-34 Flowable 配置与表治理 | 定义依赖门禁、手工 DDL、历史级别、执行器和禁用模块                                        | §8.13                 |
| R-36 流程设计器未定         | 第一期采用前端受控流程画布，由服务端校验设计模型并生成 BPMN XML                               | §8.16、§14             |
| R-29 全局绑定与租户表单矛盾     | 定案为全局模板，删除表单定义的租户双模                                                | §8.2、§8.3             |
| R-05 引擎端口过薄          | 按定义、运行、任务、查询能力拆分端口；业务列表由专用联表仓储负责                                   | §11.5                 |
| R-08 状态和事件映射缺失       | 新增 HK 状态机和 Flowable 信号映射表                                          | §8.14                 |
| R-04 标题和发起人选人缺失      | 保留三参重载，完整命令增加 `title/starterSelections`                            | §7.1、§8.2             |
| R-24 表单类型重复          | 复用 `ColumnDataType` 和 `data_source_params`                         | §8.4                  |
| R-31 事件载荷不足          | 跨服务事件携带业务类型、业务标识和操作上下文，不携带租户字段                                     | §7.4、§8.10            |
| R-11 消息复用边界不清        | 消息模块只用于模板和已实现通道，站内信与回调机制独立                                         | §9.2、§9.4             |
| R-12 提交模式不可判别        | 删除多模式设计，只保留所属业务服务经统一 Feign 和可信服务网络发起的内部提交路径                        | §4.3                  |
| R-25 旧校验 JSON 无执行方   | 规则统一并入 `form_schema_json.rules`，服务端发布与提交时权威执行                      | §8.4                  |
| R-13/R-37 重提与多实例     | 一次独立申请一个实例，是否再次发起由业务方判断                                            | §8.2、§8.10            |
| R-17 API/SPI 模块职责重叠  | 公共模型和业务 SPI 合入 `hk-workflow-core`，远程 Feign 契约保留在 `hk-api-workflow` | §5.1、§9.1             |
| R-18 项目接入项不足         | 补服务配置、网关 `application.yml`、前端运行时/代理/构建注册与权限 SQL 清单                 | §9.5                  |
| R-20 错误契约缺失          | 增加字段级错误结构和分类返回码                                                    | §7.5                  |
| R-26 动态筛选分期冲突        | 首期只支持固定列；动态筛选与索引表同时启用                                              | §8.9、§9.2             |
| R-27 审批意见和附件无承载      | 审批意见与附件引用进入操作日志，表单附件留在申请快照并通过工作流鉴权下载                               | §8.2、§8.6             |
| R-33 Flowable 服务名错误  | 删除不存在的服务，identity-link 通过 `TaskService` 管理                         | §11.5                 |
| R-32 数据字段不一致         | 事件级 Outbox 补齐 `application_id/next_retry_at`，索引规则与单库模型对齐           | §8.2、§8.10、§9.2       |
| R-21 排序规则冲突          | 统一采用 SPI `order()` 后按 Bean 名排序                                     | §6.5、§12.6            |
| L-01 历史事件受可变绑定影响     | Outbox 发布 `target_service`、事件版本与顺序号                                | §7.4                  |
| L-02 提交幂等竞态          | 中心事务与唯一键串行化重复请求，只返回已提交最终结果                                         | §7.3、§7.5             |
| L-05 抄送无运行闭环         | 抄送不建用户任务，幂等写入系统通知并按节点配置投递站外通道                                      | §8.16                 |
| L-06 任务列表穿透引擎端口      | 业务分页查询下沉 `WorkflowTaskQueryRepository`                             | §11.5                 |
| L-07 历史归档破坏时间线       | `wf_operation_log` 作为权威时间线，Flowable 历史仅用于对账                        | §8.7、§8.12            |
| L-08 版本关联不一致         | 两个版本表统一按不可变 `business_type` 关联并建立组合唯一键                             | §8.2                  |
| L-审批动作幂等与 TOCTOU     | `actionId` 唯一约束，远程校验后在事务内重验任务、候选人与版本                               | §8.15                 |
