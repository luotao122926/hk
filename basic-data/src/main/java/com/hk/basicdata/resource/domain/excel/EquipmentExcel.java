package com.hk.basicdata.resource.domain.excel;

import com.hk.common.core.excel.annotation.Excel;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 设备导入导出模型。
 *
 * @author hk
 * @date 2026-09-09 15:00:00
 */
@Getter
@Setter
public class EquipmentExcel {

    /**
     * 设备编码。
     */
    @Excel(name = "设备编码", sort = 2)
    private String equipmentCode;

    /**
     * 设备名称。
     */
    @Excel(name = "设备名称", sort = 3)
    private String equipmentName;

    /**
     * 到货时间。
     */
    @Excel(name = "到货时间", dateFormat = "yyyy-MM-dd HH:mm:ss", sort = 4)
    private LocalDateTime arrivalTime;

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


