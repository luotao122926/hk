package com.hk.common.core.excel.importer.domain;

import com.hk.common.core.web.domain.BaseDTO;

/**
 * 导入日志查询条件。
 *
 * @author hk
 * @date 2026-08-31 11:00:00
 */
public class ImportLogQuery extends BaseDTO {

    /**
     * 导入业务类型。
     */
    private String businessType;

    public String getBusinessType() {
        return businessType;
    }

    public void setBusinessType(String businessType) {
        this.businessType = businessType;
    }
}
