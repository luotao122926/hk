# hk-common-message 消息平台

`hk-common-message` 是消息能力聚合模块，消息表统一由 `hk-system` 持有，业务模块不直接访问消息表。

## 模块职责

- `hk-common-message-core`：消息模型、注解、SpEL、模板渲染器和扩展接口。
- `hk-common-message-spring`：`@MessageSend` AOP、`@MessageListener` 注册、LOCAL 进程内通道和 Spring 自动配置。
- `hk-common-message-core`：包含消息模型、消息通道契约以及消息数据库实体、Mapper 和 Service。
- `hk-common-message-channel`：MQ、邮件、短信和 Redis Pub/Sub 通道适配器。

## 业务模块依赖

需要发送或消费消息的业务模块引入：

```xml
<dependency>
    <groupId>com.hk</groupId>
    <artifactId>hk-common-message-spring</artifactId>
</dependency>
<dependency>
    <groupId>com.hk</groupId>
    <artifactId>hk-common-message-core</artifactId>
</dependency>
<dependency>
    <groupId>com.hk</groupId>
    <artifactId>hk-common-message-channel</artifactId>
</dependency>
```

MQ、短信和邮件均提供次级发送器 SPI，业务模块按供应商实现 `MessageMqClient`、`MessageSmsClient` 或 `MailMessageClient`
Bean；对应一级通道只注册本类型发送器，并根据 `sendType` 选择具体实现。邮件默认提供基于 Spring Mail 的实现，Redis 使用
Pub/Sub 发布订阅。

RocketMQ、Kafka、Redis Pub/Sub、飞书、企业微信和钉钉均提供了可直接使用的次级发送器；也可以实现对应客户端 SPI
接入其他平台，无需修改总通道。详细设计、时序图和扩展示例参见 [ARCHITECTURE.md](./ARCHITECTURE.md)。

## 发送消息

```java
@MessageSend(
        businessType = "ORDER_CREATED",
        topic = "order.created",
        group = "order-10001",
        templateCode = "ORDER_CREATED_NOTICE",
        payload = "#result",
        receivers = "#result.mobile",
        channel = MessageChannelType.MQ,
        sendType = "rocketMq"
)
public OrderVO createOrder(OrderDTO dto) {
    return orderService.create(dto);
}
```

发送飞书或企业微信消息：

```java
@MessageSend(
        businessType = "ORDER_CREATED",
        topic = "order.created",
        templateCode = "ORDER_CREATED_NOTICE",
        payload = "#result",
        receivers = "#result.notifyUserIds",
        channel = MessageChannelType.THIRD_PARTY,
        sendType = "feishu"
)
public OrderVO createOrder(OrderDTO dto) {
    return orderService.create(dto);
}
```

`sendType` 用于在第三方外部消息通道下选择具体发送类型，内置支持 `feishu`、`wechatWork` 和 `dingTalk`。其他模块只需要注册实现
`ThirdPartyMessageClient` 的 Spring Bean，即可通过自定义 `sendType` 接入新的第三方平台。

第三方机器人配置：

```yaml
hk:
  message:
    third-party:
      feishu:
        enabled: true
        default-webhook-url: ${FEISHU_WEBHOOK_URL:}
        default-secret: ${FEISHU_WEBHOOK_SECRET:}
        webhook-urls:
          "order.created": ${FEISHU_ORDER_WEBHOOK_URL:}
        secrets:
          "order.created": ${FEISHU_ORDER_WEBHOOK_SECRET:}
      wechat-work:
        enabled: true
        default-webhook-url: ${WECHAT_WORK_WEBHOOK_URL:}
        webhook-urls:
          "order.created": ${WECHAT_WORK_ORDER_WEBHOOK_URL:}
      ding-talk:
        enabled: true
        default-webhook-url: ${DINGTALK_WEBHOOK_URL:}
        default-secret: ${DINGTALK_WEBHOOK_SECRET:}
```

RocketMQ 使用独立配置，不属于第三方通知配置：

```yaml
hk:
  message:
    mq:
      enabled: true
      consumer-enabled: true
      name-server: ${ROCKETMQ_NAME_SERVER:localhost:9876}
      producer-group: hk-message-producer
      consumer-group: hk-message-consumer
      topic-mappings:
        "hk-datasource-changed": hk-datasource-change-mq-topic
      consumer-topics:
        - hk-datasource-change-mq-topic
      consumer-tag-expression: "*"
      send-timeout-millis: 3000
```

`consumer-enabled` 仅控制 RocketMQ 入站消费；未启用时不会创建消费者，也不会校验消费组和主题。`topic-mappings` 将业务逻辑主题映射为
RocketMQ 自定义物理主题，`consumer-topics` 必须订阅映射后的物理主题。发送体中的 `group` 用于将同组消息稳定路由到同一队列，未提供时使用
`default`。

Kafka 是 MQ 一级通道中的内置次级通道，发送类型为 `kafka`，使用独立配置：

