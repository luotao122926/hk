# hk-common-message 三级通道架构

## 设计目标

消息平台使用“总通道、一级通道、次级发送器”三级结构：

- 业务模块只调用 `MessagePublisher`，不接触具体通道和客户端。
- 总通道统一完成消息命令校验、模板渲染、序列化、Outbox 首次保存和一级路由。
- 一级通道提取同类消息的公共校验、单次发送、Outbox 状态回写和次级发送器选择。
- 次级发送器只调用具体中间件、供应商 SDK 或协议接口。
- 消息消费独立于发送链路，统一进入消费模板和 `MessageConsumerRegistry`。

## 总体架构图

```mermaid
flowchart TB
    Business["业务模块"] --> Publisher["DefaultMessagePublisher<br/>总通道"]
    Publisher --> Local["LocalMessageChannel<br/>一级通道"]
    Publisher --> MQ["MqMessageChannel<br/>一级通道"]
    Publisher --> Redis["RedisMessageChannel<br/>一级通道"]
    Publisher --> Mail["MailMessageChannel<br/>一级通道"]
    Publisher --> SMS["SmsMessageChannel<br/>一级通道"]
    Publisher --> Third["ThirdPartyMessageChannel<br/>一级通道"]

    Local --> LocalSpringEvent["SpringEventLocalMessageSender<br/>次级发送器"]
    LocalSpringEvent --> Dispatcher["MessageInboundDispatcher"]
    MQ --> RocketMQ["RocketMqMessageClient<br/>次级发送器"]
    MQ -.-> RabbitMQ["RabbitMqMessageClient<br/>扩展示例"]
    MQ --> Kafka["KafkaMessageClient<br/>次级发送器"]
    Redis --> PubSub["RedisPubSubMessageSender<br/>次级发送器"]
    Mail --> SpringMail["DefaultMailMessageClient<br/>次级发送器"]
    SMS -.-> SmsVendor["供应商短信客户端"]
    Third --> DingTalk["DingTalkWebhookMessageClient"]
    Third --> Feishu["FeishuWebhookMessageClient"]
    Third --> Wechat["WechatWorkWebhookMessageClient"]
```

虚线节点表示后续可增加的实现，不是当前默认注册组件。

## 类关系图

```mermaid
classDiagram
    class MessagePublisher {
        <<interface>>
        +publish(MessageCommand)
        +resend(MessageEnvelope)
        +hasChannel(MessageChannelType) boolean
    }

    class DefaultMessagePublisher {
        -Map~MessageChannelType, MessageChannel~ channels
        +publish(MessageCommand)
        +resend(MessageEnvelope)
        -registerChannel(MessageChannel)
        -dispatch(MessageChannelType, MessageEnvelope)
    }

    class MessageChannel {
        <<interface>>
        +getType() MessageChannelType
        +send(MessageEnvelope)
    }

    class AbstractMessageChannel {
        +send(MessageEnvelope)
        #validate(MessageEnvelope)
        #beforeSend(MessageEnvelope)
        #doSend(MessageEnvelope)*
    }

    class AbstractMessageSendingChannel {
        #doSend(MessageEnvelope)
        #sendOnce(MessageEnvelope)*
    }

    class AbstractProviderMessageChannel~S~ {
        -Map~String, S~ senders
        #sendOnce(MessageEnvelope)
        #beforeProviderSend(S, MessageEnvelope)
        -selectSender(String) S
    }

    class MqMessageChannel
    class MessageMqClient {
        <<interface>>
        +getSendType() String
        +send(MessageEnvelope)
    }
    class RocketMqMessageClient
    class KafkaMessageClient

    MessagePublisher <|.. DefaultMessagePublisher
    MessageChannel <|.. AbstractMessageChannel
    AbstractMessageChannel <|-- AbstractMessageSendingChannel
    AbstractMessageSendingChannel <|-- AbstractProviderMessageChannel
    AbstractProviderMessageChannel <|-- MqMessageChannel
    MessageMqClient <|.. RocketMqMessageClient
    MessageMqClient <|.. KafkaMessageClient
    DefaultMessagePublisher o-- MessageChannel
    MqMessageChannel o-- MessageMqClient
```

