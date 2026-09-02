package com.hk.common.log.service.excel;

import com.hk.common.core.importer.service.AbstractExcelService;
import com.hk.common.log.convert.OperLogConvert;
import com.hk.common.log.domain.OperLog;
import com.hk.common.log.service.IOperLogService;
import com.hk.common.log.domain.dto.OperLogDTO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import com.hk.common.core.importer.service.ImportLogService;

import java.util.List;

/**
 * 操作日志 Excel 服务。
 *
 * @author hk
 * @date 2026-09-02 00:00:00
 */
@Service
public class OperLogExcelService extends AbstractExcelService<OperLog, IOperLogService> {

    @Resource
    private IOperLogService operLogService;

    @Resource
    private OperLogConvert operLogConvert;

    /**
     * 获取操作日志服务。
     *
     * @return 操作日志服务
     */
    @Override
    protected IOperLogService getService() {
        return operLogService;
    }

    /**
     * 获取业务类型。
     *
     * @return 业务类型
     */
    @Override
    public String getBusinessType() {
        return "operLog";
    }

    /**
     * 获取工作表名称。
     *
     * @return 工作表名称
     */
    @Override
    public String getSheetName() {
        return "操作日志";
    }

    /**
     * 获取实体类型。
     *
     * @return 实体类型
     */
    @Override
    public Class<OperLog> getEntityClass() {
        return OperLog.class;
    }

    /**
     * 查询导出数据。
     *
     * @param query 查询条件
     * @return 导出数据
     */
    @Override
    public List<OperLog> selectExportData(OperLog query) {
        return getService().selectOperLogList(operLogConvert.toDto(query));
    }

    /**
     * 按请求条件查询导出数据。
     *
     * @param query 查询条件
     * @return 导出数据
     */
    public List<OperLog> selectExportData(OperLogDTO query) {
        return getService().selectOperLogList(query);
    }
}
