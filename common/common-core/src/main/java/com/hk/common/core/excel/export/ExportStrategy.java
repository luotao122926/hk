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
     * 获取导出查询参数类型，业务可使用独立查询 DTO 承载日期范围。
     *
     * @return 查询类型，默认沿用 Excel 模型以兼容既有策略
     */
    default Class<?> getQueryClass() {
        return getEntityClass();
    }

    /**
     * 按独立查询对象读取导出模型，默认适配既有 Excel 查询契约。
     *
     * @param query 已按查询类型绑定的参数
     * @return 待导出的 Excel 模型集合
     * @throws ClassCastException 查询类型与策略声明不一致时抛出
     */
    default List<T> selectExportDataByQuery(Object query) {
        return selectExportData(getEntityClass().cast(query));
    }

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
