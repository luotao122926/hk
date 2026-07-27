package com.hk.integration.core;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hk.integration.enums.IntegrationDirection;
import com.hk.integration.model.IntegrationApiDefinition;
import com.hk.integration.model.IntegrationPageResult;
import com.hk.integration.model.IntegrationStagingHandleResult;
import com.hk.integration.model.IntegrationStagingPayload;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * 第三方接口中间表调度器。
 *
 * @author hk
 * @date 2026-07-27 15:10:00
 */
public class IntegrationStagingDispatcher {
    /**
     * 第三方接口中间表处理器注册器。
     */
    private final IntegrationStagingHandlerRegistry handlerRegistry;

    /**
     * JSON 处理器。
     */
    private final ObjectMapper objectMapper;

    /**
     * 创建第三方接口中间表调度器。
     *
     * @param handlerRegistry 第三方接口中间表处理器注册器
     * @param objectMapper JSON 处理器
     */
    public IntegrationStagingDispatcher(IntegrationStagingHandlerRegistry handlerRegistry, ObjectMapper objectMapper) {
        this.handlerRegistry = handlerRegistry;
        this.objectMapper = objectMapper;
    }

    /**
     * 判断第三方接口是否存在中间表处理器。
     *
     * @param definition 第三方接口定义
     * @return 是否存在中间表处理器
     */
    public boolean hasHandler(IntegrationApiDefinition definition) {
        return handlerRegistry.hasHandler(definition.getChannelCode(), definition.getApiCode());
    }

    /**
     * 调度第三方推送数据进入接口独立中间表。
     *
     * @param definition 第三方接口定义
     * @param requestBody 第三方推送原始报文
     * @return 第三方接口中间表处理结果
     */
    public Optional<IntegrationStagingHandleResult> dispatchInbound(
            IntegrationApiDefinition definition,
            String requestBody) {
        IntegrationStagingPayload payload = createPayload(definition, IntegrationDirection.INBOUND);
        payload.setRawPayload(requestBody);
        return dispatch(payload);
    }

    /**
     * 调度主动拉取数据进入接口独立中间表。
     *
     * @param definition 第三方接口定义
     * @param pageResult 主动拉取分页结果
     * @return 第三方接口中间表处理结果
     */
    public Optional<IntegrationStagingHandleResult> dispatchOutbound(
            IntegrationApiDefinition definition,
            IntegrationPageResult<?> pageResult) {
        IntegrationStagingPayload payload = createPayload(definition, IntegrationDirection.OUTBOUND);
        List<?> records = pageResult == null ? List.of() : pageResult.getRecords();
        payload.setRecords(records);
        payload.setRawPayload(toJson(records));
        return dispatch(payload);
    }

    /**
     * 调度中间表处理器执行保存和业务同步。
     *
     * @param payload 第三方接口中间表处理载荷
     * @return 第三方接口中间表处理结果
     */
    private Optional<IntegrationStagingHandleResult> dispatch(IntegrationStagingPayload payload) {
        IntegrationApiDefinition definition = payload.getApiDefinition();
        return handlerRegistry.findHandler(definition.getChannelCode(), definition.getApiCode())
                .map(handler -> handler.handle(payload));
    }

    /**
     * 创建第三方接口中间表处理载荷。
     *
     * @param definition 第三方接口定义
     * @param direction 第三方接口调用方向
     * @return 第三方接口中间表处理载荷
     */
    private IntegrationStagingPayload createPayload(IntegrationApiDefinition definition, IntegrationDirection direction) {
        IntegrationStagingPayload payload = new IntegrationStagingPayload();
        payload.setApiDefinition(definition);
        payload.setDirection(direction);
        payload.setRequestId(UUID.randomUUID().toString());
        payload.setBatchNo(UUID.randomUUID().toString());
        return payload;
    }

    /**
     * 将对象转换为 JSON 字符串。
     *
     * @param value 待转换对象
     * @return JSON 字符串
     */
    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception exception) {
            return null;
        }
    }
}
