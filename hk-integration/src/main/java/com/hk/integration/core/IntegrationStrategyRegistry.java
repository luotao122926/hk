package com.hk.integration.core;

import com.hk.integration.spi.IntegrationInboundHandler;
import com.hk.integration.spi.IntegrationOutboundHandler;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 第三方接口策略注册中心。
 *
 * @author hk
 * @date 2026-07-27 00:00:00
 */
public class IntegrationStrategyRegistry {
    /**
     * 对外接入处理器映射。
     */
    private final Map<String, IntegrationInboundHandler> inboundHandlerMap = new HashMap<>();

    /**
     * 主动访问处理器映射。
     */
    private final Map<String, IntegrationOutboundHandler> outboundHandlerMap = new HashMap<>();

    /**
     * 创建第三方接口策略注册中心。
     *
     * @param inboundHandlers 对外接入处理器列表
     * @param outboundHandlers 主动访问处理器列表
     */
    public IntegrationStrategyRegistry(
            List<IntegrationInboundHandler> inboundHandlers,
            List<IntegrationOutboundHandler> outboundHandlers) {
        inboundHandlers.forEach(handler -> inboundHandlerMap.put(buildKey(handler.getChannelCode(), handler.getApiCode()), handler));
        outboundHandlers.forEach(handler -> outboundHandlerMap.put(buildKey(handler.getChannelCode(), handler.getApiCode()), handler));
    }

    /**
     * 查找对外接入处理器。
     *
     * @param channelCode 第三方系统编码
     * @param apiCode 第三方接口编码
     * @return 对外接入处理器
     */
    public Optional<IntegrationInboundHandler> findInboundHandler(String channelCode, String apiCode) {
        return Optional.ofNullable(inboundHandlerMap.get(buildKey(channelCode, apiCode)));
    }

    /**
     * 查找主动访问处理器。
     *
     * @param channelCode 第三方系统编码
     * @param apiCode 第三方接口编码
     * @return 主动访问处理器
     */
    public Optional<IntegrationOutboundHandler> findOutboundHandler(String channelCode, String apiCode) {
        return Optional.ofNullable(outboundHandlerMap.get(buildKey(channelCode, apiCode)));
    }

    /**
     * 生成策略映射键。
     *
     * @param channelCode 第三方系统编码
     * @param apiCode 第三方接口编码
     * @return 策略映射键
     */
    private String buildKey(String channelCode, String apiCode) {
        return String.valueOf(channelCode).toUpperCase() + ":" + String.valueOf(apiCode).toUpperCase();
    }
}
