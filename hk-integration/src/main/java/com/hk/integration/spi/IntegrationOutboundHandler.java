package com.hk.integration.spi;

import com.hk.integration.model.IntegrationOutboundContext;
import com.hk.integration.model.IntegrationPageResult;

/**
 * 主动访问第三方接口处理器。
 *
 * @author hk
 * @date 2026-07-27 00:00:00
 */
public interface IntegrationOutboundHandler {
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
     * 主动拉取第三方接口数据。
     *
     * @param context 主动访问上下文
     * @return 分页访问结果
     */
    IntegrationPageResult<?> pull(IntegrationOutboundContext context);
}
