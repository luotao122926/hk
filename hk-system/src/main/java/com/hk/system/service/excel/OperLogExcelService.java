package com.hk.system.service.excel;

import com.hk.common.core.importer.service.AbstractExcelService;
import com.hk.system.api.domain.OperLog;
import com.hk.system.service.IOperLogService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OperLogExcelService extends AbstractExcelService<OperLog, IOperLogService> {

    public String getBusinessType() {
        return "operLog";
    }

    public Class<OperLog> getEntityClass() {
        return OperLog.class;
    }

    public List<OperLog> selectExportData(OperLog query) {
        return service.selectOperLogList(query);
    }

}
