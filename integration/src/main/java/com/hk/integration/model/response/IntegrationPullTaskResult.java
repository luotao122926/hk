package com.hk.integration.model.response;

import com.hk.integration.enums.IntegrationStatus;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 第三方接口异步拉取任务结果。
 *
 * @author hk
 * @date 2026-07-27 16:00:00
 */
@Data
public class IntegrationPullTaskResult {

    /**
     * 异步拉取任务标识。
     */
    private String taskId;

    /**
     * 第三方系统编码。
     */
    private String channelCode;

    /**
     * 异步拉取任务状态。
     */
    private IntegrationStatus status = IntegrationStatus.PENDING;

    /**
     * 当前执行的第三方接口编码。
     */
    private String currentApiCode;

    /**
     * 计划执行接口数量。
     */
    private int totalApiCount;

    /**
     * 已执行接口数量。
     */
    private int finishedApiCount;

    /**
     * 成功接口数量。
     */
    private int successApiCount;

    /**
     * 失败接口数量。
     */
    private int failApiCount;

    /**
     * 请求数据总数量。
     */
    private int requestCount;

    /**
     * 成功数据总数量。
     */
    private int successCount;

    /**
     * 失败数据总数量。
     */
    private int failCount;

    /**
     * 任务错误消息。
     */
    private String errorMessage;

    /**
     * 各接口执行结果列表。
     */
    private List<IntegrationPullApiResult> apiResults = new ArrayList<>();

    /**
     * 任务开始时间。
     */
    private LocalDateTime startTime;

    /**
     * 任务结束时间。
     */
    private LocalDateTime endTime;

    /**
     * 第三方单接口拉取结果。
     *
     * @author hk
     * @date 2026-07-27 16:00:00
     */
    @Data
    public static class IntegrationPullApiResult {

        /**
         * 第三方接口编码。
         */
        private String apiCode;

        /**
         * 第三方接口名称。
         */
        private String apiName;

        /**
         * 接口执行顺序。
         */
        private Integer sortOrder;

        /**
         * 接口执行是否成功。
         */
        private boolean success;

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
         * 错误消息。
         */
        private String errorMessage;
    }
}
