package com.hk.common.core.excel.importer.service;

import com.hk.common.core.excel.importer.domain.ImportLogQuery;
import com.hk.common.core.excel.importer.domain.ImportLogVO;
import com.hk.common.core.excel.importer.model.ImportResult;

import java.util.List;

/**
 * 导入日志记录端口，由具体应用决定日志持久化方式。
 *
 * @author hk
 * @date 2026-08-31 10:00:00
 */
public interface ImportLogService {

    /**
     * 保存一次导入结果。
     *
     * @param result   导入结果
     * @param operName 操作人
     */
    void save(ImportResult result, String operName);

    /**
     * 查询导入日志。
     *
     * @param query 查询条件
     * @return 导入日志视图集合
     */
    List<ImportLogVO> selectList(ImportLogQuery query);
}
