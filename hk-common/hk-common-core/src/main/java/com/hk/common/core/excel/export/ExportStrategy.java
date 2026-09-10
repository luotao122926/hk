package com.hk.common.core.excel.export;

import com.hk.common.core.excel.ExcelStrategy;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/**
 * 单个 Excel 业务服务提供的导出操作接口。
 *
 * @param <T> 导出数据类型
 * @author hk
 * @date 2026-08-26 11:08:39
 */
public interface ExportStrategy<T> extends ExcelStrategy {

    Class<T> getEntityClass();

    List<T> selectExportData(T query);

    void export(HttpServletResponse response, List<T> data) throws IOException;

    void exportTemplate(HttpServletResponse response) throws IOException;
}
