package com.hk.job.admin.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.job.admin.domain.JobLock;
import org.apache.ibatis.annotations.Mapper;

/**
 * 调度锁数据访问接口。
 *
 * @author hk
 * @date 2026-09-14 00:00:00
 */
@Mapper
public interface JobLockMapper extends BatchMapper<JobLock> {

    /**
     * 查询并锁定调度锁记录。
     *
     * @return 调度锁名称
     */
    String scheduleLock();

}
