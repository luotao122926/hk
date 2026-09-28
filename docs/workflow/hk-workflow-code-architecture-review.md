# hk-workflow 服务代码架构评审：精简空间

> 对象：`C:\project\hk\hk-workflow`（**166 个 Java 文件 / 12428 行**，另有 9 个 Mapper XML）
> 方法：按引用关系逐个核实，不凭命名推测。所有"死代码"结论均有引用计数为证。
> 结论：架构分层基本正确，**但有一处死代码孤岛（可删 21 个类）、一处可达性问题、一处越权读路径，以及若干结构重复**。全部优化都不触及任何流程能力。

## 汇总

| 编号 | 类型 | 一句话 | 预计影响 |
|---|---|---|---|
| **D-1** | **死代码** | 5 个只读 CRUD 栈（Controller+Service+Impl）只被自己引用，无任何消费方 | **−21 个类** |
| **P-1** | **可达性缺陷** | 5 个 codegen Controller 映射 `/workflow/xxx`，经网关 `StripPrefix=1` 后变 `/xxx` → **404** | 5 个接口不可用 |
| **P-2** | **越权读路径** | 上述只读接口**无归属校验**（`/workflow/application-data/{id}` 可读任意申请），修好 P-1 就变成漏洞 | 安全 |
| **P-3** | 权限缺口 | `PUT /outbox/{id}/retry` 无管理员判定，任意登录用户可重投死信 | 安全 |
| S-1 | 结构重复 | 两套 Controller 目录（`interfaces/controller` + `controller`），11 个控制器覆盖 6 件事 | −4 个类 |
| S-2 | 结构重复 | 同一种数据有 **2~3 套 VO**（codegen VO / DetailVO / ListItemVO） | −2~3 个类 |
| S-3 | 结构重复 | 申请读路径散在 4 个类（CRUD Service + Query + List + Detail） | −2~3 个类 |
| S-4 | 层次污染 | `domain/dto`、`domain/vo` 放传输模型（属接口层） | 目录统一 |
| S-5 | 异常类过多 | 5 个异常类（2 个在 core、3 个 `Duplicate*Exception`） | −3 个类 |
| B-1 | 超大文件 | `WorkflowFormSchemaValidator` **996 行**（元数据+规范化+校验三职责） | 拆为 3 个 |
| B-2 | 超大文件 | `WorkflowProcessModelValidator` 443 行（校验+图遍历混装） | 抽 1 个 |
| B-3 | 超大文件 | `WorkflowNotificationPublisher` 249 行（编排+收件人解析混装） | 抽 1 个 |
| X-1 | 文档不一致 | 结构文档列出的类多数**未实现或被合并**（实现更精简，但文档需同步） | 防返工 |

---

## 一、D-1（最大精简点）5 个只读 CRUD 栈是死代码孤岛

### 引用证据（逐个 grep 核实）

| 服务栈 | 引用它的文件 | 结论 |
|---|---|---|
| `IWorkflowFormVersionService` | `WorkflowFormVersionController`、自身接口、`WorkflowFormVersionServiceImpl` | **闭环孤岛** |
| `IWorkflowProcessVersionService` | `WorkflowProcessVersionController`、自身、`...Impl` | **闭环孤岛** |
| `IWorkflowApplicationService` | `WorkflowApplicationDataController`、自身、`...Impl` | **闭环孤岛** |
| `IWorkflowOperationLogService` | `WorkflowOperationLogController`、自身、`...Impl` | **闭环孤岛** |
| `IWorkflowEventOutboxService` | `WorkflowEventOutboxController`、自身、`...Impl` | **闭环孤岛** |

也就是说：**真正的读路径根本没走这些 Service**。编排层直接用 Mapper：

- `WorkflowApplicationDetailService` → `WorkflowOperationLogMapper` + `WorkflowOperationLogConvert`
- `WorkflowApplicationListService` → `WorkflowApplicationMapper` + `WorkflowApplicationConvert`
- `WorkflowOutboxAdminService` → `WorkflowEventOutboxMapper` + `WorkflowEventOutboxConvert`
- `WorkflowDesignPackagePublishService` → `WorkflowBusinessTypeMapper`（**并未依赖 `IWorkflowBusinessTypeService`**，与结构文档 §8 的描述不符）

