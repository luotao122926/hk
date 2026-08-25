package com.hk.common.core.excel.strategy;

/**
 * Excel 业务策略公共契约。
 *
 * @author hk
 * @date 2026-08-25 11:15:00
 */
public interface ExcelStrategy {

    /**
     * 获取 Excel 业务类型。
     *
     * @return Excel 业务类型
     */
    String getBusinessType();

    /**
     * 获取工作表名称。
     *
     * @return 具体业务工作表名称
     */
    String getSheetName();
}
