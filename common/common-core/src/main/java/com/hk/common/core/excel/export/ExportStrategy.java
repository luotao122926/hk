package com.hk.common.core.excel.export;

import com.hk.common.core.excel.ExcelStrategy;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/**
 * 单个 Excel 业务服务提供的导出操作接口。
 *
 * @param <T> Excel导出模型类型
 * @author hk
 * @date 2026-08-26 11:08:39
 */
public interface ExportStrategy<T> extends ExcelStrategy {

    /**
     * 获取Excel导出模型类型。
     *
     * @return Excel导出模型类型
     */
    Class<T> getEntityClass();

    /**
     * 查询并返回待导出的Excel模型。
     *
     * @param query Excel模型查询条件
     * @return 待导出的Excel模型集合
     */
    List<T> selectExportData(T query);

    /**
     * 将Excel模型集合写入响应。
     *
     * @param response HTTP响应
     * @param data     Excel模型集合
     * @throws IOException 文件写出失败时抛出
     */
    void export(HttpServletResponse response, List<T> data) throws IOException;

    /**
     * 下载Excel导出模板。
     *
     * @param response HTTP响应
     * @throws IOException 模板写出失败时抛出
     */
    void exportTemplate(HttpServletResponse response) throws IOException;
}