### 可删除清单

**每栈的 Controller + Service 接口 + ServiceImpl（5×3 = 15 个类）**：
```text
WorkflowFormVersionController + IWorkflowFormVersionService + WorkflowFormVersionServiceImpl
WorkflowProcessVersionController + IWorkflowProcessVersionService + WorkflowProcessVersionServiceImpl
WorkflowApplicationDataController + IWorkflowApplicationService + WorkflowApplicationServiceImpl
WorkflowOperationLogController + IWorkflowOperationLogService + WorkflowOperationLogServiceImpl
WorkflowEventOutboxController + IWorkflowEventOutboxService + WorkflowEventOutboxServiceImpl
```

**连带确认已死的 DTO/VO/Convert（6 个类）**——按引用计数：

| 类 | 除死栈外的引用方 | 处置 |
|---|---|---|
| `domain/vo/WorkflowFormVersionVO` | 仅 `WorkflowFormVersionMapper.xml` 的 VOResult | **删**（编排用 `FormVersionDetailVO`） |
| `convert/WorkflowFormVersionConvert` | 无 | **删** |
| `domain/vo/WorkflowProcessVersionVO` | 仅 XML VOResult | **删** |
| `convert/WorkflowProcessVersionConvert` | 无 | **删** |
| `domain/vo/WorkflowApplicationVO` | 仅 XML VOResult | **删**（编排用 `ListItemVO`/`DetailVO`） |
| `domain/dto/WorkflowOperationLogDTO` | 无 | **删** |

**必须保留的**（编排层在用，不要误删）：
```text
domain/dto/WorkflowFormVersionDTO        ← WorkflowFormDesignController 复用
domain/dto/WorkflowProcessVersionDTO      ← WorkflowProcessDesignController 复用
domain/dto/WorkflowApplicationDTO         ← WorkflowApplicationController / ListService 复用
domain/vo/WorkflowOperationLogVO          ← WorkflowApplicationDetailService 复用
convert/WorkflowOperationLogConvert       ← WorkflowApplicationDetailService 复用
domain/dto|vo/WorkflowEventOutbox*        ← WorkflowOutboxAdminService 复用
convert/WorkflowApplicationConvert        ← WorkflowApplicationListService 复用
convert/WorkflowEventOutboxConvert        ← WorkflowOutboxAdminService 复用
IWorkflowBusinessTypeService 全栈          ← 业务类型管理页在用
```

**Mapper 与本表 XML 必须保留**（`WorkflowApplicationMapper.selectByRequestId`、`WorkflowOperationLogMapper` 等被编排层使用），但可删掉仅供死栈使用的 SQL：
```text
selectWorkflowFormVersionList / selectWorkflowProcessVersionList
WorkflowFormVersionVOResult / WorkflowProcessVersionVOResult / WorkflowApplicationVOResult
```
（已确认 `selectWorkflowFormVersionList`、`selectWorkflowProcessVersionList` 只被对应 `ServiceImpl` 调用。）

**合计：−21 个 Java 类（166 → 145）+ 3 段 XML 瘦身**，功能零损失——因为这套代码本来就没有调用方。

> 若出于"统一 CRUD 规范"要保留 codegen 骨架，则至少必须先把 P-1、P-2 修掉，否则保留的是一批**不可达且无归属校验**的接口。

---

## 二、P-1（可达性缺陷）5 个 codegen Controller 经网关 404

**实测映射**：

| Controller | `@RequestMapping` | 经网关是否可达 |
|---|---|---|
| `WorkflowBusinessTypeController` | `/business-type` | ✅ |
| `WorkflowFormVersionController` | `/workflow/form-version` | ❌ |
| `WorkflowProcessVersionController` | `/workflow/process-version` | ❌ |
| `WorkflowApplicationDataController` | `/workflow/application-data` | ❌ |
| `WorkflowEventOutboxController` | `/workflow/event-outbox` | ❌ |
| `WorkflowOperationLogController` | `/workflow/operation-log` | ❌ |
| `interfaces` 下 5 个编排 Controller | `/form`、`/process-design`、`/application`、`/task`、`/outbox` | ✅ |

