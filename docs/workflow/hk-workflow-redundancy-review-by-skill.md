# hk-workflow 架构冗余判定（按项目 Skill 约束复核）

> 复核对象：`C:\project\hk\hk-workflow`（166 个 Java 文件 / 12428 行）+ `hk-ui-next/apps/workflow`（8 个页面）
> 判定依据：`.agents/skills/hk-system-db-object-codegen`（含 `references/backend-generation-layout.md`、`backend-validation.md` 等）与 `code-documentation-rules`
> 修正声明：上一版评审 `hk-workflow-code-architecture-review.md` 有 **3 处判断与 Skill 不符**，已在第四节逐条修正。

## 结论

**有冗余，而且能精确定位到两类**：

| 类别 | 性质 | 规模 |
|---|---|---|
| **R-1** | Skill **明文禁止**的「同领域平行薄层 + 完全无调用空壳」 | **−21 个类** |
| **R-2** | Skill 规定「按需生成」却被无条件生成的 DTO/VO/Convert | 含在 R-1 内 |
| R-3 ~ R-7 | Skill 未覆盖的实现层冗余 | −5 ~ −8 个类 + 3 处拆分 |

**同时发现一个比冗余更严重的问题（R-8）**：`hk-workflow` 下**一个 SQL 文件都没有**——Skill 要求的 5 个 SQL 全部缺失，而前端 8 个页面已经建好。这导致的不是"多余"，而是"跑不起来 / 页面无权限资源"。

**Skill 硬性生成的合法产物（不可动）见第五节**，其中 `wf_business_definition` 完整链与 6 个 Mapper XML 均合规，我没有、也不建议改动它们。

---

## 一、判定的 Skill 原文依据

| 编号 | 出处 | 原文 |
|---|---|---|
| **S-A** | `backend-generation-layout.md:5` | 「已有同领域类型可自然承接新增方法时，**直接扩展原类型和对应 XML，不为单个查询或单个接口生成平行薄层**。」 |
| **S-B** | `backend-generation-layout.md:17` | 「不需要的对象不创建；**迁移时完全无调用且不属于远程契约的空壳类型应删除，不为兼容旧设计保留无效层**。」 |
| **S-C** | `backend-generation-layout.md:19-24` | 「只有下列边界至少一项明确不同时，才新增独立 Mapper、Service、Controller 或 Feign 契约：领域职责不同／数据源或持久化对象不同／事务边界不同／对外契约具有独立版本、权限或演进周期。」 |
| **S-D** | `backend-generation-layout.md:9-15` | 完整对象链的括号条件：`dto/XxxDTO.java`（**只有契约需要时生成**）、`vo/XxxVO.java`（**只有存在返回投影或关联展示时生成**）、`convert/XxxConvert.java`（**只有实际转换时生成**） |
| **S-E** | `backend-validation.md:7` | 「已扫描同领域现有 Mapper、Service、Controller、Feign 及 XML；**不存在可合并却另建的重复类、单方法接口或无业务边界的薄层**。」 |
| **S-F** | `backend-validation.md:16` | 「生成页面时，SQL 同时包含 `sys_page`、`sys_btn`、`sys_column`；引入菜单时还要包含 `sys_menu` 和 `sys_system_menu`。」 |
| **S-G** | `backend-generation-layout.md:40` | 「**同时存在页面时**，再生成资源 SQL 并核对前后端字段、按钮和列编码。」 |

---

## 二、R-1（Skill 明文禁止）五组「同领域平行薄层 + 无调用空壳」

### 冗余事实

