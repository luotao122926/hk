package com.hk.common.log.service.excel;

import com.hk.common.core.excel.importer.service.AbstractExcelService;
import com.hk.common.log.convert.OperLogConvert;
import com.hk.common.log.domain.OperLog;
import com.hk.common.log.domain.excel.OperLogExcel;
import com.hk.common.log.service.IOperLogService;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;
/**
 * 操作日志 Excel 服务。
 *
 * @author hk
 * @date 2026-10-30 10:30:00
 */
@Service
public class OperLogExcelService extends AbstractExcelService<OperLogExcel, OperLog> {

    @Resource
    private IOperLogService operLogService;

    @Resource
    private OperLogConvert operLogConvert;

    /**
     * 依赖注入完成后注册操作日志导入导出策略。
     */
    @PostConstruct
    protected void initializeBusiness() {
        initialize("operLog", "操作日志");
    }

    /**
     * 查询导出数据。
     *
     * @param query 查询条件
     * @return 导出数据
     */
    @Override
    protected List<OperLog> selectPersistenceData(OperLog query) {
        return operLogConvert.toEntityListFromVoList(operLogService.selectOperLogList(operLogConvert.toDto(query)));
    }

}
