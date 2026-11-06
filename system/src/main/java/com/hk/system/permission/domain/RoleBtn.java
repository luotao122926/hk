package com.hk.system.permission.domain;

import com.hk.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * 角色与按钮关联关系，对应 sys_role_btn 表。
 *
 * @author hk
 * @date 2026-08-26 11:08:39
 */
@Getter
@Setter
@TableName(value = "sys_role_btn", excludeProperty = {"status", "id", "createBy", "createTime", "updateBy", "updateTime", "remark"})
public class RoleBtn extends BaseEntity {

    /**
     * 角色标识。
     */
    private Long roleId;

    /**
     * 系统标识。
     */
    private Long systemId;

    /**
     * 菜单标识。
     */
    private Long menuId;

    /**
     * 页面标识。
     */
    private Long pageId;

    /**
     * 按钮标识。
     */
    private Long btnId;
}
