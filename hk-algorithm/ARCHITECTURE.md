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
       +-- AlgorithmWorkspaceManager
       +-- AlgorithmStorageService
       +-- AlgorithmBusinessExtensionRegistry
       +-- AlgorithmProcessExecutor

AlgorithmExecutionCoordinator
  -> 任务领取、Redis槽位、租约、终止和结果交接
```

`AlgorithmExecutionPipeline` 是模板方法入口，统一控制每个阶段的顺序。
输入文件由提交阶段直接交给业务扩展解析，流水线不再通过通用物化器二次解析。

## 执行流程

```text
1. 前端上传文件，或者内部提交继承 `AlgorithmInputBase` 的业务输入模型
2. 创建执行日志并立即生成算法执行输入文件
3. 按 `upload_enabled` 配置决定是否上传输入目录下的全部文件
4. 仅发送不携带业务数据的 SUBMITTED 消息
5. Coordinator 领取任务并占用执行槽位
6. 直接使用提交阶段生成的本地输入文件
7. BusinessExtension.buildCommand 组装命令
8. ProcessExecutor 启动算法进程
9. 状态监控读取 status.json
10. BusinessExtension.parseOutput 解析本地结果文件
11. 按 `upload_enabled` 配置上传输出目录下的全部结果文件
12. 保留本地输入、输出和临时文件，不自动删除
13. 写入最终状态并发送结果通知
```

最终下载接口使用算法执行节点上传的结果文件；结果解析阶段直接读取本地输出目录，不重复下载远程文件。

`upload_enabled` 控制输入目录和输出目录中的文件是否上传到文件服务器。算法启动阶段始终使用提交阶段生成的本地输入目录，不在启动阶段重复下载。

## 工作空间

本地工作空间由 `AlgorithmWorkspaceManager` 统一创建：

```text
{algorithmRoot}/{executionId}/input
{algorithmRoot}/{executionId}/output
{algorithmRoot}/{executionId}/status.json
{algorithmRoot}/{executionId}/run.log
```

业务扩展不得自行拼接受控根目录。每个业务扩展必须实现 `resolveWorkspace` 并显式提供目录和文件名称；
需要特殊文件名称时，只在 `prepareInput`、`buildCommand` 或 `parseOutput` 中使用工作空间提供的目录。

## 业务扩展

新增算法业务只需实现：

```java
public interface AlgorithmBusinessExtension {
    AlgorithmBusinessType getBusinessType();

    <T> List<Path> prepareInput(AlgorithmExecutionContext<T> context) throws Exception;

    AlgorithmProcessSpec buildCommand(AlgorithmExecutionContext<?> context);

    AlgorithmParseResult parseOutput(AlgorithmExecutionContext<?> context) throws Exception;
}
```

文件与 JSON 输入不需要分别创建业务扩展。业务扩展负责将 `context.getBusinessData()` 转换为一个或多个
算法输入文件并返回文件路径列表，流水线不提前判断输入数据类型。

## 文件路径

文件服务器路径固定为：

```text
algorithm/staging/{businessType}/{executionId}/{originalName}
{uploadRoot}/{businessType}/{executionId}/input/{relativePath}
{uploadRoot}/{businessType}/{executionId}/output/{relativePath}
```

提交文件直接保存在算法本地工作目录。本地输入、输出和临时文件不自动删除。

## 本地清理策略

本地输入、输出和临时文件不因上传状态自动删除，由运维或业务侧统一管理。

## 状态与幂等

```text
CREATED -> ASSEMBLING -> QUEUED -> RUNNING -> FINALIZING
FINALIZING -> RESULT_PENDING -> RESULT_PROCESSING -> 终态
RUNNING -> TERMINATING -> FINALIZING
```

状态 CAS、消息幂等标识、Redis执行槽位和节点租约继续负责重复消息、并发领取、超时及节点故障恢复。
