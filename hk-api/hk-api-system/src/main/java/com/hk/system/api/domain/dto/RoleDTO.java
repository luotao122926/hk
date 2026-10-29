package com.hk.system.api.domain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.hk.common.core.annotation.EnumValue;
import com.hk.common.core.enums.CommonStatus;
import com.hk.common.core.web.domain.BaseDTO;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;

/**
 * 角色数据传输对象。
 *
 * @author hk
 * @date 2026-08-18 15:20:00
 */
@Getter
@Setter
public class RoleDTO extends BaseDTO {

    /**
     * 创建者账号。
     */
    private String createBy;

    /**
     * 创建时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 更新者账号。
     */
    private String updateBy;

    /**
     * 更新时间。
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /**
     * 角色标识。
     */
    private Long roleId;

    /**
     * 角色名称。
     */
    private String roleName;

    /**
     * 角色权限编码。
     */
    private String roleKey;

    /**
     * 角色显示顺序。
     */
    private Integer roleSort;

    /**
     * 数据权限范围。
     */
    private String dataScope;

    /**
     * 菜单树选择项是否关联显示。
     */
    private boolean menuCheckStrictly;

    /**
     * 部门树选择项是否关联显示。
     */
    private boolean deptCheckStrictly;

    /**
     * 删除标志。
     */
    private String delFlag;

    /**
     * 当前用户是否已关联此角色。
     */
    private boolean flag = false;

    /**
     * 菜单标识集合。
     */
    private Long[] menuIds;

    /**
     * 系统标识集合。
     */
    private Long[] systemIds;

    /**
     * 页面标识集合。
     */
    private Long[] pageIds;

    /**
     * 按钮标识集合。
     */
    private Long[] btnIds;

    /**
     * 页面列标识集合。
     */
    private Long[] columnIds;

    /**
     * 角色允许访问的租户标识集合。
     */
    private Long[] tenantIds;

    /**
     * 角色资源授权集合。
     */
    private List<RoleResourceGrantDTO> resourceGrants;

    /**
     * 部门标识集合。
     */
    private Long[] deptIds;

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
