package com.xxl.job.admin.business.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.xxl.job.admin.business.model.XxlJobLock;
import org.apache.ibatis.annotations.Mapper;

/**
 * 调度锁数据访问接口。
 *
 * @author hk
 * @date 2026-09-14 00:00:00
 */
@Mapper
public interface XxlJobLockMapper extends BatchMapper<XxlJobLock> {

    /**
     * 查询并锁定调度锁记录。
     *
     * @return 调度锁名称
     */
    String scheduleLock();

}
