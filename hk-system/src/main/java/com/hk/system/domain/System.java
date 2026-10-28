package com.hk.system.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hk.common.core.annotation.EnumValue;
import com.hk.common.core.annotation.Excel;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.excel.converter.EnumExcelConverter;
import com.hk.common.core.excel.converter.NumericExcelConverter;
import com.hk.common.core.web.domain.BaseEntity;
import com.hk.system.enums.SystemPlatformType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * 系统表 sys_system
 *
 * @author hk
 * @date 2026-07-23 16:00:00
 */
@Getter
@Setter
@TableName("sys_system")
public class System extends BaseEntity {

    /**
     * 系统ID
     */
    @Excel(name = "系统序号", converter = NumericExcelConverter.class)
    @TableId(value = "system_id", type = IdType.AUTO)
    private Long systemId;

    /**
     * 系统编码
     */
    @Excel(name = "系统编码")
    @NotBlank(message = "系统编码不能为空")
    @Size(min = 0, max = 64, message = "系统编码长度不能超过64个字符")
    private String systemCode;

    /**
     * 系统名称
     */
    @Excel(name = "系统名称")
    @NotBlank(message = "系统名称不能为空")
    @Size(min = 0, max = 100, message = "系统名称长度不能超过100个字符")
    private String systemName;

    /**
     * 系统类型，0表示系统管理，1表示业务平台。
     */
    @Excel(name = "System type", converter = EnumExcelConverter.class, enumClass = SystemPlatformType.class)
    @NotBlank(message = "System type must not be blank")
    private String systemType;

    /**
     * 系统图标
     */
    @Excel(name = "系统图标")
    @Size(min = 0, max = 100, message = "系统图标长度不能超过100个字符")
    private String icon;

    /**
     * 路由路径
     */
    @Excel(name = "路由路径")
    @Size(min = 0, max = 255, message = "路由路径长度不能超过255个字符")
    private String path;

    /**
     * 显示顺序
     */
    @Excel(name = "显示顺序")
    @NotNull(message = "显示顺序不能为空")
    private Integer orderNum;

    /**
     * 系统状态
     */
    @Excel(name = "系统状态", converter = EnumExcelConverter.class, enumClass = CommonStatus.class)
    @NotBlank(message = "系统状态不能为空")
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    private String status;

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("systemId", getSystemId())
                .append("systemCode", getSystemCode())
                .append("systemName", getSystemName())
                .append("systemType", getSystemType())
                .append("icon", getIcon())
                .append("path", getPath())
                .append("orderNum", getOrderNum())
                .append("status", getStatus())
                .append("createBy", getCreateBy())
                .append("createTime", getCreateTime())
                .append("updateBy", getUpdateBy())
                .append("updateTime", getUpdateTime())
                .append("remark", getRemark())
                .toString();
    }
}
