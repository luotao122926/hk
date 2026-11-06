package com.hk.integration.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.integration.domain.IntegrationApiDefinition;
import com.hk.integration.domain.dto.IntegrationApiDefinitionDTO;
import com.hk.integration.enums.IntegrationDirection;
import com.hk.integration.enums.IntegrationOperationType;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 第三方接口定义数据层。
 *
 * @author hk
 * @date 2026-08-04 09:41:34
 */
public interface IntegrationApiDefinitionMapper extends BatchMapper<IntegrationApiDefinition> {

    /**
     * 根据查询条件查询第三方接口定义列表。
     *
     * @param query 查询条件
     * @return 第三方接口定义列表
     */
    List<IntegrationApiDefinition> selectIntegrationApiDefinitionList(IntegrationApiDefinitionDTO query);

    /**
     * 根据系统编码、接口编码、调用方向和操作类型查询接口定义。
     *
     * @param channelCode   第三方系统编码
     * @param apiCode       第三方接口编码
     * @param direction     接口调用方向
     * @param operationType 主动访问操作类型
     * @return 接口定义，不存在时返回空
     */
    IntegrationApiDefinition selectByCode(
            @Param("channelCode") String channelCode,
            @Param("apiCode") String apiCode,
            @Param("direction") IntegrationDirection direction,
            @Param("operationType") IntegrationOperationType operationType);

    /**
     * 查询指定第三方系统下启用的主动获取接口。
     *
     * @param channelCode 第三方系统编码
     * @return 按执行顺序排序后的主动获取接口列表
     */
    List<IntegrationApiDefinition> selectOutboundApis(@Param("channelCode") String channelCode);
}