**推导**（已核对网关与代理配置）：
```text
浏览器  /hk/api/workflow/form-version/list
  开发：vite rewrite 去掉 /hk/api      ┐
  生产：nginx proxy_pass ...:9999/ 去掉 /hk/api/ ┘
  ⇒ 网关收到 /workflow/form-version/list
  ⇒ 命中 Path=/workflow/** + StripPrefix=1
  ⇒ 服务收到 /form-version/list
  ⇒ 而控制器映射在 /workflow/form-version → 404
```
（网关的 `hk-api-workflow` 路由用 `StripPrefix=2` 本可命中，但它要求请求以 `/hk/api/...` 到达网关——而 `/hk/api` 已被 nginx/vite 剥离，该路由实际不可达。）

**修法**：把 5 个路径改为服务根相对（去掉 `/workflow` 前缀），与 `WorkflowBusinessTypeController` 和 5 个编排 Controller 保持一致：
```text
/form-version  /process-version  /application-data  /event-outbox  /operation-log
```
**验收**：`grep '@RequestMapping' **/*Controller.java` 的结果全部不以 `/workflow` 开头。

**注意**：修好 P-1 会立刻把 P-2 从"潜伏"变成"可利用"，两件事必须同时处理。若采纳 D-1 删除这些 Controller，则 P-1、P-2 一并消失——**这是推荐路径**。

---

## 三、P-2（越权读路径）只读 Controller 缺归属校验

**对比证据**：

| 接口 | 归属校验 |
|---|---|
| `GET /application/my/list`（编排） | ✅ `SecurityUtils.getUserId()` |
| `GET /application/{id}/detail`（编排） | ✅ `detailService.detail(id, userId, SecurityUtils.isAdmin())` |
| `GET /workflow/application-data/list`（codegen） | ❌ `service.selectList(query)` —— **全量申请，无申请人过滤** |
| `GET /workflow/application-data/{id}`（codegen） | ❌ `service.selectDetail(id)` —— **可读任意申请** |
| `GET /workflow/operation-log/list|{id}`（codegen） | ❌ 操作日志含审批意见与字段变更，**无归属校验** |
| `GET /workflow/event-outbox/list`（codegen） | ❌ 投递审计，**无归属校验** |

**处置**：随 D-1 一并删除。若确需"跨申请的操作日志查询"能力（例如运维排查），则**必须**新建一个带管理员判定的编排接口（如 `GET /admin/operation-log/list` + 管理员校验），而不是复用无范围过滤的 CRUD 查询。

---

## 四、P-3 死信重投缺管理员判定

**现状**：`WorkflowOutboxAdminController`
```java
@RequestMapping("/outbox")          // 结构文档写的是 /admin/outbox
@PutMapping("/{id}/retry")          // 任意登录用户可重投死信事件
public AjaxResult<Object> retry(@PathVariable Long id) { ... }
```
同类读接口 `WorkflowApplicationController` 会传 `SecurityUtils.isAdmin()`，这里没有任何管理员判定。

**修法**：
1. 路径改为 `/admin/outbox`（与结构文档一致，且便于在权限资源里独立授权）；
2. `WorkflowOutboxAdminService.retry` 入口判定 `SecurityUtils.isAdmin()`（或走独立权限码），并在 `sql/workflow/04_hk_workflow_permissions.sql` 里为"重投"按钮登记 `sys_btn`。

---

## 五、结构重复

### S-1 两套 Controller 目录
`interfaces/controller`（5 个编排）+ `controller`（6 个 codegen）共 11 个控制器，覆盖表单、流程、申请、任务、发件箱、日志、业务类型 7 件事。采纳 D-1 后剩 6 个（编排 5 + 业务类型 1），**恰好一个聚合一个控制器**，两套目录的困惑也随之消失（业务类型单独放在 codegen 目录即可，因为它就是标准 CRUD）。

### S-2 同一种数据 2~3 套 VO
```text
表单版本：domain/vo/WorkflowFormVersionVO(68)   +  interfaces/vo/FormVersionDetailVO(23)
流程版本：domain/vo/WorkflowProcessVersionVO(78) +  interfaces/vo/ProcessVersionDetailVO(25)
申请：    domain/vo/WorkflowApplicationVO(153)   +  WorkflowApplicationListItemVO(22)
                                                 +  WorkflowApplicationDetailVO(45)
```
**建议**：一个聚合只保留一套 VO —— 列表用 `ListItemVO`，详情用 `DetailVO`；codegen 的 `*VO` 只在"标准 CRUD 页面"存在（业务类型）。采纳 D-1 后 `WorkflowFormVersionVO`/`WorkflowProcessVersionVO`/`WorkflowApplicationVO` 自动消失，天然解决。

