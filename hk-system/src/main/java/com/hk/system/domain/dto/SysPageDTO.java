package com.hk.system.domain.dto;

import com.hk.common.core.web.domain.BaseDTO;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * Page transfer object.
 */
@Getter
@Setter
public class SysPageDTO extends BaseDTO {
    private static final long serialVersionUID = 1L;

    private Long pageId;

    private Long menuId;

    private Long parentId;

    private String pageName;

    private Integer orderNum;

    private String path;

    private String component;

    private String query;

    private String routeName;

    private Integer isFrame;

    private Integer isCache;

    private String visible;

    private String status;

    private String perms;

    private String icon;

    private Long systemId;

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
