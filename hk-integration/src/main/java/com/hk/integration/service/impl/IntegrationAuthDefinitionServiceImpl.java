package com.hk.integration.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hk.integration.enums.IntegrationDirection;
import com.hk.integration.mapper.IntegrationAuthDefinitionMapper;
import com.hk.integration.model.IntegrationAuthDefinition;
import com.hk.integration.service.IntegrationAuthDefinitionService;
import jakarta.annotation.Resource;

import java.util.Optional;

/**
 * 第三方接口鉴权配置服务实现。
 *
 * @author hk
 * @date 2026-08-04 14:00:00
 */
public class IntegrationAuthDefinitionServiceImpl
        extends ServiceImpl<IntegrationAuthDefinitionMapper, IntegrationAuthDefinition>
        implements IntegrationAuthDefinitionService {

    /**
     * 第三方接口鉴权配置数据层。
     */
    @Resource
    private IntegrationAuthDefinitionMapper authDefinitionMapper;

    /**
     * 根据系统编码和鉴权方向查询启用的鉴权配置。
     *
     * @param channelCode 第三方系统编码
     * @param direction   鉴权方向
     * @return 鉴权配置
     */
    @Override
    public Optional<IntegrationAuthDefinition> findByChannel(
            String channelCode,
            IntegrationDirection direction) {
        return Optional.ofNullable(authDefinitionMapper.selectByChannel(channelCode, direction));
    }
}