## 两级模板方法

### 总通道模板

`DefaultMessagePublisher.publish` 是外部唯一入口，固定执行以下步骤：

```text
校验 MessageCommand
  -> 遍历 MessageTarget
  -> 每个目标生成独立 deliveryId 和 MessageEnvelope
  -> 按目标一级通道查询并渲染模板
  -> 每个目标保存一条 PENDING 状态的 Outbox
  -> 从一级通道注册表选择 MessageChannel
  -> 调用 MessageChannel.send
```

总通道的一级注册键是 `MessageChannelType`。同一个类型出现两个一级通道时启动失败，避免 Bean 顺序决定实现。

### 一级通道模板

`AbstractMessageChannel.send` 使用模板方法固定公共步骤：

```text
校验 MessageEnvelope 公共字段
  -> 校验 envelope.channel 与当前通道一致
  -> 执行通道前置处理
  -> 执行差异发送行为 doSend
```

LOCAL 与其他一级通道一样继承 `AbstractProviderMessageChannel`，通过 `sendType` 选择 `LocalMessageSender`。
内置 `SpringEventLocalMessageSender` 使用本地执行器调用 `MessageInboundDispatcher` 完成进程内分发，并等待实际分发结果后再回写发送状态。

### 次级发送器模板

`AbstractProviderMessageChannel` 在一级通道内部执行：

```text
根据 sendType 选择次级发送器
  -> 执行当前一级通道的公共参数校验
  -> 调用次级发送器 send
```

当一级通道只有一个次级发送器时，`sendType` 可以为空；存在多个次级发送器时必须显式指定。
发送类型忽略大小写，空编码、类型不匹配和重复编码都会在注册或发送阶段明确失败。

## 发送时序图

```mermaid
sequenceDiagram
    participant B as 业务模块
    participant P as DefaultMessagePublisher
    participant O as MessageOutboxGateway
    participant M as MqMessageChannel
    participant R as RocketMqMessageClient
    participant RMQ as RocketMQ

    B->>P: publish(MessageCommand)
    P->>P: 校验、模板渲染、构建信封
    P->>O: save(MessageEnvelope)
    P->>M: send(MessageEnvelope)
    M->>M: 公共字段和通道类型校验
    M->>O: markSending
    M->>M: sendOnce(MessageEnvelope)
    M->>M: 根据 sendType 选择 RocketMQ
    M->>M: 校验 MQ Topic
    M->>R: send(MessageEnvelope)
    R->>RMQ: Producer.send(Message)
    alt 发送成功
        RMQ-->>R: SEND_OK
        M->>O: markSuccess
    else 发送失败
        RMQ-->>R: 异常
        M->>O: markFailure
    end
```

`MessagePublisher.publish` 返回表示消息已经提交给一级通道，不表示外部中间件一定发送成功。最终结果以 Outbox 状态为准。

## 消息表重发流程

发送失败后不会启动后台重试线程。人工接口或后续可选的定时扫描都必须调用同一个 Outbox 重发服务：

```mermaid
sequenceDiagram
    participant A as 管理端或调度入口
    participant S as SysMessageServiceImpl
    participant DB as sys_message_outbox
    participant P as MessagePublisher
    participant C as MessageChannel

    A->>S: resendOutbox(outboxId)
    S->>DB: 原子更新 FAILED -> SENDING，并增加 retry_count
    alt 领取失败
        DB-->>S: 影响行数 0
        S-->>A: 拒绝重复重发
    else 领取成功
        DB-->>S: 影响行数 1
        S->>P: resend(原 deliveryId 的 MessageEnvelope)
        P->>C: send
        C->>DB: SUCCESS 或 FAILED
    end
```

`retry_count` 只记录从消息表发起的重发次数。每次重发复用原 Outbox 和 `deliveryId`，消费侧继续依靠该标识进行幂等领取。

