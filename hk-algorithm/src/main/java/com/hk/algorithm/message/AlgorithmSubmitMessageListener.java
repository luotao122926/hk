package com.hk.algorithm.message;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.algorithm.constant.AlgorithmMessageConstants;
import com.hk.algorithm.domain.enums.AlgorithmInvocationMode;
import com.hk.algorithm.domain.model.AlgorithmSubmitRequest;
import com.hk.algorithm.service.AlgorithmExecutionApplicationService;
import com.hk.message.core.annotation.MessageListener;
import com.hk.message.core.model.MessageEnvelope;
import org.springframework.stereotype.Component;

/**
 * 算法执行提交消息监听器。
 *
 * @author hk
 * @date 2026-07-27 20:40:00
 */
@Component
public class AlgorithmSubmitMessageListener {
    /**
     * JSON 反序列化器。
     */
    private final ObjectMapper objectMapper;
    /**
     * 算法执行应用服务。
     */
    private final AlgorithmExecutionApplicationService applicationService;

    /**
     * 创建算法执行提交消息监听器。
     *
     * @param objectMapper JSON 反序列化器
     * @param applicationService 算法执行应用服务
     */
    public AlgorithmSubmitMessageListener(ObjectMapper objectMapper,
                                          AlgorithmExecutionApplicationService applicationService) {
        this.objectMapper = objectMapper;
        this.applicationService = applicationService;
    }

    /**
     * 消费业务提交消息并创建算法执行任务。
     *
     * @param envelope 统一消息信封
     */
    @MessageListener(
            businessType = AlgorithmMessageConstants.SUBMIT_BUSINESS_TYPE,
            topic = AlgorithmMessageConstants.SUBMIT_TOPIC,
            consumerCode = AlgorithmMessageConstants.SUBMIT_CONSUMER
    )
    public void consume(MessageEnvelope envelope) {
        try {
            AlgorithmSubmitRequest request = objectMapper.readValue(
                    envelope.getPayloadJson(), AlgorithmSubmitRequest.class);
            request.setInvocationMode(AlgorithmInvocationMode.MQ.name());
            applicationService.submit(request);
        } catch (Exception exception) {
            throw new IllegalStateException("消费算法执行提交消息失败", exception);
        }
    }
}
