# hk-message 消息平台

`hk-message` 是消息能力聚合模块，消息表统一由 `hk-system` 持有，业务模块不直接访问消息表。

## 模块职责

- `hk-message-core`：消息模型、注解、SpEL、模板渲染器和扩展接口。
- `hk-message-spring`：`@MessageSend` AOP、`@MessageListener` 注册和 Spring 自动配置。
- `hk-message-remote`：通过 `hk-api-system` 调用 `hk-system` 的模板、发件箱和消费记录接口。
- `hk-message-channel`：MQ、邮件、短信和 Redis Streams 通道适配器。

## 业务模块依赖

需要发送或消费消息的业务模块引入：

```xml
<dependency>
    <groupId>com.hk</groupId>
    <artifactId>hk-message-spring</artifactId>
</dependency>
<dependency>
    <groupId>com.hk</groupId>
    <artifactId>hk-message-remote</artifactId>
</dependency>
<dependency>
    <groupId>com.hk</groupId>
    <artifactId>hk-message-channel</artifactId>
</dependency>
```

MQ、短信和邮件均提供客户端 SPI，业务模块按供应商实现 `MessageMqClient`、`MessageSmsClient` 或 `MailMessageClient` Bean；这些客户端会作为 `MessageClientStrategy` 被统一注册并由通用通道分发。邮件默认提供基于 Spring Mail 的实现，Redis 使用 Redis Streams。

RocketMQ、Redis Streams、飞书、企业微信和钉钉均提供了可直接使用的发送策略；也可以实现 `MessageClientStrategy` 或对应客户端 SPI 后接入其他平台，无需修改 `MessageChannelAutoConfiguration`。

## 发送消息

```java
@MessageSend(
        businessType = "ORDER_CREATED",
        topic = "order.created",
        templateCode = "ORDER_CREATED_NOTICE",
        payload = "#result",
        receivers = "#result.mobile",
        channels = {MessageChannelType.MQ, MessageChannelType.MAIL}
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
        channels = {MessageChannelType.THIRD_PARTY},
        sendType = "feishu"
)
public OrderVO createOrder(OrderDTO dto) {
    return orderService.create(dto);
}
```

`sendType` 用于在第三方外部消息通道下选择具体发送类型，内置支持 `feishu`、`wechatWork` 和 `dingTalk`。其他模块只需要注册实现 `ThirdPartyMessageClient` 的 Spring Bean，即可通过自定义 `sendType` 接入新的第三方平台。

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
      rocket-mq:
        enabled: true
        name-server: ${ROCKETMQ_NAME_SERVER:localhost:9876}
        producer-group: hk-message-producer
        send-timeout-millis: 3000
```

消息主题匹配 `webhook-urls` 中的键时使用指定机器人，否则使用默认 Webhook。飞书和钉钉配置 `secret` 后自动生成签名；企业微信会将 `receivers` 作为 `mentioned_list` 发送。RocketMQ 的 `topic` 来自 `@MessageSend.topic`，消息信封会以 JSON 形式发送。

注解中的表达式用于提取业务数据，数据库模板不执行 SpEL。方法返回值可为任意类型，使用 `#result` 或具体属性路径提取；模板渲染器最终将内容转换为字符串。

## 消费消息

```java
@MessageListener(
        businessType = "ORDER_CREATED",
        topic = "order.created",
        consumerCode = "inventory-service"
)
public void consume(MessageEnvelope envelope, OrderCreatedEvent event) {
    inventoryService.freeze(event);
}
```

MQ 或 Redis Streams 的底层监听器接收消息后，调用 `MessageListenerRegistry.dispatch` 完成统一分发。消费记录通过 `hk-system` 远程接口保存，并以 `message_id + consumer_code` 做幂等控制。

## 模板占位符

模板表 `sys_message_template` 的 `title` 和 `content` 支持以下占位符：

- `${payload.userName}`：读取业务数据属性。
- `${context.traceId}`：读取消息上下文属性。
- `${sys.now}`、`${sys.date}`、`${sys.time}`：读取当前时间。
- `${sys.now:yyyy-MM-dd HH:mm:ss}`：按格式输出时间。
- `${sys.uuid}`：生成 UUID。
- `${sys.userId}`、`${sys.tenantId}`：读取当前用户和租户标识。

模板通过 `/internal/message/template` 远程查询，发件箱写入通过 `/internal/message/outbox` 完成，消费记录通过 `/internal/message/consume` 完成。表结构位于 `sql/ry_20260724_message.sql`。
