package com.hk.system.domain;

import com.hk.common.core.enums.CommonStatus;

import com.hk.common.core.annotation.EnumValue;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.annotation.Excel;
import com.hk.common.core.web.domain.BaseEntity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 按钮权限表 sys_btn
 */
@Getter
@Setter
@TableName("sys_btn")
public class Btn extends BaseEntity {

    /**
     * 按钮标识。
     */
    @TableId(value = "btn_id", type = IdType.AUTO)
    private Long btnId;

    /**
     * 按钮名称。
     */
    @Excel(name = "按钮名称")
    @NotBlank(message = "按钮名称不能为空")
    private String btnName;

    /**
     * 所属页面标识。
     */
    @NotNull(message = "页面不能为空")
    private Long pageId;

    /**
     * 显示顺序。
     */
    private Integer orderNum;

    /**
     * 状态。
     */
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    private String status;

    /**
     * 页面名称快照。
     */
    private String pageName;

}
