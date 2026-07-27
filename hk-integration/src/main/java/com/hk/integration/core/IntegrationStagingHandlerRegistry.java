package com.hk.integration.core;

import com.hk.common.core.exception.ServiceException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 第三方接口中间表处理器注册器。
 *
 * @author hk
 * @date 2026-07-27 15:10:00
 */
public class IntegrationStagingHandlerRegistry {
    /**
     * 中间表处理器映射。
     */
    private final Map<String, AbstractIntegrationStagingHandler<?>> handlerMap = new LinkedHashMap<>();

    /**
     * 创建第三方接口中间表处理器注册器。
     *
     * @param handlers 第三方接口中间表处理器列表
     */
    public IntegrationStagingHandlerRegistry(List<AbstractIntegrationStagingHandler<?>> handlers) {
        for (AbstractIntegrationStagingHandler<?> handler : handlers) {
            String key = buildKey(handler.getChannelCode(), handler.getApiCode());
            if (handlerMap.putIfAbsent(key, handler) != null) {
                throw new ServiceException("第三方接口中间表处理器重复注册: " + key);
            }
        }
    }

    /**
     * 查找第三方接口中间表处理器。
     *
     * @param channelCode 第三方系统编码
     * @param apiCode 第三方接口编码
     * @return 第三方接口中间表处理器
     */
    public Optional<AbstractIntegrationStagingHandler<?>> findHandler(String channelCode, String apiCode) {
        return Optional.ofNullable(handlerMap.get(buildKey(channelCode, apiCode)));
    }

    /**
     * 判断第三方接口是否存在中间表处理器。
     *
     * @param channelCode 第三方系统编码
     * @param apiCode 第三方接口编码
     * @return 是否存在中间表处理器
     */
    public boolean hasHandler(String channelCode, String apiCode) {
        return handlerMap.containsKey(buildKey(channelCode, apiCode));
    }

    /**
     * 生成中间表处理器映射键。
     *
     * @param channelCode 第三方系统编码
     * @param apiCode 第三方接口编码
     * @return 中间表处理器映射键
     */
    private String buildKey(String channelCode, String apiCode) {
        return String.valueOf(channelCode).toUpperCase() + ":" + String.valueOf(apiCode).toUpperCase();
    }
}
