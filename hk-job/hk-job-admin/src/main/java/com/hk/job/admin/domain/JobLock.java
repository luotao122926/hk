package com.hk.job.admin.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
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
@TableName("job_lock")
public class JobLock {

    /**
     * 锁名称，同时作为主键。
     */
    @TableId(value = "lock_name", type = IdType.INPUT)
    private String lockName;
}
