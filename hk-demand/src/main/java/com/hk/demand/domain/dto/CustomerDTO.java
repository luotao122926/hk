package com.hk.demand.domain.dto;

import com.hk.common.core.enums.CommonStatus;

import lombok.Getter;
import lombok.Setter;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.web.domain.BaseDTO;
import jakarta.validation.constraints.*;
import com.hk.common.core.annotation.EnumValue;
import com.hk.common.core.enums.YesOrNo;

/**
 * 客户信息请求及查询对象。
 *
 * @author hk
 * @date 2026-10-28 15:00:00
 */
@Getter
@Setter
public class CustomerDTO extends BaseDTO {

    /**
     * 客户信息标识。
     */
    private Long id;

    /**
     * 客户编码。
     */
    @NotBlank(message = "客户编码不能为空")
    @Size(max = 20, message = "客户编码不能超过20个字符")
    private String customerCode;

    /**
     * 客户名称。
     */
    @NotBlank(message = "客户名称不能为空")
    @Size(max = 50, message = "客户名称不能超过50个字符")
    private String customerName;

    /**
     * 客户等级。
     */
    @Size(max = 10, message = "客户等级不能超过10个字符")
    private String customerGrade;

    /**
     * 是否启用。
     */
    @NotBlank(message = "是否启用不能为空")
    @EnumValue(value = YesOrNo.class, useValue = true, message = "是否启用只能为是或否")
    private String enabledFlag;

    /**
     * 联系方式。
     */
    @Size(max = 32, message = "联系方式不能超过32个字符")
    @Pattern(regexp = "^(?:$|(?:\\+?[0-9]{1,4}[- ]?)?[0-9]{6,15})$", message = "联系方式格式不正确")
    private String contactPhone;

    /**
     * 客户地址。
     */
    @Size(max = 500, message = "客户地址不能超过500个字符")
    private String address;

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
     * 获取通用启停状态，空值由业务默认值或必填约束处理。
     *
     * @return 启停状态编码
     */
    @Override
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    public String getStatus() {
        return super.getStatus();
    }
}
