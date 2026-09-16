package com.hk.job.admin.mapper;

import com.hk.job.admin.model.JobInfo;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;


/**
 * job info
 * @author xuxueli 2016-1-12 18:03:45
 */
@Mapper
public interface JobInfoMapper extends BatchMapper<JobInfo> {

	List<JobInfo> pageList(@Param("offset") int offset,
									 @Param("pagesize") int pagesize,
									 @Param("jobGroup") int jobGroup,
									 @Param("triggerStatus") int triggerStatus,
									 @Param("name") String name,
									 @Param("executorHandler") String executorHandler,
									 @Param("author") String author);
	int pageListCount(@Param("offset") int offset,
							 @Param("pagesize") int pagesize,
							 @Param("jobGroup") int jobGroup,
							 @Param("triggerStatus") int triggerStatus,
							 @Param("name") String name,
							 @Param("executorHandler") String executorHandler,
							 @Param("author") String author);
	
	int save(JobInfo info);

	JobInfo loadById(@Param("id") int id);
	
	int update(JobInfo jobInfo);
	
	int delete(@Param("id") long id);

	List<JobInfo> getJobsByGroup(@Param("jobGroup") int jobGroup);

	int findAllCount();

	/**
	 * find schedule job, limit "trigger_status = 1"
	 *
	 * @param maxNextTime
	 * @param pagesize
	 * @return
	 */
	List<JobInfo> scheduleJobQuery(@Param("maxNextTime") long maxNextTime, @Param("pagesize") int pagesize );

	/**
	 * update schedule job
	 *
	 * 	1、can only update "trigger_status = 1", Avoid stopping tasks from being opened
	 * 	2、valid "triggerStatus gte 0", filter illegal state
	 *
	 * @param jobInfo
	 * @return
	 */
	int scheduleUpdate(JobInfo jobInfo);

	/**
	 * batch update job info
	 *
	 * @param jobInfoList
	 * @return
	 */
	int scheduleBatchUpdate(@Param("list") List<JobInfo> jobInfoList);

}
