---
name: controller-hk-api-tests
description: >-
  Scan a Spring Controller, generate a single self-contained PowerShell API test
  script under test/{ControllerName}/, ordered add→query→update→delete with
  isolated delete data. Use when asked to generate controller integration tests,
  API test scripts, or test cases from XxxController.java.
disable-model-invocation: true
---

# Controller 接口集成测试生成

根据给定的 **Controller 类**，扫描全部 HTTP 接口，在 `test/{Controller简单类名}/` 下生成**唯一一个**可执行脚本
`run-tests.ps1`（所有 HTTP、断言、数据库校验逻辑均写在该文件内，禁止再生成 lib、tools、README、cmd 等其它文件）。

## 触发条件

- 用户提供或指定一个 `*Controller.java`
- 用户要求「生成接口测试 / 扫描 Controller 测试 / 按 SKILL 写测试用例」
- 用户引用 `@controller-hk-api-tests` 或 `tests` skill

## 生成前必确认

| 项             | 说明                                                  | 默认                                     |
|---------------|-----------------------------------------------------|----------------------------------------|
| Controller 路径 | 如 `demo-algorithm/.../AlgorithmTaskController.java` | 用户给定                                   |
| 服务地址          | `DEMO_BASE_URL`                                     | `http://127.0.0.1:8080`                |
| 数据库           | SQLite 落库校验                                         | `data/demo.db`，环境变量 `DEMO_DB_PATH` 可覆盖 |
| 登录            | 本项目接口开放，**不要**生成登录、Token、验证码逻辑                      | 无鉴权                                    |

未指定 Controller 时，向用户确认类名与文件路径后再生成。

## 输出约束（强制）

```
test/
  {Controller简单类名}/          # 例：AlgorithmTaskController
    run-tests.ps1                # 唯一交付物，自包含全部逻辑
```

**禁止**生成：`lib/`、`tools/`、`.java` 辅助类、第二个 `.ps1`、`.cmd`、`README`、配置文件等。

运行方式（写在脚本顶部注释中）：

```powershell
powershell -NoProhk-file -ExecutionPolicy Bypass -File test\AlgorithmTaskController\run-tests.ps1
```

## 第一步：扫描 Controller

读取目标 Java 文件，提取：

1. **类级** `@RequestMapping` → `basePath`（无则 `""`）
2. **每个 public 方法**上的 `@GetMapping` / `@PostMapping` / `@PutMapping` / `@DeleteMapping` 及 `value`/`path`
3. **完整 URL** = `basePath` + 方法 path（注意类 path 与方法 path 之间的 `/` 只保留一个）
4. **参数**：`@PathVariable`、`@RequestBody` 类型、`@RequestParam` / 实体查询对象（用于 list 筛选）
5. **返回**：`CommonResult`、`TableDataInfo`、`void`（导出流）
6. **实体/DTO**：根据 `@RequestBody` 类型打开对应 `domain` 类，读取 `@NotNull`、`@NotBlank`、`@Size` 及字段名，用于构造请求体

### 接口分类规则

| 分类         | 识别条件（满足任一）                                  | 典型 path / 方法名                                      |
|------------|---------------------------------------------|----------------------------------------------------|
| **CREATE** | `POST` 且非 export/import/login/upload        | `POST /`、`POST /batch`、`add`、`batchAdd`、`insert`   |
| **READ**   | `GET`                                       | `/list`、`GET /{id}`、`/treeselect`、`optionselect`   |
| **UPDATE** | `PUT`                                       | `PUT /`、`PUT /batch`、`edit`、`batchEdit`、`update`   |
| **DELETE** | `DELETE`                                    | `DELETE /{ids}`、`remove`                           |
| **EXPORT** | `POST` + path 含 `export` 或返回 `void` 写 Excel | `/export`                                          |
| **SKIP**   | 登录、验证码、登出、刷新缓存等                             | `/login`、`/captchaImage`、`/logout`、`/refreshCache` |

同一 path 多方法时按 HTTP 动词区分。

## 第二步：测试执行顺序（强制）

按以下阶段编排 `Test-Case`，用例名前缀序号保证顺序：

