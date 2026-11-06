package com.hk.job.admin.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.job.admin.domain.JobLog;
import com.hk.job.admin.domain.dto.JobLogDTO;
import com.hk.job.admin.domain.vo.JobLogVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 调度日志数据访问接口。
 *
 * @author hk
 * @date 2026-09-16 00:00:00
 */
@Mapper
public interface JobLogMapper extends BatchMapper<JobLog> {

    /**
     * 分页查询调度日志视图。
     *
     * @param query 查询条件
     * @return 调度日志视图列表
     */
    List<JobLogVO> pageList(JobLogDTO query);

    /**
     * 统计调度日志数量。
     *
     * @param query 查询条件
     * @return 调度日志数量
     */
    int pageListCount(JobLogDTO query);

    /**
     * 根据标识查询调度日志实体。
     *
     * @param id 日志标识
     * @return 调度日志实体
     */
    JobLog load(@Param("id") long id);

    /**
     * 新增调度日志。
     *
     * @param jobLog 调度日志实体
     * @return 生成的日志标识
     */
    long save(JobLog jobLog);

    /**
     * 更新调度触发信息。
     *
     * @param jobLog 调度日志实体
     * @return 影响行数
     */
    int updateTriggerInfo(JobLog jobLog);

    /**
     * 更新任务执行结果。
     *
     * @param jobLog 调度日志实体
     * @return 影响行数
     */
    int updateHandleInfo(JobLog jobLog);

    /**
     * 删除指定任务的调度日志。
     *
     * @param jobId 任务标识
     * @return 影响行数
     */
    int delete(@Param("jobId") int jobId);

    /**
     * 查询指定时间范围的日志统计。
     *
     * @param from 开始时间
     * @param to   结束时间
     * @return 日志统计数据
     */
    Map<String, Object> findLogReport(@Param("from") Date from,
                                      @Param("to") Date to);

    /**
     * 查询待清理的日志标识。
     *
     * @param jobGroup        执行器组标识
     * @param jobId           任务标识
     * @param clearBeforeTime 清理截止时间
     * @param clearBeforeNum  保留日志数量
     * @param pagesize        单次查询数量
     * @return 日志标识列表
     */
    List<Long> findClearLogIds(@Param("jobGroup") int jobGroup,
                               @Param("jobId") int jobId,
                               @Param("clearBeforeTime") Date clearBeforeTime,
                               @Param("clearBeforeNum") int clearBeforeNum,
                               @Param("pagesize") int pagesize);

    /**
     * 批量清理调度日志。
     *
     * @param logIds 日志标识列表
     * @return 影响行数
     */
    int clearLog(@Param("logIds") List<Long> logIds);

    /**
     * 查询等待告警的失败日志标识。
     *
     * @param pagesize 查询条数
     * @return 日志标识列表
     */
    List<Long> findFailJobLogIds(@Param("pagesize") int pagesize);

    /**
     * 更新日志告警状态。
     *
     * @param logId          日志标识
     * @param oldAlarmStatus 原告警状态
     * @param newAlarmStatus 新告警状态
     * @return 影响行数
     */
    int updateAlarmStatus(@Param("logId") long logId,
                          @Param("oldAlarmStatus") int oldAlarmStatus,
                          @Param("newAlarmStatus") int newAlarmStatus);

    /**
     * 查询执行器失联的运行中日志标识。
     *
     * @param losedTime 失联判定时间
     * @return 日志标识列表
     */
    List<Long> findLostJobIds(@Param("losedTime") Date losedTime);

}
