# 统一 Trace ID 与日志排查

## 协议及边界

- 请求头、响应头：`X-Trace-Id`；日志上下文键：`traceId`。
- 编号为 32 位小写十六进制字符串；仅用于排查，不承担认证、幂等或业务主键职责。
- Gateway 为每个外部请求生成新编号，覆盖客户端传入值。通过请求头、exchange 属性及 Reactor Context 传递。
- Servlet 服务接受合法编号，缺失或非法时重新生成。入口过滤器覆盖 REQUEST、ASYNC、ERROR 分派。
- Feign 自动覆盖旧请求头并透传当前编号，无 Servlet 请求对象时仍生效。无上下文的独立出站调用生成新编号。
- Trace ID 不依赖租户上下文，不修改工作流中心数据源规则。

## 自动装配与日志

`common-core` 自动配置仅在 Servlet 应用中注册 `TraceIdFilter`，认证及 Job 服务不必额外引入日志模块。Gateway 单独注册响应式 WebFilter，不在响应式请求生命周期中长期占用 MDC。

普通服务日志通过 `%X{traceId:-}` 自动输出编号。网关用 exchange 中的编号显式记录响应提交、取消和异常日志；响应提交耗时是提交响应头之前的耗时，不代表流式响应的完整传输时间。启动及没有请求上下文的基础设施日志编号为空属于正常现象。网关其他新增日志应从 exchange 或 Reactor Context 读取编号，不能假定 MDC 在线程切换后仍然有效。

## 异步及消息

公共 IO/CPU、文件线程池在提交任务时捕获编号，执行后恢复执行线程原值；算法启动、集成拉取、本地消息 Spring 线程池使用相同任务包装。认证日志与操作日志的 `@Async` 显式使用公共 IO 池。

同一逻辑消息的所有投递目标复用编号，信封和消息发件箱均持久化编号，消费和重发期间绑定消息编号并恢复原上下文。历史消息没有合法编号时为本次执行生成新编号；历史发件箱重发在缺少原编号时使用当前重发请求编号。

Job 每次任务执行、公共周期线程每轮执行都建立新编号；Job 的超时执行线程通过任务包装沿用该编号，任务日志文件也输出编号。

新增任务或专用线程池时需要显式接入：

```java
try (TraceContext.Scope ignored = TraceContext.open(TraceContext.generate())) {
    // 在任务入口建立独立链路。
    executor.execute(TraceContext.wrap(this::executeBusiness));
}
```

Spring `ThreadPoolTaskExecutor` 使用 `setTaskDecorator(TraceContext::wrap)`。没有经过适配的线程池、默认 `ForkJoinPool` 和业务自建线程不会自动透传；不要使用 `InheritableThreadLocal` 代替提交时捕获。

## 工作流与接口集成

工作流提交保存服务端当前链路编号，不采用请求体指定的编号。申请结束事件持久化该编号，首次回调和失败重试沿用同一编号；历史事件缺少编号时从申请记录读取。流程回调日志同时包含 `applicationId` 和 `eventId`，可检索完整申请生命周期。独立 Job 和周期任务每次执行仍建立新链路。

接口集成访问记录沿用当前链路编号，缺失时生成；同一链路可以对应多条日志记录，记录主键仍负责区分单次调用。

## 前端和跨域

公共请求封装从响应头读取合法编号，错误对象使用 `RequestError.traceId` 保存，并在错误提示中显示请求编号。未收到 HTTP 响应的网络错误没有服务端编号。

网关在跨域响应中追加 `Access-Control-Expose-Headers: X-Trace-Id`，保留其他已暴露字段；现有 CORS 来源、方法和认证规则不变。

## 部署及验证

无需新增 Nacos 配置或部署监控组件。`sys_message_outbox` 需要新增 `trace_id` 列；新环境使用更新后的公共消息 DDL，已有环境执行对应 ALTER 后再发布消息模块和工作流服务。集中检索要求所有相关服务都发布新版本。

1. 发起正常请求，检查响应头 `X-Trace-Id`，搜索网关及业务服务日志中的同一编号。
2. 发起涉及 Feign 的请求，确认下游日志编号一致。
3. 验证 401、404、500 响应仍返回编号；跨域前端能够读取。
4. 并发发起请求，检查编号不串；异步执行日志沿用发起请求编号。
5. 发起工作流后执行审批，确认独立请求使用独立编号；回调日志包含申请和事件编号。

Linux 日志检索示例：

```bash
rg --fixed-strings '实际请求编号' deploy/runtime -g '*.log'
docker compose -f deploy/compose.yml logs gateway mps workflow | rg --fixed-strings '实际请求编号'
```

Windows 日志检索示例：

```powershell
Get-ChildItem logs -Recurse -Filter *.log | Select-String -SimpleMatch '实际请求编号'
```

Trace ID 只能串联已记录的日志，不会自动生成调用拓扑或记录所有方法耗时。日志不输出表单正文、令牌或凭据。
