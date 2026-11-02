package com.hk.basicdata.domain.dto;

import com.hk.common.core.web.domain.BaseDTO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * 客户信息请求对象。
 *
 * @author hk
 * @date 2026-08-20 00:00:00
 */
@Getter
@Setter
public class CustomerDTO extends BaseDTO {

    /**
     * 客户标识。
     */
    private Long id;

    /**
     * 客户编码。
     */
    @NotBlank(message = "客户编码不能为空")
    @Size(max = 64, message = "客户编码不能超过64个字符")
    private String customerCode;

    /**
     * 客户名称。
     */
    @NotBlank(message = "客户名称不能为空")
    @Size(max = 100, message = "客户名称不能超过100个字符")
    private String customerName;

    /**
     * 客户等级。
     */
    @NotBlank(message = "客户等级不能为空")
    @Size(max = 20, message = "客户等级不能超过20个字符")
    private String customerLevel;

    /**
     * 联系方式，支持区号和手机号。
     */
    @NotBlank(message = "联系方式不能为空")
    @Size(max = 32, message = "联系方式不能超过32个字符")
    @Pattern(regexp = "^(?:\\+?[0-9]{1,4}[- ]?)?[0-9]{6,15}$",
            message = "联系方式格式不正确，请输入区号和手机号，例如+86-13800138000")
    private String contactPhone;

    /**
     * 客户地址。
     */
    @Size(max = 500, message = "客户地址不能超过500个字符")
    private String address;
}