## LOCAL 调用流程

```mermaid
sequenceDiagram
    participant B as 业务模块
    participant P as DefaultMessagePublisher
    participant O as MessageOutboxGateway
    participant L as LocalMessageChannel
    participant S as SpringEventLocalMessageSender
    participant E as TaskExecutor
    participant D as AbstractMessageConsumeTemplate

    B->>P: publish(MessageCommand)
    P->>P: 构建 MessageEnvelope
    P->>O: save(MessageEnvelope)
    P->>L: send(MessageEnvelope)
    L->>S: send(MessageEnvelope)
    S->>E: submit 并等待结果
    E->>D: dispatch(MessageEnvelope)
```

## 消费调用流程

发送通道不直接调用业务消费者。LOCAL、MQ 和 Redis 入站适配器最终都进入统一消费入口：

```mermaid
flowchart LR
    LocalInbound["SpringEventLocalMessageSender"] --> Dispatcher["MessageInboundDispatcher"]
    MqInbound["MQ Consumer"] --> Dispatcher
    RedisInbound["RedisPubSubMessageSubscriber"] --> Dispatcher
    Dispatcher --> Template["AbstractMessageConsumeTemplate"]
    Template --> State["MessageConsumeGateway<br/>deliveryId 状态领取"]
    Template --> Registry["MessageConsumerRegistry"]
    Registry --> Consumer["类级 @MessageListener + MessageConsumer"]
```

基础设施消费幂等由 `messageId + consumerCode` 控制。业务侧仍应使用自身状态或唯一键保证业务幂等。

### 自定义消费接口

业务消费者必须使用类级 `@MessageListener` 并实现 `MessageConsumer`，不需要继承消费模板，也不能自行修改消息表状态：

```java
@Component
@MessageListener(
        businessType = "ORDER_CREATED",
        topic = "order.created",
        consumerCode = "order-created"
)
public class OrderCreatedMessageConsumer implements MessageConsumer {

    @Override
    public void consume(MessageConsumeContext context) {
        MessageEnvelope envelope = context.getEnvelope();
        orderService.handle(envelope.getPayloadJson());
    }
}
```

`MessageConsumerRegistry` 只注册同时满足类级注解和接口约束的标准消费者，缺少任一声明都会在应用启动时失败。统一模板固定执行：

```text
deliveryId 原子领取
  -> consumeRequired 判断
  -> messageId + consumerCode 幂等校验
  -> MessageConsumer.consume
  -> 保存消费者明细
  -> 回写投递消费状态 SUCCESS / FAILED / DUPLICATE / NOT_REQUIRED
```

发送状态与消费状态相互独立。数据库事务只包围领取和状态回写，不覆盖业务消费执行过程。

## 核心代码流转

```text
MessageCommand
  -> DefaultMessagePublisher.publish
  -> MessageTemplateRenderer.render
  -> MessageEnvelope
  -> MessageOutboxGateway.save
  -> DefaultMessagePublisher.dispatch
  -> AbstractMessageChannel.send
  -> AbstractMessageSendingChannel.doSend
  -> AbstractProviderMessageChannel.sendOnce
  -> MessageChannelSender.send
  -> 具体 SDK
```

失败回写链路：

```text
具体 SDK 抛出异常
  -> AbstractMessageSendingChannel
  -> MessageOutboxGateway.markFailure
  -> 消息保持 FAILED，等待消息表重发入口领取
```

## 开发示例：增加 RabbitMQ 次级实现

增加 MQ 的具体实现时不修改总通道和 `MqMessageChannel`，只实现 `MessageMqClient`：

```java
@Component
@ConditionalOnBean(RabbitTemplate.class)
public class RabbitMqMessageClient implements MessageMqClient {

    private final RabbitTemplate rabbitTemplate;

    public RabbitMqMessageClient(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Override
    public String getSendType() {
        return "rabbitMq";
    }

    @Override
    public void send(MessageEnvelope envelope) {
        rabbitTemplate.convertAndSend(envelope.getTopic(), envelope);
    }
}
```

