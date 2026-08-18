package com.hk.system.domain.dto;

import com.hk.common.core.web.domain.BaseDTO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 租户请求数据传输对象。
 *
 * @author hk
 * @date 2026-08-17 16:30:00
 */
@Getter
@Setter
public class SysTenantDTO extends BaseDTO {

    /**
     * 序列化版本号。
     */
    private static final long serialVersionUID = 1L;

    /**
     * 租户标识。
     */
    private Long tenantId;

    /**
     * 租户编码。
     */
    @NotBlank(message = "租户编码不能为空")
    @Size(max = 64, message = "租户编码长度不能超过64个字符")
    private String tenantCode;

    /**
     * 租户名称。
     */
    @NotBlank(message = "租户名称不能为空")
    @Size(max = 128, message = "租户名称长度不能超过128个字符")
    private String tenantName;

    /**
     * 关联的数据源键。
     */
    @NotBlank(message = "数据源键不能为空")
    @Size(max = 64, message = "数据源键长度不能超过64个字符")
    private String dataSourceKey;

    /**
     * 显示顺序。
     */
    private Integer orderNum;

    /**
     * 启用状态，0表示正常，1表示停用。
     */
    private String status;

    /**
     * 创建者账号。
     */
    private String createBy;

    /**
     * 创建时间。
     */
    private Date createTime;

    /**
     * 更新者账号。
     */
    private String updateBy;

    /**
     * 更新时间。
     */
    private Date updateTime;

    /**
     * 备注信息。
     */
    private String remark;
}
