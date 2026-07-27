package com.hk.algorithm.extension;

import com.hk.algorithm.domain.model.AlgorithmCompletionEvent;

/**
 * 算法完成事件 Feign 回调扩展点。
 *
 * @author hk
 * @date 2026-07-27 17:50:00
 */
public interface AlgorithmFeignCompletionClient {
    /**
     * 判断是否支持指定回调配置编码。
     *
     * @param callbackCode 回调配置编码
     * @return 是否支持
     */
    boolean supports(String callbackCode);

    /**
     * 发送算法完成事件。
     *
     * @param callbackCode 回调配置编码
     * @param event 算法完成事件
     */
    void send(String callbackCode, AlgorithmCompletionEvent event);
}
