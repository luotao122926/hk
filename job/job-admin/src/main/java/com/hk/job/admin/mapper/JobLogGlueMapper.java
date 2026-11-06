package com.hk.job.admin.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.job.admin.domain.JobLogGlue;
import com.hk.job.admin.domain.dto.JobLogGlueDTO;
import com.hk.job.admin.domain.vo.JobLogGlueVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 任务 GLUE 变更日志数据访问接口。
 *
 * @author hk
 * @date 2026-09-16 00:00:00
 */
@Mapper
public interface JobLogGlueMapper extends BatchMapper<JobLogGlue> {

    /**
     * 新增 GLUE 变更日志。
     *
     * @param jobLogGlue GLUE 变更日志实体
     * @return 影响行数
     */
    int save(JobLogGlue jobLogGlue);

    /**
     * 查询任务的 GLUE 变更历史。
     *
     * @param query 查询条件
     * @return GLUE 变更日志视图列表
     */
    List<JobLogGlueVO> findByJobId(JobLogGlueDTO query);

    /**
     * 删除任务超过保留数量的旧 GLUE 记录。
     *
     * @param jobId 任务标识
     * @param limit 保留数量
     * @return 影响行数
     */
    int removeOld(@Param("jobId") int jobId, @Param("limit") int limit);

    /**
     * 删除任务的全部 GLUE 记录。
     *
     * @param jobId 任务标识
     * @return 影响行数
     */
    int deleteByJobId(@Param("jobId") int jobId);

}
