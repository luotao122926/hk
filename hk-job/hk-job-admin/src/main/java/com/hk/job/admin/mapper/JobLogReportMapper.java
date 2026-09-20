package com.hk.job.admin.mapper;

import com.hk.job.admin.domain.JobLogReport;
import com.hk.job.admin.domain.dto.JobLogReportDTO;
import com.hk.job.admin.domain.vo.JobLogReportVO;
import com.hk.common.core.mybatis.mapper.BatchMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * 调度日志报表数据访问接口。
 *
 * @author hk
 * @date 2026-09-16 00:00:00
 */
@Mapper
public interface JobLogReportMapper extends BatchMapper<JobLogReport> {

	/**
	 * 新增或更新调度日志日报。
	 *
	 * @param jobLogReport 调度日志报表实体
	 * @return 影响行数
	 */
	int saveOrUpdate(JobLogReport jobLogReport);

	/**
	 * 查询指定日期范围的调度日志报表。
	 *
	 * @param query 查询条件
	 * @return 调度日志报表视图列表
	 */
	List<JobLogReportVO> queryLogReport(JobLogReportDTO query);

	/**
	 * 汇总全部调度日志报表。
	 *
	 * @return 调度日志报表汇总视图
	 */
	JobLogReportVO queryLogReportTotal();

}
