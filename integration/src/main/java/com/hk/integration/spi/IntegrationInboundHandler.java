package com.hk.integration.spi;

import com.hk.integration.core.AbstractIntegrationDataHandler;
import com.hk.integration.model.context.IntegrationInboundContext;
import com.hk.integration.model.response.IntegrationHandleResult;

/**
 * 第三方访问当前服务处理器。
 *
 * @author hk
 * @date 2026-08-04 17:30:00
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
     * 获取当前接口的数据落地处理器。
     *
     * @return 独立注册为 Spring Bean 的数据落地处理器，不需要中间表处理时返回空
     */
    default AbstractIntegrationDataHandler<?> getDataHandler() {
        return null;
    }

    /**
     * 处理第三方主动推送的数据。
     *
     * @param context 对外接入上下文
     * @return 处理结果
     */
    default IntegrationHandleResult handle(IntegrationInboundContext context) {
        throw new UnsupportedOperationException("当前处理器未配置直接处理方式");
    }
}