| 平行薄层（codegen 生成） | 同领域**已存在**的类型（应承接） | 页面 | 调用方 |
|---|---|---|---|
| `IWorkflowFormVersionService` + `Impl` + `WorkflowFormVersionController` | `application/design/WorkflowFormVersionService`、`WorkflowFormVersionMapper` | ❌ 无 | ❌ 无（仅自引用） |
| `IWorkflowProcessVersionService` + `Impl` + `WorkflowProcessVersionController` | `application/design/WorkflowProcessVersionService`、`WorkflowProcessVersionMapper` | ❌ 无 | ❌ 无 |
| `IWorkflowApplicationService` + `Impl` + `WorkflowApplicationDataController` | `application/query/WorkflowApplicationListService`、`WorkflowApplicationDetailService` | ❌ 无 | ❌ 无 |
| `IWorkflowOperationLogService` + `Impl` + `WorkflowOperationLogController` | `application/query/WorkflowApplicationDetailService`（时间线读日志） | ❌ 无 | ❌ 无 |
| **`IWorkflowEventOutboxService` + `Impl` + `WorkflowEventOutboxController`** | **`application/event/WorkflowOutboxAdminService`（同域同对象）** | ❌ 无 | ❌ 无 |

- 「调用方仅自引用」已逐个 grep 确认；
- 「页面不存在」已核对 `apps/workflow` 的 8 个页面：`WorkflowBusinessTypesPage`、`WorkflowFormDesignerPage`、`WorkflowProcessDesignerPage`、`WorkflowStartPage`、`WorkflowMyApplicationsPage`、`WorkflowTaskCenterPage`、`WorkflowOutboxAdminPage`、`WorkflowApplicationDetailPage` —— **没有**表单版本/流程版本/申请数据/操作日志/事件发件箱的列表页；
- 第 5 行最典型：`WorkflowOutboxAdminService` 已存在且被 `WorkflowOutboxAdminPage` 使用，却又为同一领域对象另建了一套 `IWorkflowEventOutboxService` 薄层。

### Skill 判定

| 依据 | 结论 |
|---|---|
| **S-A** | 同领域已有类型可承接，却另建平行薄层 → **违规** |
| **S-B** | 完全无调用、非远程契约 → **应删除** |
| **S-C** | 四个例外（领域职责／数据源对象／事务边界／独立契约）**一个都不满足** → **不得新增独立类型** |
| **S-E** | 交付校验项「不存在可合并却另建的重复类、单方法接口或无业务边界的薄层」→ **校验不通过** |

> 注意：这不是"我嫌它多余"，而是**这批生成物本身就通不过 Skill 的交付校验**。`backend-validation.md:7` 是一条交付前必查项。

### 处置（二选一，不能维持现状）

**方案甲（推荐）：删除**
```text
5 × Controller + 5 × IXxxService + 5 × XxxServiceImpl        = −15 个类
连带死掉的（依据 S-D，见 R-2）：
  domain/vo/WorkflowFormVersionVO      （只剩死栈与 XML 引用）
  convert/WorkflowFormVersionConvert    （无任何实际转换调用）
  domain/vo/WorkflowProcessVersionVO
  convert/WorkflowProcessVersionConvert
  domain/vo/WorkflowApplicationVO
  domain/dto/WorkflowOperationLogDTO
                                                              = −6 个类
合计 −21 个类（166 → 145）
```
并清理只被死栈调用的 XML 片段：`selectWorkflowFormVersionList`、`selectWorkflowProcessVersionList`、`WorkflowFormVersionVOResult`、`WorkflowProcessVersionVOResult`、`WorkflowApplicationVOResult`。

**方案乙：如果确实需要这些管理页面**（如设计文档 §9.3 提到的"表单版本管理页面"）
则按 **S-A** 改为：**扩展已有同领域类型**（在 `application/design/WorkflowFormVersionService` 上加查询方法），由编排 Controller 暴露接口；**仍然不保留**并行的 `IWorkflowFormVersionService`/`Impl`/`WorkflowFormVersionController` 三件套。

### 必须保留、不要误删（它们是编排层在用的合法产物）

