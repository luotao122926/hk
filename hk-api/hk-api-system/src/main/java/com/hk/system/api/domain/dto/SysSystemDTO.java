package com.hk.system.api.domain.dto;

import com.hk.common.core.web.domain.BaseDTO;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * System transfer object.
 */
@Getter
@Setter
public class SysSystemDTO extends BaseDTO {
    private static final long serialVersionUID = 1L;

    /**
     * 系统ID
     */
    private Long systemId;

    /**
     * 系统编码
     */
    private String systemCode;

    /**
     * 系统名称
     */
    private String systemName;

    /**
     * 系统图标
     */
    private String icon;

    /**
     * 路由路径
     */
    private String path;

    /**
     * 显示顺序
     */
    private Integer orderNum;

    /**
     * 系统状态
     */
    private String status;

    /**
     * 菜单组
     */
    private Long[] menuIds;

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
