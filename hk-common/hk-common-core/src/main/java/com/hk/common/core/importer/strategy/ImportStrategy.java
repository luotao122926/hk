package com.hk.common.core.importer.strategy;

import com.hk.common.core.excel.strategy.ExcelStrategy;
import com.hk.common.core.importer.model.ImportResult;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * 导入策略
 *
 * @param <T> 导入数据类型
 */
public interface ImportStrategy<T> extends ExcelStrategy {
    /**
     * 业务类型
     *
     * @return 业务类型
     */
    /**
     * 导入数据
     *
     * @param file          导入文件
     * @param updateSupport 是否支持更新
     * @param operName      操作人
     * @return 导入结果
     * @throws IOException IO异常
     */
    ImportResult importData(MultipartFile file, boolean updateSupport, String operName) throws IOException;

    /**
     * 下载导入模板
     *
     * @param response 响应
     * @throws IOException IO异常
     */
    void importTemplate(HttpServletResponse response) throws IOException;
}
