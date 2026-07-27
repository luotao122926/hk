package com.hk.algorithm.dispatch;

import com.hk.algorithm.constant.AlgorithmMessageConstants;
import com.hk.algorithm.domain.AlgorithmExecutionLog;
import com.hk.algorithm.domain.enums.AlgorithmDispatchMode;
import com.hk.algorithm.domain.model.AlgorithmWakeupEvent;
import com.hk.common.core.utils.uuid.IdUtils;
import com.hk.message.core.enums.MessageChannelType;
import com.hk.message.core.enums.MessageSendMode;
import com.hk.message.core.gateway.MessagePublisher;
import com.hk.message.core.model.MessageCommand;
import org.springframework.stereotype.Component;

/**
 * 通过消息队列唤醒算法协调器的调度策略。
 *
 * @author hk
 * @date 2026-07-27 18:40:00
 */
@Component
public class MqAlgorithmDispatchStrategy implements AlgorithmDispatchStrategy {
    /**
     * 统一消息发布器。
     */
    private final MessagePublisher messagePublisher;

    /**
     * 创建消息队列调度策略。
     *
     * @param messagePublisher 统一消息发布器
     */
    public MqAlgorithmDispatchStrategy(MessagePublisher messagePublisher) {
        this.messagePublisher = messagePublisher;
    }

    /**
     * 获取消息队列唤醒方式。
     *
     * @return 消息队列唤醒方式
     */
    @Override
    public AlgorithmDispatchMode getMode() {
        return AlgorithmDispatchMode.MQ_WAKEUP;
    }

    /**
     * 发送新任务对应的串行分组唤醒消息。
     *
     * @param execution 算法执行日志
     */
    @Override
    public void dispatch(AlgorithmExecutionLog execution) {
        wake(execution.getLaneKey(), execution.getExecutionId());
    }

    /**
     * 发送指定串行分组唤醒消息。
     *
     * @param laneKey 串行执行分组标识
     * @param executionId 触发唤醒的执行日志主键
     */
    @Override
    public void wake(String laneKey, Long executionId) {
        AlgorithmWakeupEvent event = new AlgorithmWakeupEvent();
        event.setLaneKey(laneKey);
        event.setExecutionId(executionId);
        messagePublisher.publish(MessageCommand.builder()
                .messageId(IdUtils.fastSimpleUUID())
                .businessType(AlgorithmMessageConstants.DISPATCH_BUSINESS_TYPE)
                .topic(AlgorithmMessageConstants.DISPATCH_TOPIC)
                .payload(event)
                .channels(new MessageChannelType[]{MessageChannelType.MQ})
                .mode(MessageSendMode.FALLBACK)
                .maxRetries(3)
                .build());
    }
}
