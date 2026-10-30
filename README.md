# HK Cloud

HK Cloud 是基于 Java 17、Spring Boot 4、Spring Cloud 和 Vue 3 的前后端分离微服务项目，提供统一认证、系统管理、基础数据、算法执行及第三方对接能力。

后端采用 Maven 多模块组织，区分独立业务服务、Feign API 契约和公共组件；前端采用 npm workspaces，按平台入口和业务模块独立开发、构建与部署。

## 整体架构

```mermaid
flowchart TB
    Browser[浏览器] --> Nginx[Nginx]
    Nginx --> UI[平台入口与业务前端]
    Nginx --> Gateway[hk-gateway]
    Gateway --> Auth[hk-auth]
    Gateway --> System[hk-system]
    Gateway --> Business[基础数据 / 需求 / 算法 / 第三方对接]
    System --> MySQL[(MySQL)]
    Business --> MySQL
    Auth --> Redis[(Redis)]
    System --> Redis
    Business --> Redis
    Business --> External[消息通道 / 文件存储 / 算法程序]
    Nacos[Nacos 注册与配置中心] -.-> Gateway
    Nacos -.-> Auth
    Nacos -.-> System
    Nacos -.-> Business
```

业务服务通过 OpenFeign 调用远程接口，共享能力以依赖库方式随服务加载。文件、消息等能力按启用的通道接入外部基础设施。

## 模块划分

### 独立后端服务

| Maven 模块         | 服务名           | 主要职责                                  | 源码默认端口 | 部署脚本端口 |
|------------------|---------------|---------------------------------------|--------|--------|
| `hk-gateway`     | `gateway`     | 统一路由、安全过滤、可信请求头处理、Sentinel 流量控制       | 9999   | 9999   |
| `hk-auth`        | `auth`        | 验证码、登录退出、令牌刷新、登录会话                    | 8200   | 8200   |
| `hk-system`      | `system`      | 用户、部门、角色、权限资源、租户、数据源、字典参数、计算规则及公共日志查询 | 8201   | 8201   |
| `hk-basic-data`  | `basic-data`  | 物料、BOM、组织、客户、销售订单、需求及其他基础主数据     | 8204   | 8204   |
| `hk-mps`      | `mps`         | 主生产计划服务基础工程，当前主要提供启动与环境配置              | 8205   | 8208   |
| `hk-algorithm`   | `algorithm`   | 文件与 JSON 输入处理、算法进程执行、状态监控、结果解析及文件上传   | 8206   | 8206   |
| `hk-integration` | `integration` | 第三方接口配置、认证、入站出站调用及对接日志                | 8207   | 8209   |

端口以各服务的 `bootstrap.yml`、环境配置和部署覆盖值为准。需求与第三方对接服务的部署端口与源码默认值不同，接入方需核对实际配置。

### 远程接口契约：hk-api

| 子模块                  | 职责          |
|----------------------|-------------|
| `hk-api-common`      | 公共远程接口契约    |
| `hk-api-system`      | 系统管理与认证相关契约 |
| `hk-api-basic-data`  | 基础数据契约      |
| `hk-api-algorithm`   | 算法提交与执行相关契约 |
| `hk-api-integration` | 第三方对接契约     |

API 模块用于定义 Feign 接口、DTO、VO 等跨服务契约，不独立启动。数据库实体及业务转换器归属具体业务模块，远程请求使用 DTO，返回使用
VO。

### 公共组件：hk-common

| 子模块                     | 职责                                         |
|-------------------------|--------------------------------------------|
| `hk-common-core`        | 基础模型、泛型响应、异常、枚举、线程池、JSON、Excel 导入导出及基础业务能力 |
| `hk-common-security`    | 登录上下文、接口安全、Feign 上下文传递、数据权限与脱敏             |
| `hk-common-datasource`  | 租户动态数据源、连接校验与预热                            |
| `hk-common-redis`       | Redis 访问与缓存支撑                              |
| `hk-common-log`         | 操作日志模型、持久化与业务能力                            |
| `hk-common-file`        | 本地、MinIO、Sandstone、远程服务器存储，单文件、批量与目录操作     |
| `hk-common-message`     | 消息发送、订阅、模板、消费及消息日志                         |
| `hk-common-calculation` | 计算规则缓存访问与表达式执行                             |
| `hk-common-swagger`     | OpenAPI 接口文档配置                             |

消息组件进一步划分为 `core`、`spring`、`channel`，支持本地、Redis Pub/Sub、RocketMQ、Kafka 和第三方消息通道。公共组件通过
Spring Boot `AutoConfiguration.imports` 注册，按需引入；组件自身的持久化能力保留在组件中，系统服务提供相应管理查询接口。

### 前端：hk-ui

