# 算法执行模块

## 设计边界

`businessType` 是算法业务能力的唯一分发键。算法模块只强制长期保存
`algorithm_execution_log`，不保存请求快照、文件元数据、业务处理日志或数据库槽位。

每个业务类型提供以下四类组件，并由 `AlgorithmBusinessComponentRegistry` 在启动时统一校验：

```text
AlgorithmBusinessApplication  提交和终止
AlgorithmFileHandler          输入组装、输出解析、上传、下载和清理
AlgorithmMessageHandler       发送、消费和系统提示
AlgorithmProcessHandler       启动算法进程
```

公共接口只约束业务能力，不限定 JSON、Excel、ZIP、文件服务器、LOCAL、MQ 或 Redis 等具体实现。

## 核心链路

```mermaid
flowchart TD
    A["页面或 Feign 提交 businessType + businessData"] --> B["按 businessType 路由应用服务"]
    B --> C["创建 CREATED 执行日志"]
    C --> D["发送 SUBMITTED 消息"]
    D --> E["消费消息并以 CAS 进入 ASSEMBLING"]
    E --> F["业务文件处理器生成并上传输入文件"]
    F --> G["更新为 QUEUED"]
    G --> H["AlgorithmExecutionCoordinator.dispatchAvailable"]
    H --> I["锁定全局最早 QUEUED 日志"]
    I --> J{"Redis Lua 原子占领槽位"}
    J -->|无可用槽位| G
    J -->|成功| K["CAS 更新 RUNNING 并绑定 workerId"]
    K --> L["业务进程处理器下载输入并启动进程"]
    L --> M["状态文件监控"]
    M --> N["终态、超时、异常或终止"]
    N --> O["协调器进入 FINALIZING 并上传交接文件"]
    O --> P["更新 RESULT_PENDING"]
    P --> Q["释放 Redis 槽位并唤醒后续调度"]
    Q --> R["发送 COMPLETED 消息"]
    R --> S["下载并解析输出，调用业务处理"]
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

领取使用数据库短事务和 `for update skip locked`，避免多节点领取同一条执行日志。状态更新继续使用执行日志状态 CAS，避免状态文件监控、终止请求和异常回收重复收口。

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

`hk-message` 消息记录及 `consumerCode` 保证同一消费者只消费一次消息记录；算法执行日志状态 CAS 保证跨通道重复投递或并发消费时，不会重复生成输入文件或重复处理输出业务。

LOCAL、MQ 和 Redis 使用相同的 `MessagePublisher`、`MessageEnvelope` 和 `@MessageListener` 模型。消息通道及次级发送类型由 `businessType` 配置决定，缺少配置时直接拒绝发送。LOCAL 和 Redis 面向在线实例，需要离线恢复和可靠投递时应使用 MQ。

## 文件与进程

数据库不保存文件 key。文件位置通过 `businessType + executionId + 业务固定规则` 推导，下载接口只提供完整归档包，不提供单文件下载。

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
2. 实现该业务的应用、文件、消息和进程四类组件。
3. 在文件处理器内部组合请求组装、输入生成、输出解析和业务处理。
4. 配置业务对应的算法编码、消息通道、命令模板和状态码协议。

配置文件不保存 Java 类名。业务实现、业务配置和算法编码必须一一对应；滚动发布期间不得修改仍有等待任务的映射关系。