```yaml
hk:
  message:
    mq:
      kafka:
        enabled: true
        bootstrap-servers:
          - ${KAFKA_BOOTSTRAP_SERVER:localhost:9092}
        producer-client-id: hk-message-kafka-producer
        send-timeout-millis: 3000
        topic-mappings:
          "order.created": hk-order-created
        consumer-enabled: true
        consumer-client-id: hk-message-kafka-consumer
        consumer-group: hk-message-kafka-consumer
        consumer-instance-id: system-8201
        broadcast: true
        consumer-topics:
          - hk-order-created
        poll-timeout-millis: 1000
        consume-backoff-millis: 1000
        auto-offset-reset: latest
```

`enabled` 只控制 Kafka 发送客户端，`consumer-enabled` 只控制入站订阅器。两者均未启用时不会创建 Kafka 客户端，也不会校验
Kafka 配置。发送体中的 `group` 作为 Kafka record key，用于保持同组消息进入同一分区，未提供时使用 `default`。`broadcast=true`
时必须为每个服务实例配置稳定且唯一的 `consumer-instance-id`；框架据此隔离消费者组，使每个实例都能收到消息。设置为 `false`
时，同一 `consumer-group` 内的实例按 Kafka 共享消费规则分摊消息。

消息主题匹配 `webhook-urls` 中的键时使用指定机器人，否则使用默认 Webhook。飞书和钉钉配置 `secret` 后自动生成签名；企业微信会将
`receivers` 作为 `mentioned_list` 发送。RocketMQ 的 `topic` 来自 `@MessageSend.topic`，消息信封会以 JSON 形式发送。

注解中的表达式用于提取业务数据，数据库模板不执行 SpEL。方法返回值可为任意类型，使用 `#result` 或具体属性路径提取；模板渲染器最终将内容转换为字符串。

## 消费消息

```java
@Component
@MessageListener(
        businessType = "ORDER_CREATED",
        topic = "order.created",
        consumerCode = "inventory-service"
)
public class InventoryMessageConsumer implements MessageConsumer {

    @Override
    public void consume(MessageConsumeContext context) {
        inventoryService.freeze(context.getEnvelope().getPayloadJson());
    }
}
```

LOCAL、MQ 或 Redis Pub/Sub 的底层监听器接收消息后，调用 `MessageInboundDispatcher` 进入统一消费模板。消费者必须同时使用类级
`@MessageListener` 并实现 `MessageConsumer`，业务类只实现 `consume`。模板统一负责 `deliveryId` 领取、消费状态回写，并以
`message_id + consumer_code` 控制业务幂等。

`MessageConsumeMode.BROADCAST` 用于需要每个 JVM 实例都执行的消息。广播消息不参与集中式领取、消费幂等记录和状态回写，发件箱消费状态记录为
`NOT_TRACKED`；Redis Pub/Sub 由每个在线订阅实例直接接收，RocketMQ 使用广播消费模式，Kafka 通过实例级消费者组分发到每个消费者实例。

Redis 通道将完整消息信封发布到显式映射的物理主题，监听容器只订阅配置的物理主题，不使用默认主题或通配订阅：

```yaml
hk:
  message:
    redis:
      consumer-enabled: true
      channel-prefix: "hk:message:"
      topic-mappings:
        "order.created": order:created
      consumer-topics:
        - order:created
```

以上配置实际发布并订阅的 Redis 频道为 `hk:message:order:created`。业务监听器仍使用逻辑主题 `order.created`，因此物理主题调整不会影响
`@MessageListener`。

通道发送只执行一次。发送失败后 Outbox 状态变为 `FAILED`，不会进入内存重试队列；需要重发时，通过消息管理接口原子领取失败记录并复用原
`deliveryId` 发送。

Redis Pub/Sub 只向在线订阅节点推送，不保存离线消息，也不提供消费确认和失败重投。发送时没有任何在线订阅者会按通道发送失败处理；消息已经推送后发生的节点宕机或消费异常仍不会由
Redis 自动补发。需要持久化、确认和故障恢复时应选择 MQ，而不是 REDIS。

LOCAL 使用 `LocalMessageChannel -> LocalMessageSender` 的标准两级结构。内置发送类型常量为 `LOCAL_SPRING_EVENT_SEND_TYPE`
，对应实现通过 Spring Event 模式和有界线程池完成节点内投递，并写入集中式发件箱记录发送状态。LOCAL
不提供节点故障恢复，适用于允许进程退出时丢失的本地任务。线程池可按应用容量调整：

```yaml
hk:
  message:
    local:
      core-pool-size: 2
      max-pool-size: 4
      queue-capacity: 1000
```

## 模板占位符

模板表 `sys_message_template` 的 `title` 和 `content` 支持以下占位符：

- `${payload.userName}`：读取业务数据属性。
- `${context.traceId}`：读取消息上下文属性。
- `${sys.now}`、`${sys.date}`、`${sys.time}`：读取当前时间。
- `${sys.now:yyyy-MM-dd HH:mm:ss}`：按格式输出时间。
- `${sys.uuid}`：生成 UUID。
- `${sys.userId}`、`${sys.tenantId}`：读取当前用户和租户标识。

模板、发件箱和消费记录通过消息组件自身的持久化服务访问，不再通过 Feign 回调 system 保存。当前表结构见
[`sql/mysql/hk/04_公共消息/DDL.sql`](../../sql/mysql/hk/04_公共消息/DDL.sql)，初始化范围见
[SQL 使用说明](../../sql/使用说明.md)。
