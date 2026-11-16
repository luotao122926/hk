package com.hk.integration.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.integration.domain.IntegrationAuthDefinition;
import com.hk.integration.domain.dto.IntegrationAuthDefinitionDTO;
import com.hk.integration.enums.IntegrationDirection;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 第三方接口鉴权配置数据层。
 *
 * @author hk
 * @date 2026-08-04 09:41:34
 */
public interface IntegrationAuthDefinitionMapper extends BatchMapper<IntegrationAuthDefinition> {

    /**
     * 根据查询条件查询第三方接口鉴权定义列表。
     *
     * @param query 查询条件
     * @return 第三方接口鉴权定义列表
     */
    List<IntegrationAuthDefinition> selectIntegrationAuthDefinitionList(IntegrationAuthDefinitionDTO query);

    /**
     * 根据第三方系统编码和鉴权方向查询启用的鉴权配置。
     *
     * @param channelCode 第三方系统编码
     * @param direction   鉴权方向
     * @return 鉴权配置，不存在时返回空
     */
    IntegrationAuthDefinition selectByChannel(
            @Param("channelCode") String channelCode,
            @Param("direction") IntegrationDirection direction);
}
