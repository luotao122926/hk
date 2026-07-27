package com.hk.algorithm.completion;

import com.hk.algorithm.domain.enums.AlgorithmCompletionMode;
import com.hk.algorithm.domain.model.AlgorithmCompletionEvent;
import com.hk.algorithm.extension.AlgorithmFeignCompletionClient;
import com.hk.common.core.exception.ServiceException;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Feign 算法完成事件回调策略。
 *
 * @author hk
 * @date 2026-07-27 20:00:00
 */
@Component
public class FeignAlgorithmCompletionSender implements AlgorithmCompletionSender {
    /**
     * 已注册的 Feign 完成回调客户端。
     */
    private final List<AlgorithmFeignCompletionClient> clients;

    /**
     * 创建 Feign 完成事件回调策略。
     *
     * @param clients Feign 完成回调客户端列表
     */
    public FeignAlgorithmCompletionSender(List<AlgorithmFeignCompletionClient> clients) {
        this.clients = clients;
    }

    /**
     * 获取 Feign 回调发送方式。
     *
     * @return Feign 回调发送方式
     */
    @Override
    public AlgorithmCompletionMode getMode() {
        return AlgorithmCompletionMode.FEIGN_CALLBACK;
    }

    /**
     * 将算法完成事件发送到匹配的 Feign 客户端。
     *
     * @param event 算法完成事件
     */
    @Override
    public void send(AlgorithmCompletionEvent event) {
        AlgorithmFeignCompletionClient client = clients.stream()
                .filter(item -> item.supports(event.getCallbackCode()))
                .findFirst()
                .orElseThrow(() -> new ServiceException("未找到算法完成 Feign 回调客户端: " + event.getCallbackCode()));
        client.send(event.getCallbackCode(), event);
    }
}
