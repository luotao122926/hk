package com.hk.job.admin.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.job.admin.domain.JobInfo;
import com.hk.job.admin.domain.dto.JobInfoDTO;
import com.hk.job.admin.domain.vo.JobInfoVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;


/**
 * 调度任务数据访问接口。
 *
 * @author hk
 * @date 2026-09-16 00:00:00
 */
@Mapper
public interface JobInfoMapper extends BatchMapper<JobInfo> {

    /**
     * 分页查询调度任务视图。
     *
     * @param query 查询条件
     * @return 调度任务视图列表
     */
    List<JobInfoVO> pageList(JobInfoDTO query);

    /**
     * 统计调度任务数量。
     *
     * @param query 查询条件
     * @return 调度任务数量
     */
    int pageListCount(JobInfoDTO query);

    /**
     * 新增调度任务。
     *
     * @param info 调度任务实体
     * @return 影响行数
     */
    int save(JobInfo info);

    /**
     * 根据标识查询调度任务实体。
     *
     * @param id 任务标识
     * @return 调度任务实体
     */
    JobInfo loadById(@Param("id") int id);

    /**
     * 更新调度任务。
     *
     * @param jobInfo 调度任务实体
     * @return 影响行数
     */
    int update(JobInfo jobInfo);

    /**
     * 删除调度任务。
     *
     * @param id 任务标识
     * @return 影响行数
     */
    int delete(@Param("id") long id);

    /**
     * 查询执行器组下的调度任务。
     *
     * @param jobGroup 执行器组标识
     * @return 调度任务实体列表
     */
    List<JobInfo> getJobsByGroup(@Param("jobGroup") int jobGroup);

    /**
     * 统计全部调度任务数量。
     *
     * @return 调度任务数量
     */
    int findAllCount();

    /**
     * 查询待调度且处于运行状态的任务。
     *
     * @param maxNextTime 最大下次触发时间
     * @param pagesize    查询条数
     * @return 调度任务实体列表
     */
    List<JobInfo> scheduleJobQuery(@Param("maxNextTime") long maxNextTime, @Param("pagesize") int pagesize);

    /**
     * 更新运行中任务的调度状态。
     *
     * @param jobInfo 调度任务实体
     * @return 影响行数
     */
    int scheduleUpdate(JobInfo jobInfo);

    /**
     * 批量更新任务调度状态。
     *
     * @param jobInfoList 调度任务实体列表
     * @return 影响行数
     */
    int scheduleBatchUpdate(@Param("list") List<JobInfo> jobInfoList);

}
