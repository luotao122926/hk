package com.hk.integration.core;

import com.hk.integration.enums.IntegrationStagingStatus;
import com.hk.integration.model.BaseIntegrationStaging;
import com.hk.integration.model.IntegrationApiDefinition;
import com.hk.integration.model.IntegrationStagingHandleResult;
import com.hk.integration.model.IntegrationStagingPayload;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

/**
 * 第三方接口中间表处理抽象类。
 *
 * @param <T> 接口独立中间表对象类型
 * @author hk
 * @date 2026-07-27 15:10:00
 */
public abstract class AbstractIntegrationStagingHandler<T extends BaseIntegrationStaging> {
    /**
     * 获取第三方系统编码。
     *
     * @return 第三方系统编码
     */
    public abstract String getChannelCode();

    /**
     * 获取第三方接口编码。
     *
     * @return 第三方接口编码
     */
    public abstract String getApiCode();

    /**
     * 将第三方原始数据转换为当前接口独立中间表对象。
     *
     * @param payload 第三方接口中间表处理载荷
     * @return 当前接口独立中间表对象列表
     */
    protected abstract List<T> convert(IntegrationStagingPayload payload);

    /**
     * 批量保存当前接口独立中间表数据。
     *
     * @param dataList 当前接口独立中间表对象列表
     */
    protected abstract void saveBatch(List<T> dataList);

    /**
     * 将当前接口独立中间表数据同步到业务表。
     *
     * @param dataList 当前接口独立中间表对象列表
     */
    protected abstract void syncToBusiness(List<T> dataList);

    /**
     * 更新当前接口独立中间表同步状态。
     *
     * @param dataList 当前接口独立中间表对象列表
     * @param status 中间表同步状态
     * @param errorMessage 同步错误消息
     */
    protected abstract void updateSyncStatus(List<T> dataList, IntegrationStagingStatus status, String errorMessage);

    /**
     * 执行当前接口独立中间表保存和业务同步。
     *
     * @param payload 第三方接口中间表处理载荷
     * @return 第三方接口中间表处理结果
     */
    public IntegrationStagingHandleResult handle(IntegrationStagingPayload payload) {
        List<T> dataList = convert(payload);
        if (dataList == null) {
            dataList = Collections.emptyList();
        }
        fillCommonFields(payload, dataList);
        IntegrationStagingHandleResult result = new IntegrationStagingHandleResult();
        result.setTotalCount(dataList.size());
        if (dataList.isEmpty()) {
            result.setMessage("未解析到需要同步的中间表数据");
            return result;
        }
        saveBatch(dataList);
        try {
            updateSyncStatus(dataList, IntegrationStagingStatus.SYNCING, null);
            syncToBusiness(dataList);
            updateSyncStatus(dataList, IntegrationStagingStatus.SUCCESS, null);
            result.setSuccessCount(dataList.size());
            result.setMessage("中间表数据同步业务表成功");
            return result;
        } catch (RuntimeException exception) {
            updateSyncStatus(dataList, IntegrationStagingStatus.FAILED, exception.getMessage());
            result.setFailCount(dataList.size());
            result.setMessage(exception.getMessage());
            throw exception;
        }
    }

    /**
     * 填充当前接口独立中间表公共字段。
     *
     * @param payload 第三方接口中间表处理载荷
     * @param dataList 当前接口独立中间表对象列表
     */
    private void fillCommonFields(IntegrationStagingPayload payload, List<T> dataList) {
        IntegrationApiDefinition definition = payload.getApiDefinition();
        LocalDateTime now = LocalDateTime.now();
        for (T data : dataList) {
            data.setChannelCode(definition.getChannelCode());
            data.setApiCode(definition.getApiCode());
            data.setDirection(payload.getDirection());
            data.setRequestId(payload.getRequestId());
            data.setBatchNo(payload.getBatchNo());
            data.setRawPayload(payload.getRawPayload());
            data.setSyncStatus(IntegrationStagingStatus.PENDING);
            data.setRetryCount(data.getRetryCount() == null ? 0 : data.getRetryCount());
            data.setReceivedTime(now);
        }
    }
}
