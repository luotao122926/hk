package com.hk.job.service.excel;

import com.hk.common.core.importer.service.AbstractExcelService;
import com.hk.job.domain.SysJobLog;
import com.hk.job.domain.dto.SysJobLogDTO;
import com.hk.job.convert.SysJobLogConvert;
import com.hk.job.service.ISysJobLogService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 调度日志 Excel 服务。
 *
 * @author hk
 * @date 2026-08-26 15:54:35
 */
@Service
public class SysJobLogExcelService extends AbstractExcelService<SysJobLog, ISysJobLogService> {

    /**
     * 任务日志服务。
     */
    @Resource
    private ISysJobLogService jobLogService;

    @Resource
    private SysJobLogConvert jobLogConvert;

    @Override
    protected ISysJobLogService getService() {
        return jobLogService;
    }

    public String getBusinessType() {
        return "jobLog";
    }

    /**
     * 获取定时任务日志工作表名称。
     *
     * @return 定时任务日志工作表名称
     */
    @Override
    public String getSheetName() {
        return "定时任务日志";
    }

    public Class<SysJobLog> getEntityClass() {
        return SysJobLog.class;
    }

    @Override
    public List<SysJobLog> selectExportData(SysJobLog query) {
        return getService().selectJobLogList(jobLogConvert.toDto(query));
    }

    public List<SysJobLog> selectExportData(SysJobLogDTO query) {
        return getService().selectJobLogList(query);
    }

}
