package com.hk.integration.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.web.domain.BaseEntity;
import com.hk.integration.enums.IntegrationDirection;
import com.hk.integration.enums.IntegrationStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 第三方接口接入访问日志实体。
 *
 * @author hk
 * @date 2026-08-27 09:38:13
 */
@Getter
@Setter
@TableName(value = "sys_integration_log", excludeProperty = {"createBy", "updateBy", "updateTime", "remark"})
public class IntegrationLogRecord extends BaseEntity {

    /**
     * 第三方接口日志标识。
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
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
     * 日志执行状态。
     */
    private IntegrationStatus status;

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
    private LocalDateTime startTime;

    /**
     * 结束时间。
     */
    private LocalDateTime endTime;

    /**
     * 执行耗时毫秒数。
     */
    private Long durationMs;

}

