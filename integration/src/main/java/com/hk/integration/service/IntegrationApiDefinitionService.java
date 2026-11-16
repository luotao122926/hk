package com.hk.integration.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.integration.domain.IntegrationApiDefinition;
import com.hk.integration.domain.dto.IntegrationApiDefinitionDTO;
import com.hk.integration.enums.IntegrationDirection;
import com.hk.integration.enums.IntegrationOperationType;
import com.hk.integration.model.request.IntegrationAssembledRequest;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 第三方接口定义服务。
 *
 * @author hk
 * @date 2026-08-04 09:26:44
 */
public interface IntegrationApiDefinitionService extends IService<IntegrationApiDefinition> {

    /**
     * 根据查询条件查询第三方接口定义列表。
     *
     * @param query 查询条件
     * @return 第三方接口定义列表
     */
    List<IntegrationApiDefinition> selectIntegrationApiDefinitionList(IntegrationApiDefinitionDTO query);

    /**
     * 根据系统编码、接口编码和调用方向查询默认主动获取接口定义。
     *
     * @param channelCode 第三方系统编码
     * @param apiCode     第三方接口编码
     * @param direction   接口调用方向
     * @return 接口定义信息
     */
    Optional<IntegrationApiDefinition> findByCode(
            String channelCode,
            String apiCode,
            IntegrationDirection direction);

    /**
     * 根据系统编码、接口编码、调用方向和操作类型查询接口定义。
     *
     * @param channelCode   第三方系统编码
     * @param apiCode       第三方接口编码
     * @param direction     接口调用方向
     * @param operationType 主动访问操作类型
     * @return 接口定义信息
     */
    Optional<IntegrationApiDefinition> findByCode(
            String channelCode,
            String apiCode,
            IntegrationDirection direction,
            IntegrationOperationType operationType);

    /**
     * 查询指定第三方系统下全部启用的主动获取接口定义。
     *
     * @param channelCode 第三方系统编码
     * @return 按执行顺序排序后的主动获取接口定义列表
     */
    List<IntegrationApiDefinition> findOutboundApis(String channelCode);

    /**
     * 根据第三方接口定义构建请求参数。
     *
     * @param definition 接口定义
     * @param parameters 业务参数
     * @param batchData  当前推送批次数据
     * @param batchNo    当前批次序号
     * @param batchSize  当前单批数量
     * @return 构建后的请求参数
     */
    IntegrationAssembledRequest buildRequest(
            IntegrationApiDefinition definition,
            Map<String, Object> parameters,
            List<?> batchData,
            Integer batchNo,
            Integer batchSize);
}