### S-3 申请读路径散在 4 个类
```text
IWorkflowApplicationService(33)        ← 死（D-1）
WorkflowApplicationQueryService(41)     ← 只有一个方法 requireCommittedResult（事务提交后回读）
WorkflowApplicationListService(63)      ← 我的申请列表
WorkflowApplicationDetailService(168)   ← 详情聚合
```
**建议**：删除死栈后，把 `QueryService` 的 `requireCommittedResult` 并入 `WorkflowSubmissionTransaction`（它才是调用方），或把 `Query + List` 合并为一个 `WorkflowApplicationQueryService`。→ 申请读路径从 4 个类收敛到 2 个（查询 + 详情聚合）。

### S-4 `domain/dto`、`domain/vo` 属层次污染
DTO/VO 是传输模型，放在领域层会让 `domain` 依赖 Web 契约（当前它们只依赖 JDK，尚无实际违规，但方向不对）。**建议**：并入 `interfaces/dto`、`interfaces/vo`，或把 codegen 生成物的 DTO/VO 也统一放接口层（需与 codegen Skill 确认包路径可参数化，同结构文档 O-8）。

### S-5 异常类过多
```text
core/error/WorkflowValidationException(36)
core/error/WorkflowRemoteException(28)
application/support/DuplicateRequestIdException(18)
application/support/DuplicateActionIdException(19)
application/support/DuplicateSubmissionRoundException(19)
```
**建议**：收敛为 `WorkflowException(WorkflowErrorCode code, String message, List<WorkflowValidationError> fieldErrors)` 一个（`WorkflowValidationException` 可保留为字段级错误的语法糖，或一并合并）。→ −3 个类，`WorkflowExceptionHandler` 只需一个分支。

---

## 六、超大文件（可读性）

### B-1 `WorkflowFormSchemaValidator` 996 行 ★
一个类干三件事：
1. **元数据表**：`DATA_TYPES`、`COMPONENTS`、`PARAM_SOURCES`、`PARAM_FIELDS`、`CONTEXT_FIELDS`、`RULE_TYPES`、`CONDITION_OPERATORS`、`FIELD_PATTERN`；
2. **规范化**：`normalizeSchema` / `normalizeField` / `normalizeDataSource` / `normalizeApiParams` / `normalizeArrayDataSource` / `validateFieldProps`；
3. **校验**：`validateSchema` / `validateData(×2)` / `validateRules` / `validateCondition` / `validateApiPath`。

**建议拆为 3 个类**：
```text
domain/form/WorkflowFormMetadata.java            ← 元数据表（唯一来源）
domain/form/WorkflowFormSchemaNormalizer.java    ← 规范化
domain/form/WorkflowFormSchemaValidator.java     ← 校验（保留现名，行数降到 ~300）
```
**额外收益**：`WorkflowFormMetadata` 正好可以同时驱动 `GET /form/render-capabilities`，让**前端字段组件注册表与后端元数据同源**——现在 `COMPONENTS` 在后端常量、字段组件在前端 TS 里各写一份，必然漂移（结构文档 §13.2 列了 8 个字段组件）。

### B-2 `WorkflowProcessModelValidator` 443 行
校验与图遍历（`validateGraph` / `traverse`）混装。**建议**抽出 `WorkflowProcessGraphValidator`（图可达性/环路/孤立节点），主类只做节点与策略校验。

### B-3 `WorkflowNotificationPublisher` 249 行
混了"通知编排"（`publish` / 通道选择 / `toCommand` / `toTarget`）与"**收件人解析**"（`resolveRecipientProfiles` 查组织、`resolveExternalReceivers` 按通道解析）。**建议**抽出 `WorkflowNotificationRecipientResolver`，Publisher 只保留编排与失败日志。

---

## 七、X-1 文档与实现不一致（避免按文档再拆一遍）

