# 算法执行模块

## 设计边界

`businessType` 是算法执行链路唯一的业务分发键。算法模块只强制长期保存
`algorithm_execution_log`，不保存请求快照、文件元数据、制品记录、业务处理日志或独立消费记录。

所有业务能力都继承 `AlgorithmBusinessComponent` 并实现 `getBusinessType()`：

```text
AlgorithmBusinessComponentRegistry
  -> AlgorithmBusinessApplication  提交和终止
  -> AlgorithmFileHandler          输入、输出、上传、下载和清理
  -> AlgorithmMessageHandler       发送、消费、唤醒和系统提示
  -> AlgorithmProcessHandler       启动和终止算法进程
```

注册中心在应用启动时校验每个 `AlgorithmBusinessType` 的四类能力必须各有一个实现，缺失或重复均直接失败。
公共接口只描述能力和场景，不限定 JSON、Excel、ZIP、文件服务器或 LOCAL、MQ、Redis 等通道实现。

## 核心调用链

```text
页面或 Feign 提交 businessType + businessData
  -> AlgorithmExecutionApplicationService 按 businessType 路由
  -> AbstractAlgorithmExecutionApplicationService<P> 绑定并校验强类型参数
  -> 创建 CREATED 执行日志
  -> AlgorithmMessageHandler 发送 SUBMITTED 消息
  -> AlgorithmUnifiedMessageListener 使用 CREATED -> ASSEMBLING CAS 获得消费权
  -> 业务 AlgorithmFileHandler 组装一个或多个输入文件并上传
  -> ASSEMBLING -> QUEUED
  -> 唤醒调度器，按 businessType 和 executionId 领取最早任务
  -> QUEUED -> RUNNING，同时占用集群容量槽
  -> AlgorithmProcessHandler 下载输入并启动 Windows 或 Linux 算法进程
  -> 状态文件监控刷新租约，发现终态、超时、终止或进程异常
  -> RUNNING / TERMINATING -> FINALIZING
  -> AlgorithmFileHandler 上传交接文件
  -> FINALIZING -> RESULT_PENDING，释放容量槽并唤醒下一任务
  -> AlgorithmMessageHandler 发送 COMPLETED 消息
  -> AlgorithmUnifiedMessageListener 使用 RESULT_PENDING -> RESULT_PROCESSING CAS 获得消费权
  -> AlgorithmFileHandler 下载交接文件、解析输出对象并调用业务处理
  -> 上传最终归档，删除本地临时文件和不再需要的交接文件
  -> 写入 SUCCESS / FAILED / CANCELLED / TIMEOUT / ABNORMAL
  -> 按业务配置通过 System API 写入系统提示消息
```

每次提交都创建新的 `executionId`，不使用前端请求标识做幂等判断。输入业务数据只存在于提交消息中，
执行日志不保存请求快照。

## 状态机

```text
CREATED
  -> ASSEMBLING
  -> QUEUED
  -> RUNNING
  -> FINALIZING
  -> RESULT_PENDING
  -> RESULT_PROCESSING
  -> SUCCESS / FAILED / CANCELLED / TIMEOUT / ABNORMAL
```

运行任务收到终止请求后先进入 `TERMINATING`，所属节点终止进程并按 `CANCELLED` 收口；
尚未启动的任务直接进入 `CANCELLED`。最终状态不重试算法、不阻断后序任务，也不应用跳过或继续策略。

串行前序只在 `CREATED、ASSEMBLING、QUEUED、RUNNING、TERMINATING、FINALIZING` 时阻塞。
算法进程进入 `RESULT_PENDING` 后已经释放容量槽，输出解析不会阻塞同一业务类型的下一次算法运算。

## 消息幂等

生命周期消息统一使用 `AlgorithmMessage` 和 `AlgorithmUnifiedMessageListener`。消息标识可重复计算：

```text
algorithm:{executionId}:SUBMITTED
algorithm:{executionId}:COMPLETED
```

`hk-message` 的消息记录和 `consumerCode` 负责消息基础设施层的唯一消费；算法模块仍以执行日志状态 CAS
确认业务处理权。前者避免同一消费者重复处理同一消息记录，后者保证跨通道重复投递或并发消费时不会重复
生成输入文件或重复更新业务数据。算法模块不新增消费记录表。

LOCAL、MQ 和 Redis 使用相同的 `MessagePublisher`、`MessageEnvelope` 和 `@MessageListener` 模型。
消息通道由 `businessType` 配置决定，没有配置时直接拒绝启动或发送。LOCAL 和 Redis 面向在线实例，
需要离线恢复和可靠投递的业务应配置 MQ。

## 文件与进程

数据库不保存文件 key。每次执行的文件路径由 `businessType + executionId + 固定业务规则` 推导，
页面只下载完整归档，不提供文件列表和单文件下载接口。

AP 示例实现使用以下归档；其他业务可以在自己的 `AlgorithmFileHandler` 中采用不同文件格式和存储方式：

```text
algorithm/{businessType}/{executionId}/input.zip
algorithm/{businessType}/{executionId}/handoff.zip
algorithm/{businessType}/{executionId}/execution.zip
```

算法进程启动后立即返回，不调用 `Process.waitFor()`。监控器读取 `status.json` 的状态码判断是否完成，
再由完成消息触发输出文件读取和业务变更。多节点通过数据库行锁、状态 CAS、容量槽、节点归属和租约避免
并发领取；`algorithm_execution_slot` 限制集群同时运行的算法进程总数。

## 扩展业务类型

新增业务类型只需要：

1. 在 `AlgorithmBusinessType` 中增加合法值。
2. 实现该业务的 `AlgorithmBusinessApplication`、`AlgorithmFileHandler`、`AlgorithmMessageHandler` 和
   `AlgorithmProcessHandler`。
3. 文件处理器内部自由组合强类型 `AlgorithmDataAssembler<P, I>`、输入文件生成器、输出解析器和业务处理器。
4. 配置该业务的算法编码、消息通道和提示策略，并配置算法运行命令与状态码协议。

配置文件不保存 Java 类名。业务实现、配置和算法编码必须保持一一对应；滚动发布期间不得修改仍有等待任务的
映射关系。
