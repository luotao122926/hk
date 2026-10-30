package com.hk.integration.model.response;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 第三方接口数据处理和推送汇总的统一结果。
 *
 * @author hk
 * @date 2026-08-04 20:00:00
 */
@Data
public class IntegrationHandleResult {

    /**
     * 请求数据数量。
     */
    private int requestCount;

    /**
     * 成功数据数量。
     */
    private int successCount;

    /**
     * 失败数据数量。
     */
    private int failCount;

    /**
     * 处理提示消息。
     */
    private String message;

    /**
     * 本次处理是否成功。
     */
    private boolean success;

    /**
     * 第三方接口业务状态码。
     */
    private String thirdPartyCode;

    /**
     * 计划处理批次数。
     */
    private int totalBatchCount;

    /**
     * 成功处理批次数。
     */
    private int successBatchCount;

    /**
     * 失败处理批次数。
     */
    private int failBatchCount;

    /**
     * 各批次处理结果。
     */
    private List<IntegrationHandleResult> batchResults = new ArrayList<>();

    /**
     * 创建全部成功的处理结果。
     *
     * @param count 成功处理数据数量
     * @return 处理结果
     */
    public static IntegrationHandleResult success(int count) {
        IntegrationHandleResult result = new IntegrationHandleResult();
        result.setRequestCount(count);
        result.setSuccessCount(count);
        result.setFailCount(0);
        result.setSuccess(true);
        result.setMessage("处理成功");
        return result;
    }
}
