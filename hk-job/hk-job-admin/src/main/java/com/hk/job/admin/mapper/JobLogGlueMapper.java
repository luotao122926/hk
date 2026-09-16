package com.hk.job.admin.mapper;

import com.hk.job.admin.model.JobLogGlue;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * job log for glue
 * @author xuxueli 2016-5-19 18:04:56
 */
@Mapper
public interface JobLogGlueMapper extends BatchMapper<JobLogGlue> {
	
	int save(JobLogGlue jobLogGlue);
	
	List<JobLogGlue> findByJobId(@Param("jobId") int jobId);

	int removeOld(@Param("jobId") int jobId, @Param("limit") int limit);

	int deleteByJobId(@Param("jobId") int jobId);
	
}
