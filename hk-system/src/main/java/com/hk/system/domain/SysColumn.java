package com.hk.system.domain;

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
 * 页面列定义表 sys_column
 */
@Getter
@Setter
@TableName("sys_column")
public class SysColumn extends BaseEntity {
    private static final long serialVersionUID = 1L;

    @TableId(value = "column_id", type = IdType.AUTO)
    private Long columnId;

    @NotNull(message = "页面不能为空")
    private Long pageId;

    @Excel(name = "列编码")
    @NotBlank(message = "列编码不能为空")
    private String columnCode;

    @Excel(name = "列名称")
    @NotBlank(message = "列名称不能为空")
    private String columnName;

    private Integer orderNum;

    private String status;
}
