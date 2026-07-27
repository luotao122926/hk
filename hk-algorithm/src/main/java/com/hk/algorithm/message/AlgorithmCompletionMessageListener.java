package com.hk.algorithm.message;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.algorithm.constant.AlgorithmMessageConstants;
import com.hk.algorithm.domain.model.AlgorithmCompletionEvent;
import com.hk.algorithm.service.AlgorithmResultProcessingService;
import com.hk.message.core.annotation.MessageListener;
import com.hk.message.core.model.MessageEnvelope;
import org.springframework.stereotype.Component;

/**
 * 算法完成消息队列事件监听器。
 *
 * @author hk
 * @date 2026-07-27 20:20:00
 */
@Component
public class AlgorithmCompletionMessageListener {
    /**
     * JSON 反序列化器。
     */
    private final ObjectMapper objectMapper;
    /**
     * 算法输出业务解析服务。
     */
    private final AlgorithmResultProcessingService processingService;

    /**
     * 创建算法完成消息队列事件监听器。
     *
     * @param objectMapper JSON 反序列化器
     * @param processingService 算法输出业务解析服务
     */
    public AlgorithmCompletionMessageListener(ObjectMapper objectMapper,
                                              AlgorithmResultProcessingService processingService) {
        this.objectMapper = objectMapper;
        this.processingService = processingService;
    }

    /**
     * 消费算法完成事件并触发输出文件业务解析。
     *
     * @param envelope 统一消息信封
     */
    @MessageListener(
            businessType = AlgorithmMessageConstants.COMPLETION_BUSINESS_TYPE,
            topic = AlgorithmMessageConstants.COMPLETION_TOPIC,
            consumerCode = AlgorithmMessageConstants.COMPLETION_CONSUMER
    )
    public void consume(MessageEnvelope envelope) {
        try {
            processingService.process(objectMapper.readValue(
                    envelope.getPayloadJson(), AlgorithmCompletionEvent.class));
        } catch (Exception exception) {
            throw new IllegalStateException("消费算法完成事件失败", exception);
        }
    }
}
