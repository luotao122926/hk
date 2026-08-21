package com.hk.integration.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hk.integration.enums.IntegrationDirection;
import com.hk.integration.model.IntegrationAuthDefinition;
import org.apache.ibatis.annotations.Param;

/**
 * 第三方接口鉴权配置数据层。
 *
 * @author hk
 * @date 2026-08-04 09:41:34
 */
public interface IntegrationAuthDefinitionMapper extends BaseMapper<IntegrationAuthDefinition> {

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
