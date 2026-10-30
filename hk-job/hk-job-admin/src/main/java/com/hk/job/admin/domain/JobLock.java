package com.hk.job.admin.domain;

import com.hk.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * 调度锁实体。
 *
 * @author hk
 * @date 2026-09-16 00:00:00
 */
@Getter
@Setter
@TableName(value = "job_lock", excludeProperty = {"createBy", "createTime", "updateBy", "updateTime", "remark"})
public class JobLock extends BaseEntity {

    /**
     * 唯一的调度锁名称。
     */
    private String lockName;
}