| 目录                | 职责                    | 开发端口 | 访问路径              |
|-------------------|-----------------------|------|-------------------|
| `apps/platform`   | 平台入口、系统切换及业务嵌入        | 9300 | `/hk/`            |
| `apps/auth`       | 登录认证页面                | 9301 | `/hk/auth/`       |
| `apps/basic-data` | 基础数据页面                | 9303 | `/hk/basic-data/` |
| `apps/system`     | 系统管理页面                | 9305 | `/hk/system/`     |
| `apps/mps`     | 主生产计划入口，历史业务路由复用 basic-data 页面             | —    | `/hk/mps/`     |
| `apps/shared`     | 共享业务页面与页面注册逻辑         | —    | —                 |
| `packages/core`   | Fetch 请求封装、认证、权限与提示处理 | —    | —                 |
| `packages/ui`     | 共享布局、主题、表单与列表组件       | —    | —                 |
| `packages/config` | 环境与公共配置               | —    | —                 |

需求前端当前仅保留预构建 `dist`，缺少源码及 `package.json`，不能直接使用对应 workspace 命令重新构建。算法和第三方对接目前没有独立前端
workspace。

## 技术框架

以下版本来自根 `pom.xml` 与前端 `package.json`；前端表中的版本为依赖声明范围，安装结果由锁文件确定。

| 分类        | 技术与版本                                                                   |
|-----------|-------------------------------------------------------------------------|
| 运行与构建     | Java 17、Maven 多模块、npm workspaces                                        |
| 应用框架      | Spring Boot 4.0.6                                                       |
| 微服务       | Spring Cloud 2025.1.1、Spring Cloud Alibaba 2025.1.0.0、OpenFeign、Gateway |
| 注册、配置与流控  | Nacos、Sentinel                                                          |
| 数据访问      | MyBatis-Plus 3.5.16、PageHelper Starter 4.1.0                            |
| 连接池与动态数据源 | Druid 1.2.28、Dynamic Datasource 4.5.0                                   |
| 数据库与缓存    | MySQL 8、Redis                                                           |
| 模型转换      | MapStruct 1.6.3                                                         |
| Excel     | Apache POI 5.4.1、EasyExcel 4.0.3                                        |
| 文件存储      | MinIO SDK 8.6.0，以及本地与远程存储实现                                             |
| 接口文档      | Springdoc OpenAPI 3.0.3                                                 |
| 日志        | SLF4J + Logback，日志依赖版本交由 Spring Boot BOM 管理                             |
| 前端        | Vue ^3.5.39、Vue Router ^4.6.4、TypeScript ^5.9.2、Vite ^5.4.19            |
| 部署        | Linux JAR 脚本、Docker Compose、Nginx                                       |

## 目录结构

```text
hk/
├── hk-auth/               认证服务
├── hk-gateway/            网关服务
├── hk-system/             系统管理服务
├── hk-basic-data/         基础数据服务
├── hk-mps/             主生产计划服务骨架
├── hk-algorithm/          算法服务
├── hk-integration/        第三方对接服务
├── hk-api/                远程接口契约
├── hk-common/             公共组件
├── hk-ui/                 前端 workspace
├── deploy/                分模块构建、JAR 运行与 Docker 部署
├── sql/                   按数据库和业务类型整理的结构及初始化数据
├── doc/                   中文架构、业务、开发及操作文档
├── test/                  接口与专项验证脚本
├── .agents/skills/        项目开发规则
└── pom.xml                根聚合构建与依赖管理
```

## 本地开发

### 1. 环境与数据库

准备 JDK 17、Maven 3.9+ 和 Node.js（建议 22 LTS，配套 npm），以及 MySQL 8、Redis、Nacos。按启用功能准备消息中间件、文件存储和算法程序。

数据库初始化按 [SQL 使用说明](sql/使用说明.md) 选择对应数据库、表结构和必要初始化数据。初始化脚本面向新环境，不应作为已有数据库的增量迁移脚本直接执行。

### 2. 服务配置

核对各服务 `src/main/resources/bootstrap*.yml` 中的 profile、Nacos 地址、namespace、group 和配置导入。项目提供 `local`、
`dev`、`test`、`prod` Maven 环境，实际运行环境还需与启动参数和配置中心保持一致。

数据库、Redis、消息与文件服务器的连接参数按实际环境设置。配置中心正文和凭据由环境单独管理。

### 3. 后端构建与启动

在仓库根目录执行：

```bash
# 全量构建，默认执行测试
mvn clean package

# 只构建系统服务及其依赖
mvn -pl hk-system -am package

# 使用生产环境构建，并显式跳过测试
mvn -Pprod clean package -DskipTests
```

开发时从 IDE 启动对应服务。建议先启动基础设施，再启动 `system`、`auth`，随后启动所需业务服务，最后启动 `gateway`。API
与公共组件不单独运行。

### 4. 前端开发

```bash
cd hk-ui
npm ci
npm run dev

# 按需启动：平台入口与认证应用
npm run dev:platform

# 或单独启动业务应用
npm run dev:system
npm run dev:basic-data
```

