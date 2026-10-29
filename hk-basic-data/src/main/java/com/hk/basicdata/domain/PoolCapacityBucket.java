package com.hk.basicdata.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.web.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 池产能桶数据库实体。
 *
 * @author hk
 * @date 2026-10-29 10:00:00
 */
@Getter
@Setter
@TableName("pool_capacity_bucket")
public class PoolCapacityBucket extends BaseEntity {

    /**
     * 记录标识。
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 资源池标识。
     */
    private Long poolId;

    /**
     * 资源池编码。
     */
    private String poolCode;

    /**
     * 资源池名称。
     */
    private String poolName;

    /**
     * 时桶起始日期。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate bucketStartDate;

    /**
     * 时桶粒度。
     */
    private String bucketGranularity;

    /**
     * 可用量（小时）。
     */
    private BigDecimal availableHours;

    /**
     * 来源。
     */
    private String sourceType;

    /**
     * 启停状态。
     */
    private String status;

}
