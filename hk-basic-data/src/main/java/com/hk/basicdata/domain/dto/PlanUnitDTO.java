package com.hk.basicdata.domain.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import com.hk.common.core.enums.CommonStatus;
import com.hk.basicdata.enums.PlanUnitGrowthRule;
import com.hk.common.core.web.domain.BaseDTO;
import com.hk.common.core.annotation.EnumValue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 计划单元请求及查询对象。
 *
 * @author hk
 * @date 2026-10-28 12:51:00
 */
@Getter
@Setter
public class PlanUnitDTO extends BaseDTO {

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
     * 计划单元标识。
     */
    private Long id;

    /**
     * 计划单元编号。
     */
    @Size(max = 20, message = "计划单元编号不能超过20个字符")
    private String planUnitId;

    /**
     * 物料标识。
     */
    private Long itemId;

    /**
     * 物料编码。
     */
    @NotBlank(message = "物料编码不能为空")
    @Size(max = 20, message = "物料编码不能超过20个字符")
    private String itemCode;

    /**
     * 物料名称。
     */
    private String itemName;

    /**
     * 计划地点标识。
     */
    private Long planLocationId;

    /**
     * 计划地点代码。
     */
    @NotBlank(message = "计划地点代码不能为空")
    @Size(max = 20, message = "计划地点代码不能超过20个字符")
    private String planLocationCode;

    /**
     * 计划地点名称。
     */
    private String planLocationName;

    /**
     * 建行规则。
     */
    @NotBlank(message = "建行规则不能为空")
    @EnumValue(value = PlanUnitGrowthRule.class, useCode = true, message = "建行规则无效")
    private String growthRule;

    /**
     * 获取通用启停状态。
     *
     * @return 启停状态编码
     */
    @Override
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    public String getStatus() {
        return super.getStatus();
    }

    /**
     * 创建人。
     */
    private String createBy;

    /**
     * 创建时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 更新人。
     */
    private String updateBy;

    /**
     * 更新时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;
}

