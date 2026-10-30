package com.hk.basicdata.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.basicdata.enums.InTransitInventoryDocType;
import com.hk.basicdata.enums.InTransitInventoryReceiptStatus;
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
 * 在途库存请求及查询对象。
 *
 * @author hk
 * @date 2026-10-28 16:00:00
 */
@Getter
@Setter
public class InTransitInventoryDTO extends BaseDTO {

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
     * 单据类型。
     */
    @NotBlank(message = "单据类型不能为空")
    @Size(max = 20, message = "单据类型不能超过20个字符")
    @EnumValue(value = InTransitInventoryDocType.class, useCode = true, message = "单据类型无效")
    private String docType;

    /**
     * 单据号。
     */
    @NotBlank(message = "单据号不能为空")
    @Size(max = 30, message = "单据号不能超过30个字符")
    private String docNo;

    /**
     * 供应数量。
     */
    @NotNull(message = "供应数量不能为空")
    @DecimalMin(value = "0", inclusive = false, message = "供应数量必须大于0")
    @Digits(integer = 20, fraction = 4, message = "供应数量最多20位整数及4位小数")
    private BigDecimal receiptQty;

    /**
     * 预计到期日。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @NotNull(message = "预计到期日不能为空")
    private LocalDate expectedDate;

    /**
     * 供应状态。
     */
    @NotBlank(message = "供应状态不能为空")
    @Size(max = 10, message = "供应状态不能超过10个字符")
    @EnumValue(value = InTransitInventoryReceiptStatus.class, useCode = true, message = "供应状态无效")
    private String receiptStatus;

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
     * 预计到期日查询起点。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate expectedDateStart;

    /**
     * 预计到期日查询终点。
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate expectedDateEnd;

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

}

