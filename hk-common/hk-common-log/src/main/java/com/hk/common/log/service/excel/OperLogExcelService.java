package com.hk.common.log.service.excel;

import com.hk.common.core.excel.importer.model.ImportValidationContext;
import com.hk.common.core.excel.converter.ExcelModelMapper;
import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.log.convert.OperLogConvert;
import com.hk.common.log.domain.OperLog;
import com.hk.common.log.domain.excel.OperLogExcel;
import com.hk.common.log.service.IOperLogService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;
/**
 * 操作日志 Excel 服务。
 *
 * @author hk
 * @date 2026-09-02 00:00:00
 */
@Service
public class OperLogExcelService extends AbstractExcelService<OperLogExcel, OperLog> {

    @Resource
    private IOperLogService operLogService;

    @Resource
    private OperLogConvert operLogConvert;

    /**
     * 创建本次导入独享的公共校验状态。
     *
     * @param dataList 导入实体集合
     * @param updateSupport 是否支持更新
     * @param operName 操作人
     * @return 本批次校验状态
     */
    @Override
    protected ImportValidationContext<OperLog> prepareValidation(List<OperLog> dataList, boolean updateSupport, String operName) {
        return new ImportValidationContext<>(0, updateSupport, operName, dataList);
    }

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
    public Class<OperLogExcel> getEntityClass() {
        return OperLogExcel.class;
    }

    /**
     * 查询导出数据。
     *
     * @param query 查询条件
     * @return 导出数据
     */
    @Override
    protected List<OperLog> selectPersistenceData(OperLog query) {
        return operLogConvert.toEntityListFromVoList(getService().selectOperLogList(operLogConvert.toDto(query)));
    }

    @Override
    protected OperLog convertToPersistence(OperLogExcel source) {
        return ExcelModelMapper.map(source, OperLog.class);
    }

    @Override
    protected OperLogExcel convertToExcel(OperLog source) {
        return ExcelModelMapper.map(source, OperLogExcel.class);
    }

    @Override
    protected Class<OperLog> getPersistenceClass() {
        return OperLog.class;
    }
}
