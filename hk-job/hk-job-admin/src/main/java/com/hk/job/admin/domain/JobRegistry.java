package com.hk.job.admin.domain;

import com.hk.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 执行器注册信息实体。
 *
 * @author hk
 * @date 2026-09-16 00:00:00
 */
@Getter
@Setter
@TableName(value = "job_registry", excludeProperty = {"createBy", "createTime", "updateBy", "remark"})
public class JobRegistry extends BaseEntity {

    /**
     * 注册分组。
     */
    private String registryGroup;

    /**
     * 注册键。
     */
    private String registryKey;

    /**
     * 注册值。
     */
    private String registryValue;

    /**
     * 更新时间。
     */
    private Date updateTime;
}