上述启动命令按需选择。Windows PowerShell 若限制运行 `npm.ps1`，使用 `npm.cmd`。

本地平台入口为 `http://localhost:9300/hk/`。默认 API 前缀为 `/hk/api`，开发代理目标为 `http://127.0.0.1:9999
`；前端路由 base 与 API 前缀分别配置。切换前端环境可使用 `dev:dev`、`dev:test` 或 `dev:prod`，具体值见前端 `.env.*`。

## 打包与部署

### 分模块生成发布产物

安装前端依赖后，在仓库根目录执行：

```bash
bash deploy/build-backend.sh system auth gateway
bash deploy/build-frontend.sh platform auth system basic-data
```

不传服务名时构建脚本处理全部模块。后端产物收集到 `deploy/artifacts/backend/<服务>/`，文件名为 `hk-<服务>.jar`；前端收集到
`deploy/artifacts/frontend/<应用>/`。

前端也可在 `hk-ui` 下使用 `npm run build:platform`、`build:auth`、`build:system`、`build:basic-data` 分别构建。`build:all`
需要完整的 workspace 源码；当前需求应用应通过部署构建脚本检查并复用已有 `dist`。前端部署构建默认使用 `prod` 环境，可通过
`UI_MODE` 指定环境。

### Linux 直接运行 JAR

将部署脚本、发布产物和环境配置放到服务器后执行：

```bash
cd /opt/hk/deploy
chmod +x run.sh backend/*/run.sh
./run.sh status
./run.sh                 # 启动或重启全部服务
./run.sh gateway         # 只启动或重启 gateway
./run.sh logs system     # 查看 system 日志
```

每个服务也有独立的 `deploy/backend/<服务>/run.sh`，通过 `java -jar` 运行。日志存放在实际 JAR 同级的 `log/`
，文件名包含时间戳；每次实际启动或重启时在 JAR 同级的 `backend/` 目录备份待运行 JAR。

### Docker 与 Nginx

Docker 使用同一份已构建 JAR 与前端产物，配置入口为 `deploy/compose.yml` 和部署环境文件。当前 Compose 使用 Linux host
网络，操作步骤见 [部署说明](deploy/README.md)。

Nginx 示例使用端口 `8088`、静态目录 `/opt/hk/ui` 和网关 `127.0.0.1:9999`；将 `/hk/api/` 转发到网关时移除此公共前缀，保留服务路由前缀，并为各前端应用提供
SPA 刷新回退。

- [Nginx 部署配置说明](doc/操作规范/Nginx部署配置.md)
- [Nginx 配置文件](doc/操作规范/Nginx配置.conf)

## 权限、租户与开发约定

- 页面展示权限按系统、菜单、页面、按钮和列组织，页面上下文使用最终指向的 `systemId:menuId:pageId`；列展示权限与数据行过滤分别管理。
- 数据权限支持部门范围与页面字段值规则，通过业务服务显式调用 `queryWithDataPermission` 定位需要过滤的主数据查询，在数据库分页之前应用条件。
- 平台请求不携带租户头时使用主数据源；业务请求根据租户上下文切换数据库，具体传递策略见权限与公共组件文档。
- 业务数据库代码遵循实体、DTO、VO、转换器、Controller、Service、Mapper、XML 分层约定，公共基础实现使用 `BaseServiceImpl` 与
  `BatchMapper`。
- 导入导出使用独立 Excel 模型与策略；新增页面需配套页面、按钮和列资源 SQL。具体规则以项目 skill 和开发规范为准。

## 文档入口

| 文档                                 | 内容                    |
|------------------------------------|-----------------------|
| [文档目录](doc/文档目录.md)                | 全部服务、组件及专题文档索引        |
| [整体技术架构](doc/技术架构/整体技术架构.md)       | 系统分层、服务边界与基础设施        |
| [后端开发规范](doc/开发规范/后端开发规范.md)       | 后端分层、接口、持久化与编码约定      |
| [前端开发规范](doc/开发规范/前端开发规范.md)       | 页面、组件、请求与权限约定         |
| [权限设计](doc/权限/权限设计.md)             | 资源权限与数据权限模型           |
| [权限配置与开发规范](doc/权限/权限配置与开发规范.md)   | 配置操作与业务接入             |
| [公共组件目录](doc/公共组件/公共组件目录.md)       | 各公共模块的设计及使用方式         |
| [部署与运维操作规范](doc/操作规范/部署与运维操作规范.md) | 环境准备、发布、日志与排障         |
| [部署脚本说明](deploy/README.md)         | 分模块构建、JAR 与 Docker 运行 |
| [SQL 使用说明](sql/使用说明.md)            | 数据库结构与必要初始化数据         |
| [项目 skill](.agents/skills)         | 代码生成、页面、文档及维护规则       |

## 开源许可

遵循 [MIT License](LICENSE)。
