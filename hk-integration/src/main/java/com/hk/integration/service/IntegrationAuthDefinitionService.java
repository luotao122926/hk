package com.hk.integration.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.integration.domain.IntegrationAuthDefinition;
import com.hk.integration.domain.dto.IntegrationAuthDefinitionDTO;
import com.hk.integration.enums.IntegrationDirection;

import java.util.List;
import java.util.Optional;

/**
 * 第三方接口鉴权配置服务。
 *
 * @author hk
 * @date 2026-08-04 14:00:00
 */
public interface IntegrationAuthDefinitionService extends IService<IntegrationAuthDefinition> {

    /**
     * 根据查询条件查询第三方接口鉴权定义列表。
     *
     * @param query 查询条件
     * @return 第三方接口鉴权定义列表
     */
    List<IntegrationAuthDefinition> selectIntegrationAuthDefinitionList(IntegrationAuthDefinitionDTO query);

    /**
     * 根据系统编码和鉴权方向查询启用的鉴权配置。
     *
     * @param channelCode 第三方系统编码
     * @param direction   鉴权方向
     * @return 鉴权配置
     */
    Optional<IntegrationAuthDefinition> findByChannel(
            String channelCode,
            IntegrationDirection direction);
}