```text
domain/dto/WorkflowFormVersionDTO        ← WorkflowFormDesignController 使用
domain/dto/WorkflowProcessVersionDTO      ← WorkflowProcessDesignController 使用
domain/dto/WorkflowApplicationDTO         ← WorkflowApplicationController / ListService 使用
domain/vo/WorkflowOperationLogVO          ← WorkflowApplicationDetailService 使用
convert/WorkflowOperationLogConvert       ← WorkflowApplicationDetailService 使用
convert/WorkflowApplicationConvert        ← WorkflowApplicationListService 使用
domain/dto|vo/WorkflowEventOutbox*        ← WorkflowOutboxAdminService 使用
convert/WorkflowEventOutboxConvert        ← WorkflowOutboxAdminService 使用
6 个 Mapper + 6 个 Mapper XML             ← 编排层直接用 Mapper（正确做法）
```

---

## 三、R-2（Skill 规定「按需」却无条件生成）

依据 **S-D**：`DTO`/`VO`/`Convert` 分别是「只有契约需要时」「只有存在返回投影或关联展示时」「只有实际转换时生成」——**都不是无条件产物**。

| 类 | 实际转换/使用情况 | 判定 |
|---|---|---|
| `WorkflowFormVersionVO` | 仅被死栈与 XML `VOResult` 引用 | **应删**（编排用 `FormVersionDetailVO`） |
| `WorkflowFormVersionConvert` | 无任何 `toVo/toDto` 调用 | **应删** |
| `WorkflowProcessVersionVO` / `Convert` | 同上 | **应删** |
| `WorkflowApplicationVO` | 仅死栈与 XML 引用 | **应删**（编排用 `ListItemVO`/`DetailVO`） |
| `WorkflowOperationLogDTO` | 无调用 | **应删** |
| `WorkflowApplicationConvert` | 被 `WorkflowApplicationListService` 实际调用 | **保留** ✓ |
| `WorkflowOperationLogVO` / `Convert` | 被 `WorkflowApplicationDetailService` 实际调用 | **保留** ✓ |
| `WorkflowEventOutboxDTO` / `VO` / `Convert` | 被 `WorkflowOutboxAdminService` 实际调用 | **保留** ✓ |

---

## 四、我上一版评审的 3 处修正

| 上一版说法 | 修正 | 依据 |
|---|---|---|
| 「6 个 19 行 MapStruct `*Convert` 是必要成本，不要动」 | **撤回**。Convert 只在"实际转换时"生成；无实际转换的应删（本次判为 3 个：Form/Process 版本的两个 + `WorkflowApplicationVO` 无对应转换可删） | **S-D** |
| 「把 codegen 生成物收进 `interfaces/dto|vo|convert`」 | **撤回**。Skill 用的是模块根相对路径（`domain/`、`dto/`、`vo/`、`convert/`、`controller/`、`service/`、`mapper/`），**生成物放模块根是合规的**。正确方向反过来：让编排层**复用** codegen 的 DTO/VO，从而消除 `interfaces/dto|vo` 与 `domain/dto|vo` 两套 | `backend-generation-layout.md:9-15`、**S-A** |
| 「`domain/dto`、`domain/vo` 属层次污染，应移到接口层」 | **降级为命名重复问题**。`domain/dto`、`domain/vo` 是 Skill 规定位置，无需移动；真正的问题是**同一种数据存在两套模型**（`domain/vo/WorkflowApplicationVO` 与 `interfaces/vo/WorkflowApplicationDetailVO`/`ListItemVO`）。处置是"按需保留一套"，不是"换目录" | **S-D**、**S-A** |

---

## 五、Skill 硬性生成物（不可动清单）

以下均为 Skill 明确要求的产物，**不要因为"看起来像样板"而改动**：

1. **`wf_business_definition` 完整对象链**（设计文档 §11.1 明确要求用 Skill 生成）：`domain/WorkflowBusinessType` + `domain/dto/WorkflowBusinessTypeDTO` + `domain/vo/WorkflowBusinessTypeVO` + `convert/WorkflowBusinessTypeConvert` + `mapper/WorkflowBusinessTypeMapper` + `WorkflowBusinessTypeMapper.xml` + `service/IWorkflowBusinessTypeService` + `service/impl/WorkflowBusinessTypeServiceImpl` + `controller/WorkflowBusinessTypeController`（`/business-type`）。
   它是**唯一有页面（`WorkflowBusinessTypesPage`）且经网关可达**的标准链 → 合规，保持不动。
