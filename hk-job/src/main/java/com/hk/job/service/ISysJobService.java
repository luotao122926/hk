package com.hk.job.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hk.common.core.exception.job.TaskException;
import com.hk.job.domain.SysJob;
import org.quartz.SchedulerException;

import java.util.List;

/**
 * 定时任务调度信息 服务层
 *
 * @author hk
 */
public interface ISysJobService extends IService<SysJob> {
    List<SysJob> selectJobList(SysJob job);

    int pauseJob(SysJob job) throws SchedulerException;

    int resumeJob(SysJob job) throws SchedulerException;

    int deleteJob(SysJob job) throws SchedulerException;

    void deleteJobByIds(Long[] jobIds) throws SchedulerException;

    int changeStatus(SysJob job) throws SchedulerException;

    boolean run(SysJob job) throws SchedulerException;

    int insertJob(SysJob job) throws SchedulerException, TaskException;

    int updateJob(SysJob job) throws SchedulerException, TaskException;

    boolean checkCronExpressionIsValid(String cronExpression);
}
