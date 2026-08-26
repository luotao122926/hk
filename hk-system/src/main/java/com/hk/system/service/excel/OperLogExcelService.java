package com.hk.system.service.excel;

import com.hk.common.core.importer.service.AbstractExcelService;
import com.hk.system.domain.OperLog;
import com.hk.system.api.domain.dto.OperLogDTO;
import com.hk.system.convert.OperLogConvert;
import com.hk.system.service.IOperLogService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 操作日志 Excel 服务。
 *
 * @author hk
 * @date 2026-08-26 15:54:35
 */
@Service
public class OperLogExcelService extends AbstractExcelService<OperLog, IOperLogService> {

    /**
     * 操作日志服务。
     */
    @Resource
    private IOperLogService operLogService;

    @Resource
    private OperLogConvert operLogConvert;

    @Override
    protected IOperLogService getService() {
        return operLogService;
    }

    public String getBusinessType() {
        return "operLog";
    }

    /**
     * 获取操作日志工作表名称。
     *
     * @return 操作日志工作表名称
     */
    @Override
    public String getSheetName() {
        return "操作日志";
    }

    public Class<OperLog> getEntityClass() {
        return OperLog.class;
    }

    @Override
    public List<OperLog> selectExportData(OperLog query) {
        return getService().selectOperLogList(operLogConvert.toDto(query));
    }

    public List<OperLog> selectExportData(OperLogDTO query) {
        return getService().selectOperLogList(query);
    }

}
