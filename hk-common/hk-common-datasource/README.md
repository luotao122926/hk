# 服务级多数据源

## 设计边界

- 每个服务维护自己的数据源配置，不再从 `hk-system` 或数据库配置表加载连接信息。
- `hk-common-datasource` 只提供 Dynamic Datasource、Druid、`@Master`、`@Slave` 和 MyBatis-Plus 审计字段自动填充能力。
- 数据源在服务启动时由 Dynamic Datasource Starter 根据当前服务的 Nacos 或 YAML 配置创建。
- 不使用 `sys_data_source_config`、运行时连接池刷新、RocketMQ/Redis 广播或 `system` 请求头切换数据源。
- 服务之间的数据源配置完全隔离，一个服务的配置变化不会修改其他服务的连接池。

## 配置示例

每个服务在自己的 Nacos 配置或环境配置文件中维护以下内容：

```yaml
spring:
  datasource:
    dynamic:
      primary: master
      strict: true
      grace-destroy: true
      datasource:
        master:
          driver-class-name: com.mysql.cj.jdbc.Driver
          url: jdbc:mysql://127.0.0.1:3306/hk_service
          username: ${DB_MASTER_USERNAME}
          password: ${DB_MASTER_PASSWORD}
          type: com.alibaba.druid.pool.DruidDataSource
        slave_1:
          driver-class-name: com.mysql.cj.jdbc.Driver
          url: jdbc:mysql://127.0.0.1:3306/hk_service
          username: ${DB_SLAVE_USERNAME}
          password: ${DB_SLAVE_PASSWORD}
          type: com.alibaba.druid.pool.DruidDataSource
```

`master` 是默认主数据源。以 `slave_` 开头的数据源属于 `slave` 组，`@Slave` 会在该组内按照 Dynamic Datasource 的负载均衡规则选择连接；没有从库的服务可以不配置 `slave_1`，但不得调用带有 `@Slave` 的方法。

## 使用方式

```java
@Master
public SysUser selectForUpdate(Long userId) {
    return getById(userId);
}

@Slave
public SysUser selectReadOnly(Long userId) {
    return getById(userId);
}
```

- 写操作、事务操作和要求读己之写的查询使用 `@Master` 或默认数据源。
- 允许复制延迟的只读查询使用 `@Slave`。
- 同一事务内不要从主库切换到从库；Spring 事务获取连接后再切换数据源不会改变已绑定的连接。
- 服务只有一个数据源时仅配置 `master`，业务代码无需添加注解。

## 配置发布

数据源配置跟随当前服务的配置中心发布流程生效。修改连接信息后重启或滚动发布该服务，不再通过业务消息热刷新连接池。

## 旧架构迁移

1. 将每个服务需要的主库、从库连接迁移到该服务独立的 Nacos/YAML 配置。
2. 检查原有 `system` 请求头切库调用，将跨系统数据访问改为调用数据所属服务的 API。
3. 部署全部服务并验证主从连接后，执行 `sql/ry_20260730_drop_data_source_config.sql` 删除旧配置表。
4. 删除旧的数据源配置菜单、页面及权限数据；后端 `/system/dataSourceConfig/**` 接口已经移除。