调用方选择 RabbitMQ：

```java
messagePublisher.publish(MessageCommand.builder()
        .messageId("order:10001:created")
        .businessType("ORDER_CREATED")
        .topic("order.created")
        .payload(orderEvent)
        .targets(List.of(new MessageTarget(
                MessageChannelType.MQ, "rabbitMq", true)))
        .build());
```

RocketMQ 与 RabbitMQ 同时存在时，调用方必须指定 `sendType`；只有一个 MQ 客户端时可以省略。

## 开发示例：增加新的一级通道

假设增加站内 WebSocket 通道：

1. 在 `MessageChannelType` 增加 `WEBSOCKET`。
2. 定义 `WebSocketMessageSender extends MessageChannelSender`，固定返回 `WEBSOCKET`。
3. 实现一个或多个次级发送器。
4. 创建 `WebSocketMessageChannel extends AbstractProviderMessageChannel<WebSocketMessageSender>`。
5. 在自动配置中按 `WebSocketMessageSender` 是否存在注册一级通道。

业务模块仍只调用 `MessagePublisher.publish`，不需要了解新增类。

## 注册和失败规则

| 场景                     | 处理方式                                          |
|------------------------|-----------------------------------------------|
| 一级通道类型重复               | 应用启动失败                                        |
| 次级发送器 `sendType` 重复    | 一级通道创建失败                                      |
| 次级发送器归属错误              | 一级通道创建失败                                      |
| 请求未配置一级通道              | Outbox 标记失败并抛出异常                              |
| 多个次级发送器但未指定 `sendType` | 异步发送失败并写入 Outbox                              |
| 具体发送器抛出异常              | Outbox 标记为 `FAILED`，不执行通道内自动重试                |
| Outbox 失败消息重发          | 原子更新 `FAILED -> SENDING` 后复用原 `deliveryId` 发送 |
| LOCAL 发送               | 保存集中式 Outbox 并回写成功/失败状态                       |
| Redis Pub/Sub 无在线订阅者   | 本次发送失败并写入 Outbox，不自动补发                        |

## 扩展约束

- 总通道不得包含 RocketMQ、Redis 或供应商判断。
- 一级通道不得直接依赖其他一级通道。
- 次级发送器不得保存 Outbox、启动后台发送线程或调用业务消费者。
- `sendType` 只选择同一一级通道内部的具体实现，不能跨通道路由。
- 入站消费适配器与出站发送器保持分离。
- 新增次级实现优先实现对应 SPI，不修改总通道和一级通道。

## 次级通道发送与监听示例

本节按照“一级通道 -> 次级发送器”的方式说明各类消息的发送方式。业务侧统一调用 `MessagePublisher.publish`，通过
`MessageTarget` 同时声明一级通道、次级发送类型和是否需要消费。每个目标生成独立发送记录。

### LOCAL 本地消息

LOCAL 使用与其他通道一致的一级通道和次级发送器结构。内置次级发送器类型为 `LOCAL_SPRING_EVENT_SEND_TYPE`，发送时进入统一
Outbox 状态链路，并且只执行一次发送。

```java
messagePublisher.publish(MessageCommand.builder()
        .messageId("local:order:10001")
        .businessType("ORDER_CREATED")
        .topic("order.created")
        .payload(orderEvent)
        .targets(List.of(new MessageTarget(
                MessageChannelType.LOCAL, LOCAL_SPRING_EVENT_SEND_TYPE, true)))
        .build());
```

LOCAL 消息会直接进入 `MessageInboundDispatcher`，业务使用标准消费者：

```java
@Component
@MessageListener(
        businessType = "ORDER_CREATED",
        topic = "order.created",
        consumerCode = "orderLocalConsumer"
)
public class OrderLocalMessageConsumer implements MessageConsumer {

    @Override
    public void consume(MessageConsumeContext context) {
        localOrderService.handle(context.getEnvelope().getPayloadJson());
    }
}
```

