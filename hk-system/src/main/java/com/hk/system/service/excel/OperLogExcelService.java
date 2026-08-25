package com.hk.system.service.excel;

import com.hk.common.core.importer.service.AbstractExcelService;
import com.hk.system.api.domain.OperLog;
import com.hk.system.service.IOperLogService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OperLogExcelService extends AbstractExcelService<OperLog, IOperLogService> {

    /**
     * 操作日志服务。
     */
    @Resource
    private IOperLogService operLogService;

    @Override
    protected IOperLogService getService() {
        return operLogService;
    }

    public String getBusinessType() {
        return "operLog";
    }

    public Class<OperLog> getEntityClass() {
        return OperLog.class;
    }

    public List<OperLog> selectExportData(OperLog query) {
        return getService().selectOperLogList(query);
    }

}
