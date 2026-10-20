package com.hk.common.core.excel.importer.service.impl;

import com.hk.common.core.excel.importer.domain.ImportLog;
import com.hk.common.core.excel.importer.domain.ImportLogQuery;
import com.hk.common.core.excel.importer.domain.ImportLogVO;
import com.hk.common.core.excel.importer.mapper.ImportLogMapper;
import com.hk.common.core.excel.importer.model.ImportResult;
import com.hk.common.core.excel.importer.service.ImportLogService;
import com.hk.common.core.mybatis.service.BaseServiceImpl;
import com.hk.common.core.utils.DateUtils;
import com.hk.common.core.utils.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 导入日志持久化服务。
 *
 * @author hk
 * @date 2026-08-31 10:00:00
 */
@Service
public class ImportLogServiceImpl extends BaseServiceImpl<ImportLogMapper, ImportLog, ImportLogVO> implements ImportLogService {

    /**
     * 错误日志最大保存长度。
     */
    private static final int ERROR_LOG_MAX_LENGTH = 2000;

    private final ImportLogMapper importLogMapper;

    /**
     * 创建导入日志持久化服务。
     *
     * @param importLogMapper 导入日志数据访问对象
     */
    public ImportLogServiceImpl(ImportLogMapper importLogMapper) {
        this.importLogMapper = importLogMapper;
    }

    /**
     * 保存导入结果。
     *
     * @param result   导入结果
     * @param operName 操作人
     */
    @Override
    public void save(ImportResult result, String operName) {
        if (result == null) {
            return;
        }
        ImportLog log = new ImportLog();
        log.setBusinessType(result.getBusinessType());
        log.setTotalCount(result.getTotalCount());
        log.setErrorCount(result.getErrorCount());
        log.setSuccessCount(result.getSuccessCount());
        String errorLog = result.getErrorLog();
        log.setErrorLog(StringUtils.isEmpty(errorLog) || errorLog.length() <= ERROR_LOG_MAX_LENGTH
                ? errorLog : errorLog.substring(0, ERROR_LOG_MAX_LENGTH));
        log.setCreateBy(operName);
        log.setUpdateBy(operName);
        log.setCreateTime(DateUtils.getNowDate());
        log.setUpdateTime(DateUtils.getNowDate());
        importLogMapper.insert(log);
    }

    /**
     * 查询导入日志并转换为视图对象。
     *
     * @param query 查询条件
     * @return 导入日志视图集合
     */
    @Override
    public List<ImportLogVO> selectList(ImportLogQuery query) {
        return importLogMapper.selectImportLogList(query).stream().map(entity -> {
            ImportLogVO vo = new ImportLogVO();
            vo.setImportLogId(entity.getImportLogId());
            vo.setBusinessType(entity.getBusinessType());
            vo.setTotalCount(entity.getTotalCount());
            vo.setErrorCount(entity.getErrorCount());
            vo.setSuccessCount(entity.getSuccessCount());
            vo.setErrorLog(entity.getErrorLog());
            vo.setCreateBy(entity.getCreateBy());
            vo.setCreateTime(entity.getCreateTime());
            vo.setUpdateBy(entity.getUpdateBy());
            vo.setUpdateTime(entity.getUpdateTime());
            vo.setRemark(entity.getRemark());
            return vo;
        }).toList();
    }

}
