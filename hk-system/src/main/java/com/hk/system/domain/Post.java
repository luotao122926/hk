package com.hk.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.annotation.EnumValue;
import com.hk.common.core.annotation.Excel;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.excel.converter.EnumExcelConverter;
import com.hk.common.core.excel.converter.NumericExcelConverter;
import com.hk.common.core.web.domain.BaseEntity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * 岗位表 sys_post
 *
 * @author hk
 * @date 2026-08-11 09:38:48
 */
@Getter
@Setter
@TableName("sys_post")
public class Post extends BaseEntity {

    /**
     * 岗位序号
     */
    @TableId(value = "post_id", type = IdType.AUTO)
    @Excel(name = "岗位序号", converter = NumericExcelConverter.class)
    private Long postId;

    /**
     * 岗位编码
     */
    @Excel(name = "岗位编码")
    @NotBlank(message = "岗位编码不能为空")
    @Size(min = 0, max = 64, message = "岗位编码长度不能超过64个字符")
    private String postCode;

    /**
     * 岗位名称
     */
    @Excel(name = "岗位名称")
    @NotBlank(message = "岗位名称不能为空")
    @Size(min = 0, max = 50, message = "岗位名称长度不能超过50个字符")
    private String postName;

    /**
     * 岗位排序
     */
    @Excel(name = "岗位排序")
    @NotNull(message = "显示顺序不能为空")
    private Integer postSort;

    /**
     * 状态
     */
    @Excel(name = "状态", converter = EnumExcelConverter.class, enumClass = CommonStatus.class)
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    private String status;

    /**
     * 用户是否存在此岗位标识
     */
    @TableField(exist = false)
    private boolean flag = false;

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("postId", getPostId())
                .append("postCode", getPostCode())
                .append("postName", getPostName())
                .append("postSort", getPostSort())
                .append("status", getStatus())
                .append("createBy", getCreateBy())
                .append("createTime", getCreateTime())
                .append("updateBy", getUpdateBy())
                .append("updateTime", getUpdateTime())
                .append("remark", getRemark())
                .toString();
    }
}
