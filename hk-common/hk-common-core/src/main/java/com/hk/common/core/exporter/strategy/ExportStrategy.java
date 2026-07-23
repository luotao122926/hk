package com.hk.common.core.exporter.strategy;

import com.hk.common.core.excel.strategy.ExcelStrategy;
import jakarta.servlet.http.HttpServletResponse;

import java.util.List;

/**
 * Export operations supplied by one Excel business service.
 */
public interface ExportStrategy<T> extends ExcelStrategy {

    Class<T> getEntityClass();

    List<T> selectExportData(T query);

    void export(HttpServletResponse response, List<T> data);

    void exportTemplate(HttpServletResponse response);
}
