package com.hk.integration.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.web.domain.BaseDTO;
import com.hk.integration.enums.IntegrationDirection;
import com.hk.integration.enums.IntegrationStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 第三方接口访问日志数据传输对象。
 *
 * @author hk
 * @date 2026-08-27 09:38:13
 */
@Getter
@Setter
public class IntegrationLogRecordDTO extends BaseDTO {

    /**
     * 第三方接口日志标识。
     */
    private Long id;

    /**
     * 链路追踪标识。
     */
    private String traceId;

    /**
     * 第三方系统编码。
     */
    private String channelCode;

    /**
     * 第三方系统名称快照。
     */
    private String channelName;

    /**
     * 接口标识快照。
     */
    private Long apiId;

    /**
     * 第三方接口编码。
     */
    private String apiCode;

    /**
     * 接口名称快照。
     */
    private String apiName;

    /**
     * 接口调用方向。
     */
    private IntegrationDirection direction;

    /**
     * 请求方式。
     */
    private String requestMethod;

    /**
     * 接口路径。
     */
    private String requestPath;

    /**
     * 请求数据数量。
     */
    private Integer requestCount;

    /**
     * 成功数据数量。
     */
    private Integer successCount;

    /**
     * 失败数据数量。
     */
    private Integer failCount;

    /**
     * 当前页码。
     */
    private Integer pageNo;

    /**
     * 每页数量。
     */
    private Integer pageSize;

    /**
     * 总数据数量。
     */
    private Long totalCount;

    /**
     * 鉴权状态。
     */
    private IntegrationStatus authStatus;

    /**
     * 鉴权异常说明。
     */
    private String authErrorMsg;

    /**
     * 调用方 IP 地址。
     */
    private String callerIp;

    /**
     * 异常说明。
     */
    private String errorMsg;

    /**
     * 开始时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    /**
     * 开始时间范围开始值。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTimeStart;

    /**
     * 开始时间范围结束值。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTimeEnd;

    /**
     * 结束时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    /**
     * 结束时间范围开始值。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTimeStart;

    /**
     * 结束时间范围结束值。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTimeEnd;

    /**
     * 执行耗时毫秒数。
     */
    private Long durationMs;

    /**
     * 日志创建时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /**
     * 日志创建时间范围开始值。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTimeStart;

    /**
     * 日志创建时间范围结束值。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTimeEnd;

}

