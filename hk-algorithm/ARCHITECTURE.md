# 算法执行模块

## 设计边界

`businessType` 是算法业务能力的唯一分发键。算法模块只强制长期保存
`algorithm_execution_log`，不保存请求快照、完整文件元数据、业务处理日志或数据库槽位；仅保存最终归档文件标识供下载使用。

每个业务类型提供以下四类能力，并由 `AlgorithmBusinessHandlerRegistry` 从统一的
`AlgorithmBusinessHandler` Bean 集合中自动识别和校验：

```text
AlgorithmDataHandler<P>       请求类型、输入生成、输出解析和业务处理
AlgorithmFileHandler          本地路径规则、上传、下载、归档和清理
AlgorithmMessageHandler       生命周期消息和系统提示发送
AlgorithmProcessHandler       命令与环境参数构建
```

`AlgorithmExecutionApplicationService` 和 `AlgorithmUnifiedMessageConsumer`
统一承担跨业务模板流程，不参与业务注册。公共接口只约束业务能力，不限定
JSON、Excel、ZIP、文件服务器、LOCAL、MQ 或 Redis 等具体实现。

## 核心链路

```mermaid
flowchart TD
    A["页面或 Feign 提交 businessType + businessData"] --> B["注册中心获取四项业务能力"]
    B --> C["DataHandler绑定请求并创建 CREATED 日志"]
    C --> D["发送 SUBMITTED 消息"]
    D --> E["消费消息并以 CAS 进入 ASSEMBLING"]
    E --> F["DataHandler生成输入，FileHandler上传归档"]
    F --> G["更新为 QUEUED"]
    G --> H["AlgorithmExecutionCoordinator.dispatchAvailable"]
    H --> I["锁定全局最早 QUEUED 日志"]
    I --> J{"Redis Lua 原子占领槽位"}
    J -->|无可用槽位| G
    J -->|成功| K["CAS 更新 RUNNING 并绑定 workerId"]
    K --> L["Coordinator下载输入并按ProcessHandler规格启动"]
    L --> M["状态文件监控"]
    M --> N["终态、超时、异常或终止"]
    N --> O["协调器进入 FINALIZING 并上传交接文件"]
    O --> P["更新 RESULT_PENDING"]
    P --> Q["释放 Redis 槽位并唤醒后续调度"]
    Q --> R["发送 COMPLETED 消息"]
    R --> S["FileHandler下载，DataHandler解析并处理业务"]
    S --> T["归档和清理本地文件"]
    T --> U["写入最终状态并按配置发送系统提示"]
```

每次提交均生成新的 `executionId` 并进入全局等待队列，不使用前端请求标识做幂等判断。输入业务数据只存在于提交消息中，执行日志不保存请求快照。

## 执行协调器

`AlgorithmExecutionCoordinator` 是算法执行阶段的唯一协调入口，内部统一完成：

1. 领取全局最早的 `QUEUED` 日志。
2. 调用 Redis 槽位工具占领容量。
3. 将日志原子迁移到 `RUNNING` 并提交进程启动线程池。
4. 处理终态状态文件、启动失败、超时和节点租约过期。
5. 终止本节点进程并收口任务。
6. 上传交接文件、发送完成消息、释放槽位并继续调度。

领取使用数据库短事务和 `for update skip locked`，避免多节点领取同一条执行日志。状态更新继续使用执行日志状态
CAS，避免状态文件监控、终止请求和异常回收重复收口。

## 多业务注册

AP、BP等业务类型平级注册，不设置默认业务实现，也不允许一个业务Handler继承另一个业务Handler：

```text
AP -> JsonDataHandler + FileDataHandler / FileHandler / MessageHandler / ProcessHandler
BP -> JsonDataHandler + FileDataHandler / FileHandler / MessageHandler / ProcessHandler
```

业务可按复杂度选择一个Bean同时实现多种能力接口，也可以继续拆分多个处理器。注册中心只注入一次统一处理器集合，
不要求扩展模块了解不同能力的注册列表。处理器可继承`AbstractAlgorithmHandler`，在构造时声明一次业务类型。

启动时校验 `AlgorithmBusinessType`、`business-types`配置、算法定义和四类Handler完整对应，缺失、重复或非法业务类型直接启动失败。运行过程中始终通过一次
`getRequired(businessType)`取得完整能力集合，避免跨业务混用处理器。

请求泛型只保留在`AlgorithmDataHandler<P>`
。Assembler、InputFileGenerator、OutputParser和BusinessResultHandler作为DataHandler内部方法；CommandBuilder作为ProcessHandler内部方法，不再作为Spring注册扩展点。

## Redis 槽位

槽位逻辑集中在 `AlgorithmExecutionSlotSupport`，业务方法不直接拼装 Redis 命令。全局集合键为
`hk:algorithm:{execution-slot}:active`，集合成员为 `{executionId}:{workerId}`。

