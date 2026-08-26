package com.hk.job.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.job.domain.SysJobLog;
import com.hk.job.domain.dto.SysJobLogDTO;

import java.util.List;

/**
 * 定时任务调度日志信息 服务层
 *
 * @author hk
 * @date 2026-08-26 15:54:35
 */
public interface ISysJobLogService extends IService<SysJobLog> {

    /**
     * 根据查询条件查询调度日志列表。
     *
     * @param query 查询条件
     * @return 调度日志列表
     */
    List<SysJobLog> selectJobLogList(SysJobLogDTO query);

    /**
     * 批量删除调度日志。
     *
     * @param logIds 调度日志标识数组
     * @return 删除记录数
     */
    int deleteJobLogByIds(Long[] logIds);

    /**
     * 清空调度日志。
     */
    void cleanJobLog();
}
