package com.hk.integration.spi;

import com.hk.integration.enums.IntegrationDirection;
import com.hk.integration.model.IntegrationAuthDefinition;

import java.util.Optional;

/**
 * 第三方接口鉴权配置仓储。
 *
 * @author hk
 * @date 2026-07-27 00:00:00
 */
public interface IntegrationAuthRepository {
    /**
     * 根据系统编码和鉴权方向查询鉴权配置。
     *
     * @param channelCode 第三方系统编码
     * @param direction 鉴权方向
     * @return 鉴权配置
     */
    Optional<IntegrationAuthDefinition> findByChannel(String channelCode, IntegrationDirection direction);
}