消费者通过 `MessageConsumeContext` 读取信封、`deliveryId` 和 `consumerCode`；业务载荷由消费者按自身协议反序列化。

### MQ - RocketMQ

RocketMQ 的次级发送器是 `RocketMqMessageClient`，发送类型为 `rocketMq`。它会将 `MessageEnvelope` 序列化为 RocketMQ
`Message`，其中：

- `topic` 使用 `envelope.topic`
- `keys` 使用 `envelope.messageId`
- `tags` 使用 `envelope.businessType`
- 队列分组键使用 `envelope.group`，未提供时使用 `default`

```java
messagePublisher.publish(MessageCommand.builder()
        .messageId("mq:order:10001")
        .businessType("ORDER_CREATED")
        .topic("order.created")
        .group("order-10001")
        .payload(orderEvent)
        .targets(List.of(new MessageTarget(
                MessageChannelType.MQ, "rocketmq", true)))
        .build());
```

当前代码已经提供 RocketMQ 发送端和入站订阅器。自定义 RocketMQ 入站适配器时，只需要把收到的消息转换为 `MessageEnvelope` 后交给
`MessageInboundDispatcher`：

```java
@Component
public class RocketMqInboundMessageConsumer {

    private final ObjectMapper objectMapper;

    private final MessageInboundDispatcher inboundDispatcher;

    public RocketMqInboundMessageConsumer(ObjectMapper objectMapper,
                                          MessageInboundDispatcher inboundDispatcher) {
        this.objectMapper = objectMapper;
        this.inboundDispatcher = inboundDispatcher;
    }

    public void consume(byte[] body) throws IOException {
        MessageEnvelope envelope = objectMapper.readValue(body, MessageEnvelope.class);
        inboundDispatcher.dispatch(envelope);
    }
}
```

RocketMQ 入站消息同样使用标准消费者，写法与 LOCAL 无差异：

```java
@Component
@MessageListener(
        businessType = "ORDER_CREATED",
        topic = "order.created",
        consumerCode = "orderRocketMqConsumer"
)
public class OrderRocketMqConsumer implements MessageConsumer {

    @Override
    public void consume(MessageConsumeContext context) {
        orderService.handle(context.getEnvelope().getPayloadJson());
    }
}
```

### MQ - Kafka

Kafka 的内置次级发送器是 `KafkaMessageClient`，发送类型为 `kafka`。它使用 `messageId` 作为 Kafka 消息键，将完整
`MessageEnvelope` 序列化为 JSON 字节发送，并等待 Broker 确认后返回。

```java
messagePublisher.publish(MessageCommand.builder()
        .messageId("mq:kafka:order:10001")
        .businessType("ORDER_CREATED")
        .topic("order.created")
        .payload(orderEvent)
        .targets(List.of(new MessageTarget(
                MessageChannelType.MQ, "kafka", true)))
        .build());
```

Kafka 入站订阅器关闭自动提交，每次成功进入 `MessageInboundDispatcher` 后提交当前偏移量；统一分发返回失败或抛出异常时回退偏移量并退避，等待
Kafka 再次投递。业务监听仍使用标准消费者：

```java
@Component
@MessageListener(
        businessType = "ORDER_CREATED",
        topic = "order.created",
        consumerCode = "orderKafkaConsumer"
)
public class OrderKafkaConsumer implements MessageConsumer {

    @Override
    public void consume(MessageConsumeContext context) {
        orderService.handle(context.getEnvelope().getPayloadJson());
    }
}
```

广播模式为每个实例生成独立消费者组，要求显式配置稳定且唯一的 `consumer-instance-id`。共享模式使用统一消费者组，由 Kafka
在实例之间分摊消息。

### MQ - 自定义 RabbitMQ

新增 MQ 次级发送器不需要修改 `MqMessageChannel`，只需要实现 `MessageMqClient` 并注册为 Spring Bean。

