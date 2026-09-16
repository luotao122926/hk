package com.hk.job.admin.mapper;

import com.hk.job.admin.model.JobLogReport;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * job log
 * @author xuxueli 2019-11-22
 */
@Mapper
public interface JobLogReportMapper extends BatchMapper<JobLogReport> {

	int saveOrUpdate(JobLogReport jobLogReport);

	List<JobLogReport> queryLogReport(@Param("triggerDayFrom") Date triggerDayFrom,
												@Param("triggerDayTo") Date triggerDayTo);

	JobLogReport queryLogReportTotal();

}