结构文档 `hk-workflow-module-and-code-structure.md` 列出了若干**实际未实现或被合并**的类，实现比文档更简洁——这是好事，但文档需同步，否则后来者会照文档再拆：

| 文档所列 | 实际情况 |
|---|---|
| `infrastructure/notification/LocalWorkflowNotificationChannel`、`MessageWorkflowNotificationChannel`、`WorkflowNotificationRouter` | **未实现**，合并为一个 `application/notification/WorkflowNotificationPublisher` |
| `domain/assignee/SameDepartmentUsersRule`、`DepartmentLeaderRule`、`DirectManagerRule`、`MultiLevelManagerRule`、`StarterSelectedRule`、`FormFieldUsersRule`（6 个规则类） | **未实现**，合并为一个 `CoreApprovalAssigneeRule`(240)（按 `ApprovalRuleCode` + 参数查组织目录） |
| `registry/WorkflowHandlerKey` | 实际名为 `WorkflowCallbackKey` |
| `WorkflowFormVersionController` 等 5 个只读 CRUD 栈 | 结构与文档一致，但**无消费方且不可达**（D-1/P-1） |
| `WorkflowDesignPackagePublishService` "依赖 `IWorkflowBusinessTypeService`" | 实际直接用 `WorkflowBusinessTypeMapper` |
| 文档 §10.1 的 `FlowableEngineAdapter` + 四个细分 Adapter | 实际为 `FlowableEngineAdapter` + `FlowableTaskAdapter` + `FlowableQueryAdapter`（已按上轮建议合并，文档未同步） |
| `WorkflowApplicationIndex` 全链 | **正确地未生成** ✓（符合"一并延期"要求） |

另：`WorkflowCcTaskDelegate`(67，Flowable Delegate) 与 `WorkflowTaskAssignmentListener`(38，Flowable Listener) 两种引擎扩展机制并存，建议统一其一（`WorkflowCcTaskDelegate` 名字也容易与"任务分配"混淆）。

---

## 八、建议不要动

1. **`hk-workflow-core` 不依赖 Spring / MyBatis-Plus / Flowable**（`pom.xml` 22 行）：这是最有价值的约束。
2. **6 个 19 行的 MapStruct `*Convert` 接口**：MapStruct 需要具体的 `(Entity, DTO, VO)` 接口才能生成实现，这是必要成本，不是样板冗余（D-1 后自然少 2~3 个）。
3. **`WorkflowSubmissionTransaction`(266) / `WorkflowActionExecutor`(284)**：单职责清晰、事务边界明确，不必拆。
4. **Mapper + XML 的双 resultMap（`*Result` 与 `*VOResult`）约定**：它是项目 codegen 规范的一部分，D-1 后死掉的部分自然消失。
5. **`FlowableTaskAdapter` / `FlowableQueryAdapter` 保持独立**：退回与联表分页是真实复杂度所在。

---

## 九、建议顺序与预期结果

| 顺序 | 动作 | 结果 |
|---|---|---|
| 1 | **删除 D-1 的 5 个只读 CRUD 栈**（同时消除 P-1、P-2） | −21 类；5 个不可达接口与 3 个越权读路径一并消失 |
| 2 | 修 **P-3**（`/admin/outbox` + 管理员判定 + 按钮权限） | 关闭死信重投缺口 |
| 3 | 收敛 **S-5** 异常（1 个 `WorkflowException` + 错误码） | −3 类，Advice 单分支 |
| 4 | 合并 **S-3** 申请读路径（删除死栈后 Query→ Transaction 或 List 合一） | −1~2 类，读路径从 4 → 2 |
| 5 | 拆 **B-1** `WorkflowFormSchemaValidator`（996 行）+ 抽出表单元数据 | 3 个类，且前端组件注册表可同源 |
| 6 | 拆 **B-2 / B-3** | −2 个超大类 |
| 7 | 同步 **X-1** 文档，并决定 **S-4** 的 DTO/VO 落位 | 防返工 |

**预期**：Java 文件 **166 → 约 138**（−17%），且仓库内不再有"不可达 + 无归属校验"的接口。所有流程能力（提交、待办、审批、退回/拒绝并退回、状态机、Outbox 与回调、通知、权限）**一项不减**。
