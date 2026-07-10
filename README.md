# HK Cloud 技术文档

## 项目简介

HK Cloud 是一个基于 `Spring Boot 4`、`Spring Cloud`、`Spring Cloud Alibaba` 和 `Vue 2 + Element UI` 的前后端分离微服务平台。

项目提供统一认证、网关路由、系统管理、定时任务、文件服务和监控中心等基础能力，适合作为企业级后台管理系统和业务中台项目的基础工程。

## 技术栈

### 后端

- JDK 17
- Maven
- Spring Boot 4.0.6
- Spring Cloud 2025.1.1
- Spring Cloud Alibaba 2025.1.0.0
- MyBatis
- Redis
- Nacos
- Sentinel
- Seata
- SpringDoc OpenAPI
- MinIO

### 前端

- Vue 2
- Vue Router
- Vuex
- Element UI
- Axios
- Sass

### 部署与运维

- Docker
- Docker Compose
- Nginx
- MySQL 5.7

## 项目结构

```text
com.hk
├── hk-ui                  前端项目
├── hk-gateway             网关服务，端口 8080
├── hk-auth                认证服务，端口 9200
├── hk-api
│   └── hk-api-system      系统远程接口定义
├── hk-common
│   ├── hk-common-core         核心公共能力
│   ├── hk-common-datascope    数据权限
│   ├── hk-common-datasource   动态数据源
│   ├── hk-common-log          日志能力
│   ├── hk-common-redis        Redis 支撑
│   ├── hk-common-seata        分布式事务支持
│   ├── hk-common-security     安全能力
│   ├── hk-common-sensitive    数据脱敏
│   └── hk-common-swagger      接口文档能力
├── hk-system              系统模块，端口 9201
├── hk-job                 定时任务模块，端口 9203
├── hk-file                文件服务模块，端口 9300
├── hk-visual
│   └── hk-monitor         监控中心，端口 9100
├── sql                    数据初始化脚本
├── docker                 容器化部署脚本
└── pom.xml                根聚合构建文件
```

## 核心功能

- 用户、角色、菜单、部门、岗位等权限体系管理
- 参数配置、字典配置、通知公告
- 登录认证、令牌鉴权、在线用户监控
- 操作日志、登录日志
- 定时任务调度与执行日志
- 文件上传与对象存储扩展
- OpenAPI 接口文档
- 网关统一路由、过滤与安全控制
- 服务状态监控

## 环境要求

- JDK 17+
- Maven 3.9+
- Node.js 16+
- npm 8+
- MySQL 5.7+
- Redis 6+
- Nacos 3.x

## 本地开发

### 1. 初始化数据库

导入 `sql` 目录中的脚本：

- `ry_20260417.sql`
- `ry_config_20260611.sql`
- `ry_seata_20210128.sql`
- `quartz.sql`

说明：

- 当前 SQL 文件名仍保留历史命名，便于兼容已有脚本。
- 如需继续统一命名，可在后续单独处理 SQL 文件名和示例数据。

### 2. 构建后端

在项目根目录执行：

```bash
mvn clean install
```

### 3. 启动服务

建议按以下顺序启动：

1. `hk-gateway`
2. `hk-auth`
3. `hk-system`
4. `hk-job`
5. `hk-file`
6. `hk-visual/hk-monitor`

也可以使用 `bin` 目录中的脚本分别启动服务。

### 4. 启动前端

```bash
cd hk-ui
npm install
npm run dev
```

默认访问入口：

- 前端：`http://localhost`
- 网关：`http://localhost:8080`

## 打包发布

### 后端打包

```bash
mvn clean package -DskipTests
```

### 前端打包

```bash
cd hk-ui
npm run build:prod
```

## Docker 部署

`docker` 目录提供 Dockerhk-file、Compose 编排和产物复制脚本。

典型流程：

1. 执行后端与前端打包
2. 将产物复制到 `docker` 对应目录
3. 运行 `docker-compose up -d`

## 配置说明

### 注册中心与配置中心

- 使用 Nacos 作为服务注册和配置管理中心。
- 参考各模块 `bootstrap.yml` 与 `sql/ry_config_20260611.sql` 中的配置数据。

### 缓存

- 使用 Redis 处理登录态、验证码和通用缓存。

### 数据源

- 默认使用 MySQL。
- 系统模块支持动态数据源配置。

### 文件服务

- 支持本地存储。
- 可扩展 MinIO 对象存储。

## 模块职责

### hk-auth

负责登录认证、令牌生成、登录信息处理与认证相关日志能力。

### hk-gateway

负责统一入口、路由转发、验证码校验、黑名单过滤和安全拦截。

### hk-system

负责平台核心业务，包括组织、权限、字典、参数、公告等系统能力。

### hk-job

负责定时任务调度与执行日志管理。

### hk-file

负责文件上传、访问及文件存储扩展。

### hk-monitor

负责服务监控与状态展示。

## 本次改造说明

当前仓库已完成以下统一调整：

- Maven 依赖与模块坐标中的 `ruoyi` 已替换为 `hk`
- 项目目录中的 `ruoyi-*` 已替换为 `hk-*`
- Java 包名已从 `com.ruoyi` 迁移为 `com.hk`
- 启动类已从 `RuoYi*Application` 调整为 `Hk*Application`
- 已移除 `hk-modules` 聚合层，业务模块提升到根目录同级
- 已删除 `hk-gen` 模块及相关路由、脚本、初始化配置引用

## 后续建议

- 执行一轮完整联调，重点检查 Nacos 配置项、网关路由名和 Docker 部署链路
- 视需要继续统一 SQL 示例数据、默认文案和历史资源命名
- 增加构建验证和回归测试，降低后续重构风险
