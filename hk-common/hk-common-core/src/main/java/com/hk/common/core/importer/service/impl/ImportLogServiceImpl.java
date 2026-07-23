package com.hk.common.core.importer.service.impl;

import com.hk.common.core.importer.domain.ImportLog;
import com.hk.common.core.importer.mapper.ImportLogMapper;
import com.hk.common.core.importer.model.ImportResult;
import com.hk.common.core.importer.service.ImportLogService;
import com.hk.common.core.utils.DateUtils;
import com.hk.common.core.utils.StringUtils;

/**
 * 导入日志服务实现
 */
public class ImportLogServiceImpl implements ImportLogService {

    private static final int ERROR_LOG_MAX_LENGTH = 2000;

    private final ImportLogMapper importLogMapper;

    public ImportLogServiceImpl(ImportLogMapper importLogMapper) {
        this.importLogMapper = importLogMapper;
    }

    @Override
    public void save(ImportResult result, String operName) {
        if (result == null) {
            return;
        }
        ImportLog importLog = new ImportLog();
        importLog.setBusinessType(result.getBusinessType());
        importLog.setTotalCount(result.getTotalCount());
        importLog.setErrorCount(result.getErrorCount());
        importLog.setSuccessCount(result.getSuccessCount());
        importLog.setErrorLog(truncate(result.getErrorLog()));
        importLog.setCreateBy(operName);
        importLog.setUpdateBy(operName);
        importLog.setCreateTime(DateUtils.getNowDate());
        importLog.setUpdateTime(DateUtils.getNowDate());
        importLogMapper.insert(importLog);
    }

    private String truncate(String errorLog) {
        if (StringUtils.isEmpty(errorLog) || errorLog.length() <= ERROR_LOG_MAX_LENGTH) {
            return errorLog;
        }
        return errorLog.substring(0, ERROR_LOG_MAX_LENGTH);
    }
}