2. **6 个 Mapper + 6 个 Mapper XML**：`BatchMapper<Xxx>` 继承、`XxxResult`/`XxxVOResult`/`xxxColumns`、`selectXxxList`、`executeBatchInsert`/`executeBatchUpdate` 单条多值 INSERT / CASE UPDATE —— 均为 Skill 强制写法。
3. **DTO/VO 写法约束**：DTO 继承 `BaseDTO`、不实现 `Serializable`、不重复 `status`/`remark`；VO 用于返回投影，不泄漏实体。
4. **Controller 写法**：继承 `BaseController`、`startPage()` + `getDataTable()`、`AjaxResult`/`TableDataInfo`、接 DTO 返 VO。
5. **命名**：`IXxxService` / `XxxServiceImpl` / `XxxMapper` / XML namespace 用 Mapper 全限定名。
6. **中文 JavaDoc**（`code-documentation-rules`）：全部 Java 类型、方法、字段；依赖注入字段不加 JavaDoc。

> 说明：上一版评审已把这批列为"建议不要动"，本次复核确认该结论正确，并把「6 个 19 行 Convert」从"必要成本"改判为"按需保留"（见第四节）。

---

## 六、R-8（比冗余更严重）Skill 交付物缺失：5 个 SQL 全部没有

> 当前状态更新：原计划的 5 个独立脚本及后续审计字段迁移已整合为
> `sql/workflow/hk_workflow_init.sql`。下述内容保留为当时的历史评审记录，不再代表当前仓库状态。

**历史事实**：评审当时 `hk-workflow/**` 下**没有任何 `.sql` 文件**；仓库 `sql/` 目录 100 个文件中也**没有 workflow 相关脚本**。而结构文档 §11 规定应有：

| 应存在的 SQL | 现状 | 影响 |
|---|---|---|
`01_flowable_mysql.sql` | ❌ 缺失 | Flowable `ACT_*` 表无处初始化 |
`02_hk_workflow_tables.sql` | ❌ 缺失 | 8 张 `wf_*` 表无建表语句，**服务无法启动** |
`03_hk_workflow_indexes.sql` | ❌ 缺失 | 唯一约束与索引（幂等键、轮次键、action 幂等键）无处落地 |
**`04_hk_workflow_permissions.sql`** | ❌ 缺失 | **前端已有 8 个页面，却没有任何 `sys_page`/`sys_btn`/`sys_column` 登记** → 直接违反 **S-F**；按 HK 项目既有现象会导致页面找不到权限资源、列权限异常、按钮不显示 |
`05_hk_workflow_message_templates.sql` | ❌ 缺失 | 通知模板编码（`wf.<businessType>.<eventType>.<channel>`）无种子数据 |

**依据**：**S-F**（生成页面时必须同时包含 `sys_page`/`sys_btn`/`sys_column`）+ **S-G**（存在页面时才生成资源 SQL——**这里页面确实存在**）+ `backend-resource-sql.md` 的幂等与命名要求。

**处置优先级最高**：`04_hk_workflow_permissions.sql` 应最先补（前端已就绪），随后 `02`/`03`（否则服务无法启动），再 `01`/`05`。脚本命名与幂等写法参照 `sql/ry_20260916_job_pages.sql`（按稳定业务键定位 `sys_system`/`sys_menu`，`insert ... where not exists`）。

---

## 七、R-3 ~ R-7（Skill 未覆盖的实现层冗余，可自由优化）