```
01_list_or_read_baseline     # 若有 GET /list 或等价列表
02_add                       # 单条新增（CREATE，主数据 primary）
03_batch_add                 # 若有 POST /batch（主数据 batch 或第二条）
04_get_by_id                 # 用 primary 的 id 查详情
05_list_filter               # 带条件列表，断言能查到 primary
06_edit                      # 修改 primary
07_batch_edit                # 若有批量修改
08_export                    # 若有导出
09_delete_prepare_add        # 【删除专用】仅为此阶段新建 deleteTarget 数据
10_delete                    # 只删除 deleteTarget，不断言 primary 仍存在
11_get_after_delete          # 确认 deleteTarget 已不存在
12_db_primary_still_exists   # 若前面未删 primary：DB/API 确认 primary 仍在（可选）
```

### 顺序原则

1. **存在新增接口时，必须先测新增**，再测查询、修改。
2. **查询 / 修改** 使用同一组 **primary** 数据（`$script:PrimaryId` 或业务主键字段），全程复用，不在中途删除。
3. **删除测试独立**：
    - 在 `09_delete_prepare_add` 中 **重新调用新增接口** 创建 `$script:DeleteTargetId`（及批量删除时的
      `$script:DeleteBatchId`），与 primary **不同 ID**。
    - `10_delete` **只删除** deleteTarget，**不得**删除 primary。
    - 删除后验证 deleteTarget 不存在；若前面步骤依赖 primary，再验证 primary 仍可查或仍在库中。

### 无某类接口时

| 缺失接口      | 处理                                  |
|-----------|-------------------------------------|
| 无 POST 新增 | 从 READ 开始；DELETE 阶段若无新增可用则跳过或改用只读断言 |
| 无 DELETE  | 不生成 09–11；最后可增加清理注释由人工处理            |
| 无 batch   | 跳过 03、07                            |
| 无 export  | 跳过 08                               |

## 第三步：测试数据要求

- 使用**真实业务含义**的字段值（路径、状态枚举、文件名等），禁止 `test1`、`foo` 等占位。
- 主键 / 业务 ID：用时间戳 + 随机数生成唯一值，写入 `$script:PrimaryId`。
- 字段值参考：同模块 `domain` 实体、枚举类（如 `AlgorithmExecuteStatus` 用 `PENDING`/`RUNNING`/`SUCCESS`）、现有 SQL 或
  `exe/` 目录结构。
- 每次 INSERT / UPDATE 成功后：
    - **API**：`code === 200`，且 GET 详情 / list 与写入一致。
    - **数据库**（有对应表时）：在脚本内嵌 SQLite 查询（见下方模板），确认 `algorithm_task` 等表存在对应行且关键列一致。

## 第四步：单文件脚本结构（模板）

生成 `test/{ControllerName}/run-tests.ps1` 时，**全文自包含**以下块（不得外部 dot-source）：

```powershell
# 顶部注释：Controller 名、basePath、运行命令、依赖（服务已启动、JAVA_HOME）
$ErrorActionPreference = 'Stop'
$BaseUrl = if ($env:DEMO_BASE_URL) { $env:DEMO_BASE_URL } else { 'http://127.0.0.1:8080' }
$ProjectRoot = (Resolve-Path (Join-Path $PSScriptRoot '..\..')).Path   # 按实际层级调整至仓库根
$DbPath = if ($env:DEMO_DB_PATH) { $env:DEMO_DB_PATH } else { Join-Path $ProjectRoot 'data\demo.db' }

# --- 内联：Invoke-Api / Invoke-ApiRaw / Assert-ApiCode / ConvertTo-JsonArray ---
# --- 内联：Get-RowFromDb（java + 临时编译 AlgorithmTaskDb 或通用 SQL 查询，均写在本文件）---
# --- 内联：Assert-RowInDb / Assert-RowNotInDb ---

$passed = 0; $failed = 0
function Test-Case { ... }

# 扫描结果写为注释块 Endpoint Map
# $script:PrimaryId = ...
# $script:DeleteTargetId = ...

# 按「第二步」顺序排列 Test-Case
```

### HTTP 约定（本项目）

- JSON 请求：`Content-Type: application/json; charset=utf-8`
- 成功：`CommonResult.code == 200`；分页：`TableDataInfo` 的 `rows` / `total`
- 批量 JSON 数组：body 为 `[{...},{...}]`，不要用 PowerShell 默认包一层对象
- **不要**加 `Authorization` 头

