package com.hk.system.api.domain.dto;

import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.annotation.EnumValue;

import com.hk.common.core.web.domain.BaseDTO;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 系统数据传输对象。
 *
 * @author hk
 * @date 2026-08-18 15:20:00
 */
@Getter
@Setter
public class SystemDTO extends BaseDTO {

    /**
     * 系统标识。
     */
    private Long systemId;

    /**
     * 系统编码。
     */
    private String systemCode;

    /**
     * 系统名称。
     */
    private String systemName;

    /**
     * 系统类型，0表示系统管理，1表示业务平台。
     */
    private String systemType;

    /**
     * 系统图标。
     */
    private String icon;

    /**
     * 路由路径。
     */
    private String path;

    /**
     * 显示顺序。
     */
    private Integer orderNum;

    /**
     * 菜单标识集合。
     */
    private Long[] menuIds;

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
     * 获取通用启停状态，空值由业务默认值或必填约束处理。
     *
     * @return 启停状态编码
     */
    @Override
    @EnumValue(value = CommonStatus.class, useCode = true, message = "状态只能为0（启用）或1（停用）")
    public String getStatus() {
        return super.getStatus();
    }
}
