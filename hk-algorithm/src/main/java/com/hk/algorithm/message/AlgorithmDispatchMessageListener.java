package com.hk.algorithm.message;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.algorithm.constant.AlgorithmMessageConstants;
import com.hk.algorithm.domain.model.AlgorithmWakeupEvent;
import com.hk.algorithm.service.AlgorithmExecutionCoordinator;
import com.hk.message.core.annotation.MessageListener;
import com.hk.message.core.model.MessageEnvelope;
import org.springframework.stereotype.Component;

/**
 * 算法调度唤醒消息监听器。
 *
 * @author hk
 * @date 2026-07-27 18:50:00
 */
@Component
public class AlgorithmDispatchMessageListener {
    /**
     * JSON 序列化器。
     */
    private final ObjectMapper objectMapper;
    /**
     * 算法执行调度协调器。
     */
    private final AlgorithmExecutionCoordinator coordinator;

    /**
     * 创建算法调度唤醒消息监听器。
     *
     * @param objectMapper JSON 序列化器
     * @param coordinator 算法执行调度协调器
     */
    public AlgorithmDispatchMessageListener(ObjectMapper objectMapper,
                                            AlgorithmExecutionCoordinator coordinator) {
        this.objectMapper = objectMapper;
        this.coordinator = coordinator;
    }

    /**
     * 消费算法串行分组唤醒消息。
     *
     * @param envelope 统一消息信封
     */
    @MessageListener(
            businessType = AlgorithmMessageConstants.DISPATCH_BUSINESS_TYPE,
            topic = AlgorithmMessageConstants.DISPATCH_TOPIC,
            consumerCode = AlgorithmMessageConstants.DISPATCH_CONSUMER
    )
    public void consume(MessageEnvelope envelope) {
        try {
            AlgorithmWakeupEvent event = objectMapper.readValue(envelope.getPayloadJson(), AlgorithmWakeupEvent.class);
            coordinator.tryDispatch(event.getLaneKey());
        } catch (Exception exception) {
            throw new IllegalStateException("解析算法调度唤醒消息失败", exception);
        }
    }
}
