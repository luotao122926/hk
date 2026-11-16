package com.hk.basicdata.inventory.domain.excel;

import com.hk.common.core.excel.annotation.Excel;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.excel.converter.EnumExcelConverter;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 物料仓库关系导入导出模型。
 *
 * @author hk
 * @date 2026-10-28 00:00:00
 */
@Getter
@Setter
public class ItemWarehouseExcel {

    /**
     * 物料编码。
     */
    @NotBlank(message = "物料编码不能为空")
    @Size(max = 20, message = "物料编码不能超过20个字符")
    @Excel(name = "物料编码", sort = 1)
    private String itemCode;

    /**
     * 物料名称。
     */
    @Excel(name = "物料名称", sort = 2)
    private String itemName;

    /**
     * 仓库编码。
     */
    @NotBlank(message = "仓库编码不能为空")
    @Size(max = 20, message = "仓库编码不能超过20个字符")
    @Excel(name = "仓库编码", sort = 3)
    private String warehouseCode;

    /**
     * 仓库名称。
     */
    @Excel(name = "仓库名称", sort = 4)
    private String warehouseName;

    /**
     * 生产组织编码。
     */
    @Excel(name = "生产组织编码", sort = 5)
    private String orgCode;

    /**
     * 生产组织名称。
     */
    @Excel(name = "生产组织名称", sort = 6)
    private String orgName;

    /**
     * 状态，0启用、1停用。
     */
    @Excel(name = "状态", sort = 7, converter = EnumExcelConverter.class,
            enumClass = CommonStatus.class)
    private String status;

    /**
     * 创建人。
     */
    @Excel(name = "创建人", sort = 8)
    private String createBy;

    /**
     * 创建时间。
     */
    @Excel(name = "创建时间", sort = 9, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 更新人。
     */
    @Excel(name = "更新人", sort = 10)
    private String updateBy;

    /**
     * 更新时间。
     */
    @Excel(name = "更新时间", sort = 11, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /**
     * 备注。
     */
    @Excel(name = "备注", sort = 12)
    private String remark;
}
