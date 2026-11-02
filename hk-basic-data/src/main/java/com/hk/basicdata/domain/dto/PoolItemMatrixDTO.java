package com.hk.basicdata.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.annotation.EnumValue;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.web.domain.BaseDTO;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 消耗矩阵请求及查询对象。
 *
 * @author hk
 * @date 2026-10-29 10:00:00
 */
@Getter
@Setter
public class PoolItemMatrixDTO extends BaseDTO {

    /**
     * 记录标识。
     */
    private Long id;

    /**
     * 资源池标识。
     */
    private Long poolId;

    /**
     * 资源池编码。
     */
    @NotBlank(message = "资源池编码不能为空")
    @Size(max = 20, message = "资源池编码不能超过20个字符")
    private String poolCode;

    /**
     * 资源池名称。
     */
    @Size(max = 100, message = "资源池名称不能超过100个字符")
    private String poolName;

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
    @Size(max = 100, message = "物料名称不能超过100个字符")
    private String itemName;

    /**
     * 单件标准工时。
     */
    @NotNull(message = "单件标准工时不能为空")
    @DecimalMin(value = "0", inclusive = false, message = "单件标准工时必须大于0")
    @Digits(integer = 9, fraction = 4, message = "单件标准工时最多9位整数和4位小数")
    private BigDecimal stdHoursPerUnit;

    /**
     * 准备时间。
     */
    @DecimalMin(value = "0", inclusive = true, message = "准备时间不能小于0")
    @Digits(integer = 9, fraction = 4, message = "准备时间最多9位整数和4位小数")
    private BigDecimal setupTime;

    /**
     * 良率。
     */
    @DecimalMin(value = "0", inclusive = true, message = "良率不能小于0")
    @Digits(integer = 5, fraction = 4, message = "良率最多5位整数和4位小数")
    @DecimalMax(value = "1", message = "良率不能大于1")
    private BigDecimal yieldRate;

    /**
     * 换型成本。
     */
    @DecimalMin(value = "0", inclusive = true, message = "换型成本不能小于0")
    @Digits(integer = 12, fraction = 4, message = "换型成本最多12位整数和4位小数")
    private BigDecimal changeoverCost;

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
     * 获取通用启停状态，空值由业务默认值处理。
     *
     * @return 启停状态编码
     */
    @Override
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    public String getStatus() {
        return super.getStatus();
    }
}