### 数据库校验（内联实现）

在**同一 `.ps1`** 内实现：

1. 首次运行时从 `demo-admin/target/demo-admin.jar` 解压 `sqlite-jdbc` 到 `$env:TEMP` 或 `$PSScriptRoot\.cache`
   （仅此脚本使用，不单独生成 jar 脚本）。
2. 用 `javac`/`java` 执行内嵌 SQL（可将查询逻辑写成脚本 here-string 调 `java -cp ... org.sqlite.JDBC` 的简单内联类，或单条
   `SELECT` 通过临时 Java 源写在 ps1 末尾 Here-String 编译一次）。
3. 表名：由实体 `@Table` 或模块惯例推断（如 `AlgorithmTask` → `algorithm_task`）。

若表不存在或无法访问 DB，在 SKILL 执行时仍保留 API 层断言，DB 断言用 `try/catch` 给出明确跳过说明。

## 第五步：按方法生成断言要点

| 接口类型       | 断言                                        |
|------------|-------------------------------------------|
| CREATE     | `code==200`；GET 详情字段一致；DB 有行              |
| READ list  | `code==200`；`rows` 含 primary              |
| READ by id | `data` 非空（存在时）；字段匹配                       |
| UPDATE     | `code==200`；GET/DB 状态已更新                  |
| DELETE     | 仅删 deleteTarget；GET `data` 为空或 null；DB 无行 |
| EXPORT     | HTTP 200；`Content-Length` 或文件大小 > 阈值      |

## 示例：AlgorithmTaskController

扫描结果摘要：

| 顺序 | 方法        | HTTP   | 路径                                    |
|----|-----------|--------|---------------------------------------|
| 01 | list      | GET    | `/algorithm/task/list`                |
| 02 | add       | POST   | `/algorithm/task`                     |
| 03 | batchAdd  | POST   | `/algorithm/task/batch`               |
| 04 | getInfo   | GET    | `/algorithm/task/{taskId}`            |
| 05 | list      | GET    | `/algorithm/task/list?status=PENDING` |
| 06 | edit      | PUT    | `/algorithm/task`                     |
| 07 | batchEdit | PUT    | `/algorithm/task/batch`               |
| 08 | export    | POST   | `/algorithm/task/export`              |
| 09 | add       | POST   | `/algorithm/task`（deleteTarget）       |
| 10 | remove    | DELETE | `/algorithm/task/{taskIds}`           |
| 11 | getInfo   | GET    | 确认 deleteTarget 不存在                   |

primary 数据示例：

```powershell
$script:PrimaryId = [int64]((Get-Date -Format 'yyyyMMddHHmmss') + (Get-Random -Maximum 99))
$primaryBody = @{
    taskId           = $script:PrimaryId
    status           = 'PENDING'
    requestFilePath  = "exe/aps-v3/input/$($script:PrimaryId)/request.json"
    responseFilePath = "exe/aps-v3/output/$($script:PrimaryId)/response.json"
    exeFile          = 'APS_V3.exe'
}
```

deleteTarget：另建 `$script:DeleteTargetId = $script:PrimaryId + 10000`，仅在步骤 09 新增，步骤 10 只删该 ID。

交付路径：`test/AlgorithmTaskController/run-tests.ps1`（仅这一文件）。

## 完成检查清单

```
- [ ] 已完整扫描 Controller 全部映射，Endpoint Map 已写入脚本注释
- [ ] 测试顺序：新增 → 查询 → 修改 →（导出）→ 删除专用新增 → 删除
- [ ] 删除阶段未破坏 primary 数据
- [ ] 仅生成 test/{ControllerName}/run-tests.ps1 一个文件
- [ ] 无登录逻辑；数据为真实业务值；含 API 与 DB（可用时）校验
- [ ] 脚本顶部注明运行命令与前置条件（服务 8080、JAVA_HOME）
```

## 禁止事项

- 不要生成多个脚本或拆分到 `lib/`
- 不要在删除步骤中删除前面用例依赖的 primary / batch 主数据
- 不要为需要登录的 `@Anonymous` 开放接口添加 Token（除非用户明确要求）
- 不要修改 Controller 业务代码（仅生成测试）
