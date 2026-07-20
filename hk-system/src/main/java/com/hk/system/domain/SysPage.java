package com.hk.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.annotation.Excel;
import com.hk.common.core.web.domain.BaseEntity;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/** 页面信息表 sys_page */
@Getter
@Setter
@TableName("sys_page")
public class SysPage extends BaseEntity {
    private static final long serialVersionUID = 1L;

    @TableId(value = "page_id", type = IdType.AUTO)
    private Long pageId;
    private Long parentId;
    @Excel(name = "页面名称")
    @NotBlank(message = "页面名称不能为空")
    private String pageName;
    private Integer orderNum;
    @NotBlank(message = "路由地址不能为空")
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

    @TableField(exist = false)
    private Long systemId;
    @TableField(exist = false)
    private Long menuId;
    @TableField(exist = false)
    private Long[] menuIds;
    @TableField(exist = false)
    private Long[] btnIds;
    @TableField(exist = false)
    private Long[] columnIds;
}
