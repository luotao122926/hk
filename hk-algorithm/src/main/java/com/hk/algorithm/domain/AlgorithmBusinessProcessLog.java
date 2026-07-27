package com.hk.algorithm.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 算法输出业务解析日志实体。
 *
 * @author hk
 * @date 2026-07-27 17:10:00
 */
@Getter
@Setter
@TableName("algorithm_business_process_log")
public class AlgorithmBusinessProcessLog extends BaseEntity {
    /**
     * 业务解析日志主键。
     */
    @TableId(value = "process_id", type = IdType.AUTO)
    private Long processId;
    /**
     * 算法执行日志主键。
     */
    private Long executionId;
    /**
     * 业务结果处理器编码。
     */
    private String handlerCode;
    /**
     * 业务解析状态。
     */
    private String processStatus;
    /**
     * 业务解析开始时间。
     */
    private LocalDateTime startTime;
    /**
     * 业务解析完成时间。
     */
    private LocalDateTime completeTime;
    /**
     * 业务解析异常说明。
     */
    private String errorMessage;
}
