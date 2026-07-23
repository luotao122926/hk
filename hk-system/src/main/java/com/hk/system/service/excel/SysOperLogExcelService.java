package com.hk.system.service.excel;

import com.hk.common.core.importer.service.AbstractExcelService;
import com.hk.system.api.domain.SysOperLog;
import com.hk.system.service.ISysOperLogService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SysOperLogExcelService extends AbstractExcelService<SysOperLog, ISysOperLogService> {

    public String getBusinessType() {
        return "operLog";
    }

    public Class<SysOperLog> getEntityClass() {
        return SysOperLog.class;
    }

    public List<SysOperLog> selectExportData(SysOperLog query) {
        return service.selectOperLogList(query);
    }

}
