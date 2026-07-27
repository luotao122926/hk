package com.hk.algorithm.message;

import com.hk.algorithm.domain.model.AlgorithmCompletionEvent;
import com.hk.algorithm.service.AlgorithmResultProcessingService;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * 算法完成 Spring 本地事件监听器。
 *
 * @author hk
 * @date 2026-07-27 20:20:00
 */
@Component
public class AlgorithmCompletionLocalListener {
    /**
     * 算法输出业务解析服务。
     */
    private final AlgorithmResultProcessingService processingService;

    /**
     * 创建算法完成本地事件监听器。
     *
     * @param processingService 算法输出业务解析服务
     */
    public AlgorithmCompletionLocalListener(AlgorithmResultProcessingService processingService) {
        this.processingService = processingService;
    }

    /**
     * 异步处理算法完成本地事件。
     *
     * @param event 算法完成事件
     */
    @Async("algorithmResultExecutor")
    @EventListener
    public void consume(AlgorithmCompletionEvent event) {
        processingService.process(event);
    }
}
