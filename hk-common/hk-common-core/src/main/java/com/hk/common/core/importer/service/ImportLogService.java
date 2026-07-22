package com.hk.common.core.importer.service;

import com.hk.common.core.importer.model.ImportResult;

/**
 * 导入日志服务
 */
public interface ImportLogService {
    /**
     * 保存导入日志
     *
     * @param result   导入结果
     * @param operName 操作人
     */
    void save(ImportResult result, String operName);
}
