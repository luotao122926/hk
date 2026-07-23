package com.hk.job.service.excel;

import com.hk.common.core.importer.service.AbstractExcelService;
import com.hk.job.domain.SysJobLog;
import com.hk.job.service.ISysJobLogService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SysJobLogExcelService extends AbstractExcelService<SysJobLog, ISysJobLogService> {

    public String getBusinessType() {
        return "jobLog";
    }

    public Class<SysJobLog> getEntityClass() {
        return SysJobLog.class;
    }

    public List<SysJobLog> selectExportData(SysJobLog query) {
        return service.selectJobLogList(query);
    }

}
