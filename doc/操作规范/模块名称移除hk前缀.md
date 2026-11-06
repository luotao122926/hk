# 模块名称移除 hk 前缀

## 命名范围

所有实际前后端模块目录删除 `hk-` 前缀，包括嵌套模块；Maven artifactId、父模块、依赖声明、JAR 名、npm 包名及部署引用同步调整。

| 原名称 | 当前名称 |
| --- | --- |
| `hk-auth`、`hk-system`、`hk-mps` 等服务 | `auth`、`system`、`mps` 等 |
| `hk-common/hk-common-core` | `common/common-core` |
| `hk-api/hk-api-system` | `api/api-system` |
| `hk-job/hk-job-admin` | `job/job-admin`，产物 `job.jar` |
| `hk-workflow/hk-workflow-service` | `workflow/workflow-service`，产物 `workflow.jar` |
| `hk-ui` | `ui`，根 npm 包 `ui-workspace` |
| `@hk/platform`、`@hk/auth` 等应用包 | `platform`、`auth` 等 |
| `@hk/config`、`@hk/core`、`@hk/ui` | `config`、`core`、`ui` |

Java 包名 `com.hk`、现有启动类名、根聚合工程 `com.hk:hk`、数据库名、Docker 镜像命名空间 `hk/`、网站统一前缀 `/hk/` 保留。服务注册名、网关转发目标和业务接口前缀原本已不带 `hk-`，继续使用 `auth`、`system`、`mps` 等名称。

## 构建与发布

1. 在 IDE 重新导入根 `pom.xml`，同步本地运行配置和 CI 中的旧模块路径。使用 `mvn clean package` 构建后端；单模块示例：`mvn -pl auth -am package`。
2. 在 `ui` 运行 `npm install` 更新工作区链接，然后运行 `npm run build:all`。单应用示例：`npm run build --workspace system`。
3. 使用 `deploy/build-backend.sh`、`deploy/build-frontend.sh` 收集产物。后端部署目录仍是 `deploy/artifacts/backend/<服务>/`，JAR 改为 `<服务>.jar`；重新构建 Docker 镜像并替换启动脚本与 JAR，避免同时保留旧名的运行产物。
4. 前端组件注册及初始化 SQL 已使用 `basic-data/...`、`system/...`、`mps/...`、`job/...`、`workflow/...`。前端仍兼容数据库和登录缓存中的旧组件标识，原有隐藏页面、退役页面过滤规则继续生效。
5. 已有数据库可在主库执行 `sql/mysql/升级/20261106_模块名称移除hk前缀.sql` 统一组件元数据。历史升级脚本保留原标识，应先完成历史升级，再执行本次迁移；全新环境使用已更新的原始初始化 SQL。迁移后重新登录刷新权限快照。

此次代码调整不会自动修改线上数据库、Nacos、CI 配置或部署中的容器。

## 本次验证

- 前端七个应用全部构建成功，外部 npm 依赖版本未变；`npm run test:page-identifiers` 的三项兼容性测试通过。
- 原样运行 `mvn clean package` 时，未改动的 `AuditMetaObjectHandlerTest.shouldFillEntityListsForCustomXml` 因测试配置缺少 `IdentifierGenerator` 而失败。
- 使用 `mvn clean package '-Dtest=!AuditMetaObjectHandlerTest' '-Dsurefire.failIfNoSpecifiedTests=false'` 后，35 个 Maven 工程全部构建成功；测试报告共 308 项，296 项通过、12 项跳过。被排除的审计测试未计入其中。
- 已核对九个可执行 JAR 的新名称、启动入口和内部依赖名称，部署 Shell 语法及服务路径映射检查通过。
- 数据库迁移脚本尚未在实际数据库执行，线上部署和登录交互未验证。
