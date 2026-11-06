package com.hk.integration.core;

import com.hk.common.core.web.domain.BaseEntity;
import com.hk.integration.domain.IntegrationApiDefinition;
import com.hk.integration.model.response.IntegrationHandleResult;
import com.hk.integration.model.response.IntegrationPageResult;
import com.hk.integration.model.staging.IntegrationStagingPayload;

import java.util.Collections;
import java.util.List;

/**
 * 第三方接口中间表数据调度器。
 *
 * @author hk
 * @date 2026-08-04 17:30:00
 */
public class IntegrationStagingDispatcher {

    /**
     * 调度第三方推送数据进入中间表并同步业务表。
     *
     * @param definition  接口定义
     * @param requestBody 请求体
     * @param dataHandler 数据落地处理器
     * @return 数据处理结果
     */
    public IntegrationHandleResult dispatchInbound(
            IntegrationApiDefinition definition,
            String requestBody,
            AbstractIntegrationDataHandler<?> dataHandler) {
        IntegrationStagingPayload payload = createPayload(definition);
        payload.setRequestBody(requestBody);
        return dispatch(payload, dataHandler);
    }

    /**
     * 调度主动拉取数据进入中间表并同步业务表。
     *
     * @param definition  接口定义
     * @param pageResult  拉取结果
     * @param dataHandler 数据落地处理器
     * @return 数据处理结果
     */
    public IntegrationHandleResult dispatchOutbound(
            IntegrationApiDefinition definition,
            IntegrationPageResult<?> pageResult,
            AbstractIntegrationDataHandler<?> dataHandler) {
        IntegrationStagingPayload payload = createPayload(definition);
        payload.setRecords(pageResult == null || pageResult.getRecords() == null
                ? Collections.emptyList()
                : pageResult.getRecords());
        return dispatch(payload, dataHandler);
    }

    /**
     * 执行数据转换、中间表替换和业务 Feign 写入。
     *
     * @param payload     中间表处理载荷
     * @param dataHandler 数据落地处理器
     * @return 数据处理结果
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    private IntegrationHandleResult dispatch(
            IntegrationStagingPayload payload,
            AbstractIntegrationDataHandler dataHandler) {
        List<? extends BaseEntity> converted = dataHandler.convert(payload);
        List<? extends BaseEntity> dataList = converted == null
                ? Collections.emptyList()
                : converted;
        dataHandler.replace(payload, dataList);
        if (dataList.isEmpty()) {
            IntegrationHandleResult emptyResult = new IntegrationHandleResult();
            emptyResult.setMessage("本次没有需要同步的数据");
            return emptyResult;
        }
        IntegrationHandleResult result = dataHandler.write(dataList);
        if (result == null) {
            throw new IllegalArgumentException("业务写入结果不能为空");
        }
        return result;
    }

    /**
     * 创建中间表处理载荷。
     *
     * @param definition 接口定义
     * @return 中间表处理载荷
     */
    private IntegrationStagingPayload createPayload(IntegrationApiDefinition definition) {
        IntegrationStagingPayload payload = new IntegrationStagingPayload();
        payload.setApiDefinition(definition);
        return payload;
    }
}
