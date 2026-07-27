package com.hk.integration.spi;

import com.hk.integration.enums.IntegrationDirection;
import com.hk.integration.model.IntegrationApiDefinition;

import java.util.List;
import java.util.Optional;

/**
 * 第三方接口定义仓储。
 *
 * @author hk
 * @date 2026-07-27 00:00:00
 */
public interface IntegrationApiDefinitionRepository {
    /**
     * 根据系统编码、接口编码和调用方向查询接口定义。
     *
     * @param channelCode 第三方系统编码
     * @param apiCode 第三方接口编码
     * @param direction 接口调用方向
     * @return 接口定义信息
     */
    Optional<IntegrationApiDefinition> findByCode(String channelCode, String apiCode, IntegrationDirection direction);

    /**
     * 查询指定第三方系统下全部主动访问接口定义。
     *
     * @param channelCode 第三方系统编码
     * @return 按执行顺序排序后的主动访问接口定义列表
     */
    List<IntegrationApiDefinition> findOutboundApis(String channelCode);
}
