package com.hk.integration.repository;

import com.hk.integration.enums.IntegrationDirection;
import com.hk.integration.model.IntegrationApiDefinition;
import com.hk.integration.spi.IntegrationApiDefinitionRepository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 内存第三方接口定义仓储。
 *
 * @author hk
 * @date 2026-07-27 00:00:00
 */
public class InMemoryIntegrationApiDefinitionRepository implements IntegrationApiDefinitionRepository {
    /**
     * 接口定义缓存。
     */
    private final Map<String, IntegrationApiDefinition> definitionMap = new ConcurrentHashMap<>();

    @Override
    public Optional<IntegrationApiDefinition> findByCode(String channelCode, String apiCode, IntegrationDirection direction) {
        return Optional.ofNullable(definitionMap.get(buildKey(channelCode, apiCode, direction)));
    }

    @Override
    public List<IntegrationApiDefinition> findOutboundApis(String channelCode) {
        return definitionMap.values().stream()
                .filter(definition -> String.valueOf(channelCode).equalsIgnoreCase(definition.getChannelCode()))
                .filter(definition -> IntegrationDirection.OUTBOUND == definition.getDirection())
                .filter(IntegrationApiDefinition::isEnabled)
                .sorted(Comparator
                        .comparing((IntegrationApiDefinition definition) -> definition.getSortOrder() == null ? 0 : definition.getSortOrder())
                        .thenComparing(IntegrationApiDefinition::getApiCode, Comparator.nullsLast(String::compareToIgnoreCase)))
                .toList();
    }

    /**
     * 保存接口定义。
     *
     * @param definition 接口定义信息
     */
    public void save(IntegrationApiDefinition definition) {
        definitionMap.put(buildKey(definition.getChannelCode(), definition.getApiCode(), definition.getDirection()), definition);
    }

    /**
     * 生成缓存键。
     *
     * @param channelCode 第三方系统编码
     * @param apiCode 第三方接口编码
     * @param direction 接口调用方向
     * @return 缓存键
     */
    private String buildKey(String channelCode, String apiCode, IntegrationDirection direction) {
        return String.valueOf(channelCode).toUpperCase() + ":" + String.valueOf(apiCode).toUpperCase() + ":" + direction;
    }
}
