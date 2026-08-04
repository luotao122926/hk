package com.hk.integration.core;

import com.hk.common.core.exception.ServiceException;
import com.hk.integration.enums.IntegrationAuthType;
import com.hk.integration.enums.IntegrationOperationType;
import com.hk.integration.spi.IntegrationInboundHandler;
import com.hk.integration.spi.IntegrationOutboundHandler;
import com.hk.integration.spi.IntegrationTokenClient;
import org.springframework.util.StringUtils;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * 第三方接口双向处理器注册中心。
 *
 * @author hk
 * @date 2026-08-04 17:30:00
 */
public class IntegrationStrategyRegistry {

    /**
     * 第三方访问当前服务处理器映射。
     */
    private final Map<String, IntegrationInboundHandler> inboundHandlerMap = new LinkedHashMap<>();

    /**
     * 当前服务访问第三方处理器映射。
     */
    private final Map<String, IntegrationOutboundHandler> outboundHandlerMap = new LinkedHashMap<>();

    /**
     * 第三方 Token 客户端映射。
     */
    private final Map<String, IntegrationTokenClient> tokenClientMap = new LinkedHashMap<>();

    /**
     * 创建第三方接口双向处理器注册中心。
     *
     * @param inboundHandlers 第三方访问当前服务处理器
     * @param outboundHandlers 当前服务访问第三方处理器
     * @param tokenClients 第三方 Token 客户端
     */
    public IntegrationStrategyRegistry(
            List<IntegrationInboundHandler> inboundHandlers,
            List<IntegrationOutboundHandler> outboundHandlers,
            List<IntegrationTokenClient> tokenClients) {
        inboundHandlers.forEach(handler -> register(
                inboundHandlerMap,
                buildApiKey(handler.getChannelCode(), handler.getApiCode()),
                handler,
                "第三方访问当前服务处理器"));
        outboundHandlers.forEach(handler -> register(
                outboundHandlerMap,
                buildOutboundKey(handler.getChannelCode(), handler.getApiCode(), handler.getOperationType()),
                handler,
                "当前服务访问第三方处理器"));
        tokenClients.forEach(client -> register(
                tokenClientMap,
                buildTokenKey(client.getChannelCode(), client.getAuthType()),
                client,
                "第三方 Token 客户端"));
    }

    /**
     * 查找第三方访问当前服务处理器。
     *
     * @param channelCode 第三方系统编码
     * @param apiCode 第三方接口编码
     * @return 第三方访问当前服务处理器
     */
    public Optional<IntegrationInboundHandler> findInboundHandler(String channelCode, String apiCode) {
        return Optional.ofNullable(inboundHandlerMap.get(buildApiKey(channelCode, apiCode)));
    }

    /**
     * 查找当前服务访问第三方处理器。
     *
     * @param channelCode 第三方系统编码
     * @param apiCode 第三方接口编码
     * @param operationType 操作类型
     * @return 当前服务访问第三方处理器
     */
    public Optional<IntegrationOutboundHandler> findOutboundHandler(
            String channelCode,
            String apiCode,
            IntegrationOperationType operationType) {
        return Optional.ofNullable(outboundHandlerMap.get(
                buildOutboundKey(channelCode, apiCode, operationType)));
    }

    /**
     * 查找第三方 Token 客户端。
     *
     * @param channelCode 第三方系统编码
     * @param authType 鉴权类型
     * @return 第三方 Token 客户端
     */
    public Optional<IntegrationTokenClient> findTokenClient(
            String channelCode,
            IntegrationAuthType authType) {
        return Optional.ofNullable(tokenClientMap.get(buildTokenKey(channelCode, authType)));
    }

    /**
     * 注册扩展实现并拒绝重复键。
     *
     * @param targetMap 扩展实现映射
     * @param key 注册键
     * @param value 扩展实现
     * @param typeName 扩展类型名称
     * @param <T> 扩展实现类型
     */
    private <T> void register(Map<String, T> targetMap, String key, T value, String typeName) {
        if (targetMap.putIfAbsent(key, value) != null) {
            throw new ServiceException(typeName + "重复注册：" + key);
        }
    }

    /**
     * 生成渠道接口注册键。
     *
     * @param channelCode 第三方系统编码
     * @param apiCode 第三方接口编码
     * @return 注册键
     */
    private String buildApiKey(String channelCode, String apiCode) {
        return normalize(channelCode, "第三方系统编码") + ":" + normalize(apiCode, "第三方接口编码");
    }

    /**
     * 生成当前服务访问第三方处理器注册键。
     *
     * @param channelCode 第三方系统编码
     * @param apiCode 第三方接口编码
     * @param operationType 操作类型
     * @return 注册键
     */
    private String buildOutboundKey(
            String channelCode,
            String apiCode,
            IntegrationOperationType operationType) {
        if (operationType == null) {
            throw new ServiceException("操作类型不能为空");
        }
        return buildApiKey(channelCode, apiCode) + ":" + operationType.name();
    }

    /**
     * 生成第三方 Token 客户端注册键。
     *
     * @param channelCode 第三方系统编码
     * @param authType 鉴权类型
     * @return 注册键
     */
    private String buildTokenKey(String channelCode, IntegrationAuthType authType) {
        if (authType == null) {
            throw new ServiceException("鉴权类型不能为空");
        }
        return normalize(channelCode, "第三方系统编码") + ":" + authType.name();
    }

    /**
     * 校验并标准化注册键字段。
     *
     * @param value 原始字段值
     * @param fieldName 字段名称
     * @return 标准化字段值
     */
    private String normalize(String value, String fieldName) {
        if (!StringUtils.hasText(value)) {
            throw new ServiceException(fieldName + "不能为空");
        }
        return value.trim().toUpperCase(Locale.ROOT);
    }
}
