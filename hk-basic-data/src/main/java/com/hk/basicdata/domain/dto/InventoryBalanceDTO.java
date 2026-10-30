package com.hk.basicdata.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.hk.basicdata.enums.InventoryType;
import com.hk.common.core.annotation.EnumValue;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.web.domain.BaseDTO;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;

/**
 * 库存余额请求及查询对象。
 *
 * @author hk
 * @date 2026-10-28 16:00:00
 */
@Getter
@Setter
public class InventoryBalanceDTO extends BaseDTO {

    /**
     * 技术主键。
     */
    private Long id;

    /**
     * 计划单元标识。
     */
    @NotNull(message = "计划单元不能为空")
    @Positive(message = "计划单元标识必须大于0")
    private Long planUnitId;

    /**
     * 物料标识。
     */
    private Long itemId;

    /**
     * 物料编码。
     */
    @Size(max = 20, message = "物料编码不能超过20个字符")
    private String itemCode;

    /**
     * 物料名称。
     */
    @Size(max = 100, message = "物料名称不能超过100个字符")
    private String itemName;

    /**
     * 计划地点标识。
     */
    private Long planLocationId;

    /**
     * 计划地点代码。
     */
    @Size(max = 20, message = "计划地点代码不能超过20个字符")
    private String planLocationCode;

    /**
     * 计划地点名称。
     */
    @Size(max = 100, message = "计划地点名称不能超过100个字符")
    private String planLocationName;

    /**
     * 仓库标识。
     */
    private Long warehouseId;

    /**
     * 仓库代码。
     */
    @NotBlank(message = "仓库代码不能为空")
    @Size(max = 20, message = "仓库代码不能超过20个字符")
    private String warehouseCode;

    /**
     * 仓库名称。
     */
    @Size(max = 100, message = "仓库名称不能超过100个字符")
    private String warehouseName;

    /**
     * 所属组织标识。
     */
    private Long orgId;

    /**
     * 所属组织编码。
     */
    @Size(max = 20, message = "所属组织编码不能超过20个字符")
    private String orgCode;

    /**
     * 所属组织名称。
     */
    @Size(max = 100, message = "所属组织名称不能超过100个字符")
    private String orgName;

    /**
     * 批次号。
     */
    @Size(max = 20, message = "批次号不能超过20个字符")
    private String lotNo;

    /**
     * 保质期至。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate shelfLifeUntil;

    /**
     * 库存数量。
     */
    @NotNull(message = "库存数量不能为空")
    @DecimalMin(value = "0", inclusive = true, message = "库存数量不能为负数")
    @Digits(integer = 20, fraction = 4, message = "库存数量最多20位整数及4位小数")
    private BigDecimal onHandQty;

    /**
     * 已分配量。
     */
    @NotNull(message = "已分配量不能为空")
    @DecimalMin(value = "0", inclusive = true, message = "已分配量不能为负数")
    @Digits(integer = 20, fraction = 4, message = "已分配量最多20位整数及4位小数")
    private BigDecimal allocatedQty;

    /**
     * 库存类型。
     */
    @NotBlank(message = "库存类型不能为空")
    @EnumValue(value = InventoryType.class, useCode = true, message = "库存类型只能为良品、待检或冻结")
    @Size(max = 20, message = "库存类型不能超过20个字符")
    private String inventoryType;

    /**
     * 库存上限。
     */
    @DecimalMin(value = "0", inclusive = true, message = "库存上限不能为负数")
    @Digits(integer = 20, fraction = 4, message = "库存上限最多20位整数及4位小数")
    private BigDecimal inventoryUpperLimit;

    /**
     * 创建人。
     */
    @Size(max = 64, message = "创建人不能超过64个字符")
    private String createBy;

    /**
     * 创建时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 更新人。
     */
    @Size(max = 64, message = "更新人不能超过64个字符")
    private String updateBy;

    /**
     * 更新时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /**
     * 保质期至查询起点。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate shelfLifeUntilStart;

    /**
     * 保质期至查询终点。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate shelfLifeUntilEnd;

    /**
     * 创建时间查询起点。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTimeStart;

    /**
     * 创建时间查询终点。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTimeEnd;

    /**
     * 更新时间查询起点。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTimeStart;

    /**
     * 更新时间查询终点。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTimeEnd;

    /**
     * 获取启停状态。
     */
    @Override
    @EnumValue(value = CommonStatus.class, useCode = true, message = "启停状态无效")
    public String getStatus() {
        return super.getStatus();
    }

    /**
     * 校验已分配量不超过库存数量。
     */
    @JsonIgnore
    @AssertTrue(message = "已分配量不能超过库存数量")
    public boolean isAllocatedQuantityValid() {
        return onHandQty == null || allocatedQty == null || allocatedQty.compareTo(onHandQty) <= 0;
    }

    /**
     * 校验批次级保质期。
     */
    @JsonIgnore
    @AssertTrue(message = "填写批次号时必须填写保质期至")
    public boolean isLotShelfLifeValid() {
        return lotNo == null || lotNo.isBlank() || shelfLifeUntil != null;
    }

}

