package com.xxl.job.admin.business.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

/**
 * 调度锁实体。
 *
 * @author hk
 * @date 2026-09-14 00:00:00
 */
@TableName("xxl_job_lock")
public class XxlJobLock {

    /**
     * 锁名称，同时作为主键。
     */
    @TableId(value = "lock_name", type = IdType.INPUT)
    private String lockName;

    /**
     * 获取锁名称。
     *
     * @return 锁名称
     */
    public String getLockName() {
        return lockName;
    }

    /**
     * 设置锁名称。
     *
     * @param lockName 锁名称
     */
    public void setLockName(String lockName) {
        this.lockName = lockName;
    }
}
