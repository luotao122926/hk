package com.hk.basicdata.domain.excel;

import com.hk.common.core.annotation.Excel;
import lombok.Getter;
import lombok.Setter;

/**
 * 产品组导入导出模型。
 *
 * @author hk
 * @date 2026-09-09 15:00:00
 */
@Getter
@Setter
public class ProductGroupExcel {

    /**
     * 产品组编码。
     */
    @Excel(name = "产品组编码", sort = 2)
    private String productGroupCode;

    /**
     * 产品组名称。
     */
    @Excel(name = "产品组名称", sort = 3)
    private String productGroupName;

    /**
     * 自定义规格。
     */
    @Excel(name = "自定义规格", sort = 4)
    private String customSpecEnabled;

    /**
     * 状态。
     */
    @Excel(name = "状态", sort = 5)
    private String status;

    /**
     * 备注。
     */
    @Excel(name = "备注", sort = 6)
    private String remark;
}


