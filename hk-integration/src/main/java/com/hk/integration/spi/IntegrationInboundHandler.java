package com.hk.integration.spi;

import com.hk.integration.model.IntegrationHandleResult;
import com.hk.integration.model.IntegrationInboundContext;

/**
 * 第三方对外接入处理器。
 *
 * @author hk
 * @date 2026-07-27 00:00:00
 */
public interface IntegrationInboundHandler {
    /**
     * 获取第三方系统编码。
     *
     * @return 第三方系统编码
     */
    String getChannelCode();

    /**
     * 获取第三方接口编码。
     *
     * @return 第三方接口编码
     */
    String getApiCode();

    /**
     * 处理第三方主动推送的数据。
     *
     * @param context 对外接入上下文
     * @return 处理结果
     */
    IntegrationHandleResult handle(IntegrationInboundContext context);
}
