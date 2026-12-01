package com.hk.basicdata.customer.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.hk.common.core.validation.EnumValue;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.web.domain.BaseQueryDTO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.math.BigDecimal;

/**
 * 客户信息请求及查询对象。
 *
 * @author hk
 * @date 2026-10-28 15:00:00
 */
@Getter
@Setter
public class CustomerDTO extends BaseQueryDTO {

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
     * 客户权重，范围0至100的整数。
     */
    @Min(value = 0, message = "客户权重不能小于0")
    @Max(value = 100, message = "客户权重不能大于100")
    private Integer customerWeight;

    /**
     * 接收客户权重时精确转换为整数，拒绝将小数静默截断。
     *
     * @param value 请求中的客户权重，空值交由业务默认或保留原值处理
     * @throws IllegalArgumentException 客户权重包含小数或超出整数范围时抛出
     */
    @JsonSetter("customerWeight")
    public void readCustomerWeight(BigDecimal value) {
        try {
            customerWeight = value == null ? null : value.intValueExact();
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException("客户权重必须为0至100的整数", exception);
        }
    }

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
     * 创建时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 更新时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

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
