# 工作流提交校验与回调边界（2026-09-24）

## 当前调用链

```text
业务服务 WorkflowIntegrationService
  -> 本地 WorkflowSubmissionValidator（* 和 businessType，按 order、Bean 名排序）
  -> Feign 提交中心服务
中心服务：申请、冻结表单/流程版本、Flowable 实例、Outbox 同事务落库
中心服务：任务权限/节点动作/申请版本等通用校验 -> 审批事务 -> Outbox
Outbox 投递器 -> Nacos 服务发现 + Feign -> 业务服务 WorkflowIntegrationService.handleCallback
  -> 本地 WorkflowCallback（businessType + eventType）
```

工作流服务不引入业务模块，不同步调用业务服务执行审批前个性化校验。旧版流程模型包含
`businessApprovalValidation` 时仍可读取，但该属性不再影响审批；设计器重新保存草稿时会移除该属性，
新生成的 BPMN 不写入该扩展属性。若要阻止审批动作，只能使用中心可执行的通用或声明式规则，
不能把只在业务服务中的 Bean 解释为中心本地校验器。

## 注册与路由

- 业务方通过 Spring Bean 实现 `WorkflowSubmissionValidator` 和 `WorkflowCallback`；构建的本地注册表不可变。
- `wf_business_definition.extension_service` 是一个业务类型对应的稳定服务归属，多个事件回调 Bean 在该服务本地分发。
- 提交时将服务归属冻结到 `wf_application.extension_service`；之后创建的审批 Outbox 一律使用该申请快照，
  已产生的 `wf_event_outbox.target_service` 也保持不变。更改当前业务类型归属不迁移历史申请或事件。
- 业务类型管理仍配置服务名；表单设计器也使用该字段作为枚举与数据源前缀，不能直接删除或改义。
- 首期不新增注册表、心跳或跨服务广播。Nacos 负责服务实例发现，Feign 负责事件投递，
  不能仅凭“内部调用”标识推断调用方身份。将来若增加启动能力上报，必须验证可信调用方、
  拒绝服务归属冲突，并保证同一服务滚动部署期间的能力兼容。

## 回调语义

- Outbox 只保证事务后至少一次投递，不保证网络超时下业务处理恰好一次。业务回调按 `eventId` 幂等；
  同一事件注册多个 Bean 时，每个 Bean 都应独立处理重复投递。
- 目前没有本地处理器的事件被视为无需业务处理并确认成功。需要“必须处理”的事件时，
  应先增加显式能力声明和发布校验，不能让处理器缺失被静默当成业务成功。
- 回调成功与否不回滚已提交的审批事务；投递失败由 Outbox 按现有策略重试。

## 发布与兼容

部署时先更新工作流中心，使其停止调用远程审批校验；确认所有中心实例完成滚动后，
再移除业务侧的旧审批校验端点。业务侧事件投递接口在两阶段都保持可用；
新版本统一使用 `/internal/workflow/callback` 路径。旧的
`/internal/workflow/extensions/validate-approval` 不再提供。检查活跃流程的历史节点配置，
向使用方说明原审批前个性化校验不再执行；该行为变化需要业务验收。
