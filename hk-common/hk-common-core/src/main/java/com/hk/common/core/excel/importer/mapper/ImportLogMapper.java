package com.hk.common.core.excel.importer.mapper;

import com.hk.common.core.excel.importer.domain.ImportLog;
import com.hk.common.core.excel.importer.domain.ImportLogQuery;
import com.hk.common.core.mybatis.mapper.BatchMapper;

/**
 * 导入日志数据访问接口。
 *
 * @author hk
 * @date 2026-08-31 10:00:00
 */
public interface ImportLogMapper extends BatchMapper<ImportLog> {

    /**
     * 分页查询导入日志。
     *
     * @param query 查询条件
     * @return 导入日志实体集合
     */
    java.util.List<ImportLog> selectImportLogList(ImportLogQuery query);
}
