# 算法执行模块

## 核心调用链

```text
页面 / Feign / MQ / 本地调用
  -> AlgorithmExecutionApplicationService
  -> 创建 ASSEMBLING 执行日志
  -> AlgorithmDataAssembler 组装输入数据
  -> 写入 JSON 并由 AlgorithmArtifactService 上传
  -> 将是否提醒和提示类型固化到执行日志
  -> 更新为 QUEUED
  -> DIRECT / MQ_WAKEUP / POLLING 调度策略
  -> 容量槽和待执行任务原子领取
  -> 独立线程启动 Windows / Linux 算法进程
  -> 状态文件监控、续租和超时控制
  -> CAS 进入 FINALIZING
  -> 保存 OUTPUT / STATUS / LOG 制品
  -> 更新为唯一终态 COMPLETED 并释放容量槽
  -> 唤醒同串行组下一条任务
  -> MQ / Feign / Spring 本地事件发送完成事件
  -> AlgorithmResultHandler 读取输出制品并更新第三方业务
  -> 记录业务解析日志
  -> 按执行日志配置调用 System API 写入系统提示消息
```

## 状态文件协议

算法脚本必须以覆盖后原子替换的方式写入 `status.json`，终态状态文件示例：

```json
{
  "schemaVersion": "1.0",
  "executionId": 10001,
  "claimToken": "4e484a43d2084be4a88f9a6e3992a082",
  "sequence": 3,
  "statusCode": "SUCCESS",
  "progress": 100,
  "outputFile": "output.json",
  "outputChecksum": "sha256:0123456789abcdef",
  "message": "执行完成",
  "updatedAt": "2026-07-27T20:00:00+08:00"
}
```

`executionId` 和 `claimToken` 用于隔离旧进程，`sequence` 必须单调递增。Java 执行器不调用
`Process.waitFor()`；状态码进入算法定义的 `terminal-status-codes` 后立即收口。本次任务无论算法成功、
失败、取消、超时或进程异常，执行生命周期都进入 `COMPLETED`，具体结果保存在
`algorithm_result_code`，不会重试本次算法。

## 调度与并发

- `DIRECT`：事务完成后直接尝试领取。
- `MQ_WAKEUP`：消息仅负责唤醒，数据库执行日志仍是任务事实源。
- `POLLING`：定时扫描等待任务。扫描器同时作为 Direct 和 MQ 丢失唤醒时的兜底。
- 同一 `lane_key` 只允许最早且前序已 `COMPLETED` 的任务被领取，前序算法失败不会阻塞后序。
- `algorithm_execution_slot` 限制集群总并发数；任务和槽均使用 `claim_token`、租约及数据库行锁避免多节点重复领取。
- 节点故障后，其他节点只在数据库 CAS 再次确认租约过期后进行异常收口，不会重新执行算法。

## 扩展点

- `AlgorithmDataAssembler`：按算法和业务类型组装输入数据。
- `AlgorithmResultHandler`：解析输出文件并更新第三方业务，业务代码不进入进程执行器。
- `AlgorithmFeignCompletionClient`：按 `callbackCode` 实现 Feign 完成回调。
- `FileStorageRegistry`：按制品记录中的 `storageType` 选择文件存储策略。
- `AlgorithmCompletionSender`：扩展新的完成事件发送方式。
- `RemoteMessageService`：解析完成后写入 System 模块的 `sys_message_outbox`，算法模块不维护提示消息表。

建表脚本位于 `sql/algorithm_execution.sql`。运行前需要配置实际文件存储组件、消息通道、算法脚本路径和
`hk.algorithm.definitions`。

业务通过 MQ 提交时使用 `businessType=ALGORITHM_SUBMIT`、`topic=algorithm-execution-submit`，消息
`payload` 为 `AlgorithmSubmitRequest` JSON。Feign 调用入口为 `POST /inner/algorithm/executions`。

提交请求通过 `notifyEnabled` 控制是否生成系统提示消息，通过 `messagePromptType` 配置提示类型；请求未指定时
使用 `hk.algorithm.notify-enabled` 和 `hk.algorithm.message-prompt-type`。提示类型为 `AUTO` 时，解析成功映射为
`SUCCESS`，解析失败映射为 `ERROR`。
