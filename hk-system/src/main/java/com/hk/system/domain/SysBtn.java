package com.hk.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.annotation.Excel;
import com.hk.common.core.web.domain.BaseEntity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/** 按钮权限表 sys_btn */
@Getter
@Setter
@TableName("sys_btn")
public class SysBtn extends BaseEntity {
    private static final long serialVersionUID = 1L;

    @TableId(value = "btn_id", type = IdType.AUTO)
    private Long btnId;
    @Excel(name = "按钮名称")
    @NotBlank(message = "按钮名称不能为空")
    private String btnName;
    @Excel(name = "权限标识")
    @NotBlank(message = "权限标识不能为空")
    private String perms;
    private Integer orderNum;
    private String status;

    @TableField(exist = false)
    private Long systemId;
    @TableField(exist = false)
    private Long menuId;
    @TableField(exist = false)
    @NotNull(message = "页面不能为空")
    private Long pageId;
}
