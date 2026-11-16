package com.hk.common.file.log.service;

import com.hk.common.file.log.domain.FileOperationLog;
import com.hk.common.file.log.domain.FileOperationLogQuery;
import com.hk.common.file.log.domain.FileOperationLogVO;

import com.hk.common.file.log.mapper.FileOperationLogMapper;
import com.github.pagehelper.Page;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 文件操作日志记录端口。
 *
 * @author hk
 * @date 2026-07-27 11:00:00
 */
@Service
public class FileOperationLogService {

    /**
     * 文件操作日志记录器。
     */
    private static final Logger log = LoggerFactory.getLogger(FileOperationLogService.class);

    /**
     * 文件操作日志 Mapper 提供器。
     */
    private final ObjectProvider<FileOperationLogMapper> logMapperProvider;

    /**
     * 创建文件操作日志服务。
     *
     * @param logMapperProvider 文件操作日志 Mapper 提供器
     */
    public FileOperationLogService(ObjectProvider<FileOperationLogMapper> logMapperProvider) {
        this.logMapperProvider = logMapperProvider;
    }

    /**
     * 保存文件操作日志。
     *
     * @param operationLog 文件操作日志对象
     */
    public void save(FileOperationLog operationLog) {
        if (operationLog == null) {
            return;
        }
        FileOperationLogMapper mapper = logMapperProvider.getIfAvailable();
        if (mapper != null) {
            try {
                mapper.insert(operationLog);
                return;
            } catch (Exception exception) {
                log.warn("文件操作日志写入数据库失败，已降级为普通日志记录: {}", exception.getMessage());
            }
        }
        log.info("文件操作日志 businessType={}, operationType={}, status={}, storageType={}, fileKey={}, costTime={}",
                operationLog.getBusinessType(), operationLog.getOperationType(), operationLog.getStatus(),
                operationLog.getStorageType(), operationLog.getFileKey(), operationLog.getCostTime());
    }

    /**
     * 查询文件操作日志并返回公共视图对象。
     *
     * @param query 查询条件
     * @return 文件日志视图集合
     */
    public List<FileOperationLogVO> selectList(FileOperationLogQuery query) {
        List<FileOperationLog> rows = logMapperProvider.getObject().selectFileOperationLogList(query);
        List<FileOperationLogVO> result = rows.stream().map(entity -> {
            FileOperationLogVO vo = new FileOperationLogVO();
            vo.setId(entity.getId());
            vo.setBusinessType(entity.getBusinessType());
            vo.setOperationType(entity.getOperationType() == null ? null : entity.getOperationType().name());
            vo.setStatus(entity.getStatus());
            vo.setStorageType(entity.getStorageType());
            vo.setFileName(entity.getFileName());
            vo.setFileKey(entity.getFileKey());
            vo.setFileSize(entity.getFileSize());
            vo.setTotalCount(entity.getTotalCount());
            vo.setSuccessCount(entity.getSuccessCount());
            vo.setErrorCount(entity.getErrorCount());
            vo.setErrorMessage(entity.getErrorMessage());
            vo.setCostTime(entity.getCostTime());
            vo.setCreateBy(entity.getCreateBy());
            vo.setCreateTime(entity.getCreateTime());
            vo.setRemark(entity.getRemark());
            return vo;
        }).toList();
        if (rows instanceof Page<?> source) {
            Page<FileOperationLogVO> page = new Page<>(source.getPageNum(), source.getPageSize());
            page.setTotal(source.getTotal());
            page.addAll(result);
            return page;
        }
        return result;
    }
}
