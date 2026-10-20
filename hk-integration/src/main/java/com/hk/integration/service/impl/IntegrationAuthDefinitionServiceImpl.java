package com.hk.integration.service.impl;

import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.integration.domain.vo.IntegrationAuthDefinitionVO;
import com.hk.integration.domain.IntegrationAuthDefinition;
import com.hk.integration.domain.dto.IntegrationAuthDefinitionDTO;
import com.hk.integration.enums.IntegrationDirection;
import com.hk.integration.mapper.IntegrationAuthDefinitionMapper;
import com.hk.integration.service.IntegrationAuthDefinitionService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * 第三方接口鉴权配置服务实现。
 *
 * @author hk
 * @date 2026-08-04 14:00:00
 */
@Service
public class IntegrationAuthDefinitionServiceImpl
        extends BaseServiceImpl<IntegrationAuthDefinitionMapper, IntegrationAuthDefinition, IntegrationAuthDefinitionVO>
        implements IntegrationAuthDefinitionService {

    /**
     * 第三方接口鉴权配置数据层。
     */
    @Resource
    private IntegrationAuthDefinitionMapper authDefinitionMapper;

    /**
     * 根据查询条件查询第三方接口鉴权定义列表。
     *
     * @param query 查询条件
     * @return 第三方接口鉴权定义列表
     */
    @Override
    public List<IntegrationAuthDefinition> selectIntegrationAuthDefinitionList(IntegrationAuthDefinitionDTO query) {
        return authDefinitionMapper.selectIntegrationAuthDefinitionList(query);
    }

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
