package com.hk.system.tenant.domain.vo;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 租户展示对象。
 *
 * @author hk
 * @date 2026-08-17 16:30:00
 */
@Getter
@Setter
public class TenantVO {

    /**
     * 租户标识。
     */
    private Long id;

    /**
     * 租户编码。
     */
    private String tenantCode;

    /**
     * 租户名称。
     */
    private String tenantName;

    /**
     * 数据源配置标识快照。
     */
    private Long dataSourceId;

    /**
     * 关联的数据源键。
     */
    private String dataSourceKey;

    /**
     * 显示顺序。
     */
    private Integer orderNum;

    /**
     * 启用状态。
     */
    private String status;

    /**
     * 创建者账号。
     */
    private String createBy;

    /**
     * 创建时间。
     */
    private Date createTime;

    /**
     * 更新者账号。
     */
    private String updateBy;

    /**
     * 更新时间。
     */
    private Date updateTime;

    /**
     * 备注信息。
     */
    private String remark;

}
