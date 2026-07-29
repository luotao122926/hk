# hk-message 三级通道架构

## 设计目标

消息平台使用“总通道、一级通道、次级发送器”三级结构：

- 业务模块只调用 `MessagePublisher`，不接触具体通道和客户端。
- 总通道统一完成消息命令校验、模板渲染、序列化、Outbox 首次保存和一级路由。
- 一级通道提取同类消息的公共校验、异步重试、Outbox 状态回写和次级发送器选择。
- 次级发送器只调用具体中间件、供应商 SDK 或协议接口。
- 消息消费独立于发送链路，统一进入 `MessageInboundDispatcher` 和 `MessageListenerRegistry`。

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

    Local --> SpringEvent["Spring Event"]
    MQ --> RocketMQ["RocketMqMessageClient<br/>次级发送器"]
    MQ -.-> RabbitMQ["RabbitMqMessageClient<br/>扩展示例"]
    MQ -.-> Kafka["KafkaMessageClient<br/>扩展示例"]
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

    class AbstractRetryingMessageChannel {
        -DelayQueue retryQueue
        #doSend(MessageEnvelope)
        #sendOnce(MessageEnvelope)*
        #nextRetryDelayMillis(int)*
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

    MessagePublisher <|.. DefaultMessagePublisher
    MessageChannel <|.. AbstractMessageChannel
    AbstractMessageChannel <|-- AbstractRetryingMessageChannel
    AbstractRetryingMessageChannel <|-- AbstractProviderMessageChannel
    AbstractProviderMessageChannel <|-- MqMessageChannel
    MessageMqClient <|.. RocketMqMessageClient
    DefaultMessagePublisher o-- MessageChannel
    MqMessageChannel o-- MessageMqClient
```

## 两级模板方法

### 总通道模板

`DefaultMessagePublisher.publish` 是外部唯一入口，固定执行以下步骤：

```text
校验 MessageCommand
  -> 遍历 channels
  -> 按当前一级通道查询并渲染模板
  -> 构建 MessageEnvelope
  -> 非 LOCAL 通道保存 Outbox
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

LOCAL 直接将 `doSend` 实现为 Spring Event 异步发布。外部通道继承
`AbstractRetryingMessageChannel`，将 `doSend` 固定为提交延迟队列。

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
    participant Q as 重试队列线程
    participant R as RocketMqMessageClient
    participant RMQ as RocketMQ

    B->>P: publish(MessageCommand)
    P->>P: 校验、模板渲染、构建信封
    P->>O: save(MessageEnvelope)
    P->>M: send(MessageEnvelope)
    M->>M: 公共字段和通道类型校验
    M->>Q: 提交 RetryTask
    Q->>M: sendOnce(MessageEnvelope)
    M->>M: 根据 sendType 选择 RocketMQ
    M->>M: 校验 MQ Topic
    M->>R: send(MessageEnvelope)
    R->>RMQ: Producer.send(Message)
    alt 发送成功
        RMQ-->>R: SEND_OK
        M->>O: markSuccess
    else 发送失败且可重试
        RMQ-->>R: 异常
        M->>O: markFailure(nextRetryTime)
        M->>Q: 重新提交 RetryTask
    else 超过重试次数
        M->>O: markFailure(null)
    end
```

`MessagePublisher.publish` 返回表示消息已经提交给一级通道，不表示外部中间件一定发送成功。最终结果以 Outbox 状态为准。

## LOCAL 调用流程

```mermaid
sequenceDiagram
    participant B as 业务模块
    participant P as DefaultMessagePublisher
    participant L as LocalMessageChannel
    participant E as TaskExecutor
    participant S as Spring Event
    participant D as MessageListenerRegistry

    B->>P: publish(MessageCommand)
    P->>P: 构建 MessageEnvelope
    Note over P: LOCAL 不写集中式 Outbox
    P->>L: send(MessageEnvelope)
    L->>E: execute
    E->>S: publishEvent(LocalMessageEvent)
    S->>D: dispatch(MessageEnvelope)
```

## 消费调用流程

发送通道不直接调用业务消费者。LOCAL、MQ 和 Redis 入站适配器最终都进入统一消费入口：

```mermaid
flowchart LR
    LocalInbound["LocalMessageEventListener"] --> Dispatcher["MessageInboundDispatcher"]
    MqInbound["MQ Consumer"] --> Dispatcher
    RedisInbound["RedisPubSubMessageSubscriber"] --> Dispatcher
    Dispatcher --> Registry["MessageListenerRegistry"]
    Registry --> Idempotent["MessageConsumeGateway<br/>messageId + consumerCode"]
    Registry --> Listener["@MessageListener 业务方法"]
```

基础设施消费幂等由 `messageId + consumerCode` 控制。业务侧仍应使用自身状态或唯一键保证业务幂等。

## 核心代码流转

```text
MessageCommand
  -> DefaultMessagePublisher.publish
  -> MessageTemplateRenderer.render
  -> MessageEnvelope
  -> MessageOutboxGateway.save
  -> DefaultMessagePublisher.dispatch
  -> AbstractMessageChannel.send
  -> AbstractRetryingMessageChannel.doSend
  -> AbstractProviderMessageChannel.sendOnce
  -> MessageChannelSender.send
  -> 具体 SDK
```

失败回写链路：

```text
具体 SDK 抛出异常
  -> AbstractRetryingMessageChannel
  -> 计算 nextRetryDelayMillis
  -> MessageOutboxGateway.markFailure
  -> 未超过 maxRetries 时重新进入 DelayQueue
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
        .channels(new MessageChannelType[]{MessageChannelType.MQ})
        .sendType("rabbitMq")
        .allowRetry(true)
        .maxRetries(3)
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

| 场景 | 处理方式 |
|---|---|
| 一级通道类型重复 | 应用启动失败 |
| 次级发送器 `sendType` 重复 | 一级通道创建失败 |
| 次级发送器归属错误 | 一级通道创建失败 |
| 请求未配置一级通道 | Outbox 标记失败并抛出异常 |
| 多个次级发送器但未指定 `sendType` | 异步发送失败并写入 Outbox |
| 具体发送器抛出异常 | 按 `maxRetries` 和通道退避规则重试 |
| LOCAL 发送 | 不保存集中式 Outbox，不提供进程故障恢复 |
| Redis Pub/Sub 无在线订阅者 | 本次发送失败，是否重试由 `maxRetries` 决定 |

## 扩展约束

- 总通道不得包含 RocketMQ、Redis 或供应商判断。
- 一级通道不得直接依赖其他一级通道。
- 次级发送器不得保存 Outbox、启动重试线程或调用业务消费者。
- `sendType` 只选择同一一级通道内部的具体实现，不能跨通道路由。
- 入站消费适配器与出站发送器保持分离。
- 新增次级实现优先实现对应 SPI，不修改总通道和一级通道。