| 编号 | 冗余 | 证据 | 处置 |
|---|---|---|---|
| **R-3** | **P-1 可达性缺陷**：5 个 codegen Controller 映射 `/workflow/xxx`，而网关是 `Path=/workflow/**` + `StripPrefix=1`，nginx/vite 已剥掉 `/hk/api` → 服务实收 `/xxx` → **404**。同批生成物中 `WorkflowBusinessTypeController` 用 `/business-type`（可达），**内部就不一致** | 网关 `application.yml:96-101`；`hk-ui-next` 代理 rewrite | 全部改为服务根相对路径（采纳 R-1 后自然消失） |
| **R-4** | **P-2 越权读路径**：`/workflow/application-data/{id}`、`/workflow/operation-log/*`、`/workflow/event-outbox/list` 均无归属校验，而编排接口会传 `userId + isAdmin()` | 对比 `WorkflowApplicationController:52-66` 与 `WorkflowApplicationDataController:41-54` | 随 R-1 删除；若需保留则必须补归属校验 |
| **R-5** | **P-3 权限缺口**：`PUT /outbox/{id}/retry` 任意登录用户可重投死信；路径也与结构文档 `/admin/outbox` 不符 | `WorkflowOutboxAdminController:23,41` | 改 `/admin/outbox` + 管理员判定 + 登记重投按钮 |
| **R-6** | **申请读路径散在 4 个类**：CRUD Service（死）+ `WorkflowApplicationQueryService`(41，仅 `requireCommittedResult` 一个方法) + `ListService`(63) + `DetailService`(168) | 引用统计 | 删死栈后，把 `requireCommittedResult` 并入 `WorkflowSubmissionTransaction`（唯一调用方）→ 读路径 4 → 2 |
| **R-7** | **超大文件**：`WorkflowFormSchemaValidator` **996 行**（元数据表 + 规范化 + 校验三职责）、`WorkflowProcessModelValidator` 443 行（校验 + 图遍历）、`WorkflowNotificationPublisher` 249 行（编排 + 收件人解析） | 方法清单 | 分别拆为 3 / 2 / 2 个类；拆分后每类仍是单一领域语义，**更符合 S-C 的"领域职责不同"判据** |
| **R-8** | **5 个异常类**：core 的 `WorkflowValidationException`、`WorkflowRemoteException` + application 的 `DuplicateRequestIdException`、`DuplicateActionIdException`、`DuplicateSubmissionRoundException` | 类清单 | 收敛为 `WorkflowException(WorkflowErrorCode, message, fieldErrors)`；非 codegen 产物，可自由改 |
| **R-9** | **两种引擎扩展机制并存**：`WorkflowCcTaskDelegate`（Flowable Delegate）与 `WorkflowTaskAssignmentListener`（Flowable Listener） | 类清单 | 统一其一，避免两套扩展约定 |

---

## 八、结论与建议顺序

> 状态说明：下表第 1、2、6 项的 SQL 补充已由初始化脚本 `sql/workflow/hk_workflow_init.sql` 完成；表中的独立文件名仅保留为历史计划记录。

**冗余总量**：可安全删除约 **21 个类**（另 5~8 个属可合并），Java 文件 **166 → 约 140**，**功能零损失**——因为待删部分既无页面、无调用方，也通不过 Skill 的交付校验。

| 顺序 | 动作 | 依据 |
|---|---|---|
| **1** | **补 `sql/workflow/04_hk_workflow_permissions.sql`**（前端 8 页已就绪，且这是 Skill 明文必查项） | **S-F**、**S-G** |
| **2** | 补 `02_hk_workflow_tables.sql` + `03_hk_workflow_indexes.sql`（否则服务无法启动） | 结构文档 §11 |
| **3** | 删除 R-1 五组平行薄层 + R-2 连带死类型（同时消除 R-3、R-4） | **S-A / S-B / S-C / S-D / S-E** |
| **4** | 修 R-5（`/admin/outbox` + 管理员判定 + 按钮权限） | Skill 未覆盖，安全要求 |
| **5** | 合并 R-6、收敛 R-8、拆分 R-7 | Skill 未覆盖 |
| **6** | 补 `01_flowable_mysql.sql`、`05_hk_workflow_message_templates.sql`；统一 R-9 | 结构文档 §11 |
| **7** | 按第四节修正同步结构文档与代码结构文档 | 防返工 |

**保持不变**：第五节列出的全部 Skill 硬性生成物（`wf_business_definition` 完整链、6 个 Mapper/XML 及其强制写法、DTO/VO/Controller 写法、命名、中文 JavaDoc）。
