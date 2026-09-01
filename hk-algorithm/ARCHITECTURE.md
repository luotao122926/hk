# 算法执行模块

## 设计目标

算法模块使用固定流水线管理提交、输入文件、文件服务器、进程、结果解析和清理策略。
业务扩展不操作消息、Redis、文件存储实现或进程注册表，只定义当前算法真正存在差异的三个行为：

- 将统一输入来源转换成算法输入文件；
- 组装算法进程命令；
- 解析算法输出并写入具体业务。

## 核心结构

```text
AlgorithmExecutionApplicationService
  -> 创建执行日志并发布 SUBMITTED

AlgorithmMessageConsumer
  -> AlgorithmExecutionPipeline
       +-- AlgorithmInputMaterializerRegistry
       |    +-- JsonAlgorithmInputMaterializer
       |    +-- FileAlgorithmInputMaterializer
       +-- AlgorithmWorkspaceManager
       +-- AlgorithmStorageService
       +-- AlgorithmBusinessExtensionRegistry
       +-- AlgorithmProcessExecutor
       +-- AlgorithmCleanupService

AlgorithmExecutionCoordinator
  -> 任务领取、Redis槽位、租约、终止和结果交接
```

`AlgorithmExecutionPipeline` 是模板方法入口，统一控制每个阶段的顺序。
输入物化、业务算法和本地清理使用策略模式，注册中心负责根据类型进行分发。

## 执行流程

```text
1. 前端上传文件，或者内部提交 JsonNode
2. 创建执行日志并发布 SUBMITTED 消息
3. InputMaterializer 准备输入来源
4. BusinessExtension.prepareInput 生成算法输入文件
5. StorageService 上传 input.zip
6. Coordinator 领取任务并占用执行槽位
7. StorageService 下载 input.zip
8. BusinessExtension.buildCommand 组装命令
9. ProcessExecutor 启动算法进程
10. 状态监控读取 status.json
11. StorageService 上传 handoff.zip 进行跨节点交接
12. BusinessExtension.parseOutput 解析业务结果
13. 按 `result_upload_enabled` 配置决定是否上传 result.zip
14. CleanupService 按配置清理本地结果文件
15. 写入最终状态并发送结果通知
```

`handoff.zip` 是分布式节点之间的内部结果交接文件，不是对外最终结果。
最终下载接口只使用解析完成后上传的 `result.zip`。

`result_upload_enabled` 只控制最终结果归档 `result.zip` 是否上传到文件服务器。关闭该配置时，结果仍会解析并正常完成执行，但不会生成 `archive_file_key`，下载接口会提示没有结果归档；输入归档 `input.zip` 和交接归档 `handoff.zip` 仍按流水线要求执行。

## 工作空间

本地工作空间由 `AlgorithmWorkspaceManager` 统一创建：

```text
{algorithmRoot}/{executionId}/input
{algorithmRoot}/{executionId}/output
{algorithmRoot}/{executionId}/status.json
{algorithmRoot}/{executionId}/run.log
```

业务扩展不得自行拼接根目录。需要特殊文件名称时，只在 `prepareInput`、`buildCommand`
或 `parseOutput` 中使用工作空间提供的目录。

## 业务扩展

新增算法业务只需实现：

```java
public interface AlgorithmBusinessExtension {
    AlgorithmBusinessType getBusinessType();

    void prepareInput(AlgorithmExecutionContext context) throws Exception;

    AlgorithmProcessSpec buildCommand(AlgorithmExecutionContext context);

    AlgorithmParseResult parseOutput(AlgorithmExecutionContext context) throws Exception;
}
```

文件与 JSON 输入不需要分别创建业务扩展。业务扩展可以通过 `context.getInputType()` 判断来源；
文件输入通过 `context.getInputFile()` 读取，JSON 输入通过 `context.getBusinessData()` 读取。

## 文件路径

文件服务器路径固定为：

```text
algorithm/staging/{businessType}/{executionId}/{originalName}
algorithm/{businessType}/{executionId}/input.zip
algorithm/{businessType}/{executionId}/handoff.zip
algorithm/{businessType}/{executionId}/result.zip
```

原始上传文件在输入归档上传成功后删除。`input.zip` 和 `handoff.zip` 在结果解析及可选结果上传处理完成后删除。

## 本地清理策略

配置字段 `local_file_policy` 支持：

| 策略 | 成功后 | 失败后 |
|---|---|---|
| `DELETE` | 删除 | 删除 |
| `KEEP` | 保留 | 保留 |
| `KEEP_ON_FAILURE` | 删除 | 保留 |

临时 ZIP 文件无论成功或失败都会删除，不受该策略影响。

## 状态与幂等

```text
CREATED -> ASSEMBLING -> QUEUED -> RUNNING -> FINALIZING
FINALIZING -> RESULT_PENDING -> RESULT_PROCESSING -> 终态
RUNNING -> TERMINATING -> FINALIZING
```

状态 CAS、消息幂等标识、Redis执行槽位和节点租约继续负责重复消息、并发领取、超时及节点故障恢复。
