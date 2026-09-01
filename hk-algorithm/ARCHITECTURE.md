# 算法执行模块

## 设计边界

算法模块负责执行日志、队列调度、进程生命周期、输入输出归档和统一消息协议。
业务模块只通过一个 `AlgorithmBusinessExtension` 提供输入物化和输出解析逻辑。

公共运行时统一处理工作目录、JSON/文件输入、ZIP 归档、命令模板、进程启动、消息发布和清理，
不要求每个业务重复实现 File、Message、Process 等处理器。

## 核心组件

```text
AlgorithmExecutionCoordinator
  ├── IAlgorithmExecutionService          状态迁移和执行日志
  ├── AlgorithmRuntime                    文件、归档和进程运行时
  ├── AlgorithmBusinessExtensionRegistry  业务扩展查找
  └── AlgorithmMessageService             生命周期消息和结果通知

AlgorithmBusinessExtension                业务输入物化和输出解析
```

`AlgorithmExecutionCoordinator` 保留分布式调度、Redis 槽位、节点租约和进程终止等必要复杂度。
这些能力不暴露给业务扩展。

## 执行流程

```text
提交
  -> 透传调用方输入
  -> 创建执行日志 CREATED
  -> MessageService 发布 SUBMITTED

输入组装
  -> 消费者 CAS 进入 ASSEMBLING
  -> AlgorithmRuntime 下载文件暂存（FILE 输入）
  -> BusinessExtension.prepareInput
  -> Runtime 上传 input.zip
  -> QUEUED

进程执行
  -> Coordinator 领取 QUEUED 并占领 Redis 槽位
  -> Runtime 下载 input.zip
  -> Runtime 根据配置模板构建并启动进程
  -> 状态监控、租约续期、超时和终止

结果收口
  -> Runtime 上传 handoff.zip
  -> 释放 Redis 槽位
  -> MessageService 发布 COMPLETED

业务结果
  -> Runtime 下载 handoff.zip
  -> BusinessExtension.parseOutput
  -> Runtime 上传 execution.zip
  -> 写入 SUCCESS、FAILED、TIMEOUT、CANCELLED 或 ABNORMAL
```

## 业务扩展

新增业务只需实现一个扩展类：

```java
public interface AlgorithmBusinessExtension {
    AlgorithmBusinessType getBusinessType();

    void prepareInput(AlgorithmExecutionContext context) throws Exception;

    AlgorithmParseResult parseOutput(AlgorithmExecutionContext context) throws Exception;
}
```

JSON 和 FILE 是输入来源，不是两个业务策略。扩展通过 `context.getInputType()` 区分输入来源，
公共运行时负责文件下载、暂存和目录安全检查。算法模块不再执行 DTO 绑定、Bean Validation 或二次校验，
业务扩展自行决定是否需要业务级校验。

算法编码、超时时间、消息通道和存储类型来自执行配置；输入和输出目录由业务扩展实现，状态文件中的 `statusCode` 直接按标准结果编码解析，
只有真正不同的业务协议才需要在
扩展中增加逻辑。

现有配置表继续保留 `input_type` 以兼容历史数据；运行时不再按它注册业务处理器，
它只用于选择 JSON/FILE 物化路径。后续可将相同业务的 JSON/FILE 配置合并为一条算法定义记录。

## 文件和命令

工作目录固定为：

```text
{algorithmRoot}/{executionId}/input
{algorithmRoot}/{executionId}/output
{algorithmRoot}/{executionId}/status.json
{algorithmRoot}/{executionId}/run.log
```

`algorithmRoot` 从 `algorithm_execution_config.algorithm_root` 读取，不再通过应用配置固定。
每个 `AlgorithmBusinessExtension` 必须实现 `resolveInputDirectory` 和 `resolveOutputDirectory`。
运行时使用 `algorithmCode` 定位算法文件，并将业务扩展返回的输入、输出目录作为命令参数传入。

归档路径固定为：

```text
algorithm/{businessType}/{executionId}/input.zip
algorithm/{businessType}/{executionId}/handoff.zip
algorithm/{businessType}/{executionId}/execution.zip
```

算法文件必须位于 `algorithmRoot` 目录内。Windows 下当 `algorithmCode` 未携带扩展名时，
运行时会自动尝试同名 `.exe` 文件。

## 状态和幂等

状态机仍保留：

```text
CREATED -> ASSEMBLING -> QUEUED -> RUNNING -> FINALIZING
FINALIZING -> RESULT_PENDING -> RESULT_PROCESSING -> 终态
RUNNING -> TERMINATING -> FINALIZING
```

状态 CAS 保证重复消息、并发监控和跨节点终止只产生一次有效收口。`RESULT_PENDING` 用于释放算法
运行槽位后异步处理业务输出，避免业务解析阻塞算法进程容量。

## 扩展约束

业务扩展不得直接访问 Redis、线程池、消息底层实现或拼装归档路径。需要容器执行、特殊归档格式
或额外通知时，新增可选的运行时策略，并保持默认运行时不变。
