package com.hk.basicdata.domain.excel;

import com.hk.common.core.annotation.Excel;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 物料替代料导入导出模型。
 *
 * @author hk
 * @date 2026-09-09 15:00:00
 */
@Getter
@Setter
public class ItemSubstituteExcel {

    /**
     * 物料编码。
     */
    @Excel(name = "物料编码", sort = 3)
    private String itemCode;

    /**
     * 物料名称。
     */
    @Excel(name = "物料名称", sort = 4)
    private String itemName;

    /**
     * 替代料编码。
     */
    @Excel(name = "替代料编码", sort = 6)
    private String substituteItemCode;

    /**
     * 替代料名称。
     */
    @Excel(name = "替代料名称", sort = 7)
    private String substituteItemName;

    /**
     * 生效时间。
     */
    @Excel(name = "生效时间", dateFormat = "yyyy-MM-dd HH:mm:ss", sort = 8)
    private LocalDateTime effectiveTime;

    /**
     * 状态。
     */
    @Excel(name = "状态", sort = 9)
    private String status;
    
    /**
     * 备注。
     */
    @Excel(name = "备注", sort = 10)
    private String remark;
}


