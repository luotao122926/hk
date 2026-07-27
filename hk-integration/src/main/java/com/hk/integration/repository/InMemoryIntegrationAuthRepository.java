package com.hk.integration.repository;

import com.hk.integration.enums.IntegrationDirection;
import com.hk.integration.model.IntegrationAuthDefinition;
import com.hk.integration.spi.IntegrationAuthRepository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 内存第三方接口鉴权仓储。
 *
 * @author hk
 * @date 2026-07-27 00:00:00
 */
public class InMemoryIntegrationAuthRepository implements IntegrationAuthRepository {
    /**
     * 鉴权配置缓存。
     */
    private final Map<String, IntegrationAuthDefinition> authMap = new ConcurrentHashMap<>();

    @Override
    public Optional<IntegrationAuthDefinition> findByChannel(String channelCode, IntegrationDirection direction) {
        return Optional.ofNullable(authMap.get(buildKey(channelCode, direction)));
    }

    /**
     * 保存鉴权配置。
     *
     * @param definition 鉴权配置
     */
    public void save(IntegrationAuthDefinition definition) {
        authMap.put(buildKey(definition.getChannelCode(), definition.getDirection()), definition);
    }

    /**
     * 生成缓存键。
     *
     * @param channelCode 第三方系统编码
     * @param direction 鉴权方向
     * @return 缓存键
     */
    private String buildKey(String channelCode, IntegrationDirection direction) {
        return String.valueOf(channelCode).toUpperCase() + ":" + direction;
    }
}