```java
@Component
public class RabbitMqMessageClient implements MessageMqClient {

    private final RabbitTemplate rabbitTemplate;

    public RabbitMqMessageClient(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Override
    public String getSendType() {
        return "rabbitMq";
    }

    @Override
    public void send(MessageEnvelope envelope) {
        rabbitTemplate.convertAndSend(envelope.getTopic(), envelope);
    }
}
```

业务发送时指定 `sendType`：

```java
messagePublisher.publish(MessageCommand.builder()
        .messageId("mq:rabbit:order:10001")
        .businessType("ORDER_CREATED")
        .topic("order.created")
        .payload(orderEvent)
        .targets(List.of(new MessageTarget(
                MessageChannelType.MQ, "rabbitMq", true)))
        .build());
```

如果需要 RabbitMQ 监听，同样把外部消息转换为 `MessageEnvelope` 后交给统一分发器：

```java
@Component
public class RabbitMqInboundMessageListener {

    private final MessageInboundDispatcher inboundDispatcher;

    public RabbitMqInboundMessageListener(MessageInboundDispatcher inboundDispatcher) {
        this.inboundDispatcher = inboundDispatcher;
    }

    @RabbitListener(queues = "order.created")
    public void consume(MessageEnvelope envelope) {
        inboundDispatcher.dispatch(envelope);
    }
}
```

### Redis Pub/Sub

Redis Pub/Sub 的次级发送器是 `RedisPubSubMessageSender`。发送时会根据 `RedisPubSubMessageProperties` 生成实际频道：

```text
channel = hk.message.redis.channel-prefix + topicMappings[logicalTopic]
```

逻辑主题不能为空。配置了 `topic-mappings` 时使用映射后的物理主题；Redis 消费者只订阅 `consumer-topics`
中显式声明的物理主题，不使用默认主题或通配订阅。

```java
messagePublisher.publish(MessageCommand.builder()
        .messageId("redis:order:10001")
        .businessType("ORDER_CREATED")
        .topic("order.created")
        .payload(orderEvent)
        .targets(List.of(new MessageTarget(
                MessageChannelType.REDIS, "redisPubSub", true)))
        .build());
```

Redis Pub/Sub 已提供入站订阅能力，`RedisPubSubMessageSubscriber` 收到消息后会反序列化为 `MessageEnvelope` 并调用
`MessageInboundDispatcher`。业务只需要定义标准消费者：

```java
@Component
@MessageListener(
        businessType = "ORDER_CREATED",
        topic = "order.created",
        consumerCode = "orderRedisConsumer"
)
public class OrderRedisMessageConsumer implements MessageConsumer {

    @Override
    public void consume(MessageConsumeContext context) {
        orderService.handle(context.getEnvelope().getPayloadJson());
    }
}
```

### MAIL - Spring Mail

邮件通道的默认次级发送器是 `DefaultMailMessageClient`，发送类型为 `springMail`。发送时会使用 `JavaMailSender`，收件人来自
`MessageCommand.receivers`，标题和正文来自模板渲染结果或 payload 序列化内容。

```java
messagePublisher.publish(MessageCommand.builder()
        .messageId("mail:order:10001")
        .businessType("ORDER_CREATED")
        .topic("order.created")
        .templateCode("ORDER_CREATED_MAIL")
        .payload(orderEvent)
        .receivers(List.of("user@example.com"))
        .targets(List.of(new MessageTarget(
                MessageChannelType.MAIL, "springMail", false)))
        .build());
```

邮件当前是出站通知通道，不提供内置入站监听。若后续需要接收邮件回执，可以新增独立的入站适配器，将回执事件转换为
`MessageEnvelope` 后调用 `MessageInboundDispatcher`。

### SMS - 短信供应商扩展

短信模块当前提供 `MessageSmsClient` 扩展接口，具体供应商通过实现该接口接入。默认发送类型为 `defaultSms`
，实际项目中建议每个供应商显式定义自己的 `sendType`。

