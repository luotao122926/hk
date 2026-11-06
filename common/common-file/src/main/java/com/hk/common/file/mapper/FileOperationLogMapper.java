package com.hk.common.file.mapper;

import com.hk.common.core.mybatis.mapper.BatchMapper;
import com.hk.common.file.log.FileOperationLog;
import com.hk.common.file.log.FileOperationLogQuery;

/**
 * 文件操作日志数据访问接口。
 *
 * @author hk
 * @date 2026-08-31 10:15:00
 */
public interface FileOperationLogMapper extends BatchMapper<FileOperationLog> {

    /**
     * 分页查询文件操作日志。
     *
     * @param query 查询条件
     * @return 文件操作日志集合
     */
    java.util.List<FileOperationLog> selectFileOperationLogList(FileOperationLogQuery query);
}
