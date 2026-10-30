# MPS 服务迁移

本文件前半部分记录历史 demand → mps 服务更名。当前客户、订单、需求已迁入 basic-data，部署这些业务时以末尾“基础业务迁移至 basic-data”为准。

原 demand 服务现统一使用 mps 标识；需求实体、需求表和 Excel 业务编码 demand 保持业务含义。

| 项目 | 新名称或路径 |
| --- | --- |
| 后端模块与构建产物 | hk-mps / hk-mps.jar |
| Java 包与启动类 | com.hk.mps / HkMpsApplication |
| 注册服务名 | mps |
| 前端 workspace | hk-ui/apps/mps / @hk/mps |
| 前端部署入口 | /hk/mps/ |
| 网关 API 服务前缀 | /mps |
| 客户、订单、需求列表 | /mps/customer/list、/mps/salesOrder/list、/mps/demand/list |
| 页面组件前缀 | hk-mps/ |
| 部署目录 | deploy/backend/mps、deploy/frontend/mps |

## 构建

```shell
mvn -pl hk-mps -am -DskipTests package
cd hk-ui
npm install
npm run build:mps
```

## 历史更名发布顺序

1. 在 Nacos 中复制对应环境的 application-demand-dev.yml、application-demand-test.yml、application-demand-prod.yml 为 application-mps-对应环境.yml。local 沿用 dev 配置。检查配置中的日志、Mapper 路径、服务名及上下文路径覆盖项，Mapper 包应为 com.hk.mps，资源路径应为 mapper/mps。配置值中的业务表 demand 不修改。
2. 将网关中原 /demand/** -> lb://demand 路由改为 /mps/** -> lb://mps，保留原有 StripPrefix 等过滤器及外层 /hk/api 处理方式。仓库未包含线上网关路由，需同步发布配置。
3. 停止旧 demand 实例，在中心库执行 `sql/mysql/hk/02_页面与资源/DML.sql` 中“历史 demand 服务资源更名为 mps”区段，以及 `sql/mysql/hk/08_工作流业务/DML.sql` 的历史需求服务标识更名区段。只更新资源和服务标识，不重建业务表、不更改权限关系 ID。若 sys_system 已有 mps 记录，应先核对并处理重复系统编码。
4. 发布 hk-mps.jar 及前端 /hk/mps/ 产物，使用更新后的 Nginx 配置。旧部署目录中的 config、文件及日志按需迁移至 mps 目录，不同时启动旧服务。
5. 工作流使用服务名常量，需重新构建并发布工作流服务。更新页面权限缓存或重新登录，检查 Nacos 注册、列表查询、客户下拉、枚举查询和 Excel 导入导出。

本次迁移更改访问路径；已有调用方、书签及外部数据源地址也需同步改为新地址。仓库修改不会自动修改运行中的 Nacos、数据库、容器或 Jenkins 作业参数。


## 基础业务迁移至 basic-data

1. 构建并发布 hk-basic-data.jar；三项业务原表及数据源不变，无需重建数据库表。
2. 在主库执行 `sql/mysql/hk/02_页面与资源/DML.sql` 中“客户、客户订单行、其他需求迁移至 basic-data”区段，保留原页面身份及权限关系，只迁移组件路径、关联接口地址及数据权限冗余地址。该区段支持已执行或尚未执行 demand → mps 更名的环境。
3. 构建并发布前端 basic-data、platform、system 和 mps。页面、表单、组合式函数的唯一实现位于 apps/basic-data；旧 mps 前端入口复用新页面。
4. 外部调用方将 `/mps/customer`、`/mps/salesOrder`、`/mps/demand` 改为对应 `/basic-data` 地址，公共 Excel 接口也使用 basic-data。网关复用已有 basic-data 路由。
5. 重新登录，核验三页列表、详情、保存、客户选项及 Excel；mps 后端保留主生产计划服务骨架。

后续只维护上述功能 DML，不新增迁移文件；历史服务更名区段必须先于基础业务迁移区段执行，避免覆盖当前页面组件归属。