```java
@Component
public class AliyunSmsMessageClient implements MessageSmsClient {

    private final AliyunSmsService aliyunSmsService;

    public AliyunSmsMessageClient(AliyunSmsService aliyunSmsService) {
        this.aliyunSmsService = aliyunSmsService;
    }

    @Override
    public String getSendType() {
        return "aliyunSms";
    }

    @Override
    public void send(MessageEnvelope envelope) {
        aliyunSmsService.send(
                envelope.getReceivers(),
                envelope.getTopic(),
                envelope.getPayloadJson()
        );
    }
}
```

业务发送时指定短信供应商：

```java
messagePublisher.publish(MessageCommand.builder()
        .messageId("sms:order:10001")
        .businessType("ORDER_CREATED")
        .topic("order.created")
        .templateCode("ORDER_CREATED_SMS")
        .payload(orderEvent)
        .receivers(List.of("13800000000"))
        .targets(List.of(new MessageTarget(
                MessageChannelType.SMS, "aliyunSms", false)))
        .build());
```

短信当前是出站通知通道，不提供内置入站监听。若供应商支持状态回调，可新增 Controller 接收回调，再转换为 `MessageEnvelope` 调用
`MessageInboundDispatcher`。

### THIRD_PARTY - 飞书

飞书次级发送器是 `FeishuWebhookMessageClient`，发送类型为 `feishu`。它使用飞书机器人 Webhook 发送文本消息，支持按照 `topic`
选择不同 Webhook 和签名密钥。

```java
messagePublisher.publish(MessageCommand.builder()
        .messageId("third:feishu:order:10001")
        .businessType("ORDER_CREATED")
        .topic("order.created")
        .payload(orderEvent)
        .targets(List.of(new MessageTarget(
                MessageChannelType.THIRD_PARTY, "feishu", false)))
        .build());
```

### THIRD_PARTY - 企业微信

企业微信次级发送器是 `WechatWorkWebhookMessageClient`，发送类型为 `wechatWork`。它使用企业微信机器人 Webhook 发送文本消息，
`receivers` 会映射为 `mentioned_list`。

```java
messagePublisher.publish(MessageCommand.builder()
        .messageId("third:wechat-work:order:10001")
        .businessType("ORDER_CREATED")
        .topic("order.created")
        .payload(orderEvent)
        .receivers(List.of("@all"))
        .targets(List.of(new MessageTarget(
                MessageChannelType.THIRD_PARTY, "wechatWork", false)))
        .build());
```

### THIRD_PARTY - 钉钉

钉钉次级发送器是 `DingTalkWebhookMessageClient`，发送类型为 `dingTalk`。它使用钉钉机器人 Webhook 发送文本消息，支持按照
`topic` 选择 Webhook 和签名密钥。

```java
messagePublisher.publish(MessageCommand.builder()
        .messageId("third:ding-talk:order:10001")
        .businessType("ORDER_CREATED")
        .topic("order.created")
        .payload(orderEvent)
        .receivers(List.of("13800000000"))
        .targets(List.of(new MessageTarget(
                MessageChannelType.THIRD_PARTY, "dingTalk", false)))
        .build());
```

第三方机器人当前都是出站通知通道，不提供内置入站监听。若第三方平台有事件回调，可新增回调 Controller，并按统一入口转发：

```java
@RestController
@RequestMapping("/message/callback/third-party")
public class ThirdPartyMessageCallbackController {

    private final MessageInboundDispatcher inboundDispatcher;

    public ThirdPartyMessageCallbackController(MessageInboundDispatcher inboundDispatcher) {
        this.inboundDispatcher = inboundDispatcher;
    }

    @PostMapping("/feishu")
    public void feishuCallback(@RequestBody ThirdPartyCallbackBody body) {
        MessageEnvelope envelope = MessageEnvelope.builder()
                .messageId(body.getEventId())
                .businessType(body.getBusinessType())
                .topic(body.getTopic())
                .payloadJson(body.getPayloadJson())
                .deliveryId(body.getEventId())
                .channel(MessageChannelType.THIRD_PARTY)
                .consumeRequired(true)
                .build();
        inboundDispatcher.dispatch(envelope);
    }
}
```