Lua 脚本在一次原子操作中执行 `SISMEMBER + SCARD + SADD`：

- `maxConcurrent = 1` 时，全局只允许一个算法进程运行，即串行执行。
- `maxConcurrent > 1` 时，全局最多并行运行对应数量的算法进程。
- 槽位不设置 TTL，不进行心跳续租，只在算法完成、异常收口或进程终止后执行 `SREM`。
- 释放时 Redis 键或成员不存在，按已经释放处理，不创建新键。
- Redis 数据整体丢失后，不从数据库恢复旧成员；下一次领取任务时由占领操作重新创建集合。

数据库中的 `lease_expire_time` 和 `heartbeat_time` 只用于识别执行节点故障，不参与 Redis 槽位续租和容量计算。

## 终止链路

```mermaid
sequenceDiagram
    participant API as 应用服务
    participant C as 执行协调器
    participant DB as 执行日志
    participant W as 进程所属节点
    participant R as Redis槽位

    API->>C: terminate(executionId)
    C->>DB: CREATED/ASSEMBLING/QUEUED -> CANCELLED<br/>RUNNING -> TERMINATING
    alt 尚未启动
        C->>C: 唤醒后续调度
    else 正在运行且请求命中所属节点
        C->>W: 终止主进程及子进程
        W->>C: 执行结果收口
        C->>R: SREM 槽位成员
        C->>C: 唤醒后续调度
    else 请求命中其他节点
        W->>DB: 监控到 TERMINATING
        W->>W: 终止本地进程
        W->>C: 执行结果收口
        C->>R: SREM 槽位成员
        C->>C: 唤醒后续调度
    end
```

终止不新增执行日志字段，最终直接写入 `CANCELLED`。最终状态不重试算法，不阻断后续任务，也不应用跳过或继续策略。

## 状态机

```text
CREATED -> ASSEMBLING -> QUEUED -> RUNNING -> FINALIZING
FINALIZING -> RESULT_PENDING -> RESULT_PROCESSING
RESULT_PROCESSING -> SUCCESS / FAILED / CANCELLED / TIMEOUT / ABNORMAL

RUNNING -> TERMINATING -> FINALIZING
CREATED / ASSEMBLING / QUEUED -> CANCELLED
```

算法进程进入 `RESULT_PENDING` 前已经完成计算和交接文件上传，此时释放槽位。后续输出解析和业务变更不占用算法运行容量。

## 消息幂等

生命周期消息统一使用 `AlgorithmMessage` 和 `AlgorithmUnifiedMessageConsumer`，消息标识可重复计算：

```text
algorithm:{executionId}:SUBMITTED
algorithm:{executionId}:COMPLETED
```

`hk-common-message` 消息记录及 `consumerCode` 保证同一消费者只消费一次消息记录；算法执行日志状态 CAS
保证跨通道重复投递或并发消费时，不会重复生成输入文件或重复处理输出业务。

LOCAL、MQ 和 Redis 使用相同的 `MessagePublisher`、`MessageEnvelope` 和 `@MessageListener` 模型。消息通道及次级发送类型由
`businessType` 配置决定，缺少配置时直接拒绝发送。LOCAL 和 Redis 面向在线实例，需要离线恢复和可靠投递时应使用 MQ。

## 文件与进程

输入和交接文件位置通过 `businessType + executionId + 业务固定规则` 推导。最终归档上传后将实际返回的
`archive_file_key` 写入执行日志，下载接口只依据该字段调用公共文件模块，不再重新推导存储路径。

AP 示例使用以下归档路径，其他业务可在自己的 `AlgorithmFileHandler` 中选择不同格式和存储方式：

```text
algorithm/{businessType}/{executionId}/input.zip
algorithm/{businessType}/{executionId}/handoff.zip
algorithm/{businessType}/{executionId}/execution.zip
```

算法进程启动后立即返回，不调用 `Process.waitFor()`。监控器读取 `status.json` 判断终态，再由完成消息触发输出文件读取与业务变更。

## 扩展业务类型

新增业务类型只需要：

1. 在 `AlgorithmBusinessType` 中增加合法值。
2. 使用一个或多个Bean实现该业务的数据、文件、消息和进程能力接口。
3. 在DataHandler内部实现请求绑定协议、输入生成、输出解析和业务处理。
4. 配置业务对应的算法编码、消息通道、命令模板和状态码协议。

配置文件不保存Java类名。业务实现、业务配置和算法编码必须一一对应；滚动发布期间不得修改仍有等待任务的映射关系。简单业务可使用一个主Handler组合多种能力，复杂业务再按能力拆分，不新增Application、Assembler、Parser、Generator或CommandBuilder注册类。
