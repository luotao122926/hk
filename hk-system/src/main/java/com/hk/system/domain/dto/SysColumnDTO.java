package com.hk.system.domain.dto;

import com.hk.common.core.web.domain.BaseDTO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 页面列数据传输对象。
 *
 * @author hk
 * @date 2026-08-17 14:15:08
 */
@Getter
@Setter
public class SysColumnDTO extends BaseDTO {
    private static final long serialVersionUID = 1L;

    private Long columnId;

    @NotNull(message = "页面不能为空")
    private Long pageId;

    /**
     * 父列节点标识，顶层节点为0。
     */
    private Long parentId;

    @NotBlank(message = "列编码不能为空")
    private String columnCode;

    @NotBlank(message = "列名称不能为空")
    private String columnName;

    /**
     * 数据类型。
     */
    @NotBlank(message = "数据类型不能为空")
    @Pattern(regexp = "STRING|NUMBER|ENUM|BOOLEAN|DATE|DATETIME",
            message = "数据类型仅支持 STRING、NUMBER、ENUM、BOOLEAN、DATE、DATETIME")
    private String dataType;

    /**
     * 枚举数据来源，记录枚举对象的完整标识。
     */
    @Size(max = 255, message = "数据来源长度不能超过255个字符")
    private String dataSource;

    private Integer orderNum;

    private String status;

    /**
     * 创建者
     */
    private String createBy;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新者
     */
    private String updateBy;

    /**
     * 更新时间
     */
    private Date updateTime;

    /**
     * 备注
     */
    private String remark;
}
